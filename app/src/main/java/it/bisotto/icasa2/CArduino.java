package it.bisotto.icasa2;

import android.os.SystemClock;

import java.io.IOException;
import java.util.Calendar;
import java.util.concurrent.TimeUnit;

public class CArduino {
    static boolean useWifi = true;
    static boolean prevConnected;
    static volatile boolean stopWorker;
    static Thread workerThread;
    static byte[] readBuffer;
    static int readBufferPosition;
    static volatile int lastRxLoopCnt;
    static volatile int rxLoopCnt;
    static volatile int rxBytesQty;
    static volatile String szLastRx;
    static volatile String szLastTx;
    static volatile Long tLastRx;
    static volatile Long tLastTx;
    static String lastTxPhone;
    static boolean ackLastTx;

    protected static void startWorkerThread() {
        //final Handler handler = new Handler();
        openAdapter();
        if (workerThread != null && workerThread.isAlive()) {
            MyApp.logDebug("startWorkerThread: already working");
            //stopWorker=true;
            //workerThread.stop(); deprecato perche' e' pericoloso stoppare un thread
        } else {
            MyApp.logDebug("startWorkerThread: starting");
            workerThread = null;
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
        byte[] packetBytes = new byte[30];
        int bytesAvailable;

        while (!Thread.currentThread().isInterrupted() && !stopWorker) {
            try {
                rxLoopCnt++;
                // di default aspettero' 0.1s prima di rieseguire questo codice
                delay = 100;

                if (tryConnect()) {

                    bytesAvailable = getBytesAvailable(packetBytes);

                    if (bytesAvailable > 0) {
                        rxBytesQty += bytesAvailable;
                        for (int i = 0; i < bytesAvailable; i++) {
                            byte b = packetBytes[i];
                            // metto nel buffer anche il delimitatore
                            readBuffer[readBufferPosition++] = b;
                            if (b == delimiter || readBufferPosition > 20) // dopo 20 caratteri scarico comunque il buffer
                            {
                                byte[] encodedBytes = new byte[readBufferPosition];
                                System.arraycopy(readBuffer, 0, encodedBytes, 0, encodedBytes.length);
                                //final String data = new String(encodedBytes, "US-ASCII");
                                szLastRx = new String(encodedBytes, "US-ASCII");
                                lastRxLoopCnt = rxLoopCnt;
                                MyApp.logDebug("threadArduino: tx " + szLastTx + " rx " + szLastRx);
                                tLastRx = SystemClock.elapsedRealtime();
                                if (szLastRx.equals(szLastTx)) {
                                    ackLastTx = true;
                                    // se c'e' un numero associato mando il sms in risposta
                                    CSms.sendAnsw(szLastTx, lastTxPhone);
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
                        delay = 10;
                    }
                } else {
                    delay = 10000;    // provo a ricollegarmi da 10s
                }


                // metto in attesa in thread per 0.1s, per non saturare la CPU
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } catch (IOException ex) {
                stopWorker = true;
                MyApp.logDebug("threadArduino: IOException");
            }
        }
    }

    protected static void sendData(String sz, String szPhone) {
        szLastTx = sz;
        tLastTx = SystemClock.elapsedRealtime();
        lastTxPhone = szPhone;
        ackLastTx = false;

        if (useWifi)
            CWifi.sendData(sz, szPhone);
        else
            CBluetooth.sendData(sz, szPhone);
    }

    protected static void openAdapter() {
        if (useWifi)
            CWifi.openAdapter();
        else
            CBluetooth.openAdapter();
    }


    protected static int getBytesAvailable(byte[] packetBytes) throws IOException {
        if (useWifi)
            return CWifi.getBytesAvailable(packetBytes);
        else
            return CBluetooth.getBytesAvailable(packetBytes);
    }

    protected static boolean tryConnect() throws IOException {
        boolean ret = false;

        if (useWifi)
            ret = CWifi.tryConnect();
        else
            ret = CBluetooth.tryConnect();

        if (!prevConnected && ret) {
            tLastTx = SystemClock.elapsedRealtime();    // per evitare che parta subito il watchdog
            tLastRx = tLastTx;
        }

        if (ret) {
            if (SystemClock.elapsedRealtime() - tLastTx > 10000) {
                    // c'e' la connessione ed e' parecchio che non spedisco nulla mando un messaggio di watchdog
                sendData("WD!", null);
            }
        } else {
            // se manca la connessione o se e' molto tempo che non ricevo nulla provo a riaprire la connessione bluetooth
            // avevo 30s ma staccando l'alimentazione al cellulare ha cominciato a darmi diversi falsi timeouts, ogni 2-3 minuti
            //  provo a raddoppiare il timeout per vedere se e' solo un maggiore ritardo, o se invece spegne proprio il dispositivo
            if (SystemClock.elapsedRealtime() - tLastRx > 60000)  // API14 !mmSocket.
            {
                MyApp.logDebug("threadArduino: timeout RX bluetooth, try to reconnect");
                if (useWifi)
                    CWifi.reConnect();
                else
                    CBluetooth.reConnect();
                if (MyApp.getGlobals().sendSmsConn)
                    CSms.sendSMS(MyApp.myAppGlobals.phoneNumber, "BT timeout: saltata corrente?");
                //delay=500; // preferisco dare il tempo di stabilizzare la connessione
            }
        }

        prevConnected = ret;
        return ret;
    }
}