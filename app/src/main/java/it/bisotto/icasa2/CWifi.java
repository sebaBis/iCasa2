package it.bisotto.icasa2;

import android.os.SystemClock;

import java.io.IOException;

// classe per dialogare con Arduino via WiFi
public class CWifi {

    static volatile String szLastTx;
    static volatile Long tLastTx;

    protected static void openAdapter() {
        // findBT crea un handler per cui non posso chiamarlo in un thread differente, se no avrei fatto tutto in threadArduino
        //if (mBluetoothAdapter==null){
        //    findBT();
        //}
        // todo - create socket
    }

    protected static boolean tryConnect() {
        // todo - create connection
        return false;
    }

    protected static void reConnect() throws IOException {
        // todo - reconnect after long timeout
    }

    protected static int getBytesAvailable(byte[] packetBytes) throws IOException {
        /*
        if (mmInputStream != null) {
            // prima cosa controllo se ci sono caratteri
            int bytesAvailable = mmInputStream.available();
            if (bytesAvailable > 0) {
                mmInputStream.read(packetBytes);
                tLastRx = SystemClock.elapsedRealtime();
                return bytesAvailable;
            }
        }
         */
        // todo - check if data available and if yes copy to packetBytes and return quantity
        return 0;
    }


    // spedisce una stringa appendendo il \n in fondo
    protected static void sendDataLF(String szMsg) throws IOException {
        String msg = szMsg;
        msg += "\n";
        // todo mmOutputStream.write(msg.getBytes());
        //mmOutputStream.write('A');
    }

    // spedisce la stringa cosi com'e', senza appendere nulla
    protected static void sendData(String sz, String szPhone) {
        try {
            szLastTx = sz;
            tLastTx = SystemClock.elapsedRealtime();
            // todo - send data
            /*
            if(mmOutputStream == null) {
                MyApp.logDebug("No bluetooth stream available");
                return ;
            }
            mmOutputStream.write(szLastTx.getBytes());
             */
            //myLabel.setText("Data Sent");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
