package com.parentshield.child.services;
import android.accessibilityservice.*;import android.view.accessibility.*;
import com.parentshield.child.utils.Supabase;import okhttp3.*;import org.json.*;import java.io.*;import java.util.*;
public class ParentShieldAccessibilityService extends AccessibilityService {
    private final Set<String> blocked=new HashSet<>();private String id;
    @Override public void onServiceConnected(){id=getSharedPreferences("ps",MODE_PRIVATE).getString("device_id","");load();}
    private void load(){if(id.isEmpty())return;Supabase.get("blocked_apps","device_id=eq."+id+"&blocked=eq.true&select=package_name",new Callback(){@Override public void onResponse(Call c,Response r) throws IOException{try{JSONArray a=new JSONArray(r.body().string());blocked.clear();for(int i=0;i<a.length();i++)blocked.add(a.getJSONObject(i).getString("package_name"));}catch(Exception e){}}@Override public void onFailure(Call c,IOException e){}});new android.os.Handler().postDelayed(this::load,300000);}
    @Override public void onAccessibilityEvent(AccessibilityEvent e){if(e==null)return;String pkg=e.getPackageName()!=null?e.getPackageName().toString():"";if(blocked.contains(pkg)||"com.android.settings".equals(pkg)){performGlobalAction(GLOBAL_ACTION_HOME);return;}if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){AccessibilityNodeInfo root=getRootInActiveWindow();if(root!=null){List<AccessibilityNodeInfo> uns=root.findAccessibilityNodeInfosByText("Uninstall");if(!uns.isEmpty()){List<AccessibilityNodeInfo> cancel=root.findAccessibilityNodeInfosByText("Cancel");if(!cancel.isEmpty())cancel.get(0).performAction(AccessibilityNodeInfo.ACTION_CLICK);else performGlobalAction(GLOBAL_ACTION_HOME);}}}}
    @Override public void onInterrupt(){}
}