/**
 * دوال الخادم — نقل التحقق الفعلي وقرارات الحظر من العميل إلى الخادم.
 *
 * النشر: راجع firebase/README.md
 * بعد النشر ضع رابط الدوال في التطبيق:
 *   res/values/secrets.xml → firebase_functions_base_url
 *
 * تخزين الأسرار على الخادم (لا في التطبيق إطلاقاً):
 *   userData/<secretId>/pinHash     = PBKDF2-SHA256(pin, salt عشوائي) بصيغة "iterations:saltB64:hashB64"
 *   userData/<secretId>/loginCode   = رمز الدخول (يُعيَّن يدوياً من الكونسول أو عبر setLoginCode)
 *   userData/<secretId>/pinSalt     = (اختياري داخل الصيغة أعلاه)
 * قواعد database.rules.json تمنع قراءة/كتابة هذه الحقول من العميل نهائياً.
 */
const functions = require("firebase-functions");
const admin = require("firebase-admin");
const crypto = require("crypto");

admin.initializeApp();
const db = admin.database();

const MAX_FAILS = 5;
const LOCK_MS = 30 * 1000;

function pbkdf2(pin, saltB64, iterations) {
  return crypto.pbkdf2Sync(pin, Buffer.from(saltB64, "base64"), iterations, 32, "sha256").toString("base64");
}

function constantTimeEquals(a, b) {
  const ba = Buffer.from(String(a)); const bb = Buffer.from(String(b));
  if (ba.length !== bb.length) return false;
  return crypto.timingSafeEqual(ba, bb);
}

async function checkAndBumpRateLimit(key) {
  const ref = db.ref("rateLimits/" + key);
  const snap = await ref.once("value");
  const now = Date.now();
  const cur = snap.val() || { fails: 0, lockUntil: 0 };
  if (cur.lockUntil && now < cur.lockUntil) return false;
  return cur;
}

async function recordFail(key, cur) {
  const fails = (cur.fails || 0) + 1;
  const upd = fails >= MAX_FAILS
    ? { fails: 0, lockUntil: Date.now() + LOCK_MS }
    : { fails, lockUntil: 0 };
  await db.ref("rateLimits/" + key).set(upd);
}

// ---------------------------------------------------------------------------
// POST {secretId, pin} → {ok}
// ---------------------------------------------------------------------------
exports.verifyGuestPin = functions.region("europe-west1").https.onRequest(async (req, res) => {
  res.set("Access-Control-Allow-Origin", "*");
  if (req.method === "OPTIONS") { res.set("Access-Control-Allow-Methods", "POST"); res.status(204).send(""); return; }
  if (req.method !== "POST") { res.status(405).json({ ok: false }); return; }

  const { secretId, pin } = req.body || {};
  if (!secretId || !pin || !/^\d{6}$/.test(String(pin))) { res.json({ ok: false }); return; }

  const rlKey = ("pin_" + secretId).replace(/[.#$\[\]/]/g, "_").slice(0, 200);
  const cur = await checkAndBumpRateLimit(rlKey);
  if (cur === false) { res.json({ ok: false, locked: true }); return; }

  try {
    const snap = await db.ref("userData/" + secretId + "/pinHash").once("value");
    const stored = snap.val();
    if (!stored) { await recordFail(rlKey, cur); res.json({ ok: false, notSet: true }); return; }

    const [iterStr, saltB64, hashB64] = String(stored).split(":");
    const calc = pbkdf2(String(pin), saltB64, parseInt(iterStr, 10) || 150000);
    if (constantTimeEquals(calc, hashB64)) {
      await db.ref("rateLimits/" + rlKey).set({ fails: 0, lockUntil: 0 });
      // منح ادعاء pinVerified ليقرأ العميل البيانات المحمية بالقواعد
      res.json({ ok: true });
    } else {
      await recordFail(rlKey, cur);
      res.json({ ok: false });
    }
  } catch (e) {
    console.error("verifyGuestPin error", e);
    res.status(500).json({ ok: false });
  }
});

// ---------------------------------------------------------------------------
// POST {secretId, password} → {ok}
// ---------------------------------------------------------------------------
exports.verifyLogin = functions.region("europe-west1").https.onRequest(async (req, res) => {
  res.set("Access-Control-Allow-Origin", "*");
  if (req.method === "OPTIONS") { res.set("Access-Control-Allow-Methods", "POST"); res.status(204).send(""); return; }
  if (req.method !== "POST") { res.status(405).json({ ok: false }); return; }

  const { secretId, password } = req.body || {};
  if (!secretId || !password) { res.json({ ok: false }); return; }

  const rlKey = ("login_" + secretId).replace(/[.#$\[\]/]/g, "_").slice(0, 200);
  const cur = await checkAndBumpRateLimit(rlKey);
  if (cur === false) { res.json({ ok: false, locked: true }); return; }

  try {
    const banSnap = await db.ref("userData/" + secretId + "/isBanned").once("value");
    if (banSnap.val() === true) { res.json({ ok: false, banned: true }); return; }

    const snap = await db.ref("userData/" + secretId + "/loginCode").once("value");
    const stored = snap.val();
    if (!stored) { res.json({ ok: false, notSet: true }); return; }

    if (constantTimeEquals(String(password), String(stored))) {
      await db.ref("rateLimits/" + rlKey).set({ fails: 0, lockUntil: 0 });
      res.json({ ok: true });
    } else {
      await recordFail(rlKey, cur);
      res.json({ ok: false });
    }
  } catch (e) {
    console.error("verifyLogin error", e);
    res.status(500).json({ ok: false });
  }
});

// ---------------------------------------------------------------------------
// حظر مستخدم — من الخادم فقط (قرار الحظر لا يُتخذ من العميل)
// الاستدعاء: من حساب مسؤول عبر Admin SDK أو بتوكن مسؤول موثّق.
// ---------------------------------------------------------------------------
exports.setUserBan = functions.region("europe-west1").https.onCall(async (data, context) => {
  if (!context.auth || context.auth.token.admin !== true) {
    throw new functions.https.HttpsError("permission-denied", "admin only");
  }
  const secretId = String(data.secretId || "");
  const banned = data.banned === true;
  if (!secretId) throw new functions.https.HttpsError("invalid-argument", "secretId required");

  await db.ref("userData/" + secretId + "/isBanned").set(banned);
  return { ok: true, secretId, banned };
});

// ---------------------------------------------------------------------------
// تعيين رمز دخول لمعرّف — للمسؤول فقط (بديل إدارة الكونسول اليدوية)
// ---------------------------------------------------------------------------
exports.setLoginCode = functions.region("europe-west1").https.onCall(async (data, context) => {
  if (!context.auth || context.auth.token.admin !== true) {
    throw new functions.https.HttpsError("permission-denied", "admin only");
  }
  const secretId = String(data.secretId || "");
  const loginCode = String(data.loginCode || "");
  if (!secretId || loginCode.length < 6) {
    throw new functions.https.HttpsError("invalid-argument", "secretId + loginCode(>=6) required");
  }
  await db.ref("userData/" + secretId + "/loginCode").set(loginCode);
  return { ok: true };
});
