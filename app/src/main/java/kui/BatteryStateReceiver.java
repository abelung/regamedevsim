package kui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Listens for {@code ACTION_BATTERY_CHANGED} and updates {@link IApplication#batteryLevelPercent}
 * / {@link IApplication#batteryStatus}
 */
final class BatteryStateReceiver extends BroadcastReceiver {

    final IApplication application;

    BatteryStateReceiver(IApplication application) {
        this.application = application;
    }

    @Override
    public final void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.intent.action.BATTERY_CHANGED")) {
            this.application.batteryStatus = intent.getIntExtra("status", 0);
            int batteryLevel = intent.getIntExtra("level", 0);
            this.application.batteryLevelPercent = (batteryLevel * 100) / intent.getIntExtra("scale", 0);
            if (this.application.batteryLevelPercent < 0) {
                this.application.batteryLevelPercent = 0;
            }
            if (this.application.batteryLevelPercent > 100) {
                this.application.batteryLevelPercent = 100;
            }
        }
    }
}
