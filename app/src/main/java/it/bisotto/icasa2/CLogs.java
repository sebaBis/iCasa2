package it.bisotto.icasa2;

import androidx.appcompat.app.AppCompatActivity;
import android.text.format.Time;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.GregorianCalendar;

/**
 * Created by Seba on 05/01/16.
 */
public class CLogs {
    ArrayAdapter<String> adapt;
    public ArrayList<String> lst;
    public AppCompatActivity act;

    public CLogs() {
        lst= new ArrayList<String>();
    }

    /**
     * chiamata quando entro nell'activity che visualizza la lista, aggancia il listView al lst dei messaggi
     */
    protected void newAdapt(AppCompatActivity actParent, ListView listView) {
        act=actParent;
        adapt = new ArrayAdapter<String>(actParent, R.layout.listitem, R.id.listItemTextView, lst);
        listView.setAdapter(adapt);
        refreshTxt();
    }


    protected void closeAdapt() {
        adapt = null;
    }

    public void add(String sz) {
        GregorianCalendar now = new GregorianCalendar();    // assegna automaticamente l'istante attuale
        SimpleDateFormat fmt = new SimpleDateFormat("dd-MM-yyyy kk:mm:ss");    // .SSS per i millisecondi
        //fmt.setCalendar(now);
        String dateFormatted = fmt.format(now.getTime());
        MyApp.logDebug("CLogs.add: " + sz);
        lst.add(dateFormatted+ " " + sz);
        if (adapt!=null){
            // this method will refresh your listview manually
            adapt.notifyDataSetChanged();
        }
        refreshTxt();
        //for (int i=0; i<lst.size();i++)
        //    MyApp.logDebug("CLogs.add: [" + i + "]=" + lst.get(i));
    }

    public void clear() {
        adapt.clear();
        refreshTxt();
    }

    public void remove(int pos) {
        adapt.remove(adapt.getItem(pos));
        refreshTxt();
    }

    public void refreshTxt() {
        String sz;

        if (act==null){
            // gestisco l'arrivo di messaggi senza essere entrati del form di log
            return;
        }

        sz="";
        if (adapt!=null){
            sz+=adapt.getCount() + " ";
        }
            // contatori bluetooth
            sz+=CBluetooth.rxBytesQty + " " + CBluetooth.rxLoopCnt + " " + CBluetooth.szLastRx + "@" + CBluetooth.lastRxLoopCnt;
            TextView tvQty = ((TextView)act.findViewById(R.id.textQty));
            if (tvQty!=null){
                tvQty.setText(sz);  //
            }
            TextView tvConn = ((TextView)act.findViewById(R.id.textConn));
            if (tvConn!=null){
                tvConn.setText(CBluetooth.connectedStatus());  //
            }
    }

}
