package com.parentshield.child.receivers;

import android.app.admin.DeviceAdminReceiver;
import android.content.Context;
import android.content.Intent;

/** Device Admin — Uninstall block, Remote Lock, Remote Wipe */
public class DeviceAdminReceiver extends DeviceAdminReceiver {
    @Override public void onEnabled(Context ctx, Intent i){}
    @Override public void onDisableRequested(Context ctx, Intent i){}
    @Override public void onDisabled(Context ctx, Intent i){
        // Admin disabled — restart karo
        ctx.startForegroundService(new Intent(ctx, com.parentshield.child.services.AliveKeeperService.class));
    }
}