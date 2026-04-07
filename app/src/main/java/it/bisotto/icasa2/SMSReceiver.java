package it.bisotto.icasa2;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsMessage;
import android.util.Log;

/**
 * Created by Seba on 17/10/15.
 */
public class SMSReceiver extends BroadcastReceiver {
    private final String DEBUG_TAG = getClass().getSimpleName().toString();
    private static final String ACTION_SMS_RECEIVED = "android.provider.Telephony.SMS_RECEIVED";
    public static final String ACTION_PULSE_SMS_ALARM ="is.bisotto.iCasa2.ACTION_PULSE_SMS_ALARM";
    private Context mContext;
    private Intent mIntent;
    protected static String szLastSms;

    // Retrieve SMS
    public void onReceive(Context context, Intent intent) {
        mContext = context;
        mIntent = intent;

        String action = intent.getAction();

        if(action.equals(ACTION_SMS_RECEIVED)){

            String phone, str = "";
            int contactId = -1;

            SmsMessage[] msgs = getMessagesFromIntent(mIntent);
            if (msgs != null) {
                // non funziona perche' il context passato non e' quello dell'applicazione ma uno locale al thread di ricezione
                // MyAppGlobals appGlobals = ((MyApp)context).getGlobals();
                for (int i = 0; i < msgs.length; i++) {
                    phone = msgs[i].getOriginatingAddress();
                    str +="@" + phone +":";
                    // non riesco ad accedere a appGlobals
                    //contactId = appGlobals.contactUtils.getContactId(phone, "phone");
                    //if(contactId != -1){
                    //    str += appGlobals.contactUtils.getContactName(contactId) + " ";
                    //}
                    str += msgs[i].getMessageBody().toString();
                    //str += "\n";
                    szLastSms =str;
                }

                // avvio il servizio che mi spedisce le info sul bluetooth
                /*
                MyApp.logDebug("OnReceive for " + intent.getAction());
                MyApp.logDebug(intent.getExtras().toString());
                Intent serviceIntent = new Intent(MyApp.getContext(), MonitorService.class);
                MyApp.getContext().startService(serviceIntent);
                */
                // qui eseguo direttamente il task bluetooth senza passare attraverso il MonitorService, funziona alla stessa maniera, non riesco a capire che vantaggio darebbe il Service
                CBluetooth.taskSms();
            }

            //if(contactId != -1){
                showNotification(contactId, str);
            //}

            // ---send a broadcast intent to update the SMS received in the
            // activity---
            Intent broadcastIntent = new Intent();
            broadcastIntent.setAction("SMS_RECEIVED_ACTION");
            broadcastIntent.putExtra("sms", str);
            context.sendBroadcast(broadcastIntent);
        }

    }

    public static SmsMessage[] getMessagesFromIntent(Intent intent) {
        Object[] messages = (Object[]) intent.getSerializableExtra("pdus");
        byte[][] pduObjs = new byte[messages.length][];

        for (int i = 0; i < messages.length; i++) {
            pduObjs[i] = (byte[]) messages[i];
        }
        byte[][] pdus = new byte[pduObjs.length][];
        int pduCount = pdus.length;
        SmsMessage[] msgs = new SmsMessage[pduCount];
        for (int i = 0; i < pduCount; i++) {
            pdus[i] = pduObjs[i];
            msgs[i] = SmsMessage.createFromPdu(pdus[i]);
        }
        return msgs;
    }

    /**
     * The notification is the icon and associated expanded entry in the status
     * bar.
     */
    protected void showNotification(int contactId, String message) {
        //Display notification...
        Log.i("showNotification:", "id="+contactId+ " msg="+message);
    }
}
