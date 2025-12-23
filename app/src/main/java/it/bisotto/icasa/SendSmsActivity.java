package it.bisotto.icasa2;

import android.app.PendingIntent;
import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;

public class SendSmsActivity extends AppCompatActivity {
    private static String SENT = "SMS_SENT";
    private static String DELIVERED = "SMS_DELIVERED";
    private static int MAX_SMS_MESSAGE_LENGTH = 160;
    //private static Context mContext;
    private static MyAppGlobals appGlobals;
    private TextView tvSms;
    private TextView tvClock;
    private long startTime = 0;

    //runs without a timer by reposting this handler at the end of the runnable
    Handler timerHandler = new Handler();
    Runnable timerRunnable = new Runnable() {

        @Override
        public void run() {
            long millis = System.currentTimeMillis() - startTime;
            int seconds = (int) (millis / 1000);
            int minutes = seconds / 60;
            String sz;
            seconds = seconds % 60;

            sz=String.format("%d:%02d", minutes, seconds);
            tvClock.setText(sz);
            if (SMSReceiver.szLastSms !=null && !SMSReceiver.szLastSms.isEmpty())
            {
                tvSms.setText(sz+":"+SMSReceiver.szLastSms);
                SMSReceiver.szLastSms ="";
            }
            timerHandler.postDelayed(this, 500);
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_sms);
        //mContext=getApplicationContext();
        appGlobals = ((MyApp)getApplicationContext()).getGlobals();
        EditText etNumber = (EditText) findViewById(R.id.send_sms_number);
        etNumber.setText(appGlobals.phoneNumber);
        EditText etMsg = (EditText) findViewById(R.id.send_sms_message);
        tvSms = (TextView) findViewById(R.id.textSms);
        tvClock = (TextView) findViewById(R.id.textClock);
        etMsg.setText(appGlobals.message);

        // per visualizzare se arrivano degli sms attivo un handler che mi fa da timer per continuare a testare la lista di ricezione
        startTime = System.currentTimeMillis();
        timerHandler.postDelayed(timerRunnable, 0);
    }

    // chiamata quando il programma va in pause (anche solo per una dialog sovrapposta
    // viene anche chiamata all'uscita per cui uso questa per salvare la stringa serverIp
    protected void onPause(){
        super.onPause();

        timerHandler.removeCallbacks(timerRunnable);
        if (appGlobals!=null)
        {
            EditText etNumber = (EditText) findViewById(R.id.send_sms_number);
            appGlobals.phoneNumber= etNumber.getText().toString();
            EditText etMsg = (EditText) findViewById(R.id.send_sms_message);
            appGlobals.message= etMsg.getText().toString();
            ((MyApp)getApplicationContext()).onPause();
        }
    }

    // ---sends an SMS message to another device---
    public void sendSMS(String phoneNumber, String message) {

        PendingIntent piSent = null; //PendingIntent.getBroadcast(mContext, 0, new Intent(SENT), 0);
        PendingIntent piDelivered = null; //PendingIntent.getBroadcast(mContext, 0, new Intent(DELIVERED), 0);
        SmsManager smsManager = SmsManager.getDefault();

        int length = message.length();
        if(length > MAX_SMS_MESSAGE_LENGTH) {
            ArrayList<String> messagelist = smsManager.divideMessage(message);
            smsManager.sendMultipartTextMessage(phoneNumber, null, messagelist, null, null);
        }
        else
            smsManager.sendTextMessage(phoneNumber, null, message, piSent, piDelivered);

        // visualizzo l'ultima stringa
        TextView tv;
        tv = ((TextView)findViewById(R.id.textLog));
        if (tv!=null)
            tv.setText(phoneNumber + ":" + message);
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_send_sms, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    public void openSendSms(View view) {
        String phoneNumber = ((EditText)findViewById(R.id.send_sms_number)).getText().toString();
        String message = ((EditText)findViewById(R.id.send_sms_message)).getText().toString();
        sendSMS(phoneNumber, message);

    }


}
