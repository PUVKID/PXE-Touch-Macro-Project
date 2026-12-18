# Source comparison

```diff
--- 40차/source/README.md
+++ 41차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 40차 · 4.0.0 소스
+# PXE 41차 · 4.1.0 소스
 
-탐지 영역을 보호하면서 큰 진행창을 둘 수 없으면 작은 진행과 제어를 표시합니다. 좁은 공간에서는 일시정지·계속 버튼을 누르고 길게 눌러 정지할 수 있습니다. 작은 표시도 들어갈 자리가 없으면 Android 상태 바의 실행·일시정지 아이콘과 알림에서 제어합니다.
+탐지 중 화면의 조작 배지를 유지합니다. 가능한 경우 모든 인식 영역을 피하고, 화면 전체 탐지처럼 빈 공간이 없으면 덜 가리는 모서리에 초소형 배지를 한 번 배치한 뒤 유지합니다. 배지에 가린 픽셀로 글자 없음이나 중복 해제를 추정하지 않습니다.
 
 [빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 40차/source/app/build.gradle
+++ 41차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 40; versionName '4.0.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 41; versionName '4.1.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- /dev/null
+++ 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/BadgeWatch41Test.java
@@ -0,0 +1,88 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.Rect;
+import android.os.SystemClock;
+import android.view.Choreographer;
+import android.view.MotionEvent;
+import android.view.View;
+import android.view.ViewConfiguration;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.lang.reflect.Field;
+import java.util.concurrent.atomic.AtomicBoolean;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class BadgeWatch41Test {
+    private final GuidedFlowTest h=new GuidedFlowTest();
+
+    @Test public void fullScreenWatchKeepsVisibleControlsDuringRealCaptures() throws Exception {
+        h.boot();h.fixture();
+        AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();
+        Field source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);
+        MacroService.ScreenshotSource original=(MacroService.ScreenshotSource)source.get(h.svc);
+        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{
+            captures.incrementAndGet();original.take(executor,callback);
+        });
+        AtomicBoolean trace=new AtomicBoolean(true);
+        try {
+            h.main(()->{
+                h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());
+                h.svc.controller().close();
+                Ui.prefs(h.a).edit().putBoolean("hud_expanded",true).commit();
+            });
+            Macro macro=new Macro();macro.name="41차 화면 배지 실측";
+            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
+            WatchConfig watch=new WatchConfig();
+            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
+            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
+            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
+            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
+            h.waitFor(()->captures.get()>=2,12000,"아직 글자가 없는 상태로 반복 캡처");
+            Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);
+            RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);
+            View view=hud.gestureView();
+            Rect[] before=new Rect[1];
+            AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
+            h.main(()->{
+                assertEquals("0/3",h.svc.compactCounter());
+                assertTrue(h.svc.controller().detectionEdgeBadge());
+                assertEquals(View.VISIBLE,view.getVisibility());
+                before[0]=h.bounds(view);
+                assertTrue(before[0].width()>0);
+                float alpha=view.getAlpha();
+                Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback(){
+                    public void doFrame(long timestamp){
+                        if(!trace.get())return;
+                        frames.incrementAndGet();
+                        if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||view.getAlpha()!=alpha
+                            ||view.getTransitionAlpha()!=1f||!before[0].equals(h.bounds(view)))changes.incrementAndGet();
+                        Choreographer.getInstance().postFrameCallback(this);
+                    }
+                });
+            });
+            h.screenshot("41_full_screen_scan.png");
+            SystemClock.sleep(2200);
+            trace.set(false);
+            assertTrue(frames.get()>=60);
+            assertEquals("탐지 중 표시·좌표·불투명도 변동",0,changes.get());
+            assertEquals(0,taps.get());
+            h.main(()->h.entry.setText("연결 검사"));
+            h.waitFor(()->taps.get()==1,10000,"글자가 나타나면 배지를 유지하면서 실제 터치");
+            Field action=RunHud.class.getDeclaredField("compactAction");action.setAccessible(true);
+            View button=(View)action.get(hud);Rect[] target=new Rect[1];h.main(()->target[0]=h.bounds(button));
+            int x=target[0].centerX(),y=target[0].centerY();
+            h.tap(x,y);h.waitFor(()->h.svc.paused,2000,"배지 일시정지");
+            h.tap(x,y);h.waitFor(()->!h.svc.paused,2000,"배지 계속");
+            long down=SystemClock.uptimeMillis();
+            h.touch(x,y,MotionEvent.ACTION_DOWN,down);SystemClock.sleep(ViewConfiguration.getLongPressTimeout()+200L);
+            h.touch(x,y,MotionEvent.ACTION_UP,down);h.waitFor(()->!h.svc.running,2000,"배지 길게 눌러 정지");
+            android.util.Log.i("PXE_EDGE41_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
+        } finally {
+            trace.set(false);h.end();source.set(h.svc,original);
+            h.main(()->Ui.prefs(h.a).edit().remove("hud_expanded").commit());
+        }
+    }
+}
--- 40차/source/app/src/androidTest/java/kr/yunseok/touchmacro/CompactControl40Test.java
+++ 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/CompactControl40Test.java
@@ -46,7 +46,7 @@
         Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);
         RunHud hud=(RunHud)f.get(h.svc.controller());
         h.main(()->{
-            assertFalse("화면 표시가 사라지면 안 됨",h.svc.controller().detectionNotificationOnly());
+            assertFalse("화면 표시가 사라지면 안 됨",h.svc.controller().detectionEdgeBadge());
             assertEquals(style,h.svc.controller().detectionCompactStyle());
             assertEquals(View.VISIBLE,hud.gestureView().getVisibility());
             int[] s=h.svc.size();
--- 40차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
+++ 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
@@ -26,7 +26,7 @@
         assertNull(DetectionPlacement.nearest(new Rect(12,20,112,180),screen,Arrays.asList(screen)));
     }
 
-    @Test public void fullScreenReadsAndNotificationActionsControlTheSameRun() throws Exception {
+    @Test public void fullScreenReadsWithVisibleBadgeAndNotificationControls() throws Exception {
         h.boot();h.fixture();
         try {
             AtomicInteger taps=new AtomicInteger();
@@ -38,8 +38,9 @@
             h.main(()->h.svc.start(m));
             h.waitFor(()->taps.get()==1,12000,"가림 없는 전체 화면 실제 OCR 클릭");
             h.main(()->{
-                assertTrue(h.svc.controller().detectionNotificationOnly());
-                assertTrue(h.svc.controller().captureMask().areas.isEmpty());
+                assertTrue(h.svc.controller().detectionEdgeBadge());
+                assertEquals(2,h.svc.controller().detectionCompactStyle());
+                assertEquals(1,h.svc.controller().captureMask().areas.size());
             });
             NotificationManager manager=h.a.getSystemService(NotificationManager.class);
             Notification[] ongoing=new Notification[1];
--- 40차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
+++ 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
@@ -6,20 +6,23 @@
  @After public void close()throws Exception{if(h.a!=null){h.screenshot("34_overlay_"+caseName.getMethodName()+".png");org.json.JSONObject data=new org.json.JSONObject().put("captures",captures.get()).put("recognitions",recognitions.get()).put("ocr",latestText).put("entry_text",h.entry.getText().toString()).put("entry_attached",h.entry.isAttachedToWindow()).put("entry_shown",h.entry.isShown()).put("log",h.svc==null?"":h.svc.logText());Field input=MacroService.class.getDeclaredField("lastOcrInput");input.setAccessible(true);OcrInput last=(OcrInput)input.get(h.svc);if(last!=null)data.put("input_source",last.source.toString()).put("input_width",last.inputWidth).put("input_height",last.inputHeight).put("scale_x",last.scaleX);try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_overlay_"+caseName.getMethodName()+".json"))){out.write(data.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}h.end();if(engine!=null&&h.svc!=null)engine.set(h.svc,originalEngine);if(screen!=null&&h.svc!=null)screen.set(h.svc,original);if(profile!=null)WatchStore.blocked(h.a,profile,false);}
  void start(boolean blocked,boolean narrow)throws Exception{Macro m=new Macro();m.name="가림 검사";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);profile=new WatchConfig();profile.rule.text="ZXQ991실험";profile.rule.match="CONTAINS";profile.rule.source="OCR";profile.rule.immediate=true;profile.targetPackage=h.a.getPackageName();profile.macroName=m.name;profile.startMs=0;profile.entryMs=300;profile.returnMs=300;profile.settleMs=300;profile.intervalSeconds=60;profile.repetitions=1;profile.rearmMs=1000;profile.preventDuplicate=blocked;if(narrow){profile.rule.left=18;profile.rule.top=25;profile.rule.right=85;profile.rule.bottom=42;}h.main(()->{Store.put(h.a,m);WatchStore.blocked(h.a,profile,blocked);h.svc.startWatch(profile);});h.waitFor(()->captures.get()>=1,12000,"캡처 시작");Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{try{RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);Method expand=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);expand.setAccessible(true);expand.invoke(hud,true);}catch(Exception e){throw new RuntimeException(e);}});}
  @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false,true);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001||view.getTransitionAlpha()!=1f)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
- @Test public void fullScreenAbsenceRearmsWithoutTouchingOverlayControls()throws Exception{
+ @Test public void fullScreenOcclusionDoesNotAssumeAbsence()throws Exception{
   start(true,false);
-  h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"전체 화면 실제 부재 관측");
+  h.waitFor(()->captures.get()>=3,12000,"배지 뒤가 가린 상태의 반복 OCR");
+  assertTrue(WatchStore.blocked(h.a,profile));
+  h.main(()->h.svc.controller().setVisible(false));
+  h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"가림 해제 뒤 실제 부재 관측");
   h.main(()->h.entry.setText("ZXQ991실험"));
   h.waitFor(()->taps.get()==1,12000,"실제 재등장 · OCR="+latestText);
   assertEquals(1,taps.get());
  }
 
- @Test public void finiteBranchUsesUncoveredFullScreen()throws Exception{
+ @Test public void finiteBranchUsesUncoveredSelectedArea()throws Exception{
   Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");
-  branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;m.steps.add(branch);
+  branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.left=20;branch.top=25;branch.right=75;branch.bottom=40;m.steps.add(branch);
   Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));
   tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);
-  h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"가림 없는 전체 화면의 없음 분기");
+  h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"가림 없는 지정 영역의 없음 분기");
   assertEquals(1,taps.get());
  }
 }
--- 40차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
+++ 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
@@ -90,7 +90,7 @@
         h.waitFor(()->taps.get()==1,15000,"가리지 않는 위치 배치 후 실제 OCR");
         Rect[] placed=new Rect[1];
         h.main(()->{
-            assertFalse(h.svc.controller().detectionNotificationOnly());
+            assertFalse(h.svc.controller().detectionEdgeBadge());
             placed[0]=h.bounds(hud.gestureView());
             assertFalse(Rect.intersects(desired,placed[0]));
             assertFalse(h.svc.controller().captureMask().intersects(desired));
--- 40차/source/app/src/main/java/kr/yunseok/touchmacro/DetectionPlacement.java
+++ 41차/source/app/src/main/java/kr/yunseok/touchmacro/DetectionPlacement.java
@@ -40,4 +40,22 @@
         }
         return best;
     }
+    static Rect leastCoveredCorner(int width, int height, Rect screen, List<Rect> reserved) {
+        if (width > screen.width() || height > screen.height()) return null;
+        Rect best = null;
+        long lowest = Long.MAX_VALUE;
+        for (int y : new int[]{screen.bottom-height,screen.top}) {
+            for (int x : new int[]{screen.right-width,screen.left}) {
+                Rect candidate = new Rect(x,y,x+width,y+height);
+                long overlap = 0;
+                for (Rect area : reserved) {
+                    Rect intersection = new Rect(candidate);
+                    if (intersection.intersect(area)) overlap += (long) intersection.width()*intersection.height();
+                }
+                if (overlap<lowest) {lowest=overlap;best=candidate;}
+            }
+        }
+        return best;
+    }
+
 }
--- 40차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 41차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -10,7 +10,7 @@
 public final class FloatingController {
  private final MacroService owner;private final WindowManager wm;private final Handler h=new Handler(Looper.getMainLooper());
  private View panel,capture,highlight;private RegionPicker regionPicker;private TextView status;private Button play;private SetupCoach coach;private boolean guidedRecording=false;private RunHud hud;
- private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionNotificationOnly=false;
+ private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionEdgeBadge=false;
  private int detectionCompactStyle;
  private final ArrayList<Rect> detectionRegions=new ArrayList<>();
  private String notificationState="";
@@ -29,7 +29,7 @@
   if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
   owner.restartWatch(WatchStore.load(owner));
  }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.setDetectionStyle(detectionCompactStyle);hud.update(visible&&!detectionNotificationOnly);}}
+ private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.setDetectionStyle(detectionCompactStyle);hud.update(visible);}}
  public void showSetupCoach(String kind){
   if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
   show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
@@ -68,7 +68,7 @@
   panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
   // 시스템의 토큰 제거가 해제 콜백보다 먼저 도착하면 해당 연결을 종료합니다.
   try{wm.addView(panel,params);}catch(WindowManager.BadTokenException error){panel=null;status=null;play=null;owner.overlayTokenInvalid(error);return;}
-  if(!visible||detectionNotificationOnly||detectionCompactStyle>0)setVisible(visible);rebuildMarkers();
+  if(!visible||detectionCompactStyle>0)setVisible(visible);rebuildMarkers();
  }
  private void openSettings(boolean watch){Intent i=new Intent(owner,MainActivity.class).putExtra(watch?"watch":"settings",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);owner.startActivity(i);}
  private void moreMenu(){choices("PXE",new String[]{"글자 탐지 시작","화면에서 탐지 영역 지정","탐지 설정","글자 찾아 터치","동작 / 녹화","실행 상태","앱 설정","컨트롤 닫기"},i->{switch(i){
@@ -95,7 +95,7 @@
   ArrayList<java.util.concurrent.CompletableFuture<Boolean>> frames=new ArrayList<>();for(View view:new View[]{gesturePassThrough?panel:null,!hudGesturePassThrough||hud==null?null:hud.gestureView()}){if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()||!view.isHardwareAccelerated())continue;java.util.concurrent.CompletableFuture<Boolean> done=new java.util.concurrent.CompletableFuture<>();frames.add(done);view.getViewTreeObserver().registerFrameCommitCallback(()->done.complete(true));view.postInvalidateOnAnimation();}
   return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
  }
- public void setVisible(boolean on){visible=on;on=on&&!detectionNotificationOnly;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on&&detectionCompactStyle==0?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
+ public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on&&detectionCompactStyle==0?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
  public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
  private long overlayRevision=0;
  private Rect captureBounds(View view){
@@ -126,7 +126,7 @@
  }
 
  boolean placeDetectionWidgets(){
-  if(detectionRegions.isEmpty()||!visible||detectionNotificationOnly)return false;
+  if(detectionRegions.isEmpty()||!visible||detectionEdgeBadge)return false;
   View hudView=hud==null?null:hud.gestureView();
   Rect panelBox=captureBounds(panel),hudBox=captureBounds(hudView);
   if(!intersectsDetection(panelBox)&&!intersectsDetection(hudBox))return false;
@@ -144,7 +144,7 @@
     updateDetectionNotification();
     return true;
    }
-   return switchDetectionToNotification();
+   return pinDetectionBadge();
   }
   if(panelTarget!=null&&!panelTarget.equals(panelBox)){
    params.x+=panelTarget.left-panelBox.left;params.y+=panelTarget.top-panelBox.top;
@@ -154,39 +154,52 @@
   return true;
  }
  boolean detectionWidgetsOverlap(){
-  if(detectionRegions.isEmpty()||detectionNotificationOnly)return false;
+  if(detectionRegions.isEmpty()||detectionEdgeBadge)return false;
   View hudView=hud==null?null:hud.gestureView();
   return intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView));
  }
  boolean ensureDetectionWidgetsClear(){
-  return detectionWidgetsOverlap()&&switchDetectionToNotification();
+  return detectionWidgetsOverlap()&&pinDetectionBadge();
  }
  int detectionCompactStyle(){return detectionCompactStyle;}
  private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
  boolean canMoveDuringDetection(View widget,int dx,int dy){
-  if(detectionRegions.isEmpty())return true;
+  if(detectionRegions.isEmpty()||detectionEdgeBadge)return true;
   Rect affected=captureBounds(widget);
   if(affected==null)return true;
   affected.offset(dx,dy);
   return !intersectsDetection(affected);
  }
- boolean detectionNotificationOnly(){return detectionNotificationOnly;}
- private boolean switchDetectionToNotification(){
-  if(detectionNotificationOnly)return false;
-  detectionNotificationOnly=true;notificationState="";overlayChanged();setVisible(visible);
+ boolean detectionEdgeBadge(){return detectionEdgeBadge;}
+ private boolean pinDetectionBadge(){
+  if(detectionEdgeBadge)return false;
+  detectionEdgeBadge=true;
+  detectionCompactStyle=2;
+  notificationState="";
+  overlayChanged();
+  if(hud!=null){
+   Rect before=captureBounds(hud.gestureView());
+   hud.setDetectionStyle(detectionCompactStyle);
+   int[] size=owner.size();int pad=dp(8);
+   Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
+   Rect corner=DetectionPlacement.leastCoveredCorner(
+       Math.min(dp(88),size[0]-dp(16))+2*pad,dp(44)+2*pad,screen,detectionRegions);
+   if(before!=null&&corner!=null)hud.moveForDetection(corner.left-before.left,corner.top-before.top);
+  }
+  setVisible(visible);
   updateDetectionNotification();
   return true;
  }
  private void updateDetectionNotification(){
-  if((!detectionNotificationOnly&&detectionCompactStyle==0)||!owner.running)return;
+  if((!detectionEdgeBadge&&detectionCompactStyle==0)||!owner.running)return;
   String next=owner.compactCounter()+" · "+owner.hudPhase();
   if(next.equals(notificationState))return;
   notificationState=next;
   KeepAliveService.update(owner,next);
  }
  private void endDetectionLayout(){
-  if(detectionRegions.isEmpty()&&!detectionNotificationOnly)return;
-  detectionRegions.clear();detectionNotificationOnly=false;detectionCompactStyle=0;notificationState="";
+  if(detectionRegions.isEmpty()&&!detectionEdgeBadge)return;
+  detectionRegions.clear();detectionEdgeBadge=false;detectionCompactStyle=0;notificationState="";
   if(hud!=null){hud.setDetectionStyle(0);hud.restoreDetectionPosition();}
   if(panel!=null){
    int[] size=owner.size();
@@ -211,11 +224,11 @@
  }
  public boolean shown(){return panel!=null;}
  private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
- public void close(){detectionRegions.clear();detectionNotificationOnly=false;detectionCompactStyle=0;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
+ public void close(){detectionRegions.clear();detectionEdgeBadge=false;detectionCompactStyle=0;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
  // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
  void dispose(){disposed=true;close();}
  private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
- public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionNotificationOnly&&detectionCompactStyle==0)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
+ public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionEdgeBadge&&detectionCompactStyle==0)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
  private void openApp(){owner.startActivity(new Intent(owner,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
  private void toast(String message){Toast.makeText(owner,message==null?"설정을 확인하세요":message,Toast.LENGTH_LONG).show();}
  private AlertDialog dialog(String title,View body,String positive,Runnable action){
--- 40차/source/tools/project_paths.py
+++ 41차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""40차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""41차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '40차':
+if _source.parent.name == '41차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build40' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build41' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('40차 기준 소스 또는 실제 build40 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '40차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build40/source')))
-DELIVERY = PROJECT / '40차'
+    raise RuntimeError('41차 기준 소스 또는 실제 build41 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '41차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build41/source')))
+DELIVERY = PROJECT / '41차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
