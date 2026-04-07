package it.bisotto.icasa2;

import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

public class LogActivity extends AppCompatActivity {

    // questo e' un modo per eseguire del codice a tempo, non utilizza un timer ma bensi riavvia questo codice alla fine del runnable
    private final Handler timerHandler = new Handler();
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            MyApp.getGlobals().logs.refreshTxt();
            timerHandler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MyApp.logDebug("LogActivity.onCreate");
        setContentView(R.layout.activity_log);
    }

    // richiamata all'inizio e dopo ogni onPause
    @Override
    protected void onResume() {
        super.onResume();
        MyApp.logDebug("LogActivity.onResume");
        initList();

        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.postDelayed(timerRunnable, 0);
    }

    // chiamata quando il programma va in pause (anche solo per una dialog sovrapposta
    // viene anche chiamata all'uscita per cui uso questa per salvare la stringa serverIp
    @Override
    protected void onPause(){
        super.onPause();
        MyApp.logDebug("LogActivity.onPause");
        timerHandler.removeCallbacks(timerRunnable);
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
        ListView listView = findViewById(R.id.listView1);
        MyApp.getGlobals().logs.newAdapt(this, listView);
        listView.setOnItemClickListener((adapterView, view, position, id) -> {
            ListView lv = (ListView) adapterView;
            @SuppressWarnings("unchecked")
            ArrayAdapter<String> arrayAdapter = ((ArrayAdapter<String>) lv.getAdapter());
            if (arrayAdapter != null) {
                String item = arrayAdapter.getItem(position);
                Toast.makeText(LogActivity.this, "Hai toccato " + item, Toast.LENGTH_SHORT).show();
            }
        });
        listView.setOnItemLongClickListener((adapterView, view, position, id) -> true);
    }

    public void onClickIcon(View view) {
        // provo a leggere buoan parte degli aforismi per vedere se ce n'e' qualcuno che da problemi
        for(int i=0; i<1000;i++)
        {
            MyApp.getAforismi();
        }
        Toast.makeText(getBaseContext(), MyApp.getAforismi(), Toast.LENGTH_LONG).show();
    }
}
