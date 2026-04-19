package it.bisotto.icasa2;

import android.app.PendingIntent;
import android.telephony.SmsManager;

import java.util.Calendar;
import java.util.concurrent.TimeUnit;

// classe per la gestione degli SMS (o comunque delle istruzioni da remoto, che possono arrivare ora anche da Firebase)
public class CSms {

    static private long startTime = 0;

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
                                CArduino.sendData(szSend, szPhone);
                            else
                                CArduino.sendData(szSend, null);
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
            MyApp.logDebug("sendSMS: exception " + message + " " + e.getMessage() );
        } catch (SecurityException e) {
            MyApp.logDebug("sendSMS: SecurityException " + message + " " + e.getMessage() );
        }
    }

    public static void sendAnsw(String szLastTx, String lastTxPhone) {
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
            CSms.sendSMS(lastTxPhone, sz);
        }

    }
}
