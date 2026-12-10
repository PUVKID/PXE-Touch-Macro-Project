package kr.yunseok.touchmacro;
import android.app.*;
import android.content.*;
import android.os.IBinder;
public class KeepAliveService extends Service {
 private static final int ID=20;
 private static boolean requested;private static KeepAliveService active;private boolean foreground;
 public static Notification note(Context c,String status){
  NotificationManager nm=(NotificationManager)c.getSystemService(NOTIFICATION_SERVICE);nm.createNotificationChannel(new NotificationChannel("nex_control","PXE 화면 위 컨트롤",NotificationManager.IMPORTANCE_LOW));
  PendingIntent open=PendingIntent.getActivity(c,20,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent stop=PendingIntent.getBroadcast(c,21,new Intent(c,StopReceiver.class).setAction("STOP"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent close=PendingIntent.getBroadcast(c,22,new Intent(c,StopReceiver.class).setAction("CLOSE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent pause=PendingIntent.getBroadcast(c,23,new Intent(c,StopReceiver.class).setAction("PAUSE_TOGGLE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  MacroService macro=MacroService.get();
  int icon=macro!=null&&macro.running?(macro.paused?R.drawable.pxe_control_pause:R.drawable.pxe_control_play):R.drawable.ic_stat_nex;
  return new Notification.Builder(c,"nex_control").setSmallIcon(icon).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"일시정지 / 계속",pause).build()).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
 }
 public static void show(Context c){if(requested)return;requested=true;try{c.startForegroundService(new Intent(c,KeepAliveService.class));}catch(RuntimeException e){requested=false;throw e;}}
 public static void update(Context c,String s){((NotificationManager)c.getSystemService(NOTIFICATION_SERVICE)).notify(ID,note(c,s));}
 public static void close(Context c){requested=false;
  // 아직 onStartCommand가 오지 않은 foreground 시작 요청은 stopService로 취소하지 않는다.
  // 먼저 startForeground를 이행한 뒤 아래 onStartCommand에서 같은 startId를 종료한다.
  KeepAliveService service=active;if(service!=null&&service.foreground)service.stopSelf();
 }
 @Override public void onCreate(){super.onCreate();active=this;}
 @Override public int onStartCommand(Intent i,int flags,int startId){startForeground(ID,note(this,"준비 · 알림에서 정지할 수 있습니다"));foreground=true;if(!requested)stopSelfResult(startId);return START_NOT_STICKY;}
 @Override public IBinder onBind(Intent i){return null;}
 @Override public void onDestroy(){foreground=false;if(active==this)active=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}
