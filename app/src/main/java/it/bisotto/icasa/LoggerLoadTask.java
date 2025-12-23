package it.bisotto.icasa2;

import android.app.AlarmManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.SystemClock;

/**
 * Created by Seba on 02/01/16.
 * codice per creare un task in background, potrei usarlo nella executeBluetooth per creare un ulteriore task in background,
 * ma visto che e' rapido eseguo direttamente il CBluetooth.run()
 */
public class LoggerLoadTask extends AsyncTask<Void, Void, Void> {
    //public enum Status
    //{
    //    NONE,
    //    FINISHED
    //}

    private ConnectivityManager cnnxManager;
    //private CCfg settings;
    //private AlarmManager alarms;
    private MonitorService svc;

    public LoggerLoadTask(MonitorService svc2){
        svc=svc2;
    }

    // TODO: create two base service urls, one for debugging and one for live.
    @Override
    protected Void doInBackground(Void... arg0) {
/* visto che per ora non la utilizzo la commento per non avere dubbi di chi stia lavorando
        try {
            // codice comodo per verificare se c'e' connessione, cosi da skippare esecuzioni che la necessitano
            //NetworkInfo ni = cnnxManager.getActiveNetworkInfo();
            //if (ni == null || !ni.isAvailable() || !ni.isConnected()) {
            //    MyApp.logWarning("No usable network. Skipping pulse action.");
            //    return null;
            //}
            // eseguo il codice utile
            CBluetooth.taskSms();
        } catch (Exception e) {
            MyApp.logError("Unknown error in background pulse task. Error: '%s'.",
                    e, e.getMessage());
        } finally {

            // il codice a seguire se si vuole attivare un allarme che richiami il servizio che
            // richiamera' questo task
            if (false)
            {
                    // always set the next wakeup alarm.
                int interval;
                //if (settings == null
                //        || settings.getPulseIntervalSeconds() == -1) {
                //    interval = Integer
                //            .parseInt(getString(R.string.pulseIntervalSeconds));
                //} else {
                //    interval = settings.getPulseIntervalSeconds();
                //}
                    interval =1;
                    long timeToAlarm = SystemClock.elapsedRealtime() + interval*1000;
                    svc.alarms.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, timeToAlarm,
                            svc.alarmIntent);

            }
        }
*/
        return null;
    }
}
/*
private Class CCfg {
        int pulseIntervalSeconds;

public int getPulseIntervalSeconds(){
        return -1;
        }
        }

*/