package it.bisotto.icasa2;

import android.os.Handler;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

public class LogActivity extends AppCompatActivity {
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
            //tvClock.setText(sz);

            MyApp.getGlobals().logs.refreshTxt();

            timerHandler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MyApp.logDebug("LogActivity.onCreate");
        setContentView(R.layout.activity_log);
        initList();

        // per visualizzare se arrivano degli sms attivo un handler che mi fa da timer per continuare a testare la lista di ricezione
        startTime = System.currentTimeMillis();
        timerHandler.postDelayed(timerRunnable, 0);
    }

    // richiamata all'inizio e dopo ogni onPause
    @Override
    protected void onResume() {
        super.onResume();
        MyApp.logDebug("LogActivity.onResume");
        initList();

        timerHandler.postDelayed(timerRunnable, 0);
    }

    // chiamata quando il programma va in pause (anche solo per una dialog sovrapposta
    // viene anche chiamata all'uscita per cui uso questa per salvare la stringa serverIp
    protected void onPause(){
        super.onPause();
        MyApp.logDebug("LogActivity.onPause");
        MyApp.getGlobals().logs.closeAdapt();
    }

    @Override
    protected void onStop() {
        super.onStop();
        MyApp.logDebug("LogActivity.onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MyApp.logDebug("LogActivity.onDestroy");
    }

    protected void initList(){
        //load(szAutoFileName);

        ListView listView = (ListView) findViewById(R.id.listView1);
        MyApp.getGlobals().logs.newAdapt(this, listView);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                ListView listView = (ListView) adapterView;
                ArrayAdapter<String> arrayAdapter = ((ArrayAdapter<String>) listView.getAdapter());
                String item = arrayAdapter.getItem(position);
                Toast toast = Toast.makeText(LogActivity.this, "Hai toccato " + item, Toast.LENGTH_SHORT);
                toast.show();
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long id) {
				/*
                removeSelectedPos = position;
                removeId = removeIdEnum.STROKE;
                showDialog(DIALOG_REMOVE_ITEM_ID);
				ListView listView = (ListView) adapterView;
				ArrayAdapter<String> arrayAdapter = (ArrayAdapter<String>) listView.getAdapter();
				String item = arrayAdapter.getItem(position);
				Toast toast = Toast.makeText(MainActivity.this, "Hai toccato " + item + " a lungo", Toast.LENGTH_SHORT);
				toast.show();
				*/
                return true;
            }
        });
    }

    public void onClickIcon(View view) {
        // provo a leggere buoan parte degli aforismi per vedere se ce n'e' qualcuno che da problemi
        for(int i=0; i<1000;i++)
        {
            MyApp.getAforismi();
        }
        Toast msg = Toast.makeText(getBaseContext(), MyApp.getAforismi(), Toast.LENGTH_LONG);
        msg.show();
    }
}
