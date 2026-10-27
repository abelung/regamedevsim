package kui;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.Process;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.webkit.WebView;
import java.util.Vector;
import ikar.android.scene.IkarSceneRunner;
import uilayer.UiLayerHost;
import ikar.android.nativebridge.NativeBridge;
import ikar.android.util.ClockTime;

/**
 * Ikar {@link Activity} shell — display metrics, game thread, orientation, battery.
 * Subclass: {@code org.rdgs.gamedev.Main}.
 */
public abstract class IApplication extends Activity implements Runnable {

    private static IApplication instance;

    protected int batteryLevelPercent;

    protected int batteryStatus;

    protected boolean shutdownRequested;

    protected boolean activityStarted;

    protected OrientationIdleHandler orientationIdleHandler;

    private int savedRequestedOrientation;

    private Thread gameThread;

    protected static String cachedUserAgentString = null;

    private static Vector<Object[]> systemServiceCache = new Vector<>();

    private static int tabletLayoutFlagCached = -1;

    private static int legacyStatusBarHeightPx = -1;

    protected Handler mainThreadHandler = new Handler();

    private DisplayMetrics displayMetrics = new DisplayMetrics();

    private boolean orientationHandlingEnabled = true;

    private BroadcastReceiver batteryReceiver = new BatteryStateReceiver(this);

    protected class OrientationIdleHandler extends Handler {
        protected OrientationIdleHandler() {
        }

        public final void scheduleIdleTick(long delayMs) {
            removeMessages(0);
            sendMessageDelayed(obtainMessage(0), delayMs);
        }

        @Override
        public final void handleMessage(Message message) {
            if (IApplication.this.orientationIdleHandler != null) {
                IApplication.this.orientationIdleHandler.scheduleIdleTick(100L);
            }
        }
    }

    protected IApplication() {
    }

    public static String getMidpSystemProperty(String propertyName) {
        if (propertyName.equals("microedition.platform")) {
            propertyName = "Platform";
        }
        return propertyName.equals("Platform") ? cachedUserAgentString : System.getProperty(propertyName);
    }

    public static IApplication getInstance() {
        return instance;
    }

    protected static void registerInstance(IApplication app) {
        instance = app;
    }

    public static void runBlockingRenderPoll(int maxDurationMs) {
        IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
        UiLayerHost uiCoordinator = surfaceView.getUiLayerCoordinator();
        long pollStartMs = System.currentTimeMillis();
        while (0 <= System.currentTimeMillis() - pollStartMs && System.currentTimeMillis() - pollStartMs <= maxDurationMs) {
            long frameStartMs = System.currentTimeMillis();
            if (uiCoordinator != null) {
                try {
                    uiCoordinator.handleOrientationChange(true);
                } catch (Throwable th2) {
                    surfaceView.refreshSurfaceIfIdle();
                }
            }
            if (uiCoordinator != null) {
                uiCoordinator.updateViewportLayout();
            }
            try {
                try {
                    IkarCanvas canvas = surfaceView.lockCanvasForDraw();
                    if (canvas != null) {
                        try {
                            uiCoordinator.layoutAllLayers(canvas);
                            uiCoordinator.drawAllLayersBackground(canvas);
                            IkarSceneRunner sceneRunner = instance.getSceneRunner();
                            if (sceneRunner != null) {
                                sceneRunner.requestFullLayerRender();
                            }
                            if (uiCoordinator != null) {
                                uiCoordinator.drawUiLayers(canvas);
                            }
                        } catch (Throwable th3) {
                            surfaceView.finishCanvasDraw();
                            throw th3;
                        }
                    }
                    if (canvas != null) {
                        surfaceView.finishCanvasDraw();
                    }
                } catch (Exception e) {
                    surfaceView.finishCanvasDraw();
                }
                long sleepMs = 50 - (System.currentTimeMillis() - frameStartMs);
                if (sleepMs > 50) {
                    sleepMs = 50;
                }
                if (sleepMs >= 0) {
                    try {
                        Thread.sleep(sleepMs);
                    } catch (InterruptedException e2) {
                    }
                }
                Thread.yield();
            } catch (Throwable th4) {
            }
        }
    }

    public final void setRequestedOrientationForCurrentSize(int orientationMode) {
        if (orientationMode == -1) {
            setRequestedOrientation(-1);
            return;
        }
        int longEdgePx = !isDisplayLandscape() ? getDisplayWidthPx() : getDisplayHeightPx();
        int shortEdgePx = !isDisplayLandscape() ? getDisplayHeightPx() : getDisplayWidthPx();
        int displayOrientation = instance.getDisplayOrientation();
        if (longEdgePx <= shortEdgePx) {
            if (displayOrientation % 2 != 0) {
                setRequestedOrientation(0);
                return;
            }
        } else if (displayOrientation % 2 == 0) {
            setRequestedOrientation(0);
            return;
        }
        setRequestedOrientation(1);
    }

    public final void setOrientationHandlingEnabled(boolean enabled) {
        this.orientationHandlingEnabled = enabled;
    }

    public final void shutdown() {
        if (this.shutdownRequested) {
            return;
        }
        this.shutdownRequested = true;
        try {
            this.gameThread.interrupt();
        } catch (Exception e) {
        }
        this.gameThread = null;
        SystemUiBridge systemUiBridge = SystemUiBridge.getInstance();
        if (systemUiBridge != null) {
            systemUiBridge.notifyUiEvent(8);
        }
        NativeBridge nativeBridge = NativeBridge.getInstance();
        if (nativeBridge != null) {
            nativeBridge.suspendNativeBridge();
        }
        ClockTime.cancelAlarmAndTimer();
        finish();
    }

    protected abstract void runMainGameLoop();

    public abstract void onApplicationStop();

    @Override
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getAction() == 0 && keyEvent.getRepeatCount() == 0) {
            IkarSurfaceView surfaceView = IkarSurfaceView.getInstance();
            switch (keyEvent.getKeyCode()) {
                case 4:
                    if (this.shutdownRequested) {
                        return true;
                    }
                    String leftSoftkey = surfaceView.getSoftkeyLeftLabel();
                    String rightSoftkey = surfaceView.getSoftkeyRightLabel();
                    if (leftSoftkey != null && (leftSoftkey.equals("戻る") || leftSoftkey.equalsIgnoreCase("Back"))) {
                        surfaceView.keyDown(2097152);
                        return true;
                    }
                    if (rightSoftkey != null && (rightSoftkey.equals("戻る") || rightSoftkey.equalsIgnoreCase("Back"))) {
                        surfaceView.keyDown(4194304);
                        return true;
                    }
                    if (getSceneRunner() == null) {
                        return true;
                    }
                    getSceneRunner().requestAppExitConfirm();
                    return true;
            }
        }
        if (keyEvent.getKeyCode() == 82 && !this.shutdownRequested) {
            onKeyDown(82, keyEvent);
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    public final int getLayoutScalePercent() {
        int usableHeightPx;
        Display defaultDisplay = ((WindowManager) getSystemService("window")).getDefaultDisplay();
        int width = defaultDisplay.getWidth();
        int height = defaultDisplay.getHeight();
        if (getLegacyStatusBarHeightPx() > 0) {
            try {
                usableHeightPx = ((Integer) Display.class.getMethod("getRawHeight", new Class[0]).invoke(defaultDisplay, new Object[0])).intValue() - getLegacyStatusBarHeightPx();
            } catch (Throwable th) {
                usableHeightPx = height - getLegacyStatusBarHeightPx();
            }
        } else {
            usableHeightPx = height;
        }
        return width < usableHeightPx ? (width * 100) / 240 : (usableHeightPx * 100) / 240;
    }

    public final Handler getMainThreadHandler() {
        return this.mainThreadHandler;
    }

    public final int getBatteryLevelPercent() {
        return this.batteryLevelPercent;
    }

    @Override
    public Object getSystemService(String serviceName) {
        if ("window".equals(serviceName) || "search".equals(serviceName)) {
            return super.getSystemService(serviceName);
        }
        for (int cacheIndex = 0; cacheIndex < systemServiceCache.size(); cacheIndex++) {
            Object[] elementAt = systemServiceCache.elementAt(cacheIndex);
            if (((String) elementAt[0]).equals(serviceName)) {
                return elementAt[1];
            }
        }
        Object systemService = super.getSystemService(serviceName);
        systemServiceCache.add(new Object[]{serviceName, systemService});
        return systemService;
    }

    public final boolean isBatteryCharging() {
        return this.batteryStatus == 2;
    }

    public final boolean isShutdownRequested() {
        return this.shutdownRequested;
    }

    public final boolean isActivityStarted() {
        return this.activityStarted;
    }

    public final boolean isDisplayLandscape() {
        return ((WindowManager) getSystemService("window")).getDefaultDisplay().getOrientation() % 2 == 1;
    }

    public final int getDisplayWidthPx() {
        ((WindowManager) getSystemService("window")).getDefaultDisplay().getMetrics(this.displayMetrics);
        return this.displayMetrics.widthPixels;
    }

    public final int getDisplayHeightPx() {
        Display defaultDisplay = ((WindowManager) getSystemService("window")).getDefaultDisplay();
        if (getLegacyStatusBarHeightPx() > 0) {
            try {
                return ((Integer) Display.class.getMethod("getRawHeight", new Class[0]).invoke(defaultDisplay, new Object[0])).intValue();
            } catch (Throwable th) {
            }
        }
        defaultDisplay.getMetrics(this.displayMetrics);
        return this.displayMetrics.heightPixels;
    }

    public final int getDisplayOrientation() {
        return ((WindowManager) getSystemService("window")).getDefaultDisplay().getOrientation();
    }

    public final boolean isOrientationUnlocked() {
        return getRequestedOrientation() == -1;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        NativeBridge.getInstance();
        super.onActivityResult(requestCode, resultCode, intent);
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        requestWindowFeature(1);
        IkarSurfaceView.getInstance().attachToActivity(this);
        cachedUserAgentString = new WebView(this).getSettings().getUserAgentString();
        this.savedRequestedOrientation = getRequestedOrientation();
        this.gameThread = new Thread(this);
        this.gameThread.setPriority(10);
        this.gameThread.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SystemUiBridge systemUiBridge = SystemUiBridge.getInstance();
        if (systemUiBridge != null) {
            systemUiBridge.notifyUiEvent(8);
        }
        Process.killProcess(Process.myPid());
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent keyEvent) {
        boolean handled = super.onKeyDown(keyCode, keyEvent);
        IkarSurfaceView.getInstance().onKeyDown(keyCode, keyEvent);
        return handled;
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent keyEvent) {
        boolean handled = super.onKeyUp(keyCode, keyEvent);
        IkarSurfaceView.getInstance().onKeyUp(keyCode, keyEvent);
        return handled;
    }

    @Override
    protected void onPause() {
        super.onPause();
        this.orientationIdleHandler = null;
        unregisterReceiver(this.batteryReceiver);
        IkarSceneRunner sceneRunner = getSceneRunner();
        for (int stackIndex = sceneRunner.getSceneStackSize() - 1; stackIndex >= 0; stackIndex--) {
            sceneRunner.getSceneAt(stackIndex);
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        this.activityStarted = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        this.orientationIdleHandler = new OrientationIdleHandler();
        this.orientationIdleHandler.scheduleIdleTick(0L);
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.BATTERY_CHANGED");
        registerReceiver(this.batteryReceiver, intentFilter);
        onApplicationStop();
    }

    @Override
    protected void onStart() {
        super.onStart();
        this.activityStarted = true;
    }

    @Override
    protected void onStop() {
        super.onStop();
        this.activityStarted = false;
        SoundPlayer.getInstance().pauseForKeyguardOrBackground();
    }

    public final void restoreSavedOrientation() {
        setRequestedOrientation(this.savedRequestedOrientation);
    }

    public final boolean isInputAllowed() {
        if (((KeyguardManager) getSystemService("keyguard")).inKeyguardRestrictedInputMode() || !this.activityStarted) {
            return false;
        }
        return hasWindowFocus();
    }

    public abstract IkarSceneRunner getSceneRunner();

    @Override
    public void run() {
        runMainGameLoop();
    }

    public final boolean isOrientationHandlingEnabled() {
        return this.orientationHandlingEnabled;
    }

    public final int getLegacyStatusBarHeightPx() {
        if (legacyStatusBarHeightPx == -1) {
            legacyStatusBarHeightPx = 0;
            if (11 <= Build.VERSION.SDK_INT && Build.VERSION.SDK_INT < 14) {
                if (tabletLayoutFlagCached == -1) {
                    tabletLayoutFlagCached = (getResources().getConfiguration().screenLayout & 15) >= 3 ? 1 : 0;
                }
                if (tabletLayoutFlagCached == 1) {
                    legacyStatusBarHeightPx = 48;
                }
            }
        }
        return legacyStatusBarHeightPx;
    }

    public final SharedPreferences getPreferences(int prefsIndex) {
        return getSharedPreferences(Integer.toString(prefsIndex), Context.MODE_PRIVATE);
    }
}
