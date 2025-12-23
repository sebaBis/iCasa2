package it.bisotto.icasa2;

import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.Handler;
import android.os.SystemClock;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.TextView;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Created by Seba on 03/01/16.
 * per collegare un dispositivo bisogna prima associarlo nel menu configurazione-bluetooth di Android
 * con il modulo HC-05 funziona su Galaxy S2 (GT-i9100) e su Wonder (GT-i8150) che a detta di wikipedia hanno bluetooth v3.0
 * ma non su Galaxy Ace (GT-S5830) o Galaxy Mini (GT-S5570) che hanno v2.1
 */
public class CBluetooth {
    static BluetoothAdapter mBluetoothAdapter;
    static BluetoothSocket mmSocket;
    static BluetoothDevice mmDevice;
    static OutputStream mmOutputStream;
    static InputStream mmInputStream;
    static byte[] readBuffer;
    static int readBufferPosition;
    static int counter;
    static Thread workerThread;
    static volatile boolean stopWorker;
    static private long startTime = 0;
    static volatile Long tLastTx;
    static boolean ackLastTx;
    static String lastTxPhone;
    static volatile String szLastTx;
    static volatile Long tLastRx;
    static volatile String szLastRx;
    static volatile int lastRxLoopCnt;
    static volatile int rxLoopCnt;
    static volatile int rxBytesQty;


//    protected static int start(TextView myLabel){
//        int ret=0;
//        try {
//            MyApp.logDebug("CBluetooth.start: ");
//            ret=CBluetooth.findBT();
//            if (ret==0) {
//                if (myLabel!=null)
//                    myLabel.setText("Bluetooth Device Found");
//                openBT();
//                if (myLabel!=null)
//                    myLabel.setText("Bluetooth Opened");
//            }
//            else if (ret==-1)
//                myLabel.setText("No bluetooth adapter available");
//            else if (ret==-2)
//            {
//                myLabel.setText("Bluetooth not enabled");
//            }
//        } catch (IOException ex) {
//            ex.printStackTrace();
//        } finally {
//            return ret;
//        }
//    }


    /**
     * Created by Seba on 03/01/16.
     * task principale che controlla se sono arrivati degli SMS
     * di fatto viene chiamato solo dopo aver ricevuto un sms
     */
    protected static void taskSms(){
        long millis;
        int seconds;
        int minutes;
        String sz;

        if (startTime==0)
            startTime=System.currentTimeMillis();
        millis = System.currentTimeMillis() - startTime;
        seconds = (int) (millis / 1000);
        minutes = seconds / 60;
        seconds = seconds % 60;

        sz=String.format("%d:%02d", minutes, seconds);
        MyApp.logDebug("CBluetooth.taskSms: "+sz);
        // TODO: 03/01/16 riattivare quando avro' il bind all activity
        //tvClock.setText(sz);
        if (SMSReceiver.szLastSms!=null && !SMSReceiver.szLastSms.isEmpty())
        {
            MyApp.getGlobals().logs.add(SMSReceiver.szLastSms);
            MyApp.logDebug("CBluetooth.taskSms: LastSms=" + SMSReceiver.szLastSms);
            // TODO:riattivare quando avro' il bind alla activity
            //tvSms.setText(sz + ":" + SMSReceiver.szLastSms);
            // la stringa che ricevo e' del tipo @<numeroDiTelefono>:<corpoMessaggio>
            int iPhone;
            int iMsg;
            String szAll;
            szAll=SMSReceiver.szLastSms.trim();    //.toUpperCase();
            SMSReceiver.szLastSms = "";
            // il testo compreso tra "@" e ":" e' il numero di telefono (e.g.: "@+393453670541:G")
            iPhone=szAll.indexOf('@');
            //MyApp.logDebug("CBluetooth.taskSms: iPhone=" + iPhone);
            if (iPhone>=0)
            {
                iMsg=szAll.indexOf(':', iPhone);
                //MyApp.logDebug("CBluetooth.taskSms: iMsg=" + iMsg);
                if (iMsg>=0)
                {
                    String szPhone;
                    String szMsg;

                    Boolean sendFeedback=false;
                    szPhone=szAll.substring(iPhone+1, iMsg);
                    szMsg=szAll.substring(iMsg+1);
                    if (MyApp.getGlobals().contactUtils.getContactId(szPhone, "phone")>=0)
                    {
                        boolean toSend=false;
                        String szSend=null;

                        if (szMsg.equals("?"))
                        {
                            szMsg=szMsg.substring(0, szMsg.length()-1);
                            sendFeedback=true;
                            sendSMS(szPhone, "Usare: A=PortaCancello, B=PortaScale, C=Cancello, G=Garage, S=luciScale, L=Luci Led 60s (S10 per accesa per 10s)" );
                            return;
                        }

                        // se il comando finisce per ? forzo il feedback
                        if (szMsg.endsWith("?"))
                        {
                            szMsg=szMsg.substring(0, szMsg.length()-1);
                            sendFeedback=true;
                        }

                        // se il messaggio inizia con "!" mando il comando cosi com'e', dando la possibilita' di passare i comandi da sms a arduino senza traduzioni
                        if (szMsg.startsWith("!"))
                        {
                            // tolto l'esclamativo iniziale e nel dubbio converto in maiuscolo
                            szSend=szMsg.substring(1).toUpperCase();
                            sendFeedback=true;
                            toSend=true;
                        }
                        else
                        {
                            // vado a interpretare il messaggio per gestire comandi piu' semplici da usare quotidianamente
                            String[] szArr;
                            int iRele;
                            int delay;
                            String opt;

                            if (szMsg.equalsIgnoreCase("Ci") || szMsg.equalsIgnoreCase("Cancello intelligente"))
                            { // se e' notte accendo anche i LED
                                if (isNight())
                                    szMsg="C L";
                                else
                                    szMsg="C";
                            }
                            szArr=szMsg.split(" ");
                            szSend = ""; //""RP";
                            MyApp.logDebug("CBluetooth.taskSms: len=" + szArr.length);
                            for (int i=0; i<szArr.length; ++i)
                            {
                                szMsg=szArr[i];
                                opt="";
                                MyApp.logDebug("CBluetooth.taskSms: szArr[" + i + "]=" + szArr[i]);
                                iRele=0;
                                    // ora accetto qualunque parola che inizi per G
                                if (szMsg.isEmpty())
                                    ; // se la stringa inizia per spazio la prima posizione di array e' vuota
                                else if (szMsg.equalsIgnoreCase("1") || szMsg.substring(0, 1).equalsIgnoreCase("G")) // szMsg.equalsIgnoreCase("G") || szMsg.equalsIgnoreCase("Garage"))
                                    iRele=1;
                                else if (szMsg.equalsIgnoreCase("2") || szMsg.substring(0, 1).equalsIgnoreCase("C")) //  szMsg.equalsIgnoreCase("C") || szMsg.equalsIgnoreCase("Cancello"))
                                    iRele=2;
                                else if (szMsg.equalsIgnoreCase("3") || szMsg.equalsIgnoreCase("Pi") || szMsg.equalsIgnoreCase("PortaIngresso") || szMsg.substring(0, 1).equalsIgnoreCase("B")) {
                                    iRele = 3;
                                    opt="r3";   // faccio ripetere 3 volte
                                }
                                else if (szMsg.equalsIgnoreCase("4") || szMsg.equalsIgnoreCase("Pc") || szMsg.equalsIgnoreCase("PortaCancello") || szMsg.substring(0, 1).equalsIgnoreCase("A"))
                                    iRele=4;
                                else if (szMsg.equalsIgnoreCase("P") || szMsg.equalsIgnoreCase("Porte"))
                                {
                                        // con Porte apro entrambe senza mettere la ripetizione sul Pi tanto arriverei comunque tardi
                                    //szSend += "34"; // non piu' gestito il multi rele nello stesso RP
                                    iRele=5;
                                }
                                else if (szMsg.equalsIgnoreCase("5") || szMsg.substring(0, 1).equalsIgnoreCase("S")) //  szMsg.equalsIgnoreCase("S") || szMsg.equalsIgnoreCase("Scale"))
                                    iRele=5;
                                else if (szMsg.equalsIgnoreCase("6") || szMsg.substring(0, 1).equalsIgnoreCase("L")) // Luci Led: Striscia Led che illumina il cortile
                                {
                                    int j0, j1;
                                    iRele = 6;
                                    delay=180;   // di default faccio tenere il rele' acceso per 3 minuti
                                    // cerco la parte numerica che segue la "L"
                                    j0=0;
                                    j1=0;
                                    for (int j=1; j<szMsg.length(); ++j)
                                    {
                                        if (j0==0)
                                        {   // cerco l'inizio della parte numerica
                                            if (Character.isDigit(szMsg.charAt(j)))
                                                j0=j;
                                        }
                                        else
                                        {   // cerco il temine della parte numerica
                                            if (!Character.isDigit(szMsg.charAt(j)))
                                            {
                                                j1=j;
                                                break;
                                            }
                                        }
                                    }
                                    if (j0>0)
                                    {
                                        int k;
                                        k=0;
                                        if (j1==0)
                                        {
                                            j1 = szMsg.length();
                                        }
                                        else
                                        {
                                            MyApp.logDebug("szMsg= "+szMsg + " j1="+j1);
                                            // cerco l'eventuale lettera 's' o 'm'
                                            if (szMsg.charAt(j1)=='s')
                                                k=1;
                                            else if (szMsg.charAt(j1)=='m')
                                                k=60;
                                            else if (szMsg.charAt(j1)=='h')
                                                k=3600;
                                        }
                                        // estraggo il delay dalla parte numerica
                                        delay=Integer.decode(szMsg.substring(j0, j1-j0+1));
                                            // se il valore e' sotto i 30, lo intendo come minuti
                                        if (k==0)
                                        {
                                            // se non e' stato specificato un k, do di default "minuti" se il valore e' sotto i 30
                                            if (delay<30)
                                                k=60;
                                            else
                                                k=1;
                                        }
                                        delay *= k;
                                    }
                                    opt = "t" + Integer.toString(delay);
                                }
                                else if (szMsg.equalsIgnoreCase("7") || szMsg.substring(0, 1).equalsIgnoreCase("F")) // Faretto che illumina il cortile
                                    iRele=7;
                                else if (szMsg.equalsIgnoreCase("8"))
                                    iRele=8;
                                if (iRele>0) {
                                    szSend += "RP";
                                    szSend += iRele;
                                    szSend += opt;
                                    szSend += "!";
                                    toSend=true;
                                }
                            }
                        }
                        if (toSend)
                        {
                            if (sendFeedback)
                            {
                                // c'e' una esplicita richiesta di feedback per cui mando anche un sms per indicare che ho ricevuto il comando, cosi capisco
                                // se il programma e' attivo e se Arduino comunica
                                sendSMS(szPhone, szMsg + " ricevuto");
                            }
                            if(MyApp.getGlobals().sendSmsFeedback)
                                sendFeedback=true;
                            MyApp.logDebug("CBluetooth.taskSms: sending to Arduino:" + szSend);
                            if (sendFeedback)
                                sendData(szSend, szPhone);
                            else
                                sendData(szSend, null);
                            MyApp.getGlobals().logs.add("BT send: "+szSend);

                        }
                        else
                            MyApp.logDebug("CBluetooth.taskSms: message not handled '" + szMsg + "' in " + szAll);
                    }
                    else
                        MyApp.logDebug("CBluetooth.taskSms: phone not handled '" + szPhone + "' in " + szAll);
                }
                else
                    MyApp.logDebug("CBluetooth.taskSms: missing ':' in " + SMSReceiver.szLastSms);
            }
            else
            {
                MyApp.logDebug("CBluetooth.taskSms: missing '@' in " + SMSReceiver.szLastSms);
            }
        }
    }

    protected static boolean isNight() {
        Calendar cal = Calendar.getInstance();
        double dHour = cal.get(Calendar.HOUR_OF_DAY)+cal.get(Calendar.MINUTE)/100;
        int month = cal.get(Calendar.MONTH);
        double[] sunRise = {8.04,   7.33,  6.41,  6.44,  5.59,  5.40,  5.54,  6.28,  7.05,  7.43,  7.25,  7.59};
        double[] sunFall = {17.09, 17.52, 18.33, 20.13, 20.50, 21.17, 21.14, 20.38, 19.42, 18.46, 17.01, 16.46};
        return dHour<sunRise[month] || dHour>sunFall[month];
    }

    // spedisce la stringa cosi com'e', senza appendere nulla
    protected static void sendData(String sz, String szPhone) {
        try {
            szLastTx = sz;
            tLastTx = SystemClock.elapsedRealtime();
            lastTxPhone=szPhone;
            ackLastTx=false;
            if(mmOutputStream == null) {
                MyApp.logDebug("No bluetooth stream available");
                return ;
            }
            mmOutputStream.write(szLastTx.getBytes());
            //myLabel.setText("Data Sent");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static int findBT() {
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if(mBluetoothAdapter == null) {
            MyApp.logDebug("No bluetooth adapter available");
            return -1;
        }

        if(!mBluetoothAdapter.isEnabled()) {
            return -2;
        }

        // riceve l'elenco dei dispositivi registrati (associati) sul telefono, indipendetemente dal fatto che siano accesi o spenti
        Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();
        if(pairedDevices.size() > 0) {
            for(BluetoothDevice device : pairedDevices) {
                Log.i("findBT", device.getName());
                if(device.getName().equals("HC-05")) {
                    mmDevice = device;
                    break;
                }
            }
        }
        MyApp.logDebug("Bluetooth Device Found");
        return 0;
    }

    private static void creteSock() throws IOException {
        MyApp.logDebug("creteSock: ...");
        UUID uuid = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb"); //Standard //SerialPortService ID

        // avvio il thread prima delle connessioni, perche' se falliscono le connessioni non mi parte il thread stesso
        if (mmDevice==null)
            MyApp.logDebug("creteSock: mmDevice NULL");
        else
        {
            mmSocket = mmDevice.createRfcommSocketToServiceRecord(uuid);
            MyApp.logDebug("creteSock: done");
        }
    }

    // crea la connessione con il dispositivo bluetooth remoto
    // ritorna false se fallisce
    private static boolean connect() throws IOException {
        try {
            MyApp.logDebug("CBluetooth.connect: ...");
            mmSocket.connect();
            tLastTx = SystemClock.elapsedRealtime();    // per evitare che parta subito il watchdog
            tLastRx =tLastTx;
            mmOutputStream = mmSocket.getOutputStream();
            mmInputStream = mmSocket.getInputStream();
            MyApp.logDebug("CBluetooth.connect: done");
            return true;
        }
        catch (IOException ex) {
            MyApp.logDebug("CBluetooth.connect: IOException");
            return false;
        }
    }

    protected static void startWorkerThread() {
        //final Handler handler = new Handler();
            // findBT crea un handler per cui non posso chiamarlo in un thread differente, se no avrei fatto tutto in threadArduino
        if (mBluetoothAdapter==null){
            findBT();
        }
        if (workerThread!=null && workerThread.isAlive()){
            MyApp.logDebug("startWorkerThread: already working");
            //stopWorker=true;
            //workerThread.stop(); deprecato perche' e' pericoloso stoppare un thread
        }
        else{
            MyApp.logDebug("startWorkerThread: starting");
            workerThread=null;
            stopWorker = false;
            readBufferPosition = 0;
            readBuffer = new byte[1024];
            workerThread = new Thread(new Runnable() {
                public void run() {
                    threadArduino();
                }
            });
            workerThread.start();
            MyApp.logDebug("startWorkerThread: started");
        }
    }

    /**
     * thread che gestisce il dialogo con Arduino via Bluetooth
     */
    protected static void threadArduino() {
        final byte delimiter = 33; // punto esclamativo
        int delay;
        while(!Thread.currentThread().isInterrupted() && !stopWorker) {
            try {
                rxLoopCnt++;
                // di default aspettero' 0.1s prima di rieseguire questo codice
                delay=100;

                //if (mBluetoothAdapter==null)
                //    findBT(); non posso chiamarlo in thread differente perche' crea un handler e da errore fatto qui
                if (mmDevice==null)
                    ; // non ho nulla da fare se non ho trovato il device
                else if (mmSocket==null){
                    creteSock();
                }
                else if (mmInputStream==null){
                    if (connect()){
                        if(MyApp.getGlobals().sendSmsConn)
                            sendSMS(MyApp.myAppGlobals.phoneNumber, "BT Connected: tornata connessione");
                    }
                    else
                        delay=10000;    // provo a ricollegarmi da 10s
                }
                else{
                    if(mmInputStream!=null){
                        // prima cosa controllo se ci sono caratteri
                        int bytesAvailable = mmInputStream.available();
                        if(bytesAvailable > 0) {
                            byte[] packetBytes = new byte[bytesAvailable];
                            rxBytesQty+=bytesAvailable;
                            mmInputStream.read(packetBytes);
                            for(int i=0;i<bytesAvailable;i++) {
                                byte b = packetBytes[i];
                                // metto nel buffer anche il delimitatore
                                readBuffer[readBufferPosition++] = b;
                                if (b == delimiter || readBufferPosition > 20) // dopo 20 caratteri scarico comunque il buffer
                                {
                                    byte[] encodedBytes = new byte[readBufferPosition];
                                    System.arraycopy(readBuffer, 0, encodedBytes, 0, encodedBytes.length);
                                    //final String data = new String(encodedBytes, "US-ASCII");
                                    szLastRx = new String(encodedBytes, "US-ASCII");
                                    lastRxLoopCnt=rxLoopCnt;
                                    MyApp.logDebug("threadArduino: tx " + szLastTx + " rx " + szLastRx);
                                    tLastRx = SystemClock.elapsedRealtime();
                                    if (szLastRx.equals(szLastTx)) {
                                        ackLastTx = true;
                                        // se c'e' un numero associato mando il sms in risposta
                                        //### commento la trasmissione sms per vedere se centra con il bloccarsi del programma
                                        if (false) { // lastTxPhone != null) {
                                            String sz;
                                            sz=szLastTx + " eseguito: " ;
                                            // specifico per cecilia: ho il dubbio che stia piantando il programma per cui commento
                                            if (false) // (lastTxPhone.endsWith("648") && new Random().nextInt(4)==0)
                                            {
                                                /* versione che mandava i giorni mancanti alla maturita'
                                                // La data scelta per il primo scritto degli esami di maturità è mercoledì 21 giugno 2017
                                                Calendar calendar = Calendar.getInstance();
                                                calendar.set(Calendar.DAY_OF_MONTH, 21);
                                                calendar.set(Calendar.MONTH, Calendar.JUNE);
                                                calendar.set(Calendar.YEAR, 2017);
                                                //calendar.set(Calendar.HOUR_OF_DAY, 0);
                                                //calendar.set(Calendar.MINUTE, 0);
                                                //calendar.set(Calendar.SECOND, 0);
                                                //calendar.set(Calendar.MILLISECOND, 0);
                                                long msDiff = calendar.getTimeInMillis()-Calendar.getInstance().getTimeInMillis();
                                                long daysDiff = TimeUnit.MILLISECONDS.toDays(msDiff);
                                                sz+= "mancano " + daysDiff + " giorni alla maturita' :-*";
                                                */
                                                /* versione che manda i giorni mancanti al prossimo compleanno */
                                                // La data scelta per il primo scritto degli esami di maturità è mercoledì 21 giugno 2017
                                                Calendar calendar = Calendar.getInstance();
                                                if (calendar.get(Calendar.MONTH) > Calendar.MAY ||
                                                        (calendar.get(Calendar.MONTH) >= Calendar.MAY) && calendar.get(Calendar.DAY_OF_MONTH)>6)
                                                {
                                                    calendar.set(Calendar.YEAR, calendar.get(Calendar.YEAR)+1);
                                                }
                                                calendar.set(Calendar.DAY_OF_MONTH, 6);
                                                calendar.set(Calendar.MONTH, Calendar.MAY);
                                                long msDiff = calendar.getTimeInMillis()-Calendar.getInstance().getTimeInMillis();
                                                long daysDiff = TimeUnit.MILLISECONDS.toDays(msDiff);
                                                sz+= "mancano " + daysDiff + " giorni al compleanno' :-*";
                                            }
                                            else
                                            {
                                                sz+= MyApp.getAforismi();
                                            }
                                            sendSMS(lastTxPhone, sz);
                                        }
                                    }
                                    readBufferPosition = 0;

                                    //handler.post(new Runnable() {
                                    //    public void run() {
                                    //        myLabel.setText(data);
                                    //    }
                                    //});
                                }
                            }   // for
                            // ho appena gestito dei caratteri, preferisco tornare al piu' presto a vedere se ce ne sono altri
                            delay=10;
                        }
                        // c'e' la connessione ed e' parecchio che non spedisco nulla mando un messaggio di watchdog
                        if (SystemClock.elapsedRealtime()-tLastTx>10000)
                        {
                            sendData("WD!", null);
                        }
                    }

                    // se manca la connessione o se e' molto tempo che non ricevo nulla provo a riaprire la connessione bluetooth
                    // avevo 30s ma staccando l'alimentazione al cellulare ha cominciato a darmi diversi falsi timeouts, ogni 2-3 minuti
                    //  provo a raddoppiare il timeout per vedree se e' solo un maggiore ritardo, o se invece spegne proprio il dispositivo
                    if (!isConnected() || SystemClock.elapsedRealtime()-tLastRx>60000)  // API14 !mmSocket.
                    {
                        MyApp.logDebug("threadArduino: timeout RX bluetooth, try to reconnect");
                        closeBT();
                        if(MyApp.getGlobals().sendSmsConn)
                            sendSMS(MyApp.myAppGlobals.phoneNumber, "BT timeout: saltata corrente?");
                        delay=500; // preferisco dare il tempo di stabilizzare la connessione
                    }
                }
                // metto in attesa in thread per 0.1s, per non saturare la CPU
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            catch (IOException ex) {
                stopWorker = true;
                MyApp.logDebug("threadArduino: IOException");
            }
        }
    }

    // spedisce una stringa appendendo il \n in fondo
    protected static void sendDataLF(String szMsg) throws IOException {
        String msg = szMsg;
        msg += "\n";
        mmOutputStream.write(msg.getBytes());
        //mmOutputStream.write('A');
    }

    protected static void closeBT() throws IOException {
        //stopWorker = true;
        mmOutputStream.close();
        mmInputStream.close();
        mmSocket.close();
        mmSocket=null;
        mmInputStream=null;
        mmOutputStream=null;
    }

    protected static boolean isConnected() {
        if (mmSocket==null || mmInputStream==null)
            return false;
        // funziona solo da API14 in poi
        //return mmSocket.isConnected();
        return true;
    }

    protected static String connectedStatus() {
        //return "???";
        if (mmSocket==null)
            return "socketErr";  // e' fallita la creazione del socket createRfcommSocketToServiceRecord, di solito va
        else if (mmInputStream==null)
            return "connecting";  // e' fallita la connessione mmSocket.connect
        else if (SystemClock.elapsedRealtime()-tLastRx>15000)
            return "TOUT";
        else if (isConnected())
            return "ON";
        else
            return "OFF";
    }

    // ---sends an SMS message to another device---
    public static void sendSMS(String phoneNumber, String message) {
        // messo try perche' con qualche messaggio la sendTextMessage fallisce (non ho ancora capiro perche' fallisce con
        //  Diffida dell’ uomo a cui piace tutto, di quello che odia
        //mentre funziona con (piu' lungo, con lettere accentate ...)
        //  Nel mondo assurdo, il valore di una nozione o di una vita viene misurato in base alla sua infecondità.
        try {
            if (MyApp.getGlobals().skipAllSms)
            {
                MyApp.logDebug("sendSMS: skipped" + message + " to " + phoneNumber);
                return ;    // per ora skippo l'invio di sms
            }

            MyApp.logDebug("sendSMS: " + message + " to " + phoneNumber);
            if (message.length()>120)
            {
                message=message.substring(0, 120)+"...";
                MyApp.logDebug("sendSMS: message clipped to" + message );
            }
            PendingIntent piSent = null; //PendingIntent.getBroadcast(mContext, 0, new Intent(SENT), 0);
            PendingIntent piDelivered = null; //PendingIntent.getBroadcast(mContext, 0, new Intent(DELIVERED), 0);
            SmsManager smsManager = SmsManager.getDefault();

            smsManager.sendTextMessage(phoneNumber, null, message, piSent, piDelivered);
        } catch (NullPointerException e) {
            //System.err.println("IndexOutOfBoundsException: " + e.getMessage());
            MyApp.logDebug("sendSMS: axception " + message + " " + e.getMessage() );
        }
    }

}
