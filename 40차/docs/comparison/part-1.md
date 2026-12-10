# Source comparison

```diff
--- 39차/source/README.md
+++ 40차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 39차 · 3.9.0 소스
+# PXE 40차 · 4.0.0 소스
 
-실행 전에 글자 인식에 쓰는 모든 설정 영역을 피해서 진행창과 단축창을 배치합니다. 두 창이 들어갈 공간이 부족하면 같은 실행이 끝날 때까지 Android 알림에서 진행 상태와 제어를 제공합니다.
+탐지 영역을 보호하면서 큰 진행창을 둘 수 없으면 작은 진행과 제어를 표시합니다. 좁은 공간에서는 일시정지·계속 버튼을 누르고 길게 눌러 정지할 수 있습니다. 작은 표시도 들어갈 자리가 없으면 Android 상태 바의 실행·일시정지 아이콘과 알림에서 제어합니다.
 
 [빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 39차/source/app/build.gradle
+++ 40차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 39; versionName '3.9.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 40; versionName '4.0.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- /dev/null
+++ 40차/source/app/src/androidTest/java/kr/yunseok/touchmacro/CompactControl40Test.java
@@ -0,0 +1,89 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.Rect;
+import android.os.SystemClock;
+import android.view.MotionEvent;
+import android.view.View;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.lang.reflect.Field;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class CompactControl40Test {
+    private final GuidedFlowTest h=new GuidedFlowTest();
+
+    @Before public void boot() throws Exception {
+        h.boot();h.fixture();
+        h.main(()->{
+            h.svc.controller().close();
+            Ui.prefs(h.a).edit().putBoolean("hud_expanded",true).commit();
+        });
+    }
+
+    @After public void close(){
+        h.end();
+        h.main(()->Ui.prefs(h.a).edit().remove("hud_expanded").commit());
+    }
+
+    private View fieldView(RunHud hud,String name) throws Exception {
+        Field f=RunHud.class.getDeclaredField(name);f.setAccessible(true);
+        return (View)f.get(hud);
+    }
+
+    private RunHud startInNarrowSpace(double right,int style) throws Exception {
+        AtomicInteger taps=new AtomicInteger();
+        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
+        Macro macro=new Macro();macro.startDelay=0;macro.rounds=3;
+        Step text=new Step("TEXT_TAP");text.text="안내 대상";text.source="OCR";
+        text.right=right;text.immediate=true;text.waitForever=true;text.after=0;
+        macro.steps.add(text);
+        Step wait=new Step("WAIT");wait.duration=60000;macro.steps.add(wait);
+        h.main(()->h.svc.start(macro));
+        h.waitFor(()->taps.get()==1,12000,"영역 클릭 후 작은 표시 확인");
+        Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);
+        RunHud hud=(RunHud)f.get(h.svc.controller());
+        h.main(()->{
+            assertFalse("화면 표시가 사라지면 안 됨",h.svc.controller().detectionNotificationOnly());
+            assertEquals(style,h.svc.controller().detectionCompactStyle());
+            assertEquals(View.VISIBLE,hud.gestureView().getVisibility());
+            int[] s=h.svc.size();
+            assertFalse("작은 제어창도 OCR 영역에 겹치지 않음",h.svc.controller().captureMask().intersects(OcrInput.region(text,s[0],s[1])));
+        });
+        assertEquals(1,taps.get());
+        return hud;
+    }
+
+    private Rect bounds(View view){
+        Rect[] r=new Rect[1];h.main(()->r[0]=h.bounds(view));return r[0];
+    }
+
+    @Test public void shortStripShowsCountAndSeparatePauseResumeStopActions() throws Exception {
+        RunHud hud=startInNarrowSpace(59,1);
+        Rect action=bounds(fieldView(hud,"compactAction")),stop=bounds(fieldView(hud,"compactStop"));
+        h.screenshot("40_compact_controls.png");
+        h.tap(action.centerX(),action.centerY());
+        h.waitFor(()->h.svc.paused,2500,"작은 표시 일시정지");
+        h.tap(action.centerX(),action.centerY());
+        h.waitFor(()->!h.svc.paused,2500,"작은 표시 계속");
+        h.tap(stop.centerX(),stop.centerY());
+        h.waitFor(()->!h.svc.running,2500,"작은 표시 정지");
+    }
+
+    @Test public void tinyStripStillShowsCountAndUsesLongPressForStop() throws Exception {
+        RunHud hud=startInNarrowSpace(73,2);
+        Rect action=bounds(fieldView(hud,"compactAction"));
+        h.screenshot("40_tiny_controls.png");
+        h.tap(action.centerX(),action.centerY());
+        h.waitFor(()->h.svc.paused,2500,"초소형 표시 일시정지");
+        h.tap(action.centerX(),action.centerY());
+        h.waitFor(()->!h.svc.paused,2500,"초소형 표시 계속");
+        long down=SystemClock.uptimeMillis();
+        h.touch(action.centerX(),action.centerY(),MotionEvent.ACTION_DOWN,down);
+        SystemClock.sleep(android.view.ViewConfiguration.getLongPressTimeout()+200L);
+        h.touch(action.centerX(),action.centerY(),MotionEvent.ACTION_UP,down);
+        h.waitFor(()->!h.svc.running,2500,"초소형 표시 길게 눌러 정지");
+    }
+}
--- 39차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
+++ 40차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
@@ -48,11 +48,17 @@
                     if(entry.getId()==20&&entry.getNotification().actions!=null){ongoing[0]=entry.getNotification();return true;}
                 return false;
             },4000,"실행 알림");
+            assertEquals(R.drawable.pxe_control_play,ongoing[0].getSmallIcon().getResId());
             Notification.Action pause=ongoing[0].actions[0],stop=ongoing[0].actions[1];
             assertEquals("일시정지 / 계속",pause.title.toString());
             assertEquals("정지",stop.title.toString());
             pause.actionIntent.send();
             h.waitFor(()->h.svc.paused,2500,"알림 일시정지");
+            h.waitFor(()->{
+                for(android.service.notification.StatusBarNotification n:manager.getActiveNotifications())
+                    if(n.getId()==20&&n.getNotification().getSmallIcon().getResId()==R.drawable.pxe_control_pause)return true;
+                return false;
+            },2500,"상태 바 일시정지 아이콘");
             pause.actionIntent.send();
             h.waitFor(()->!h.svc.paused,2500,"알림 계속");
             stop.actionIntent.send();
--- 39차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 40차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -11,6 +11,7 @@
  private final MacroService owner;private final WindowManager wm;private final Handler h=new Handler(Looper.getMainLooper());
  private View panel,capture,highlight;private RegionPicker regionPicker;private TextView status;private Button play;private SetupCoach coach;private boolean guidedRecording=false;private RunHud hud;
  private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionNotificationOnly=false;
+ private int detectionCompactStyle;
  private final ArrayList<Rect> detectionRegions=new ArrayList<>();
  private String notificationState="";
  public boolean recording=false;private boolean once=false;private int replace=-1;private long session=0;private boolean collapsed=true, visible=true,disposed=false,gesturePassThrough=false,hudGesturePassThrough=false;private long lastReplayEnd=0;private int lastRecorded=-1;
@@ -28,7 +29,7 @@
   if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
   owner.restartWatch(WatchStore.load(owner));
  }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible&&!detectionNotificationOnly);}}
+ private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.setDetectionStyle(detectionCompactStyle);hud.update(visible&&!detectionNotificationOnly);}}
  public void showSetupCoach(String kind){
   if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
   show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
@@ -67,7 +68,7 @@
   panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
   // 시스템의 토큰 제거가 해제 콜백보다 먼저 도착하면 해당 연결을 종료합니다.
   try{wm.addView(panel,params);}catch(WindowManager.BadTokenException error){panel=null;status=null;play=null;owner.overlayTokenInvalid(error);return;}
-  if(!visible||detectionNotificationOnly)setVisible(visible);rebuildMarkers();
+  if(!visible||detectionNotificationOnly||detectionCompactStyle>0)setVisible(visible);rebuildMarkers();
  }
  private void openSettings(boolean watch){Intent i=new Intent(owner,MainActivity.class).putExtra(watch?"watch":"settings",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);owner.startActivity(i);}
  private void moreMenu(){choices("PXE",new String[]{"글자 탐지 시작","화면에서 탐지 영역 지정","탐지 설정","글자 찾아 터치","동작 / 녹화","실행 상태","앱 설정","컨트롤 닫기"},i->{switch(i){
@@ -94,7 +95,7 @@
   ArrayList<java.util.concurrent.CompletableFuture<Boolean>> frames=new ArrayList<>();for(View view:new View[]{gesturePassThrough?panel:null,!hudGesturePassThrough||hud==null?null:hud.gestureView()}){if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()||!view.isHardwareAccelerated())continue;java.util.concurrent.CompletableFuture<Boolean> done=new java.util.concurrent.CompletableFuture<>();frames.add(done);view.getViewTreeObserver().registerFrameCommitCallback(()->done.complete(true));view.postInvalidateOnAnimation();}
   return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
  }
- public void setVisible(boolean on){visible=on;on=on&&!detectionNotificationOnly;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
+ public void setVisible(boolean on){visible=on;on=on&&!detectionNotificationOnly;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on&&detectionCompactStyle==0?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
  public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
  private long overlayRevision=0;
  private Rect captureBounds(View view){
@@ -136,6 +137,13 @@
   if(panelTarget!=null)occupied.add(panelTarget);
   Rect hudTarget=hudBox==null?null:DetectionPlacement.nearest(hudBox,screen,occupied);
   if(panelBox!=null&&panelTarget==null||hudBox!=null&&hudTarget==null){
+   if(hudView!=null&&detectionCompactStyle<2){
+    detectionCompactStyle++;
+    hud.setDetectionStyle(detectionCompactStyle);
+    setVisible(visible);
+    updateDetectionNotification();
+    return true;
+   }
    return switchDetectionToNotification();
   }
   if(panelTarget!=null&&!panelTarget.equals(panelBox)){
@@ -145,12 +153,15 @@
   if(hudTarget!=null&&!hudTarget.equals(hudBox))hud.moveForDetection(hudTarget.left-hudBox.left,hudTarget.top-hudBox.top);
   return true;
  }
- boolean ensureDetectionWidgetsClear(){
+ boolean detectionWidgetsOverlap(){
   if(detectionRegions.isEmpty()||detectionNotificationOnly)return false;
   View hudView=hud==null?null:hud.gestureView();
-  if(intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView)))return switchDetectionToNotification();
-  return false;
- }
+  return intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView));
+ }
+ boolean ensureDetectionWidgetsClear(){
+  return detectionWidgetsOverlap()&&switchDetectionToNotification();
+ }
+ int detectionCompactStyle(){return detectionCompactStyle;}
  private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
  boolean canMoveDuringDetection(View widget,int dx,int dy){
   if(detectionRegions.isEmpty())return true;
@@ -167,7 +178,7 @@
   return true;
  }
  private void updateDetectionNotification(){
-  if(!detectionNotificationOnly||!owner.running)return;
+  if((!detectionNotificationOnly&&detectionCompactStyle==0)||!owner.running)return;
   String next=owner.compactCounter()+" · "+owner.hudPhase();
   if(next.equals(notificationState))return;
   notificationState=next;
@@ -175,8 +186,8 @@
  }
  private void endDetectionLayout(){
   if(detectionRegions.isEmpty()&&!detectionNotificationOnly)return;
-  detectionRegions.clear();detectionNotificationOnly=false;notificationState="";
-  if(hud!=null)hud.restoreDetectionPosition();
+  detectionRegions.clear();detectionNotificationOnly=false;detectionCompactStyle=0;notificationState="";
+  if(hud!=null){hud.setDetectionStyle(0);hud.restoreDetectionPosition();}
   if(panel!=null){
    int[] size=owner.size();
    params.x=Math.max(0,Math.min(size[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));
@@ -200,11 +211,11 @@
  }
  public boolean shown(){return panel!=null;}
  private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
- public void close(){detectionRegions.clear();detectionNotificationOnly=false;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
+ public void close(){detectionRegions.clear();detectionNotificationOnly=false;detectionCompactStyle=0;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
  // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
  void dispose(){disposed=true;close();}
  private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
- public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionNotificationOnly)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
+ public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionNotificationOnly&&detectionCompactStyle==0)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
  private void openApp(){owner.startActivity(new Intent(owner,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
  private void toast(String message){Toast.makeText(owner,message==null?"설정을 확인하세요":message,Toast.LENGTH_LONG).show();}
  private AlertDialog dialog(String title,View body,String positive,Runnable action){
--- 39차/source/app/src/main/java/kr/yunseok/touchmacro/KeepAliveService.java
+++ 40차/source/app/src/main/java/kr/yunseok/touchmacro/KeepAliveService.java
@@ -11,7 +11,9 @@
   PendingIntent stop=PendingIntent.getBroadcast(c,21,new Intent(c,StopReceiver.class).setAction("STOP"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   PendingIntent close=PendingIntent.getBroadcast(c,22,new Intent(c,StopReceiver.class).setAction("CLOSE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   PendingIntent pause=PendingIntent.getBroadcast(c,23,new Intent(c,StopReceiver.class).setAction("PAUSE_TOGGLE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
-  return new Notification.Builder(c,"nex_control").setSmallIcon(R.drawable.ic_stat_nex).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"일시정지 / 계속",pause).build()).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
+  MacroService macro=MacroService.get();
+  int icon=macro!=null&&macro.running?(macro.paused?R.drawable.pxe_control_pause:R.drawable.pxe_control_play):R.drawable.ic_stat_nex;
+  return new Notification.Builder(c,"nex_control").setSmallIcon(icon).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"일시정지 / 계속",pause).build()).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
  }
  public static void show(Context c){if(requested)return;requested=true;try{c.startForegroundService(new Intent(c,KeepAliveService.class));}catch(RuntimeException e){requested=false;throw e;}}
  public static void update(Context c,String s){((NotificationManager)c.getSystemService(NOTIFICATION_SERVICE)).notify(ID,note(c,s));}
--- 39차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 40차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -840,7 +840,13 @@
         onUi(()->{controller.setDetectionRegions(scopes);return true;},token);
         if(scopes.isEmpty())return;
         gestureFrames(token);
-        if(onUi(()->controller.placeDetectionWidgets(),token))gestureFrames(token);
+        settleDetectionWidgets(token);
+    }
+    private void settleDetectionWidgets(long token)throws Exception{
+        for(int i=0;i<4;i++){
+            if(!onUi(()->controller.placeDetectionWidgets(),token))break;
+            gestureFrames(token);
+        }
         if(onUi(()->controller.ensureDetectionWidgetsClear(),token))gestureFrames(token);
     }
     private Bitmap screenshot(long token)throws Exception{
@@ -881,7 +887,7 @@
             // 150ms의 화면 안정화와 응답 기준 최소 간격은 모두 유지합니다.
             sleep(150,token);
             long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
-            if(onUi(()->controller.ensureDetectionWidgetsClear(),token))gestureFrames(token);
+            if(onUi(()->controller.detectionWidgetsOverlap(),token))settleDetectionWidgets(token);
             OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
             CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
             ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
--- 39차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 40차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -12,10 +12,11 @@
     private LinearLayout view,details,shortcuts;
     private ScrollView detailScroll;
     private TextView indicator,counter,phase,reader,previous,next,cycle,total;
-    private ImageButton expand;
+    private ImageButton expand, compactAction, compactStop;
     private Button target;
     private WindowManager.LayoutParams params;
     private boolean expanded,gesturePassThrough;
+    private int detectionStyle;
     private boolean darkTheme;
     private String shortcutState="",watchState="",wordState="",activeState="";
     private int screenWidth,screenHeight;
@@ -33,6 +34,15 @@
         header.addView(indicator,new LinearLayout.LayoutParams(dp(22),-1));drag(indicator);
         counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
         expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(36),-1));expand.setOnClickListener(v->setExpanded(!expanded));
+        compactAction=icon(c,R.drawable.pxe_control_pause,"일시정지");
+        compactAction.setPadding(dp(11),dp(11),dp(11),dp(11));
+        compactAction.setOnClickListener(v->{if(owner.running)owner.togglePause();});
+        compactAction.setOnLongClickListener(v->{owner.stop();return true;});
+        header.addView(compactAction,new LinearLayout.LayoutParams(dp(40),-1));
+        compactStop=icon(c,R.drawable.pxe_control_stop,"정지");
+        compactStop.setPadding(dp(11),dp(11),dp(11),dp(11));
+        compactStop.setOnClickListener(v->owner.stop());
+        header.addView(compactStop,new LinearLayout.LayoutParams(dp(40),-1));
         // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
         detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
         detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
@@ -72,9 +82,30 @@
         row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
         return value;
     }
-    private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
+    private int width(){
+        int preferred=detectionStyle==2?88:detectionStyle==1?144:expanded?280:104;
+        return Math.min(dp(preferred),owner.size()[0]-dp(16));
+    }
+    void setDetectionStyle(int style){
+        if(detectionStyle==style)return;
+        detectionStyle=style;
+        if(view==null)return;
+        owner.controller().overlayChanged();
+        applyExpanded();
+        params.width=width();clamp();
+        if(view.isAttachedToWindow())wm.updateViewLayout(view,params);
+    }
     private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
-    private void applyExpanded(){detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);expand.setRotation(expanded?270:90);expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");}
+    private void applyExpanded(){
+        boolean compact=detectionStyle>0;
+        detailScroll.setVisibility(expanded&&!compact?View.VISIBLE:View.GONE);
+        expand.setVisibility(compact?View.GONE:View.VISIBLE);
+        compactAction.setVisibility(compact?View.VISIBLE:View.GONE);
+        compactStop.setVisibility(detectionStyle==1?View.VISIBLE:View.GONE);
+        indicator.setVisibility(detectionStyle==2?View.GONE:View.VISIBLE);
+        expand.setRotation(expanded?270:90);
+        expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");
+    }
     private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
     private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
     // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
@@ -129,7 +160,15 @@
         if(view==null)return;
         fitScreen();
         refreshState();
-        if(expanded){
+        if(detectionStyle>0){
+            String label=owner.paused?"계속 실행":"일시정지";
+            if(detectionStyle==2)label+=" · 길게 눌러 정지";
+            if(!TextUtils.equals(compactAction.getContentDescription(),label)){
+                compactAction.setContentDescription(label);
+                compactAction.setImageResource(owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);
+            }
+        }
+        if(expanded&&detectionStyle==0){
             Ui.textIfChanged(phase,owner.hudPhase());
             Ui.textIfChanged(reader,owner.hudReader());
             Ui.textIfChanged(previous,owner.hudPrevious());
--- 39차/source/tools/project_paths.py
+++ 40차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""39차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""40차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '39차':
+if _source.parent.name == '40차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build39' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build40' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('39차 기준 소스 또는 실제 build39 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '39차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build39/source')))
-DELIVERY = PROJECT / '39차'
+    raise RuntimeError('40차 기준 소스 또는 실제 build40 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '40차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build40/source')))
+DELIVERY = PROJECT / '40차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
