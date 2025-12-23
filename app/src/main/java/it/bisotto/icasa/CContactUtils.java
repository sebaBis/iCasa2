package it.bisotto.icasa2;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Seba on 17/10/15.
 */
public class CContactUtils {
    List<CItem> list;

    protected CContactUtils()
    {
        list = new ArrayList<CItem>();
        //list.add(new CItem());
        list.add(new CItem("Seba", "+393282241277"));
        list.add(new CItem("Anna", "+393282241257"));
        list.add(new CItem("Giulia", "+393497010549"));
        list.add(new CItem("Ceci", "+393453151648"));
        list.add(new CItem("Matteo", "+393703365858"));
        list.add(new CItem("iCasa", "+393703365859"));
        list.add(new CItem("SebaForvet", "+393453670541"));
        list.add(new CItem("Francesco", "+393343839762"));
        list.add(new CItem("Giacomo", "+393403323989"));
    }

    protected int getContactId(String szSearch, String szFieldId)
    {
        CItem it;
        for(int i=0; i<list.size(); i++){
            it=list.get(i);
            //MyApp.logDebug("getContactId: i=" + i + " name=" + it.name+ " phone=" + it.phone);
            if (szFieldId.equalsIgnoreCase("phone"))
            {
                if (it.phone.equalsIgnoreCase(szSearch))
                    return i;
            }
            else if (szFieldId.equalsIgnoreCase("name"))
            {
                if (it.name.equalsIgnoreCase(szSearch))
                    return i;
            }
            else
            {
                MyApp.logDebug("getContactId: unknown szFieldId " + szFieldId);
                return -1;
            }
        }
        return -1;
    }
    protected String getContactName(int ind)
    {
        return list.get(ind).name;
    }

    public class CItem {
        protected String name;
        protected String phone;

        public CItem(){
        }

        public CItem(String name, String phone){
            this.name=name;
            this.phone=phone;
        }

    }

}
