package it.bisotto.icasa2;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

public class MainActivity extends AppCompatActivity {
    // nome di parametro passato tra le attivita'
    public final static String EXTRA_MESSAGE = "it.bisotto.icasa2.MESSAGE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MyApp.logDebug("MainActivity.onCreate");
        setContentView(R.layout.activity_main);
        // carico le configurazioni
        ((MyApp)getApplicationContext()).loadPrefs();
        // avvio il thread
        CBluetooth.startWorkerThread();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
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
        // qui apro activity vuota
        //Intent intent = new Intent(this, EmptyActivity.class);
        //startActivity(intent);

        Intent intent = new Intent(this, SendSmsActivity.class);
        startActivity(intent);
        /*
        EditText editText = (EditText) findViewById(R.id.edit_message);
        String message = editText.getText().toString();
        intent.putExtra(EXTRA_MESSAGE, message);
        */
    }


    public void openBluetooth(View view) {
        Intent intent = new Intent(this, BluetoothActivity.class);
        startActivity(intent);
    }

    public void openService(View view) {
        Intent intent = new Intent(this, ServiceActivity.class);
        startActivity(intent);
    }


    public void openLog(View view) {
        Intent intent = new Intent(this, LogActivity.class);
        startActivity(intent);
    }
}
