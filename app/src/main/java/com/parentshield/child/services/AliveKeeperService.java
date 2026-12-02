package com.parentshield.child.services;
import android.app.*;import android.content.Intent;import android.os.*;import androidx.core.app.NotificationCompat;
public class AliveKeeperService extends Service {
    private final Handler h=new Handler(Looper.getMainLooper());
    private final Runnable t=new Runnable(){@Override public void run(){startService(new Intent(AliveKeeperService.this,LocationService.class));startService(new Intent(AliveKeeperService.this,CommandListenerService.class));startService(new Intent(AliveKeeperService.this,RemoteCameraService.class));if(ScreenCaptureService.resultData!=null)startService(new Intent(AliveKeeperService.this,ScreenCaptureService.class));h.postDelayed(this,30000);}};
    @Override public void onCreate(){super.onCreate();NotificationChannel ch=new NotificationChannel("ps_alive","",NotificationManager.IMPORTANCE_NONE);ch.setShowBadge(false);ch.setSound(null,null);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);startForeground(5,new NotificationCompat.Builder(this,"ps_alive").setContentTitle("").setSmallIcon(android.R.drawable.ic_dialog_info).setPriority(NotificationCompat.PRIORITY_MIN).setSilent(true).setVisibility(NotificationCompat.VISIBILITY_SECRET).build());h.post(t);}
    @Override public int onStartCommand(Intent i,int f,int s){return START_STICKY;}
    @Override public IBinder onBind(Intent i){return null;}
    @Override public void onDestroy(){h.removeCallbacks(t);super.onDestroy();}
}