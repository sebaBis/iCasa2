package it.bisotto.icasa2;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {
    // nome di parametro passato tra le attivita'
    //public final static String EXTRA_MESSAGE = "it.bisotto.icasa2.MESSAGE";

    private static final int PERMISSION_REQUEST_CODE = 200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MyApp.logDebug("MainActivity.onCreate");
        MyApp.logDebug("MainActivity.onCreate: setContentView");
        setContentView(R.layout.activity_main);
        // carico le configurazioni
        ((MyApp)getApplicationContext()).loadPrefs();

        // Check permissions before starting Bluetooth
        if (checkAndRequestPermissions()) {
            startBluetooth();
        }

        // Firebase Realtime Database listener
        MyApp.logDebug("MainActivity.onCreate: FirebaseDatabase.getInstance:");
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        MyApp.logDebug("MainActivity.onCreate: database.getReference:");
        DatabaseReference myRef = database.getReference("iCasa");
        MyApp.logDebug("MainActivity.onCreate: database.getReference:" + myRef);

        // aggiungendo limitToLast(1) mi fa filtro mandandomi solo il record piu' recente
        // da notare che se si cancella un record scatena comunque la onDataChange e mi ritornera' il record piu' recente tra i rimanenti
        myRef.limitToLast(1).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // This method is called once with the initial value and again
                // whenever data at this location is updated.
                MyApp.logDebug("MainActivity.onCreate: Firebase onDataChange Value is: " + dataSnapshot);

                // When using a query (like limitToLast), dataSnapshot is a list of results.
                // We must iterate through it to get the actual CFireNode.
                for (DataSnapshot child : dataSnapshot.getChildren()) {
                    //  converto i dati nel DF con la deserializzazione della classe CFireNode
                    CFireNode node = child.getValue(CFireNode.class);
                    String msgId = child.getKey();
                    if (node != null) {
                        MyApp.logDebug("MainActivity.onCreate: msgId=" + msgId + " node:" + node.toString());
                        MyApp.getGlobals().logs.add(node.toStringShort());
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Failed to read value
                MyApp.logDebug("MainActivity.onCreate: Firebase onCancelled Value is: Failed to read value." + error.toException());
            }
        });
    }

    private boolean checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, PERMISSION_REQUEST_CODE);
                return false;
            }
        }
        return true;
    }

    private void startBluetooth() {
        // avvio il thread
        MyApp.logDebug("MainActivity: startWorkerThread");
        CBluetooth.startWorkerThread();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startBluetooth();
            } else {
                MyApp.logDebug("MainActivity: BLUETOOTH_CONNECT permission denied");
            }
        }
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
        // Intent intent = new Intent(this, EmptyActivity.class);
        // startActivity(intent);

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
