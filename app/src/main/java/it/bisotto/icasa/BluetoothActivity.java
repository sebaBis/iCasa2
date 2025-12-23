package it.bisotto.icasa2;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

import java.io.IOException;

public class BluetoothActivity extends AppCompatActivity {
    TextView myLabel;
    EditText myTextbox;
    private TextView tvSms;
    private TextView tvClock;
    private long startTime = 0;

    // questo e' un modo per eseguire del codice a tempo, non utilizza un timer ma bensi riavvia questo codice alla fine del runnable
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
            // CBluetooth.taskSms(); non lo chiamo piu' perche' e' chiamato gia' dal MonitorService
            timerHandler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bluetooth);


        Button openButton = (Button)findViewById(R.id.bt_open);
        Button sendButton = (Button)findViewById(R.id.bt_send);
        Button closeButton = (Button)findViewById(R.id.bt_close);
        myLabel = (TextView)findViewById(R.id.bt_label);
        myTextbox = (EditText)findViewById(R.id.bt_entry);

        //Open Button
        openButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
//                if (CBluetooth.start(null)==-2) {
//                    Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
//                    startActivityForResult(enableBluetooth, 0);
//                }
            }
        });

        //Send Button
        sendButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    CBluetooth.sendDataLF(myTextbox.getText().toString());
                    myLabel.setText("Data Sent");
                } catch (IOException ex) {
                    showMessage("SEND FAILED");
                }
            }
        });

        //Close button
        closeButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    CBluetooth.closeBT();
                    myLabel.setText("Bluetooth Closed");
                }
                catch (IOException ex) { }
            }
        });

        tvSms = (TextView) findViewById(R.id.textSms);
        tvClock = (TextView) findViewById(R.id.textClock);

        // per visualizzare se arrivano degli sms attivo un handler che mi fa da timer per continuare a testare la lista di ricezione
        startTime = System.currentTimeMillis();
            // attiverei l'esecuzione del timer ma non lo voglio piu' fare per far lavorare CBluetooth.run() sotto Service
        if (false)
            timerHandler.postDelayed(timerRunnable, 0);
    }

    // chiamata quando il programma va in pause (anche solo per una dialog sovrapposta
    // viene anche chiamata all'uscita per cui uso questa per salvare la stringa serverIp
    protected void onPause(){
        super.onPause();

        timerHandler.removeCallbacks(timerRunnable);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_bluetooth, menu);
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


    private void showMessage(String theMsg) {
        Toast msg = Toast.makeText(getBaseContext(),
                theMsg, Toast.LENGTH_LONG);
        msg.show();
    }

}




