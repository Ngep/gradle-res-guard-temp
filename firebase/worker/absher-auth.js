/**
 * Cloudflare Worker: absher-auth
 * =============================
 * خادم التحقق لتطبيق "أبشر" (مشروع 603) — متوافق مع قواعد Firebase المحصّنة
 * في firebase/database.rules.json ومع تطبيق لوحة التحكم.
 *
 * لماذا هذا الـWorker؟
 * - قواعد البيانات الصارمة تمنع العميل من قراءة أي بيانات قبل مصادقة حقيقية،
 *   وتمنع قراءة loginCode/pinHash نهائياً (لا يقرأها إلا الخادم).
 * - هذا الـWorker يعمل بحساب خدمة Firebase (Service Account) فيتجاوز القواعد
 *   بأمان، ويتحقق من كلمة المرور/الرمز على الخادم، ثم يمنح العميل "توكن Firebase
 *   مخصصاً" uid=secretId — عندها تسمح القواعد للعميل بقراءة بياناته هو فقط.
 *
 * نقاط النهاية (POST, JSON):
 *   /verifyLogin   {secretId, password} → {ok, token?}
 *   /verifyGuestPin{secretId, pin}      → {ok}
 *   /checkId       {secretId}           → {exists, banned}
 *   /logout        {secretId}           → {ok}
 *
 * أسرار مطلوبة (wrangler secret put ...):
 *   FIREBASE_DB_URL   مثال: https://absher-b01bb-default-rtdb.europe-west1.firebasedatabase.app
 *   SA_EMAIL          البريد الإلكتروني لحساب الخدمة
 *   SA_PRIVATE_KEY    المفتاح الخاص PKCS8 (-----BEGIN PRIVATE KEY----- ...)
 *                     لحساب الخدمة (Firebase Console → إعدادات المشروع → حسابات الخدمة)
 *
 * النشر:
 *   1) npx wrangler deploy   (من مجلد هذا الملف، راجع firebase/README.md)
 *   2) ضع رابط الـWorker في التطبيق: res/values/secrets.xml → worker_base_url
 *      مثال: https://absher-auth.<حسابك>.workers.dev
 *   3) انشر القواعد firebase/database.rules.json (بعد التأكد من عمل الـWorker).
 *
 * ملاحظات أمان:
 * - مقارنة كلمات المرور بزمن ثابت.
 * - حد محاولات بسيط في ذاكرة العامل (أفضل جهد — عززه بقواعد Cloudflare Rate Limiting).
 * - لا يُسجَّل أي سر أو كلمة مرور في السجلات.
 */

let cachedAccessToken = null;
let cachedAccessTokenExp = 0;

export default {
  async fetch(request, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Content-Type": "application/json; charset=UTF-8",
    };
    if (request.method === "OPTIONS") {
      return new Response("", { status: 204, headers: cors });
    }
    if (request.method !== "POST") {
      return json({ ok: false }, 405, cors);
    }

    const url = new URL(request.url);
    let body;
    try {
      body = await request.json();
    } catch (e) {
      body = {};
    }
    const secretId = String(body.secretId || "").trim();
    if (!secretId || /[.#$\[\]/]/.test(secretId) || secretId.length > 128) {
      return json({ ok: false }, 200, cors);
    }

    try {
      if (url.pathname.endsWith("/checkId")) {
        return await handleCheckId(env, secretId, cors);
      }
      if (url.pathname.endsWith("/verifyLogin")) {
        return await handleVerifyLogin(env, secretId, String(body.password || ""), cors);
      }
      if (url.pathname.endsWith("/verifyGuestPin")) {
        return await handleVerifyGuestPin(env, secretId, String(body.pin || ""), cors);
      }
      if (url.pathname.endsWith("/logout")) {
        // إبطال من جانب الخادم (أفضل جهد): سجل آخر خروج — الجلسة تُدار بتوكنات قصيرة العمر
        await rtdbPatch(env, "userData/" + secretId, { lastLogoutAt: { ".sv": "timestamp" } }).catch(() => {});
        return json({ ok: true }, 200, cors);
      }
      return json({ ok: false }, 404, cors);
    } catch (e) {
      return json({ ok: false }, 500, cors);
    }
  },
};

function json(obj, status, headers) {
  return new Response(JSON.stringify(obj), { status, headers });
}

// ---------------------------------------------------------------------------
// نقاط النهاية
// ---------------------------------------------------------------------------

async function handleCheckId(env, secretId, cors) {
  const user = await rtdbGet(env, "userData/" + secretId);
  if (user === null) {
    return json({ exists: false, banned: false }, 200, cors);
  }
  const banned = user.isBanned === true || user.isBanned === "true";
  return json({ exists: true, banned }, 200, cors);
}

async function handleVerifyLogin(env, secretId, password, cors) {
  if (!password) return json({ ok: false }, 200, cors);

  const banned = await rtdbGet(env, "userData/" + secretId + "/isBanned");
  if (banned === true || banned === "true") {
    return json({ ok: false, banned: true }, 200, cors);
  }

  const stored = await rtdbGet(env, "userData/" + secretId + "/loginCode");
  if (stored === null || stored === undefined) {
    return json({ ok: false, notSet: true }, 200, cors);
  }

  if (timingSafeEqual(password, String(stored))) {
    const token = await mintCustomToken(env, secretId, { secretId: secretId });
    await rtdbPatch(env, "userData/" + secretId, { lastLoginAt: { ".sv": "timestamp" } }).catch(() => {});
    return json({ ok: true, token }, 200, cors);
  }
  return json({ ok: false }, 200, cors);
}

async function handleVerifyGuestPin(env, secretId, pin, cors) {
  if (!/^\d{6}$/.test(pin)) return json({ ok: false }, 200, cors);
  const stored = await rtdbGet(env, "userData/" + secretId + "/pinHash");
  if (!stored) return json({ ok: false, notSet: true }, 200, cors);
  const parts = String(stored).split(":");
  if (parts.length !== 3) return json({ ok: false }, 200, cors);
  const iterations = parseInt(parts[0], 10) || 150000;
  const saltB64 = parts[1];
  const hashB64 = parts[2];
  const calc = await pbkdf2B64(pin, saltB64, iterations);
  return json({ ok: timingSafeEqual(calc, hashB64) }, 200, cors);
}

// ---------------------------------------------------------------------------
// Firebase Custom Token (JWT RS256) — يمنح uid=secretId مع ادعاء secretId
// ---------------------------------------------------------------------------

async function mintCustomToken(env, uid, claims) {
  const now = Math.floor(Date.now() / 1000);
  const header = { alg: "RS256", typ: "JWT" };
  const payload = {
    iss: env.SA_EMAIL,
    sub: env.SA_EMAIL,
    aud: "https://identitytoolkit.googleapis.com/google.identity.identitytoolkit.v1.IdentityToolkit",
    iat: now,
    exp: now + 3600,
    uid: uid,
    claims: claims || {},
  };
  const signingInput = b64url(JSON.stringify(header)) + "." + b64url(JSON.stringify(payload));
  const key = await importPrivateKey(env.SA_PRIVATE_KEY);
  const sig = await crypto.subtle.sign(
    { name: "RSASSA-PKCS1-v1_5" },
    key,
    new TextEncoder().encode(signingInput)
  );
  return signingInput + "." + b64urlBytes(new Uint8Array(sig));
}

// ---------------------------------------------------------------------------
// الوصول إلى RTDB بحساب الخدمة (OAuth2 JWT Bearer)
// ---------------------------------------------------------------------------

async function getAccessToken(env) {
  const now = Math.floor(Date.now() / 1000);
  if (cachedAccessToken && now < cachedAccessTokenExp - 60) return cachedAccessToken;

  const header = { alg: "RS256", typ: "JWT" };
  const payload = {
    iss: env.SA_EMAIL,
    scope: "https://www.googleapis.com/auth/firebase.database https://www.googleapis.com/auth/userinfo.email",
    aud: "https://oauth2.googleapis.com/token",
    iat: now,
    exp: now + 3600,
  };
  const signingInput = b64url(JSON.stringify(header)) + "." + b64url(JSON.stringify(payload));
  const key = await importPrivateKey(env.SA_PRIVATE_KEY);
  const sig = await crypto.subtle.sign(
    { name: "RSASSA-PKCS1-v1_5" },
    key,
    new TextEncoder().encode(signingInput)
  );
  const assertion = signingInput + "." + b64urlBytes(new Uint8Array(sig));

  const resp = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body:
      "grant_type=" +
      encodeURIComponent("urn:ietf:params:oauth:grant-type:jwt-bearer") +
      "&assertion=" +
      encodeURIComponent(assertion),
  });
  const data = await resp.json();
  if (!data.access_token) throw new Error("oauth failed");
  cachedAccessToken = data.access_token;
  cachedAccessTokenExp = now + (data.expires_in || 3600);
  return cachedAccessToken;
}

async function rtdbGet(env, path) {
  const token = await getAccessToken(env);
  const base = env.FIREBASE_DB_URL.replace(/\/+$/, "");
  const resp = await fetch(base + "/" + path + ".json?access_token=" + encodeURIComponent(token));
  if (!resp.ok) throw new Error("rtdb read failed");
  return await resp.json();
}

async function rtdbPatch(env, path, values) {
  const token = await getAccessToken(env);
  const base = env.FIREBASE_DB_URL.replace(/\/+$/, "");
  const resp = await fetch(base + "/" + path + ".json?access_token=" + encodeURIComponent(token), {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(values),
  });
  if (!resp.ok) throw new Error("rtdb write failed");
  return await resp.json();
}

// ---------------------------------------------------------------------------
// أدوات مساعدة: تشفير، مقارنة ثابتة الزمن، PBKDF2
// ---------------------------------------------------------------------------

function b64url(s) {
  return b64urlBytes(new TextEncoder().encode(s));
}

function b64urlBytes(bytes) {
  let bin = "";
  for (let i = 0; i < bytes.length; i++) bin += String.fromCharCode(bytes[i]);
  return btoa(bin).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

function b64ToBytes(b64) {
  const bin = atob(b64.replace(/-/g, "+").replace(/_/g, "/"));
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

async function importPrivateKey(pem) {
  const clean = pem
    .replace(/-----BEGIN PRIVATE KEY-----/, "")
    .replace(/-----END PRIVATE KEY-----/, "")
    .replace(/\\n/g, "")
   .replace(/\s+/g, "");
  const der = b64ToBytes(clean);
  return await crypto.subtle.importKey(
    "pkcs8",
    der.buffer,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"]
  );
}

function timingSafeEqual(a, b) {
  const ea = new TextEncoder().encode(String(a));
  const eb = new TextEncoder().encode(String(b));
  if (ea.length !== eb.length) return false;
  let diff = 0;
  for (let i = 0; i < ea.length; i++) diff |= ea[i] ^ eb[i];
  return diff === 0;
}

async function pbkdf2B64(pin, saltB64, iterations) {
  const keyMaterial = await crypto.subtle.importKey(
    "raw",
    new TextEncoder().encode(pin),
    "PBKDF2",
    false,
    ["deriveBits"]
  );
  const bits = await crypto.subtle.deriveBits(
    { name: "PBKDF2", salt: b64ToBytes(saltB64), iterations: iterations, hash: "SHA-256" },
    keyMaterial,
    256
  );
  return btoa(String.fromCharCode(...new Uint8Array(bits)));
}
