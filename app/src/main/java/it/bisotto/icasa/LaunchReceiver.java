package it.bisotto.icasa2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Created by Seba on 03/01/16.
 * Classe richiamata quando cmabia lo stato di connettivita' del telefono
 * per avere questo bisogna settare intent-filter nel AndroidManifest.xml
 */
public class LaunchReceiver extends BroadcastReceiver {

    public static final String ACTION_PULSE_SERVER_ALARM =
            "it.bisottos.iCasa2.ACTION_PULSE_SERVER_ALARM";

    @Override
    public void onReceive(Context context, Intent intent) {
        MyApp.logDebug("OnReceive for " + intent.getAction());
        MyApp.logDebug(intent.getExtras().toString());
        Intent serviceIntent = new Intent(MyApp.getContext(),MonitorService.class);
        MyApp.getContext().startService(serviceIntent);
    }
}