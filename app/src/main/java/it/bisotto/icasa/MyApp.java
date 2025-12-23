package it.bisotto.icasa2;

/**
 * Created by Seba on 17/10/15.
 */

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import android.app.Application;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.SystemClock;
import android.support.v7.app.ActionBarActivity;
import android.support.v7.app.AppCompatActivity;
import android.text.format.Time;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

// per poter usare questa class in giro facendo il cast
// bisogna informare che l'applicazione e' di questo tipo e quindi in AndroidManifest aggiungere
// android:name=".MyApp"

public class MyApp extends Application {
    protected static MyAppGlobals myAppGlobals = new MyAppGlobals();
    private static MyApp inst;
//	MyApp() {
//			loadPrefs();  // se chiamo nel costruttore si pianta tutto
//		  }

    public static final String PREFS_NAME = "iCasaPrefs";

    protected void loadPrefs() {
        inst=MyApp.this;
        SharedPreferences settings = getSharedPreferences(PREFS_NAME,0);
        myAppGlobals.phoneNumber=settings.getString("phoneNumber", "+393282241277");
        myAppGlobals.message=settings.getString("message", "Ciau");
        myAppGlobals.aforismi_array= getResources().getStringArray(R.array.aforismi_array);

        myAppGlobals.sendSmsFeedback=settings.getBoolean("sendSmsFeedback", false);
        myAppGlobals.sendSmsConn=settings.getBoolean("sendSmsConn", true);
        myAppGlobals.skipAllSms=settings.getBoolean("skipAllSms", false);

        Log.i("MainActivity", "loadPrefs: " + myAppGlobals.phoneNumber + " " + myAppGlobals.message);
    }
    // chiamata da me quando la main activity va in pausa
    // viene anche chiamata all'uscita per cui uso questa
    protected void onPause(){
        savePrefs();
        Log.i("MainActivity", "onPause");
    }

    protected void savePrefs() {
        SharedPreferences settings = getSharedPreferences(PREFS_NAME,0);
        SharedPreferences.Editor editor = settings.edit();
        // Necessary to clear first if we save preferences onPause.
        editor.clear();
        editor.putString("phoneNumber", myAppGlobals.phoneNumber);
        editor.putString("message", myAppGlobals.message);
        editor.putBoolean("sendSmsFeedback", myAppGlobals.sendSmsFeedback);
        editor.putBoolean("sendSmsConn", myAppGlobals.sendSmsConn);
        editor.putBoolean("skipAllSms", myAppGlobals.skipAllSms);

        editor.commit();
    }
    public static MyAppGlobals getGlobals(){
        return myAppGlobals ;
    }

    public static void logDebug(String sz){
        Log.d("iCasaDeb", sz);
    }

    public static void logWarning(String sz){
        Log.w("iCasaDeb", sz);
    }

    public static String getAforismi(){
        Random rand = new Random();
        int n = rand.nextInt(myAppGlobals.aforismi_array.length);
        //n=10219; forzatura del messaggio che blocca l'app
        return myAppGlobals.aforismi_array[n];
    }

    public static void logError(String szFormat, Exception e, Object... args){
        String sz;
        sz=String.format(szFormat,  args);
        Log.e("iCasaDeb", sz, e);
    }

    public static MyApp getContext(){
        return (MyApp)inst.getApplicationContext();
    }
}



class MyAppGlobals {
    // variabili globali al programma, eventualmente anche di configurazione caricate mediante loadPrefs
    protected String serverIp="192.9.200.182";
    protected String phoneNumber="+393282241277";
    protected String message="Ciau";
    protected final int serverPort = 2015;
    protected String szVer="1.00";	// versione
    protected String szSN="001";	// numero di serie dell'applicazione, potra' venir comodo per future protezioni
    protected CContactUtils contactUtils;
    protected CLogs logs;
    //protected int feedbackSMS=1;  // 0 mai, 1 sempre, 2 solo se c'e' il ?
    protected boolean sendSmsFeedback;  // fa mandare un SMS con tutto il traffico bluetooth
    protected boolean sendSmsConn;  // fa mandare un SMS quando cade/torna la connessione
    protected boolean skipAllSms;  // fa ignorare qualsiasi trasmissione di SMS
    protected String[] aforismi_array;

    MyAppGlobals() {
	    /* this should be fast */
        contactUtils= new CContactUtils();
        logs=new CLogs();
    }

    String getServerIp() {
	    /* if necessary, perform blocking calls here */
	    /* make sure to deal with any multithreading/synchronicity issues */
        return serverIp;
    }

    String getPhoneNumber() {
        return phoneNumber;
    }



}
