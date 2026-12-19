# Source comparison

```diff
--- 47차/source/README.md
+++ 48차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 47차 · 4.7.0
+# PXE 48차 · 4.8.0
 
-39차 스크롤과 매크로 흐름에 45차 화면 캡처 준비 처리와 화면 위 조작부를 적용했습니다. 인식 영역 밖에 조작부를 둘 자리가 없으면 39차 방식대로 알림에서 조작할 수 있습니다.
+실행 중 PXE 단축 버튼과 화면 위 진행 수·상태·조작부를 표시합니다. 인식 영역 밖의 빈자리를 우선 사용하고, 전체 화면에 빈자리가 없으면 위젯이 덮는 부분을 OCR에서 제외합니다. UI와 대상 창의 일시적 지연은 복구를 기다리며, 캡처 응답 시간은 실제 요청을 보낸 뒤부터 계산합니다.
 
 [빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 47차/source/app/build.gradle
+++ 48차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 47; versionName '4.7.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 48; versionName '4.8.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
+++ 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
@@ -26,7 +26,7 @@
         assertNull(DetectionPlacement.nearest(new Rect(12,20,112,180),screen,Arrays.asList(screen)));
     }
 
-    @Test public void fullScreenReadsAndNotificationActionsControlTheSameRun() throws Exception {
+    @Test public void fullScreenReadsWithVisibleBadgeAndNotificationControls() throws Exception {
         h.boot();h.fixture();
         try {
             AtomicInteger taps=new AtomicInteger();
@@ -38,21 +38,27 @@
             h.main(()->h.svc.start(m));
             h.waitFor(()->taps.get()==1,12000,"가림 없는 전체 화면 실제 OCR 클릭");
             h.main(()->{
-                assertTrue(h.svc.controller().detectionNotificationOnly());
-                assertTrue(h.svc.controller().captureMask().areas.isEmpty());
+                assertTrue(h.svc.controller().detectionEdgeBadge());
+                assertEquals(2,h.svc.controller().captureMask().areas.size());
             });
             NotificationManager manager=h.a.getSystemService(NotificationManager.class);
             Notification[] ongoing=new Notification[1];
             h.waitFor(()->{
                 for(android.service.notification.StatusBarNotification entry:manager.getActiveNotifications())
-                    if(entry.getId()==20&&entry.getNotification().actions!=null){ongoing[0]=entry.getNotification();return true;}
+                    if(entry.getId()==20&&entry.getNotification().actions!=null&&entry.getNotification().getSmallIcon().getResId()==R.drawable.pxe_control_play){ongoing[0]=entry.getNotification();return true;}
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
--- 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
+++ 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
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
--- /dev/null
+++ 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ResponseRecovery48Test.java
@@ -0,0 +1,100 @@
+package kr.yunseok.touchmacro;
+
+import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback;
+import android.os.Looper;
+import android.os.SystemClock;
+import android.view.MotionEvent;
+import android.view.View;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.After;
+import org.junit.Before;
+import org.junit.Test;
+import org.junit.runner.RunWith;
+import java.lang.reflect.Field;
+import java.util.concurrent.CountDownLatch;
+import java.util.concurrent.Executor;
+import java.util.concurrent.atomic.AtomicInteger;
+import java.util.concurrent.atomic.AtomicReference;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class ResponseRecovery48Test {
+    private final GuidedFlowTest h=new GuidedFlowTest();
+    private final AtomicInteger taps=new AtomicInteger();
+    @Before public void boot() throws Exception {
+        h.boot();h.fixture();
+        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
+    }
+    @After public void finish(){h.end();}
+    private void start(Step step){
+        Macro macro=new Macro();macro.startDelay=0;macro.steps.add(step);
+        h.main(()->h.svc.start(macro));
+    }
+    private Step selectedTarget(String source){
+        Step step=new Step("TEXT_TAP");step.text="안내 대상";step.source=source;step.immediate=true;
+        step.timeout=1200;step.after=0;
+        step.left=20;step.right=80;step.top=25;step.bottom=43;
+        return step;
+    }
+
+    @Test public void windowQueryDelayDoesNotEndFiniteTextAction() throws Exception {
+        Field field=MacroService.class.getDeclaredField("windowSource");field.setAccessible(true);
+        MacroService.WindowSource original=(MacroService.WindowSource)field.get(h.svc);
+        CountDownLatch release=new CountDownLatch(1);
+        AtomicInteger calls=new AtomicInteger();
+        field.set(h.svc,(MacroService.WindowSource)()->{
+            if(Looper.myLooper()!=Looper.getMainLooper()&&calls.incrementAndGet()==1){
+                try{release.await();}catch(InterruptedException e){Thread.currentThread().interrupt();return java.util.Collections.emptyList();}
+            }
+            return original.read();
+        });
+        try{
+            start(selectedTarget("ACCESS"));
+            h.waitFor(()->calls.get()==1,4000,"대상 창 조회 대기");
+            SystemClock.sleep(2400);
+            assertTrue(h.svc.running);assertEquals(0,taps.get());assertEquals(1,calls.get());
+            release.countDown();
+            h.waitFor(()->taps.get()==1&&!h.svc.running,8000,"대상 창 응답 뒤 실제 터치");
+            assertEquals(1,taps.get());
+        }finally{release.countDown();field.set(h.svc,original);}
+    }
+
+    @Test public void delayedScreenshotRecoversWithoutRepeatingTap() throws Exception {
+        Field field=MacroService.class.getDeclaredField("screenshotSource");field.setAccessible(true);
+        MacroService.ScreenshotSource original=(MacroService.ScreenshotSource)field.get(h.svc);
+        AtomicInteger captures=new AtomicInteger();
+        AtomicReference<TakeScreenshotCallback> delayed=new AtomicReference<>();
+        AtomicReference<Executor> executor=new AtomicReference<>();
+        field.set(h.svc,(MacroService.ScreenshotSource)(thread,callback)->{
+            if(captures.incrementAndGet()==1){delayed.set(callback);executor.set(thread);}
+            else original.take(thread,callback);
+        });
+        try{
+            start(selectedTarget("OCR"));
+            h.waitFor(()->delayed.get()!=null,5000,"첫 캡처 보류");
+            SystemClock.sleep(2700);
+            assertTrue(h.svc.running);assertEquals(0,taps.get());
+            h.waitFor(()->taps.get()==1&&!h.svc.running,19000,"새 캡처 복구 후 한 번 터치");
+            assertTrue(captures.get()>=2);
+            h.main(()->original.take(executor.get(),delayed.get()));
+            SystemClock.sleep(650);
+            assertEquals(1,taps.get());
+        }finally{field.set(h.svc,original);}
+    }
+
+    @Test public void fullScreenScrollRetryStillWorksWithVisibleControls() throws Exception {
+        long[] down={0},elapsed={0};float[] first={0},travel={0};
+        h.main(()->((View)h.entry.getParent()).setOnTouchListener((v,event)->{
+            if(event.getActionMasked()==MotionEvent.ACTION_DOWN){down[0]=event.getEventTime();first[0]=event.getRawY();}
+            if(event.getActionMasked()==MotionEvent.ACTION_UP){elapsed[0]=event.getEventTime()-down[0];travel[0]=first[0]-event.getRawY();v.performClick();}
+            return true;
+        }));
+        Step step=new Step("TEXT_TAP");step.text="ZXQ화면에없는검사";step.source="OCR";step.timeout=450;
+        step.failure="SCROLL_RETRY";step.retries=1;step.retryDelay=300;
+        start(step);
+        h.waitFor(()->elapsed[0]>0&&!h.svc.running,15000,"기존 전체 화면 스크롤");
+        assertTrue(elapsed[0]>=700&&elapsed[0]<3000);
+        assertEquals(h.svc.size()[1]*.225,travel[0],30);
+        assertEquals(0,taps.get());
+    }
+}
--- 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/VisibleControls39PatchTest.java
+++ 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/VisibleControls39PatchTest.java
@@ -65,7 +65,7 @@
             AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
             h.main(()->{
                 assertEquals("0/3",h.svc.compactCounter());
-                assertFalse(h.svc.controller().detectionNotificationOnly());
+                assertFalse(h.svc.controller().detectionEdgeBadge());
                 assertEquals(View.VISIBLE,view.getVisibility());
                 before[0]=h.bounds(view);
                 assertTrue(before[0].width()>0);
--- /dev/null
+++ 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/VisibleControls48Test.java
@@ -0,0 +1,143 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.Rect;
+import android.os.SystemClock;
+import android.view.Choreographer;
+import android.view.View;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.lang.reflect.Field;
+import java.util.concurrent.atomic.AtomicBoolean;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class VisibleControls48Test {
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
+                Ui.prefs(h.a).edit().remove("hud_details_expanded").commit();
+            });
+            Macro macro=new Macro();macro.name="48차 화면 제어 실측";
+            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
+            WatchConfig watch=new WatchConfig();
+            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
+            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
+            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
+            h.main(()->{Store.put(h.a,macro);WatchStore.save(h.a,watch);});
+            h.svc.showControls();
+            // The fixture stays in the PXE Activity; mirror its out-of-app visibility transition.
+            h.main(()->h.svc.controller().setVisible(true));
+            Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);
+            RunHud[] ready=new RunHud[1];
+            h.waitFor(()->{
+                h.main(()->{
+                    try{
+                        RunHud hud=(RunHud)field.get(h.svc.controller());
+                        if(hud!=null&&hud.gestureView()!=null&&hud.gestureView().getWidth()>0)ready[0]=hud;
+                    }catch(IllegalAccessException e){throw new AssertionError(e);}
+                });
+                return ready[0]!=null;
+            },4000,"재생하기 전에도 조작부 표시");
+            RunHud hud=ready[0];
+            View play=fieldView(hud,"play"),pause=fieldView(hud,"pause"),stop=fieldView(hud,"stop");
+            View expand=fieldView(hud,"expand"),details=fieldView(hud,"detailScroll");
+            assertHeader(play,pause,stop,expand);
+            assertEquals(View.GONE,details.getVisibility());
+            tap(play);
+            h.waitFor(()->captures.get()>=2,12000,"재생 버튼으로 시작하고 글자가 없는 동안 반복 캡처");
+            View view=hud.gestureView();
+            Field panelField=FloatingController.class.getDeclaredField("panel");panelField.setAccessible(true);
+            View logo=(View)panelField.get(h.svc.controller());
+            View indicator=fieldView(hud,"indicator");
+            Rect[] before=new Rect[1];
+            AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
+            h.main(()->{
+                assertEquals("0/3",h.svc.compactCounter());
+                assertTrue(h.svc.controller().detectionEdgeBadge());
+                assertEquals(2,h.svc.controller().captureMask().areas.size());
+                assertEquals(View.VISIBLE,view.getVisibility());
+                assertTrue(logo.isShown());
+                assertTrue(indicator.isShown());
+                assertEquals("◉",((android.widget.TextView)indicator).getText().toString());
+                before[0]=h.bounds(view);
+                assertTrue(before[0].width()>0);
+                float alpha=view.getAlpha();
+                Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback(){
+                    public void doFrame(long timestamp){
+                        if(!trace.get())return;
+                        frames.incrementAndGet();
+                        if(!logo.isShown()||!indicator.isShown()||view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||view.getAlpha()!=alpha
+                            ||view.getTransitionAlpha()!=1f||!before[0].equals(h.bounds(view)))changes.incrementAndGet();
+                        Choreographer.getInstance().postFrameCallback(this);
+                    }
+                });
+            });
+            assertHeader(play,pause,stop,expand);
+            h.screenshot("48_full_screen_scan.png");
+            SystemClock.sleep(2200);
+            trace.set(false);
+            assertTrue(frames.get()>=60);
+            assertEquals("탐지 중 표시·좌표·불투명도 변동",0,changes.get());
+            assertEquals(0,taps.get());
+            tap(expand);
+            h.waitFor(()->details.isShown(),2000,"화살표를 눌러 상세 펼치기");
+            int priorCaptures=captures.get();
+            h.waitFor(()->captures.get()>priorCaptures,6000,"펼친 상태에서도 OCR 진행");
+            assertHeader(play,pause,stop,expand);
+            h.screenshot("48_expanded_details.png");
+            tap(expand);
+            h.waitFor(()->!details.isShown(),2000,"화살표를 눌러 상세 접기");
+            tap(pause);h.waitFor(()->h.svc.paused&&play.isEnabled(),2500,"일시정지");
+            assertHeader(play,pause,stop,expand);
+            tap(play);h.waitFor(()->!h.svc.paused&&pause.isEnabled(),2500,"재생으로 재개");
+            h.main(()->h.entry.setText("연결 검사"));
+            h.waitFor(()->taps.get()==1,10000,"글자가 나타나면 조작부를 유지하며 터치");
+            tap(stop);h.waitFor(()->!h.svc.running&&play.isEnabled(),2500,"정지");
+            assertSame(view,hud.gestureView());
+            assertHeader(play,pause,stop,expand);
+            android.util.Log.i("PXE_CONTROLS48_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
+        } finally {
+            trace.set(false);h.end();source.set(h.svc,original);
+            h.main(()->Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("watch_config").commit());
+        }
+    }
+
+    private View fieldView(RunHud hud,String name) throws Exception {
+        Field field=RunHud.class.getDeclaredField(name);field.setAccessible(true);
+        return (View)field.get(hud);
+    }
+    private void assertHeader(View... views){
+        h.in.waitForIdleSync();
+        h.main(()->{
+            int width=views[0].getWidth();
+            assertTrue(width>0);
+            for(View view:views){
+                assertTrue(view.getContentDescription()+" · "+h.svc.logText(),view.isShown());
+                assertTrue(Math.abs(width-view.getWidth())<=1);
+            }
+        });
+    }
+    private void tap(View view){
+        Rect[] bounds=new Rect[1];h.main(()->bounds[0]=h.bounds(view));
+        int[] screen=h.svc.size();
+        assertTrue(view.getContentDescription()+" "+bounds[0]+" / "+screen[0]+"×"+screen[1],
+            bounds[0].width()>0&&bounds[0].centerX()>=0&&bounds[0].centerX()<screen[0]
+            &&bounds[0].centerY()>=0&&bounds[0].centerY()<screen[1]);
+        h.tap(bounds[0].centerX(),bounds[0].centerY());
+    }
+
+}
--- 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
+++ 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
@@ -1,133 +1,133 @@
-package kr.yunseok.touchmacro;
-
-import android.graphics.Rect;
-import android.os.SystemClock;
-import android.view.View;
-import android.widget.Button;
-import android.widget.FrameLayout;
-import android.widget.TextView;
-import androidx.test.ext.junit.runners.AndroidJUnit4;
-import org.junit.*;
-import org.junit.runner.RunWith;
-import java.lang.reflect.Field;
-import java.util.concurrent.atomic.AtomicInteger;
-import static org.junit.Assert.*;
-
-@RunWith(AndroidJUnit4.class)
-public class Widget36Test {
-    private final GuidedFlowTest h = new GuidedFlowTest();
-    private RunHud hud;
-
-    @Before public void boot() throws Exception {
-        h.boot();
-        h.fixture();
-        h.main(() -> {
-            h.svc.controller().close();
-            Ui.prefs(h.a).edit().putBoolean("hud_details_expanded", true)
-                .putInt("hud_x", Math.round(h.screenX(170))).putInt("hud_y", Math.round(h.screenY(900))).commit();
-            Macro macro = new Macro();
-            macro.rounds = 3;
-            macro.startDelay = 30000;
-            macro.steps.add(new Step("WAIT"));
-            h.svc.start(macro);
-        });
-        Field field = FloatingController.class.getDeclaredField("hud");
-        field.setAccessible(true);
-        h.waitFor(() -> {
-            try { hud = (RunHud) field.get(h.svc.controller()); return hud != null; }
-            catch (IllegalAccessException e) { throw new AssertionError(e); }
-        }, 4000, "반복 위젯 생성");
-        h.waitFor(() -> hud.gestureView().getWidth() > 0, 3000, "위젯 배치");
-    }
-
-    @After public void close() {
-        h.end();
-        h.main(() -> Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("hud_x").remove("hud_y").commit());
-    }
-
-    @Test public void statusSymbolUpdatesBesideLiveCounter() throws Exception {
-        Field f = RunHud.class.getDeclaredField("indicator"); f.setAccessible(true);
-        TextView indicator = (TextView) f.get(hud);
-        assertEquals("0/3", h.svc.compactCounter());
-        h.waitFor(() -> "▶".contentEquals(indicator.getText()), 2500, "실행 표시");
-        h.screenshot("38_widget_running.png");
-        h.main(() -> h.svc.togglePause());
-        h.waitFor(() -> "Ⅱ".contentEquals(indicator.getText()), 2500, "일시정지 표시");
-        h.main(() -> h.svc.stop());
-        h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
-    }
-
-    @Test public void narrowProtectedAreaRelocatesHudOnceThenTapsRealText() throws Exception {
-        AtomicInteger taps=new AtomicInteger();
-        Button[] button=new Button[1];
-        Rect[] originallyCovered=new Rect[1];
-        h.main(()->{
-            h.svc.stop();
-            FrameLayout fixture=new FrameLayout(h.a);fixture.setBackgroundColor(0xfffafafa);
-            h.a.setContentView(fixture);
-            Rect overlay=h.bounds(hud.gestureView());
-            int[] origin=new int[2];fixture.getLocationOnScreen(origin);
-            FrameLayout.LayoutParams layout=new FrameLayout.LayoutParams(
-                Math.round(h.screenX(300)),Math.round(h.screenY(110)));
-            layout.leftMargin=overlay.left+Math.round(h.screenX(45))-origin[0];
-            layout.topMargin=overlay.top+Math.round(h.screenY(115))-origin[1];
-            button[0]=new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
-            button[0].setOnClickListener(v->taps.incrementAndGet());fixture.addView(button[0],layout);
-        });
-        h.in.waitForIdleSync();
-        h.main(()->{
-            originallyCovered[0]=h.bounds(button[0]);
-            assertTrue(h.bounds(hud.gestureView()).contains(originallyCovered[0].centerX(),originallyCovered[0].centerY()));
-        });
-        Macro macro=new Macro();macro.startDelay=0;
-        Step text=new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";text.waitForever=true;text.immediate=true;text.after=0;
-        int[] size=h.svc.size();Rect desired=originallyCovered[0];
-        text.left=desired.left*100.0/size[0];text.right=desired.right*100.0/size[0];
-        text.top=desired.top*100.0/size[1];text.bottom=desired.bottom*100.0/size[1];
-        macro.steps.add(text);
-        Step wait=new Step("WAIT");wait.duration=4000;macro.steps.add(wait);
-        h.main(()->h.svc.start(macro));
-        h.waitFor(()->taps.get()==1,15000,"가리지 않는 위치 배치 후 실제 OCR");
-        Rect[] placed=new Rect[1];
-        h.main(()->{
-            assertFalse(h.svc.controller().detectionNotificationOnly());
-            placed[0]=h.bounds(hud.gestureView());
-            assertFalse(Rect.intersects(desired,placed[0]));
-            assertFalse(h.svc.controller().captureMask().intersects(desired));
-        });
-        SystemClock.sleep(400);
-        h.main(()->assertEquals(placed[0],h.bounds(hud.gestureView())));
-    }
-
-    @Test public void detailRowsKeepColumnAndHeightWithLongMessage() throws Exception {
-        TextView[] values=new TextView[6];
-        String[] fields={"phase","reader","previous","next","cycle","total"};
-        for(int i=0;i<fields.length;i++){
-            Field f=RunHud.class.getDeclaredField(fields[i]);f.setAccessible(true);values[i]=(TextView)f.get(hud);
-        }
-        Rect[] before=new Rect[6];
-        h.main(()->{
-            h.svc.stop();h.svc.log("짧은 상태");
-            hud.update(true);
-        });
-        h.in.waitForIdleSync();
-        h.main(()->{
-            for(int i=0;i<values.length;i++){
-                before[i]=h.bounds(values[i]);
-                assertEquals("고정 값 시작 위치",before[0].left,before[i].left);
-                assertTrue(before[i].width()>0);
-            }
-            h.svc.log("중단 · 화면 처리 취소 원인과 다음 조치에 대한 매우 긴 검사 문구가 한 줄에 표시됩니다.");
-            hud.update(true);
-        });
-        h.in.waitForIdleSync();
-        h.main(()->{
-            for(int i=0;i<values.length;i++){
-                assertEquals("값 영역 높이와 위치",before[i],h.bounds(values[i]));
-                assertEquals(1,values[i].getLineCount());
-            }
-            assertTrue(values[0].getLayout().getEllipsisCount(0)>0);
-        });
-        h.screenshot("38_widget_long_text.png");
-    }
-}
+package kr.yunseok.touchmacro;
+
+import android.graphics.Rect;
+import android.os.SystemClock;
+import android.view.View;
+import android.widget.Button;
+import android.widget.FrameLayout;
+import android.widget.TextView;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.lang.reflect.Field;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class Widget36Test {
+    private final GuidedFlowTest h = new GuidedFlowTest();
+    private RunHud hud;
+
+    @Before public void boot() throws Exception {
+        h.boot();
+        h.fixture();
+        h.main(() -> {
+            h.svc.controller().close();
+            Ui.prefs(h.a).edit().putBoolean("hud_details_expanded", true)
+                .putInt("hud_x", Math.round(h.screenX(170))).putInt("hud_y", Math.round(h.screenY(900))).commit();
+            Macro macro = new Macro();
+            macro.rounds = 3;
+            macro.startDelay = 30000;
+            macro.steps.add(new Step("WAIT"));
+            h.svc.start(macro);
+        });
+        Field field = FloatingController.class.getDeclaredField("hud");
+        field.setAccessible(true);
+        h.waitFor(() -> {
+            try { hud = (RunHud) field.get(h.svc.controller()); return hud != null; }
+            catch (IllegalAccessException e) { throw new AssertionError(e); }
+        }, 4000, "반복 위젯 생성");
+        h.waitFor(() -> hud.gestureView().getWidth() > 0, 3000, "위젯 배치");
+    }
+
+    @After public void close() {
+        h.end();
+        h.main(() -> Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("hud_x").remove("hud_y").commit());
+    }
+
+    @Test public void statusSymbolUpdatesBesideLiveCounter() throws Exception {
+        Field f = RunHud.class.getDeclaredField("indicator"); f.setAccessible(true);
+        TextView indicator = (TextView) f.get(hud);
+        assertEquals("0/3", h.svc.compactCounter());
+        h.waitFor(() -> "▶".contentEquals(indicator.getText()), 2500, "실행 표시");
+        h.screenshot("38_widget_running.png");
+        h.main(() -> h.svc.togglePause());
+        h.waitFor(() -> "Ⅱ".contentEquals(indicator.getText()), 2500, "일시정지 표시");
+        h.main(() -> h.svc.stop());
+        h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
+    }
+
+    @Test public void narrowProtectedAreaRelocatesHudOnceThenTapsRealText() throws Exception {
+        AtomicInteger taps=new AtomicInteger();
+        Button[] button=new Button[1];
+        Rect[] originallyCovered=new Rect[1];
+        h.main(()->{
+            h.svc.stop();
+            FrameLayout fixture=new FrameLayout(h.a);fixture.setBackgroundColor(0xfffafafa);
+            h.a.setContentView(fixture);
+            Rect overlay=h.bounds(hud.gestureView());
+            int[] origin=new int[2];fixture.getLocationOnScreen(origin);
+            FrameLayout.LayoutParams layout=new FrameLayout.LayoutParams(
+                Math.round(h.screenX(300)),Math.round(h.screenY(110)));
+            layout.leftMargin=overlay.left+Math.round(h.screenX(45))-origin[0];
+            layout.topMargin=overlay.top+Math.round(h.screenY(115))-origin[1];
+            button[0]=new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
+            button[0].setOnClickListener(v->taps.incrementAndGet());fixture.addView(button[0],layout);
+        });
+        h.in.waitForIdleSync();
+        h.main(()->{
+            originallyCovered[0]=h.bounds(button[0]);
+            assertTrue(h.bounds(hud.gestureView()).contains(originallyCovered[0].centerX(),originallyCovered[0].centerY()));
+        });
+        Macro macro=new Macro();macro.startDelay=0;
+        Step text=new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";text.waitForever=true;text.immediate=true;text.after=0;
+        int[] size=h.svc.size();Rect desired=originallyCovered[0];
+        text.left=desired.left*100.0/size[0];text.right=desired.right*100.0/size[0];
+        text.top=desired.top*100.0/size[1];text.bottom=desired.bottom*100.0/size[1];
+        macro.steps.add(text);
+        Step wait=new Step("WAIT");wait.duration=4000;macro.steps.add(wait);
+        h.main(()->h.svc.start(macro));
+        h.waitFor(()->taps.get()==1,15000,"가리지 않는 위치 배치 후 실제 OCR");
+        Rect[] placed=new Rect[1];
+        h.main(()->{
+            assertFalse(h.svc.controller().detectionEdgeBadge());
+            placed[0]=h.bounds(hud.gestureView());
+            assertFalse(Rect.intersects(desired,placed[0]));
+            assertFalse(h.svc.controller().captureMask().intersects(desired));
+        });
+        SystemClock.sleep(400);
+        h.main(()->assertEquals(placed[0],h.bounds(hud.gestureView())));
+    }
+
+    @Test public void detailRowsKeepColumnAndHeightWithLongMessage() throws Exception {
+        TextView[] values=new TextView[6];
+        String[] fields={"phase","reader","previous","next","cycle","total"};
+        for(int i=0;i<fields.length;i++){
+            Field f=RunHud.class.getDeclaredField(fields[i]);f.setAccessible(true);values[i]=(TextView)f.get(hud);
+        }
+        Rect[] before=new Rect[6];
+        h.main(()->{
+            h.svc.stop();h.svc.log("짧은 상태");
+            hud.update(true);
+        });
+        h.in.waitForIdleSync();
+        h.main(()->{
+            for(int i=0;i<values.length;i++){
+                before[i]=h.bounds(values[i]);
+                assertEquals("고정 값 시작 위치",before[0].left,before[i].left);
+                assertTrue(before[i].width()>0);
+            }
+            h.svc.log("중단 · 화면 처리 취소 원인과 다음 조치에 대한 매우 긴 검사 문구가 한 줄에 표시됩니다.");
+            hud.update(true);
+        });
+        h.in.waitForIdleSync();
+        h.main(()->{
+            for(int i=0;i<values.length;i++){
+                assertEquals("값 영역 높이와 위치",before[i],h.bounds(values[i]));
+                assertEquals(1,values[i].getLineCount());
+            }
+            assertTrue(values[0].getLayout().getEllipsisCount(0)>0);
+        });
+        h.screenshot("38_widget_long_text.png");
+    }
+}
--- 47차/source/app/src/main/java/kr/yunseok/touchmacro/DetectionPlacement.java
+++ 48차/source/app/src/main/java/kr/yunseok/touchmacro/DetectionPlacement.java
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
--- 47차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 48차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -1,298 +1,309 @@
-package kr.yunseok.touchmacro;
-import android.app.*;
-import android.content.*;
-import android.graphics.*;
-import android.os.*;
-import android.view.*;
-import android.widget.*;
-import org.json.*;
-import java.util.*;
-public final class FloatingController {
- private final MacroService owner;private final WindowManager wm;private final Handler h=new Handler(Looper.getMainLooper());
- private View panel,capture,highlight;private RegionPicker regionPicker;private TextView status;private Button play;private SetupCoach coach;private boolean guidedRecording=false;private RunHud hud;
- private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionNotificationOnly=false;
- private final ArrayList<Rect> detectionRegions=new ArrayList<>();
- private String notificationState="";
- public boolean recording=false;private boolean once=false;private int replace=-1;private long session=0;private boolean collapsed=true, visible=true,disposed=false,gesturePassThrough=false,hudGesturePassThrough=false;private long lastReplayEnd=0;private int lastRecorded=-1;
- public FloatingController(MacroService s){owner=s;wm=(WindowManager)s.getSystemService(Context.WINDOW_SERVICE);}
- private Context ctx(){return Ui.themed(owner);}private int dp(float v){return Ui.dp(owner,v);}private int scaled(float v){return dp(v*Ui.prefs(owner).getInt("scale",100)/100f);}
- private WindowManager.LayoutParams layout(int w,int height,boolean touch){
-  WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,height,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|(touch?0:WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.START;return p;
- }
- private boolean usable(){return !disposed&&owner.connectionActive();}
- public void show(){if(!usable()||panel!=null)return;KeepAliveService.show(owner);build();if(panel!=null)h.post(ticker);}
- public void refresh(){if(!usable()||panel==null)return;removePanel();build();}
- private final Runnable ticker=new Runnable(){@Override public void run(){if(!usable()||panel==null)return;if(builtRunning!=owner.running)refresh();if(!usable()||panel==null)return;Ui.textIfChanged(status,caption());updatePlay();updateHud();updateDetectionNotification();h.postDelayed(this,250);}};
- private void updatePlay(){if(play!=null){if(recording){Ui.textIfChanged(play,"완료");}else Ui.controlIcon(play,!owner.running||owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);String description=recording?"녹화 완료":!owner.running?"글자 탐지 시작":owner.paused?"계속 실행":"일시정지";if(!android.text.TextUtils.equals(play.getContentDescription(),description))play.setContentDescription(description);}}
- private void startDetection(){
-  if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
-  owner.restartWatch(WatchStore.load(owner));
- }
- void playDetection(){
-  if(recording)return;
-  if(owner.running){if(owner.paused)owner.togglePause();return;}
-  try{startDetection();}catch(Exception e){toast(e.getMessage());}
- }
- private void updateHud(){
-  if(panel==null)return;
-  if(hud==null&&(owner.running||owner.hasRunStats()||Ui.prefs(owner).contains("watch_config")))hud=new RunHud(owner);
-  if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible&&!detectionNotificationOnly);}
- }
- public void showSetupCoach(String kind){
-  if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
-  show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
-  Runnable back=()->{closeCoach();openWizard();};
-  if(kind.equals("REGION"))coach.show("글자가 보이는 대상 앱의 목록 화면을 열고 누르세요.","영역 그리기",()->{
-   closeCoach();regionPicker=new RegionPicker(owner,r->{WatchConfig p=WatchStore.load(owner);int index=SetupFlow.areaIndex(owner);String pkg=requireTargetPackage();if(p.priorityAreas.size()>1&&!p.targetPackage.isEmpty()&&!p.targetPackage.equals(pkg))throw new IllegalArgumentException("다른 영역과 같은 대상 앱에서 지정하세요");WatchArea area=new WatchArea(r.left,r.top,r.right,r.bottom);if(index<0||index>p.priorityAreas.size()||index>=6)throw new IllegalArgumentException("영역 순서를 다시 선택하세요");if(index==p.priorityAreas.size())p.priorityAreas.add(area);else p.priorityAreas.set(index,area);p.priorityAreas.get(0).apply(p.rule);p.targetPackage=pkg;WatchStore.save(owner,p);SetupFlow.stage(owner,1);h.postDelayed(this::openWizard,150);},()->showSetupCoach("REGION"));regionPicker.show();
-  },back);
-  else if(kind.equals("RECORD"))coach.show("글자를 직접 눌러 들어간 뒤, 안에서 할 동작만 녹화하세요.","녹화 시작",()->{SetupFlow.beginDraft(owner);closeCoach();guidedRecording=true;beginRecording(false,-1);},back);
-  else coach.show("대상 앱의 목록 화면을 열고 시작하세요. 중복 방지가 적용됩니다.","이 화면에서 시작",()->{
-   WatchConfig p=WatchStore.load(owner);String pkg=requireTargetPackage();if(!p.targetPackage.isEmpty()&&!p.targetPackage.equals(pkg))throw new IllegalStateException("영역을 지정했던 대상 앱으로 이동하세요");owner.startWatch(p);SetupFlow.finished(owner);closeCoach();
-  },back);
- }
- private void closeCoach(){if(coach!=null){coach.close();coach=null;}setVisible(true);}
- private String requireTargetPackage(){String pkg=owner.activePackage();if(pkg.isEmpty())throw new IllegalStateException("대상 앱을 확인하지 못했습니다. 취소 후 대상 앱을 한 번 터치하고 다시 시도하세요");return pkg;}
- private void openWizard(){owner.startActivity(new Intent(owner,MainActivity.class).putExtra("watch",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
- public void cancelRegion(){if(regionPicker!=null){regionPicker.close();regionPicker=null;}}
- public void pickWatchRegion(){if(owner.running||recording){toast("먼저 실행과 녹화를 정지하세요");return;}SetupFlow.stage(owner,1);openWizard();}
- public void minimize(){if(recording)return;collapsed=true;refresh();}
- public boolean isCollapsed(){return collapsed;}
- private void build(){
-  overlayChanged();
-  if(!usable())return;
-  builtRunning=owner.running;
-  Context c=ctx();LinearLayout box=new LinearLayout(c);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(0,0,0,0);box.setBackground(Ui.outline(c,Ui.card(c),12));box.setElevation(dp(2));box.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
-  LinearLayout r=row(box);
-  ImageButton logo=new ImageButton(c);logo.setImageResource(R.drawable.ic_macro);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);logo.setPadding(scaled(4),scaled(4),scaled(4),scaled(4));logo.setBackgroundColor(Color.TRANSPARENT);
-  logo.setContentDescription(collapsed?"PXE 컨트롤 펼치기 · 길게 눌러 정지":"PXE 컨트롤 바로 접기");r.addView(logo,new LinearLayout.LayoutParams(scaled(44),scaled(44)));
-  logo.setOnClickListener(v->{if(recording){toast("녹화를 먼저 끝내세요");return;}collapsed=!collapsed;refresh();});logo.setOnLongClickListener(v->{owner.stop();return true;});drag(logo);
-  if(!collapsed||recording){
-   play=button(r,recording?"완료":!owner.running?"▶":owner.paused?"▶":"Ⅱ",()->{if(recording){endRecording();return;}if(owner.running)owner.togglePause();else try{startDetection();}catch(Exception e){toast(e.getMessage());}});
-   updatePlay();play.setTextSize(recording?10:17);play.setTextColor(Ui.accentInk(c));
-   Button stop=button(r,"■",()->{owner.stop();if(recording)endRecording();});stop.setContentDescription("정지");stop.setTextSize(17);Ui.controlIcon(stop,R.drawable.pxe_control_stop);
-   Button more=button(r,"⋮",()->{if(recording){endRecording();return;}moreMenu();});Ui.controlIcon(more,R.drawable.pxe_more);more.setContentDescription(recording?"녹화 끝내기":"컨트롤 더보기");
-  }
-  params=layout(collapsed&&!recording?scaled(44):scaled(176),scaled(44),true);int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));params.y=Math.max(dp(30),Math.min(s[1]-scaled(60),Ui.prefs(owner).getInt("panel_y",dp(95))));
-  panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
-  // 시스템의 토큰 제거가 해제 콜백보다 먼저 도착하면 해당 연결을 종료합니다.
-  try{wm.addView(panel,params);}catch(WindowManager.BadTokenException error){panel=null;status=null;play=null;owner.overlayTokenInvalid(error);return;}
-  if(!visible||detectionNotificationOnly)setVisible(visible);rebuildMarkers();
- }
- private void openSettings(boolean watch){Intent i=new Intent(owner,MainActivity.class).putExtra(watch?"watch":"settings",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);owner.startActivity(i);}
- private void moreMenu(){choices("PXE",new String[]{"글자 탐지 시작","화면에서 탐지 영역 지정","탐지 설정","글자 찾아 터치","동작 / 녹화","실행 상태","앱 설정","컨트롤 닫기"},i->{switch(i){
-  case 0:try{startDetection();}catch(Exception e){toast(e.getMessage());}break;
-  case 1:pickWatchRegion();break;case 2:openSettings(true);break;case 3:wordDialog();break;
-  case 4:toolsMenu();break;case 5:choices(owner.status+" · "+owner.clockText(),new String[]{"닫기"},n->{});break;
-  case 6:openSettings(false);break;case 7:owner.stop();close();break;}});
- }
- private void toolsMenu(){choices("동작 / 녹화",new String[]{"동작 추가","녹화","동작 목록","저장","편집 화면","점 표시 켜기 / 끄기","글자 탐지 없이 매크로만 실행"},i->{switch(i){
-  case 0:actionMenu();break;case 1:beginRecording(false,-1);break;case 2:sequenceDialog();break;case 3:saveDialog();break;
-  case 4:owner.stop();openApp();break;case 5:Ui.prefs(owner).edit().putBoolean("markers",!Ui.prefs(owner).getBoolean("markers",true)).apply();rebuildMarkers();break;
-  case 6:try{owner.start(Store.load(owner));minimize();}catch(Exception e){toast(e.getMessage());}break;}});
- }
- private LinearLayout row(LinearLayout b){LinearLayout r=new LinearLayout(ctx());b.addView(r);return r;}
- private Button button(LinearLayout r,String text,Runnable action){Button b=Ui.button(ctx(),text);b.setTextSize(10);b.setPadding(0,0,0,0);b.setBackgroundColor(Color.TRANSPARENT);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,scaled(44),1);p.setMargins(0,0,0,0);r.addView(b,p);b.setOnClickListener(v->action.run());return b;}
- @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){int[] s=owner.size();int nextX=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));int nextY=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(!canMoveDuringDetection(panel,nextX-params.x,nextY-params.y))return true;overlayChanged();params.x=nextX;params.y=nextY;if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
- public boolean prepareGesture(JSONArray strokes,int width,int height){
-  RectF panelBox=panel==null||params==null||!visible?null:new RectF(params.x,params.y,params.x+Math.max(panel.getWidth(),params.width),params.y+Math.max(panel.getHeight(),params.height));RectF hudBox=hud==null?null:hud.touchBounds();boolean hidePanel=false,hideHud=hudBox==null||hudBox.width()<=0||hudBox.height()<=0;
-  try{for(int i=0;i<strokes.length();i++){JSONArray points=strokes.getJSONObject(i).getJSONArray("points");float minX=width,minY=height,maxX=0,maxY=0;for(int k=0;k<points.length();k++){JSONArray p=points.getJSONArray(k);float x=(float)p.getDouble(0)*width/100,y=(float)p.getDouble(1)*height/100;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}RectF bounds=new RectF(minX-dp(5),minY-dp(5),maxX+dp(5),maxY+dp(5));hidePanel|=panelBox!=null&&RectF.intersects(panelBox,bounds);hideHud|=hudBox!=null&&RectF.intersects(hudBox,bounds);}}catch(Exception ignored){hidePanel=true;hideHud=true;}
-  if(!hidePanel&&!hideHud)return false;gesturePassThrough=hidePanel;hudGesturePassThrough=hideHud;setVisible(visible);return true;
- }
- void finishGesture(){gesturePassThrough=false;hudGesturePassThrough=false;setVisible(visible);}
- java.util.concurrent.CompletableFuture<Boolean> gestureWindowsApplied(){
-  ArrayList<java.util.concurrent.CompletableFuture<Boolean>> frames=new ArrayList<>();for(View view:new View[]{gesturePassThrough?panel:null,!hudGesturePassThrough||hud==null?null:hud.gestureView()}){if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()||!view.isHardwareAccelerated())continue;java.util.concurrent.CompletableFuture<Boolean> done=new java.util.concurrent.CompletableFuture<>();frames.add(done);view.getViewTreeObserver().registerFrameCommitCallback(()->done.complete(true));view.postInvalidateOnAnimation();}
-  return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
- }
- public void setVisible(boolean on){visible=on;on=on&&!detectionNotificationOnly;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
- public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
- private long overlayRevision=0;
- private Rect captureBounds(View view){
-  if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()
-      ||view.getAlpha()<=0||view.getTransitionAlpha()<=0||view.getWidth()==0||view.getHeight()==0)return null;
-  int[] at=new int[2];view.getLocationOnScreen(at);int pad=dp(8);
-  return new Rect(at[0]-pad,at[1]-pad,at[0]+view.getWidth()+pad,at[1]+view.getHeight()+pad);
- }
- void overlayChanged(){overlayRevision++;}
- boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
- boolean hasOtherOverlayIn(Step scope){
-  int[] size=owner.size();
-  Rect area=OcrInput.region(scope,size[0],size[1]);
-  View hudView=hud==null?null:hud.gestureView();
-  for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){
-   if(v==panel||v==hudView||v==highlight||markers.contains(v)||!isAccessibilityOverlay(v))continue;
-   Rect bounds=captureBounds(v);
-   if(bounds!=null&&Rect.intersects(area,bounds))return true;
-  }
-  return false;
- }
- void setDetectionRegions(java.util.List<Step> scopes){
-  endDetectionLayout();
-  if(scopes.isEmpty())return;
-  int[] size=owner.size();
-  for(Step scope:scopes)detectionRegions.add(OcrInput.region(scope,size[0],size[1]));
-  updateHud();
- }
-
- boolean placeDetectionWidgets(){
-  if(detectionRegions.isEmpty()||!visible||detectionNotificationOnly)return false;
-  View hudView=hud==null?null:hud.gestureView();
-  Rect panelBox=captureBounds(panel),hudBox=captureBounds(hudView);
-  if(!intersectsDetection(panelBox)&&!intersectsDetection(hudBox))return false;
-  int[] size=owner.size();
-  Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
-  Rect panelTarget=panelBox==null?null:DetectionPlacement.nearest(panelBox,screen,detectionRegions);
-  ArrayList<Rect> occupied=new ArrayList<>(detectionRegions);
-  if(panelTarget!=null)occupied.add(panelTarget);
-  Rect hudTarget=hudBox==null?null:DetectionPlacement.nearest(hudBox,screen,occupied);
-  if(panelBox!=null&&panelTarget==null||hudBox!=null&&hudTarget==null){
-   return switchDetectionToNotification();
-  }
-  if(panelTarget!=null&&!panelTarget.equals(panelBox)){
-   params.x+=panelTarget.left-panelBox.left;params.y+=panelTarget.top-panelBox.top;
-   overlayChanged();wm.updateViewLayout(panel,params);
-  }
-  if(hudTarget!=null&&!hudTarget.equals(hudBox))hud.moveForDetection(hudTarget.left-hudBox.left,hudTarget.top-hudBox.top);
-  return true;
- }
- boolean detectionWidgetsOverlap(){
-  if(detectionRegions.isEmpty()||detectionNotificationOnly)return false;
-  View hudView=hud==null?null:hud.gestureView();
-  return intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView));
- }
- boolean ensureDetectionWidgetsClear(){
-  return detectionWidgetsOverlap()&&switchDetectionToNotification();
- }
- private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
- boolean canMoveDuringDetection(View widget,int dx,int dy){
-  if(detectionRegions.isEmpty())return true;
-  Rect affected=captureBounds(widget);
-  if(affected==null)return true;
-  affected.offset(dx,dy);
-  return !intersectsDetection(affected);
- }
- boolean detectionNotificationOnly(){return detectionNotificationOnly;}
- private boolean switchDetectionToNotification(){
-  if(detectionNotificationOnly)return false;
-  detectionNotificationOnly=true;notificationState="";overlayChanged();setVisible(visible);
-  updateDetectionNotification();
-  return true;
- }
- private void updateDetectionNotification(){
-  if(!detectionNotificationOnly||!owner.running)return;
-  String next=owner.compactCounter()+" · "+owner.hudPhase();
-  if(next.equals(notificationState))return;
-  notificationState=next;
-  KeepAliveService.update(owner,next);
- }
- private void endDetectionLayout(){
-  if(detectionRegions.isEmpty()&&!detectionNotificationOnly)return;
-  detectionRegions.clear();detectionNotificationOnly=false;notificationState="";
-  if(hud!=null)hud.restoreDetectionPosition();
-  if(panel!=null){
-   int[] size=owner.size();
-   params.x=Math.max(0,Math.min(size[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));
-   params.y=Math.max(dp(30),Math.min(size[1]-scaled(60),Ui.prefs(owner).getInt("panel_y",dp(95))));
-   if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);
-  }
-  overlayChanged();setVisible(visible);
- }
- private boolean isAccessibilityOverlay(View v){
-  return v.getLayoutParams() instanceof WindowManager.LayoutParams
-      &&((WindowManager.LayoutParams)v.getLayoutParams()).type==WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
- }
- OverlaySnapshot captureMask(){
-  int[] size=owner.size();
-  ArrayList<Rect> boxes=new ArrayList<>();
-  for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){
-   if(!isAccessibilityOverlay(v))continue;
-   Rect bounds=captureBounds(v);if(bounds!=null)boxes.add(bounds);
-  }
-  return new OverlaySnapshot(size[0],size[1],boxes,overlayRevision,owner.windowEpoch(),owner.windowEventDetail());
- }
- public boolean shown(){return panel!=null;}
- private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
- public void close(){detectionRegions.clear();detectionNotificationOnly=false;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
- // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
- void dispose(){disposed=true;close();}
- private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
- public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionNotificationOnly)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
- private void openApp(){owner.startActivity(new Intent(owner,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
- private void toast(String message){Toast.makeText(owner,message==null?"설정을 확인하세요":message,Toast.LENGTH_LONG).show();}
- private AlertDialog dialog(String title,View body,String positive,Runnable action){
-  AlertDialog d=new AlertDialog.Builder(ctx()).setTitle(title).setView(body).setPositiveButton(positive,null).setNegativeButton("취소",null).create();d.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.setOnShowListener(v->{Ui.styleDialog(d);d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{try{action.run();d.dismiss();}catch(Exception e){toast(e.getMessage());}});});d.show();return d;
- }
- private void choices(String title,String[] values,java.util.function.IntConsumer choose){AlertDialog d=new AlertDialog.Builder(ctx()).setTitle(title).setItems(values,(a,w)->choose.accept(w)).setNegativeButton("닫기",null).create();d.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.setOnShowListener(v->Ui.styleDialog(d));d.show();}
- private LinearLayout form(){LinearLayout f=new LinearLayout(ctx());f.setOrientation(LinearLayout.VERTICAL);f.setPadding(dp(18),dp(8),dp(18),dp(12));return f;}
- private EditText field(LinearLayout f,String hint,String value){EditText e=new EditText(ctx());e.setHint(hint);e.setText(value);e.setTextSize(15);e.setMaxLines(3);e.setTextColor(Ui.ink(owner));e.setHintTextColor(Ui.muted(owner));f.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
- private void readyEdit(){if(owner.running||recording)throw new IllegalStateException("먼저 실행·녹화를 정지하세요");}
- public void wordDialog(){
-  if(recording){toast("녹화를 먼저 끝내세요");return;}
-  final long editedRun=owner.runRevision();final boolean resumeOnCancel=owner.running&&!owner.paused;final boolean[] applied={false};if(resumeOnCancel)owner.togglePause();
-  LinearLayout f=form();EditText value=field(f,"찾을 글자",Ui.prefs(owner).getString("word","확인"));CheckBox back=new CheckBox(ctx());back.setText("글자 없으면 뒤로가기 후 최대 3회 재검색");back.setChecked(Ui.prefs(owner).getBoolean("word_back",true));f.addView(back);Spinner mode=Ui.spinner(ctx(),new String[]{"인식하고 터치","인식 위치 미리보기","현재 동작 목록에 추가"},0);mode.setContentDescription("글자 인식 후 동작");f.addView(mode,new LinearLayout.LayoutParams(-1,-2));
-  AlertDialog wordEditor=dialog("PXE · 글자 인식",f,"시작",()->{applyWordDialog(value.getText().toString(),back.isChecked(),mode.getSelectedItemPosition());applied[0]=true;});
-  wordEditor.setOnDismissListener(d->{if(!applied[0]&&resumeOnCancel&&owner.runRevision()==editedRun&&owner.running&&owner.paused)owner.togglePause();});
- }
- // 시작 거절 시 저장된 글자를 바꾸지 않고, 성공한 입력은 두 표시 경로에 함께 저장합니다.
- void applyWordDialog(String input,boolean back,int mode){
-  String text=input.trim();if(text.isEmpty())throw new IllegalArgumentException("찾을 글자를 입력하세요");
-  WatchConfig watch=WatchStore.load(owner);watch.rule.text=text;watch.validate();
-  Step step=wordStep(owner);step.text=text;step.failure=back?"BACK_RETRY":"STOP";
-  if(mode==2){readyEdit();Macro macro=Store.load(owner);step.validate(macro.steps.size()+1);macro.steps.add(step);macro.validate();Store.save(owner,macro);refresh();owner.log("글자 동작 추가됨");}
-  else{if(mode==1){step.type="TEXT_CHECK";step.failure="STOP";}Macro macro=new Macro();macro.name="PXE 글자 모드";macro.startDelay=600;macro.maxMinutes=3;macro.steps.add(step);macro.validate();owner.restartWord(macro);}
-  if(!Ui.prefs(owner).edit().putString("word",text).putString("watch_config",watch.json().toString()).putBoolean("word_back",back).commit())throw new IllegalStateException("찾을 글자를 저장하지 못했습니다");
- }
- public static Step wordStep(Context c){Step s=new Step("TEXT_TAP");s.text=Ui.prefs(c).getString("word","확인");s.source=Ui.prefs(c).getString("word_source","AUTO");s.match="CONTAINS";s.ignoreSpaces=true;s.ignoreCase=true;s.failure=Ui.prefs(c).getBoolean("word_back",true)?"BACK_RETRY":"STOP";s.timeout=Ui.prefs(c).getInt("word_timeout",2000);s.retries=3;s.retryDelay=1000;return s;}
- private void actionMenu(){try{readyEdit();choices("동작 추가",new String[]{"화면에서 터치 위치 선택","곡선·멀티터치 한 동작 녹화","글자 찾아 터치","뒤로가기","대기 1초","홈","최근 앱"},i->{try{if(i==0){beginPoint();return;}if(i==1){beginRecording(true,-1);return;}if(i==2){wordDialog();return;}Step s=new Step(i==3?"BACK":i==4?"WAIT":i==5?"HOME":"RECENTS");if(i==4)s.duration=1000;Macro m=Store.load(owner);m.steps.add(s);Store.save(owner,m);refresh();owner.log("동작 추가");}catch(Exception e){toast(e.getMessage());}});}catch(Exception e){toast(e.getMessage());}}
- private void sequenceDialog(){try{readyEdit();Macro m=Store.load(owner);String[] names=new String[m.steps.size()];for(int i=0;i<names.length;i++)names[i]=(i+1)+" · "+m.steps.get(i).name()+"\n"+m.steps.get(i).detail();choices("현재 동작 · 눌러 편집",names,i->choices((i+1)+"번 동작",new String[]{"여기서부터 실행","위로 이동","아래로 이동","복제","사용/사용 안 함","삭제","이 위치를 다시 녹화"},w->{try{Macro now=Store.load(owner);if(i>=now.steps.size())return;if(w==0){now.startAt=i+1;owner.start(now);return;}if(w==1&&i>0)Collections.swap(now.steps,i,i-1);if(w==2&&i<now.steps.size()-1)Collections.swap(now.steps,i,i+1);if(w==3)now.steps.add(i+1,new Step(now.steps.get(i).json()));if(w==4)now.steps.get(i).enabled=!now.steps.get(i).enabled;if(w==5)now.steps.remove(i);if(w==6){beginRecording(true,i);return;}now.startAt=1;Store.save(owner,now);refresh();}catch(Exception e){toast(e.getMessage());}}));}catch(Exception e){toast(e.getMessage());}}
- private void saveDialog(){LinearLayout f=form();Macro m=Store.load(owner);EditText name=field(f,"저장 이름",m.name);dialog("현재 매크로 저장",f,"저장",()->{String n=name.getText().toString().trim();if(n.isEmpty())throw new IllegalArgumentException("이름을 입력하세요");m.name=n;Store.put(owner,m);owner.log("저장 완료");});}
- public void beginPoint(){try{readyEdit();beginRecording(true,-2);}catch(Exception e){toast(e.getMessage());}}
- public void beginRecording(boolean single,int replaceIndex){
-  if(owner.running){toast("먼저 정지하세요");return;}if(recording)return;recording=true;once=single;replace=replaceIndex;session++;lastReplayEnd=0;lastRecorded=-1;clearMarkers();collapsed=false;
-  if(panel==null)KeepAliveService.show(owner);removePanel();CaptureView view=new CaptureView(ctx());capture=view;WindowManager.LayoutParams p=layout(-1,-1,true);p.flags|=WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;captureParams=p;wm.addView(capture,p);build();owner.log(replace==-2?"원하는 위치를 한 번 누르세요":"녹화 중 · 손을 떼면 원래 앱에 재생");
- }
- public void endRecording(){boolean guided=guidedRecording;guidedRecording=false;endRecordingInternal();refresh();owner.log("녹화 완료 · 현재 매크로에 저장됨");if(guided){try{SetupFlow.finishDraft(owner);openWizard();}catch(Exception e){toast("녹화할 동작이 없습니다. 다시 녹화하세요");showSetupCoach("RECORD");}}}
- private void endRecordingInternal(){session++;recording=false;if(capture!=null){try{wm.removeView(capture);}catch(Exception ignored){}capture=null;}}
- private void captured(Step s){
-  long ticket=session;Macro m=Store.load(owner);if(m.steps.size()>=500){toast("동작은 최대 500개입니다");endRecording();return;}
-  if(replace>=0&&replace<m.steps.size()){m.steps.set(replace,s);lastRecorded=replace;}else{m.steps.add(s);lastRecorded=m.steps.size()-1;}Store.save(owner,m);if(guidedRecording)SetupFlow.captureDraft(owner,m);owner.log("녹화 동작 "+m.steps.size()+"개");
-  if(replace==-2){endRecording();return;}
-  if(capture!=null){captureParams.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(capture,captureParams);capture.setVisibility(View.GONE);}if(panel!=null){params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(panel,params);panel.setVisibility(View.GONE);}
-  h.postDelayed(()->{if(session!=ticket||!recording)return;owner.replayRecorded(s,()->{if(session!=ticket||!recording)return;lastReplayEnd=SystemClock.uptimeMillis();if(once){endRecording();return;}if(capture!=null){captureParams.flags&=~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(capture,captureParams);capture.setVisibility(View.VISIBLE);}if(panel!=null){params.flags&=~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(panel,params);panel.setVisibility(View.VISIBLE);}});},180);
- }
- private final class CaptureView extends View {
-  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final Path drawing=new Path();final LinkedHashMap<Integer,Track> active=new LinkedHashMap<>();final ArrayList<Track> ended=new ArrayList<>();long begin=0;boolean failed=false;
-  CaptureView(Context c){super(c);}
-  final class Track {JSONArray points=new JSONArray();int start;int duration;void add(float x,float y){int[] s=owner.size();if(points.length()>=512){JSONArray reduced=new JSONArray
```
