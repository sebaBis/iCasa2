package it.bisotto.icasa2;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.os.SystemClock;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

// classe per dialogare con Arduino via WiFi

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
    static int counter;
    static String lastTxPhone;
    static volatile Long tLastRx;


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



    // spedisce la stringa cosi com'e', senza appendere nulla
    protected static void sendData(String sz, String szPhone) {
        try {
            lastTxPhone=szPhone;
            if(mmOutputStream == null) {
                MyApp.logDebug("No bluetooth stream available");
                return ;
            }
            mmOutputStream.write(sz.getBytes());
            //myLabel.setText("Data Sent");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // chiamato alla creazione di un worker per dialogare con Arduino, ma ancora nel thread principale
    protected static void openAdapter() {
        // findBT crea un handler per cui non posso chiamarlo in un thread differente, se no avrei fatto tutto in threadArduino
        if (mBluetoothAdapter==null){
            findBT();
        }
    }

        private static int findBT() {
        try {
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
                    try {
                        Log.i("findBT", device.getName());
                        if(device.getName().equals("HC-05")) {
                            mmDevice = device;
                            break;
                        }
                    } catch (SecurityException se) {
                        MyApp.logDebug("SecurityException getting device name: " + se.getMessage());
                    }
                }
            }
            MyApp.logDebug("Bluetooth Device Found");
            return 0;
        } catch (SecurityException e) {
            MyApp.logDebug("SecurityException in findBT: " + e.getMessage());
            return -3;
        }
    }

    private static void createSock() throws IOException {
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
            mmOutputStream = mmSocket.getOutputStream();
            mmInputStream = mmSocket.getInputStream();
            MyApp.logDebug("CBluetooth.connect: done");
            return true;
        }
        catch (IOException ex) {
            MyApp.logDebug("CBluetooth.connect: IOException");
            return false;
        }
        catch (SecurityException se) {
            MyApp.logDebug("CBluetooth.connect: SecurityException " + se.getMessage());
            return false;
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

    protected static boolean tryConnect() throws IOException {
        //if (mBluetoothAdapter==null)
        //    findBT(); non posso chiamarlo in thread differente perche' crea un handler e da errore fatto qui
        if (mmDevice==null)
            return false; // non ho nulla da fare se non ho trovato il device
        else if (mmSocket==null){
            createSock();
            return false;
        }
        else if (mmInputStream==null){
            if (connect()){
                if(MyApp.getGlobals().sendSmsConn)
                    CSms.sendSMS(MyApp.myAppGlobals.phoneNumber, "BT Connected: tornata connessione");
                return true;
            }
        }
        else{
            return true;
        }
        return false;
    }

    protected static void reConnect() throws IOException {
        closeBT();
    }


    // recupera gli eventuali dati disponibili dal bluetooth
    protected static int getBytesAvailable(byte[] packetBytes) throws IOException {
        if (mmInputStream != null) {
            // prima cosa controllo se ci sono caratteri
            int bytesAvailable = mmInputStream.available();
            if (bytesAvailable > 0) {
                mmInputStream.read(packetBytes);
                tLastRx = SystemClock.elapsedRealtime();
                return bytesAvailable;
            }
        }
        return 0;
    }

}
