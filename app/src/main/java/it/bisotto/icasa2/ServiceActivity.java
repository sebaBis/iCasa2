package it.bisotto.icasa2;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.CheckBox;
import android.widget.EditText;

public class ServiceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);

        CheckBox cb;
        MyAppGlobals appGlobals = ((MyApp)getApplicationContext()).getGlobals();

        cb = (CheckBox) findViewById(R.id.check_sms_conn);
        cb.setChecked(appGlobals.sendSmsConn);

        cb = (CheckBox) findViewById(R.id.check_sms_feedbak);
        cb.setChecked(appGlobals.sendSmsFeedback);

        cb = (CheckBox) findViewById(R.id.check_sms_skip);
        cb.setChecked(appGlobals.skipAllSms);

    }

    // chiamata quando il programma va in pause (anche solo per una dialog sovrapposta
    // viene anche chiamata all'uscita per cui uso questa per salvare la stringa serverIp
    protected void onPause(){
        super.onPause();

        CheckBox cb;
        MyAppGlobals appGlobals = ((MyApp)getApplicationContext()).getGlobals();

        cb = (CheckBox) findViewById(R.id.check_sms_conn);
        appGlobals.sendSmsConn = cb.isChecked();

        cb = (CheckBox) findViewById(R.id.check_sms_feedbak);
        appGlobals.sendSmsFeedback = cb.isChecked();

        cb = (CheckBox) findViewById(R.id.check_sms_skip);
        appGlobals.skipAllSms = cb.isChecked();

        ((MyApp)getApplicationContext()).onPause();
    }


}
