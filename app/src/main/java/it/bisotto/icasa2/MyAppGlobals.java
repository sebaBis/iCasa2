package it.bisotto.icasa2;

public class MyAppGlobals {
    // variabili globali al programma, eventualmente anche di configurazione caricate mediante loadPrefs
    public String serverIp="192.9.200.182";
    public String phoneNumber="+393282241277";
    public String message="Ciau";
    public final int serverPort = 2015;
    public String szVer="1.00";	// versione
    public String szSN="001";	// numero di serie dell'applicazione, potra' venir comodo per future protezioni
    public CContactUtils contactUtils;
    public CLogs logs;
    //protected int feedbackSMS=1;  // 0 mai, 1 sempre, 2 solo se c'e' il ?
    public boolean sendSmsFeedback;  // fa mandare un SMS con tutto il traffico bluetooth
    public boolean sendSmsConn;  // fa mandare un SMS quando cade/torna la connessione
    public boolean skipAllSms;  // fa ignorare qualsiasi trasmissione di SMS
    public String[] aforismi_array;

    public MyAppGlobals() {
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
