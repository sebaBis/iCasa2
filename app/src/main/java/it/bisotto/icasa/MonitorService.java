package it.bisotto.icasa2;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

/**
 * Created by Seba on 02/01/16.
 * preso spunto da
 * http://stackoverflow.com/questions/2775628/android-how-to-periodically-send-location-to-a-server/2779589#2779589
 * ricordare che perche' un Service si avvii deve essere dichiarato nel AndroidManifest
 *         <service android:name=".MonitorService" />
 */
public class MonitorService extends Service {
    private LoggerLoadTask mTask;
    //private String mPulseUrl;
    //private DataFile dataFile;
    public AlarmManager alarms;
    public PendingIntent alarmIntent;
    private int runCnt =0;

    /**
     * Class for clients to access.  Because we know this service always
     * runs in the same process as its clients, we don't need to deal with
     * IPC.
     */
    public class LocalBinder extends Binder {
        MonitorService getService() {
            return MonitorService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        MyApp.logDebug("MonitorService.onCreate");
        //cnnxManager = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        alarms = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intentOnAlarm = new Intent(SMSReceiver.ACTION_PULSE_SMS_ALARM);
        alarmIntent = PendingIntent.getBroadcast(this, 0, intentOnAlarm, 0);
    }

    /* e' deprecato da API5 per cui usare onStartCommand
    @Override
    public void onStart(Intent intent, int startId) {
        super.onStart(intent, startId);
        // fa solo vedere come prendere le info dal RES una sola volta, comodo specie se devo fare parse
        // if (mPulseUrl == null) {
        //     mPulseUrl = getString(R.string.urlPulse);
        // }
        MyApp.logDebug("MonitorService.OnStart.");
        //executeBluetooth();
    }
    */

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        runCnt++;
        MyApp.logDebug("MonitorService.onStartCommand: cnt=" + runCnt + " id=" + startId + ": " + intent);
        executeBluetooth();
        // al prossimo sms la startService() fa eseguire solo piu'  onStartCommand()
        // se uso stopSelf() verra' chiamata sia la  onCreate() che la onStartCommand()
        //stopSelf();

        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    // This is the object that receives interactions from clients.  See
    // RemoteService for a more complete example.
    private final IBinder mBinder = new LocalBinder();

    private void executeBluetooth() {
        if (true)
        {
            // qui eseguo direttamente il task bluetooth senza creare un ulteriore task contenitore
            CBluetooth.taskSms();
        }
        else
        {
            /*
            // qui creo un task in background
            if (mTask != null
                    && mTask.getStatus() != LoggerLoadTask.Status.FINISHED) {
                return;
            }
            mTask = new LoggerLoadTask(this);
            mTask.execute();
            */
        }
    }
}
