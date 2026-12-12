package kr.yunseok.touchmacro;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class StopReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        MacroService service = MacroService.get();
        if (service == null) {
            KeepAliveService.close(context);
            return;
        }
        if ("PAUSE_TOGGLE".equals(intent.getAction())) {
            service.togglePause();
            return;
        }
        service.stop();
        if ("CLOSE".equals(intent.getAction())) service.hideControls();
        if (service.controller().recording) service.controller().endRecording();
    }
}
