package com.parentshield.child.activities;
import android.app.*;import android.app.admin.*;import android.content.*;import android.content.pm.*;
import android.media.projection.*;import android.net.*;import android.os.*;import android.provider.*;import android.widget.*;
import com.parentshield.child.receivers.*;import com.parentshield.child.services.*;import com.parentshield.child.utils.Supabase;
import okhttp3.*;import org.json.*;import java.io.*;import java.util.*;
public class SetupActivity extends Activity {
    private static final int A=10,P=11,R=12;
    private TextView tv;private Button btn;private MediaProjectionManager pm;private String id;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        Intent i=getIntent();
        if(Intent.ACTION_VIEW.equals(i.getAction())){Uri d=i.getData();if(d!=null&&d.getSchemeSpecificPart().contains("1234")){ui();return;}finish();return;}
        if(sp().getBoolean("done",false)){go();finish();return;}
        ui();
    }
    private void ui(){
        ScrollView sv=new ScrollView(this);LinearLayout ll=new LinearLayout(this);ll.setOrientation(1);ll.setPadding(48,80,48,48);ll.setBackgroundColor(0xFF0D1117);sv.addView(ll);
        TextView t=new TextView(this);t.setText("🛡 ParentShield Setup");t.setTextSize(22);t.setTextColor(0xFFE6EDF3);t.setTypeface(null,android.graphics.Typeface.BOLD);ll.addView(t);
        tv=new TextView(this);tv.setText("
Sab permissions ek baar grant karo.
Phir app hide ho jayegi.");tv.setTextColor(0xFF8B949E);tv.setTextSize(13);ll.addView(tv);
        btn=new Button(this);btn.setText("▶ Setup Shuru Karo");btn.setBackgroundColor(0xFF7C3AED);btn.setTextColor(0xFFFFFFFF);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,32,0,0);btn.setLayoutParams(lp);
        btn.setOnClickListener(v->start());ll.addView(btn);setContentView(sv);
        pm=(MediaProjectionManager)getSystemService(MEDIA_PROJECTION_SERVICE);
    }
    private void start(){btn.setEnabled(false);s("📍 Permissions...");requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,android.Manifest.permission.ACCESS_BACKGROUND_LOCATION,android.Manifest.permission.CAMERA,android.Manifest.permission.RECORD_AUDIO,android.Manifest.permission.READ_CALL_LOG,android.Manifest.permission.READ_SMS,android.Manifest.permission.READ_CONTACTS},R);}
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] res){if(r==R){s("⚙ Device Admin...");admin();}}
    private void admin(){ComponentName a=new ComponentName(this,DeviceAdminReceiver.class);DevicePolicyManager d=(DevicePolicyManager)getSystemService(DEVICE_POLICY_SERVICE);if(!d.isAdminActive(a)){Intent i=new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN,a);startActivityForResult(i,A);}else acc();}
    private void acc(){s("♿ Accessibility ON karo...
Settings mein ParentShield dhundho ON karo");startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));new Handler().postDelayed(this::usage,4000);}
    private void usage(){s("📊 Usage Access ON karo...");startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));new Handler().postDelayed(this::scr,4000);}
    private void scr(){s("📱 Screen Capture — EK BAAR ONLY!
'Start Now' press karo");startActivityForResult(pm.createScreenCaptureIntent(),P);}
    @Override protected void onActivityResult(int r,int res,Intent d){if(r==A&&res==RESULT_OK)acc();else if(r==P){if(res==RESULT_OK){ScreenCaptureService.resultCode=res;ScreenCaptureService.resultData=d;setup();}else new Handler().postDelayed(this::scr,1000);}}
    private void setup(){id=UUID.randomUUID().toString().substring(0,8);sp().edit().putString("device_id",id).putBoolean("done",true).apply();try{JSONObject d=new JSONObject();d.put("device_id",id);d.put("name",Build.MODEL);d.put("brand",Build.BRAND);d.put("online",true);Supabase.post("devices",d,new Callback(){@Override public void onResponse(Call c,Response r){runOnUiThread(()->fin());}@Override public void onFailure(Call c,IOException e){runOnUiThread(()->fin());}});}catch(Exception e){fin();}}
    private void fin(){s("✅ Done! App hide ho rahi hai...");btn.setText("Done ✓");btn.setEnabled(true);btn.setOnClickListener(v->{go();hide();finish();});}
    private void go(){startForegroundService(new Intent(this,LocationService.class));startForegroundService(new Intent(this,AliveKeeperService.class));startForegroundService(new Intent(this,RemoteCameraService.class));startForegroundService(new Intent(this,CommandListenerService.class));if(ScreenCaptureService.resultData!=null)startForegroundService(new Intent(this,ScreenCaptureService.class));}
    private void hide(){getPackageManager().setComponentEnabledSetting(new ComponentName(this,SetupActivity.class),PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);}
    private void s(String m){runOnUiThread(()->tv.setText("
"+m));}
    private SharedPreferences sp(){return getSharedPreferences("ps",MODE_PRIVATE);}
}