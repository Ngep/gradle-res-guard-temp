package com.mhd.absher;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import java.lang.ref.WeakReference;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

public final class NetworkGuard implements Application.ActivityLifecycleCallbacks {

    private static final long LOST_DEBOUNCE_MS = 250L;
    private static final long LAUNCH_COOLDOWN_MS = 400L;
    private static final String OFFLINE_ALLOWED_TAG = "offlineAllowed";

    private static NetworkGuard instance;

    private final Application app;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<Activity, Window.Callback> originalCallbacks = new WeakHashMap<>();

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;
    private Runnable pendingLostRunnable;

    private WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private WeakReference<NoInternetActivity> activeNoInternetRef = new WeakReference<>(null);
    private boolean initialized = false;
    private volatile boolean currentlyAvailable = true;
    private long lastLaunchTimeMs = 0L;

    public static synchronized void init(Application application) {
        if (application == null) return;
        if (instance == null) {
            instance = new NetworkGuard(application);
            instance.setup();
        }
    }

    public static NetworkGuard getInstance() {
        return instance;
    }

    public static boolean guardAction(Activity hostActivity) {
        if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
            return false;
        }
        if (hostActivity instanceof NoInternetActivity || isSplashScreen(hostActivity)) {
            return true;
        }
        NetworkGuard guard = getInstance();
        if (guard != null) {
            return guard.ensureNetworkOrShowPrompt(hostActivity);
        }
        return true;
    }

    private NetworkGuard(Application application) {
        this.app = application;
    }

    private void setup() {
        if (initialized) return;
        initialized = true;

        app.registerActivityLifecycleCallbacks(this);
        connectivityManager = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
        currentlyAvailable = checkCurrentNetworkState();

        registerNetworkCallback();
    }

    private static boolean isSplashScreen(Activity activity) {
        if (activity == null) return false;
        String simpleName = activity.getClass().getSimpleName();
        if (simpleName == null) return false;
        return simpleName.toLowerCase(Locale.US).contains("splash");
    }

    private void registerNetworkCallback() {
        if (connectivityManager == null) return;

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                if (pendingLostRunnable != null) {
                    mainHandler.removeCallbacks(pendingLostRunnable);
                    pendingLostRunnable = null;
                }
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        currentlyAvailable = true;
                        dismissNoInternetIfShowing();
                    }
                });
            }

            @Override
            public void onCapabilitiesChanged(Network network, NetworkCapabilities caps) {
                final boolean hasInternet = evaluateCapabilities(caps);
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        currentlyAvailable = hasInternet;
                        if (hasInternet) {
                            dismissNoInternetIfShowing();
                        }
                    }
                });
            }

            @Override
            public void onLost(Network network) {
                if (pendingLostRunnable != null) {
                    mainHandler.removeCallbacks(pendingLostRunnable);
                }
                pendingLostRunnable = new Runnable() {
                    @Override
                    public void run() {
                        pendingLostRunnable = null;
                        currentlyAvailable = checkCurrentNetworkState();
                    }
                };
                mainHandler.postDelayed(pendingLostRunnable, LOST_DEBOUNCE_MS);
            }

            @Override
            public void onLinkPropertiesChanged(Network network, LinkProperties linkProperties) {
            }
        };

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(networkCallback);
            } else {
                NetworkRequest request = new NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build();
                connectivityManager.registerNetworkCallback(request, networkCallback);
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean evaluateCapabilities(NetworkCapabilities caps) {
        if (caps == null) return false;
        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            return false;
        }
        boolean hasTransport = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
        if (!hasTransport) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                return true;
            }
            return !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
        }
        return true;
    }

    public boolean checkCurrentNetworkState() {
        if (connectivityManager == null) {
            connectivityManager = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
        }
        if (connectivityManager == null) return false;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Network activeNetwork = connectivityManager.getActiveNetwork();
                if (activeNetwork == null) return false;
                NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(activeNetwork);
                return evaluateCapabilities(caps);
            } else {
                NetworkInfo info = connectivityManager.getActiveNetworkInfo();
                return info != null && info.isConnected();
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    public boolean ensureNetworkOrShowPrompt(Activity hostActivity) {
        boolean connected = checkCurrentNetworkState();
        currentlyAvailable = connected;
        if (connected) {
            return true;
        }
        showNoInternetFrom(hostActivity);
        return false;
    }

    public void showNoInternetFrom(Activity hostActivity) {
        Activity top = hostActivity != null ? hostActivity : currentActivityRef.get();
        if (top == null || top.isFinishing() || top.isDestroyed()) return;
        if (top instanceof NoInternetActivity || isSplashScreen(top)) return;

        NoInternetActivity existing = activeNoInternetRef.get();
        if (existing != null && !existing.isFinishing() && !existing.isDestroyed()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastLaunchTimeMs < LAUNCH_COOLDOWN_MS) {
            return;
        }
        lastLaunchTimeMs = now;

        try {
            Intent intent = new Intent(top, NoInternetActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            top.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    public void showNoInternetIfNeeded() {
        Activity top = currentActivityRef.get();
        if (top == null || isSplashScreen(top)) return;
        if (!checkCurrentNetworkState()) {
            showNoInternetFrom(top);
        }
    }

    public void dismissNoInternetIfShowing() {
        NoInternetActivity noInternet = activeNoInternetRef.get();
        if (noInternet != null && !noInternet.isFinishing() && !noInternet.isDestroyed()) {
            noInternet.onNetworkRestoredFromGuard();
        }
    }

    public void registerNoInternetActivity(NoInternetActivity activity) {
        activeNoInternetRef = new WeakReference<>(activity);
    }

    public void unregisterNoInternetActivity(NoInternetActivity activity) {
        NoInternetActivity current = activeNoInternetRef.get();
        if (current == activity || current == null) {
            activeNoInternetRef.clear();
        }
    }

    private void attachWindowClickGuard(Activity activity) {
        if (activity == null || activity instanceof NoInternetActivity || isSplashScreen(activity)) {
            return;
        }
        if (originalCallbacks.containsKey(activity)) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) return;
            Window.Callback current = window.getCallback();
            if (current == null || current instanceof GuardedWindowCallback) {
                return;
            }
            GuardedWindowCallback guardCallback = new GuardedWindowCallback(activity, current);
            originalCallbacks.put(activity, current);
            window.setCallback(guardCallback);
        } catch (Throwable ignored) {
        }
    }

    private void detachWindowClickGuard(Activity activity) {
        if (activity == null) return;
        Window.Callback original = originalCallbacks.remove(activity);
        if (original != null) {
            try {
                Window window = activity.getWindow();
                if (window != null) {
                    window.setCallback(original);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        currentActivityRef = new WeakReference<>(activity);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        currentActivityRef = new WeakReference<>(activity);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        currentActivityRef = new WeakReference<>(activity);
        attachWindowClickGuard(activity);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        detachWindowClickGuard(activity);
    }

    @Override
    public void onActivityStopped(Activity activity) {
        detachWindowClickGuard(activity);
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        detachWindowClickGuard(activity);
        if (activity instanceof NoInternetActivity) {
            unregisterNoInternetActivity((NoInternetActivity) activity);
        }
        Activity current = currentActivityRef.get();
        if (current == activity) {
            currentActivityRef.clear();
        }
    }

    private final class GuardedWindowCallback implements Window.Callback {

        private final WeakReference<Activity> activityRef;
        private final Window.Callback delegate;
        private final int[] locationBuffer = new int[2];

        GuardedWindowCallback(Activity activity, Window.Callback delegate) {
            this.activityRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent event) {
            if (event != null && event.getActionMasked() == MotionEvent.ACTION_UP) {
                Activity act = activityRef.get();
                if (act != null && !act.isFinishing() && !act.isDestroyed()
                        && !isSplashScreen(act) && !(act instanceof NoInternetActivity)) {
                    try {
                        Window win = act.getWindow();
                        View decor = win != null ? win.getDecorView() : null;
                        View hitTarget = findClickableHitTarget(decor, event.getRawX(), event.getRawY());
                        if (hitTarget != null && !isOfflineAllowedView(hitTarget) && !checkCurrentNetworkState()) {
                            showNoInternetFrom(act);
                            return true;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            return delegate.dispatchTouchEvent(event);
        }

        private View findClickableHitTarget(View root, float rawX, float rawY) {
            if (root == null || root.getVisibility() != View.VISIBLE || !root.isAttachedToWindow()) {
                return null;
            }

            root.getLocationOnScreen(locationBuffer);
            int left = locationBuffer[0];
            int top = locationBuffer[1];
            int right = left + root.getWidth();
            int bottom = top + root.getHeight();

            if (rawX < left || rawX > right || rawY < top || rawY > bottom) {
                return null;
            }

            if (root instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) root;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View childHit = findClickableHitTarget(group.getChildAt(i), rawX, rawY);
                    if (childHit != null) {
                        return childHit;
                    }
                }
            }

            if (root.isClickable() && root.isEnabled()) {
                return root;
            }
            return null;
        }

        private boolean isOfflineAllowedView(View view) {
            View cur = view;
            while (cur != null) {
                Object tag = cur.getTag();
                if (OFFLINE_ALLOWED_TAG.equals(String.valueOf(tag))) {
                    return true;
                }
                if (cur.getParent() instanceof View) {
                    cur = (View) cur.getParent();
                } else {
                    break;
                }
            }
            return false;
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            return delegate.dispatchKeyEvent(event);
        }

        @Override
        public boolean dispatchKeyShortcutEvent(KeyEvent event) {
            return delegate.dispatchKeyShortcutEvent(event);
        }

        @Override
        public boolean dispatchTrackballEvent(MotionEvent event) {
            return delegate.dispatchTrackballEvent(event);
        }

        @Override
        public boolean dispatchGenericMotionEvent(MotionEvent event) {
            return delegate.dispatchGenericMotionEvent(event);
        }

        @Override
        public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
            return delegate.dispatchPopulateAccessibilityEvent(event);
        }

        @Override
        public View onCreatePanelView(int featureId) {
            return delegate.onCreatePanelView(featureId);
        }

        @Override
        public boolean onCreatePanelMenu(int featureId, Menu menu) {
            return delegate.onCreatePanelMenu(featureId, menu);
        }

        @Override
        public boolean onPreparePanel(int featureId, View view, Menu menu) {
            return delegate.onPreparePanel(featureId, view, menu);
        }

        @Override
        public boolean onMenuOpened(int featureId, Menu menu) {
            return delegate.onMenuOpened(featureId, menu);
        }

        @Override
        public boolean onMenuItemSelected(int featureId, MenuItem item) {
            return delegate.onMenuItemSelected(featureId, item);
        }

        @Override
        public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) {
            delegate.onWindowAttributesChanged(attrs);
        }

        @Override
        public void onContentChanged() {
            delegate.onContentChanged();
        }

        @Override
        public void onWindowFocusChanged(boolean hasFocus) {
            delegate.onWindowFocusChanged(hasFocus);
        }

        @Override
        public void onAttachedToWindow() {
            delegate.onAttachedToWindow();
        }

        @Override
        public void onDetachedFromWindow() {
            delegate.onDetachedFromWindow();
        }

        @Override
        public void onPanelClosed(int featureId, Menu menu) {
            delegate.onPanelClosed(featureId, menu);
        }

        @Override
        public boolean onSearchRequested() {
            return delegate.onSearchRequested();
        }

        @Override
        public boolean onSearchRequested(SearchEvent searchEvent) {
            return delegate.onSearchRequested(searchEvent);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) {
            return delegate.onWindowStartingActionMode(callback);
        }

        @Override
        public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) {
            return delegate.onWindowStartingActionMode(callback, type);
        }

        @Override
        public void onActionModeStarted(ActionMode mode) {
            delegate.onActionModeStarted(mode);
        }

        @Override
        public void onActionModeFinished(ActionMode mode) {
            delegate.onActionModeFinished(mode);
        }
    }
}
