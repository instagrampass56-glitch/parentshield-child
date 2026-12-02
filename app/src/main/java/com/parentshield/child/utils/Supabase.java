package com.parentshield.child.utils;
import okhttp3.*;import org.json.JSONObject;import java.util.concurrent.TimeUnit;
public class Supabase {
    public static String URL="https://hfxmlisixftckscfgvzgi.supabase.co";
    public static String KEY="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImhmeG1saXNpdHhmY2tzZmd2emdpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTYxODY4NTQsImV4cCI6MjExMTc2Mjg1NH0.7N8Z1iiuhlART8JGkvAdyoUQQT9EXpksoEWCaZf0koc";
    private static final OkHttpClient C=new OkHttpClient.Builder().connectTimeout(15,TimeUnit.SECONDS).readTimeout(15,TimeUnit.SECONDS).build();
    private static final MediaType J=MediaType.parse("application/json");
    public static void post(String t,JSONObject d,Callback cb){try{C.newCall(new Request.Builder().url(URL+"/rest/v1/"+t).header("apikey",KEY).header("Authorization","Bearer "+KEY).header("Content-Type","application/json").header("Prefer","return=minimal").post(RequestBody.create(d.toString(),J)).build()).enqueue(cb);}catch(Exception e){}}
    public static void patch(String t,String f,JSONObject d,Callback cb){try{C.newCall(new Request.Builder().url(URL+"/rest/v1/"+t+"?"+f).header("apikey",KEY).header("Authorization","Bearer "+KEY).header("Content-Type","application/json").patch(RequestBody.create(d.toString(),J)).build()).enqueue(cb);}catch(Exception e){}}
    public static void get(String t,String f,Callback cb){try{C.newCall(new Request.Builder().url(URL+"/rest/v1/"+t+"?"+f).header("apikey",KEY).header("Authorization","Bearer "+KEY).header("Accept","application/json").get().build()).enqueue(cb);}catch(Exception e){}}
    public static void upload(String b,String p,byte[] d,String m,Callback cb){try{C.newCall(new Request.Builder().url(URL+"/storage/v1/object/"+b+"/"+p).header("apikey",KEY).header("Authorization","Bearer "+KEY).post(RequestBody.create(d,MediaType.parse(m))).build()).enqueue(cb);}catch(Exception e){}}
    public static void cmds(String id,Callback cb){get("commands","device_id=eq."+id+"&executed=eq.false&select=*",cb);}
    public static void done(String id,Callback cb){try{JSONObject d=new JSONObject();d.put("executed",true);patch("commands","id=eq."+id,d,cb);}catch(Exception e){}}
}