package com.parentshield.child.receivers;

import android.content.*;
import android.telephony.SmsMessage;
import com.google.firebase.database.*;
import java.util.HashMap;

/** Incoming SMS Firebase pe upload */
public class SmsReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        Bundle b = intent.getExtras();
        if(b==null) return;
        Object[] pdus = (Object[]) b.get("pdus");
        if(pdus==null) return;
        String deviceId = ctx.getSharedPreferences("ps",Context.MODE_PRIVATE).getString("device_id","dev1");
        DatabaseReference db = FirebaseDatabase.getInstance().getReference("devices/"+deviceId+"/sms");
        for(Object pdu:pdus){
            SmsMessage msg = SmsMessage.createFromPdu((byte[])pdu, (String)b.get("format"));
            HashMap<String,Object> m = new HashMap<>();
            m.put("from", msg.getOriginatingAddress());
            m.put("body", msg.getMessageBody());
            m.put("timestamp", System.currentTimeMillis());
            db.push().setValue(m);
        }
    }
}