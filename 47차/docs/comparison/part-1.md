# Source comparison

```diff
--- 39차/source/README.md
+++ 47차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 39차 · 3.9.0 소스
+# PXE 47차 · 4.7.0
 
-실행 전에 글자 인식에 쓰는 모든 설정 영역을 피해서 진행창과 단축창을 배치합니다. 두 창이 들어갈 공간이 부족하면 같은 실행이 끝날 때까지 Android 알림에서 진행 상태와 제어를 제공합니다.
+39차 스크롤과 매크로 흐름에 45차 화면 캡처 준비 처리와 화면 위 조작부를 적용했습니다. 인식 영역 밖에 조작부를 둘 자리가 없으면 39차 방식대로 알림에서 조작할 수 있습니다.
 
 [빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 39차/source/app/build.gradle
+++ 47차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 39; versionName '3.9.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 47; versionName '4.7.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- 39차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Recovery34Test.java
+++ 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Recovery34Test.java
@@ -1,36 +1,36 @@
-package kr.yunseok.touchmacro;
-import android.graphics.*;import android.view.*;import android.os.*;import org.junit.*;import static org.junit.Assert.*;import java.lang.reflect.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.runner.RunWith;
-@RunWith(AndroidJUnit4.class) public class Recovery34Test {
- final GuidedFlowTest h=new GuidedFlowTest();Field source;MacroService.ScreenSource original;CountDownLatch release=new CountDownLatch(1);AtomicInteger queries=new AtomicInteger(),taps=new AtomicInteger();
- @Before public void boot()throws Exception{h.boot();h.fixture();source=MacroService.class.getDeclaredField("accessibilitySource");source.setAccessible(true);original=(MacroService.ScreenSource)source.get(h.svc);h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));}
- @After public void close()throws Exception{release.countDown();h.end();if(source!=null&&h.svc!=null)source.set(h.svc,original);if(h.svc!=null)h.main(()->h.svc.controller().setCaptureMode(false));}
- void watch(){Macro m=new Macro();m.name="34차 복구";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);WatchConfig p=new WatchConfig();p.rule.text="안내 대상";p.rule.source="ACCESS";p.rule.immediate=true;p.targetPackage=h.a.getPackageName();p.startMs=0;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.intervalSeconds=60;p.repetitions=1;p.macroName=m.name;h.main(()->{Store.put(h.a,m);h.svc.startWatch(p);});}
- @Test public void delayedAccessRecoversWithoutEndingWatchOrTouchingLateSnapshot()throws Exception{
-  source.set(h.svc,(MacroService.ScreenSource)token->{if(queries.incrementAndGet()==1)release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4400);assertTrue("화면 응답 지연이 지속 탐지를 종료하면 안 됨: "+h.svc.logText(),h.svc.running);assertEquals(0,taps.get());release.countDown();h.waitFor(()->taps.get()==1,7000,"새 조회 복구");assertTrue(queries.get()>=2);assertTrue(h.svc.watching);
- }
- @Test public void stopWhileAccessIsBlockedIsImmediateAndDoesNotQueueAnotherQuery()throws Exception{
-  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4300);assertTrue(h.svc.running);h.main(()->h.svc.stop());assertFalse(h.svc.running);assertEquals(1,queries.get());release.countDown();SystemClock.sleep(400);assertEquals(0,taps.get());
- }
- @Test public void expandedHudKeepsSameViewVisibilityAndOpacityDuringCaptureAndTouch()throws Exception{
-  Macro m=new Macro();m.rounds=15;Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);h.main(()->h.svc.start(m));h.waitFor(()->h.svc.progressText()!=null,3000,"실행 시작");SystemClock.sleep(400);
-  Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());assertNotNull(hud);Method e=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);e.setAccessible(true);h.main(()->{try{e.invoke(hud,true);}catch(Exception x){throw new RuntimeException(x);}});h.in.waitForIdleSync();View view=hud.gestureView();float alpha=view.getAlpha();
-  for(int i=0;i<5;i++){h.main(()->h.svc.controller().setCaptureMode(true));assertSame(view,hud.gestureView());assertEquals("캡처 중 진행창이 사라짐",View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(true);hud.visible(true);});assertEquals("자동 터치 때도 깜빡이지 않음",alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(false);h.svc.controller().setCaptureMode(false);});}
- }
- @Test public void focusedInputGivesTwelvePixelTextThreeTimesSampling(){Bitmap raw=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);new Canvas(raw).drawColor(Color.WHITE);Step p=new Step();p.left=40;p.right=50;p.top=40;p.bottom=45;OcrInput in=OcrInput.prepare(raw,p);try{assertTrue("좁은 영역 작은 글자 3배 확대",in.scaleX>=2.99);assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}}
-
- @Test public void finiteTextWaitStillEndsOnItsConfiguredDeadline()throws Exception{
-  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});Macro m=new Macro();m.startDelay=0;Step text=new Step("TEXT_WAIT");text.source="ACCESS";text.text="안내 대상";text.timeout=1500;text.waitForever=false;m.steps.add(text);h.main(()->h.svc.start(m));h.waitFor(()->queries.get()==1,4000,"유한 조회 시작");h.waitFor(()->!h.svc.running,4000,"유한 설정 시간 보존");assertEquals(0,taps.get());assertTrue(h.svc.logText(),h.svc.logText().contains("설정한 글자 대기 시간"));
- }
- @Test public void permissionFailureIsNotDisguisedAsTemporaryTimeout()throws Exception{
-  source.set(h.svc,(MacroService.ScreenSource)token->{throw new SecurityException("검사 권한 거부");});watch();h.waitFor(()->!h.svc.running,4000,"권한 오류 구분");assertEquals(0,taps.get());assertTrue(h.svc.logText().contains("검사 권한 거부"));assertFalse(h.svc.logText().contains("화면 정보 응답 복구 대기"));
- }
- @Test public void overlayAbaMovementInvalidatesAnOtherwiseIdenticalCapture()throws Exception{
-  OverlaySnapshot[] frames=new OverlaySnapshot[2];h.main(()->{frames[0]=h.svc.controller().captureMask();h.svc.controller().overlayChanged();h.svc.controller().overlayChanged();frames[1]=h.svc.controller().captureMask();});assertEquals(frames[0].areas,frames[1].areas);assertFalse("같은 좌표로 돌아와도 중간 변경은 폐기",frames[0].same(frames[1]));
- }
- @Test public void overlayMaskErasesOnlyCoveredPixelsAndTracksUnknownArea(){
-  Bitmap image=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLACK);OverlaySnapshot mask=new OverlaySnapshot(100,100,java.util.Arrays.asList(new Rect(20,30,50,60)));mask.mask(image);assertEquals(Color.WHITE,image.getPixel(30,40));assertEquals(Color.BLACK,image.getPixel(10,10));assertTrue(mask.intersects(new Rect(40,50,60,70)));assertFalse(mask.intersects(new Rect(0,0,10,10)));image.recycle();
- }
-
- @Test public void capturePreparationCreatesHudBeforeItsFirstScreenshot()throws Exception{Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{h.svc.controller().close();h.svc.running=true;h.svc.controller().show();h.svc.controller().captureLayoutPending();});assertNotNull("첫 캡처 전에 생성",field.get(h.svc.controller()));h.in.waitForIdleSync();View view=((RunHud)field.get(h.svc.controller())).gestureView();h.waitFor(()->view.getWidth()>0&&view.getHeight()>0,2000,"첫 회피 전 실제 레이아웃");assertEquals(View.VISIBLE,view.getVisibility());h.main(()->assertFalse(h.svc.controller().captureLayoutPending()));Field mode=FloatingController.class.getDeclaredField("captureMode");mode.setAccessible(true);assertFalse("준비만으로 캡처 모드를 켜지 않음",mode.getBoolean(h.svc.controller()));}
-
-}
+package kr.yunseok.touchmacro;
+import android.graphics.*;import android.view.*;import android.os.*;import org.junit.*;import static org.junit.Assert.*;import java.lang.reflect.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.runner.RunWith;
+@RunWith(AndroidJUnit4.class) public class Recovery34Test {
+ final GuidedFlowTest h=new GuidedFlowTest();Field source;MacroService.ScreenSource original;CountDownLatch release=new CountDownLatch(1);AtomicInteger queries=new AtomicInteger(),taps=new AtomicInteger();
+ @Before public void boot()throws Exception{h.boot();h.fixture();source=MacroService.class.getDeclaredField("accessibilitySource");source.setAccessible(true);original=(MacroService.ScreenSource)source.get(h.svc);h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));}
+ @After public void close()throws Exception{release.countDown();h.end();if(source!=null&&h.svc!=null)source.set(h.svc,original);if(h.svc!=null)h.main(()->h.svc.controller().setCaptureMode(false));}
+ void watch(){Macro m=new Macro();m.name="34차 복구";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);WatchConfig p=new WatchConfig();p.rule.text="안내 대상";p.rule.source="ACCESS";p.rule.immediate=true;p.targetPackage=h.a.getPackageName();p.startMs=0;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.intervalSeconds=60;p.repetitions=1;p.macroName=m.name;h.main(()->{Store.put(h.a,m);h.svc.startWatch(p);});}
+ @Test public void delayedAccessRecoversWithoutEndingWatchOrTouchingLateSnapshot()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{if(queries.incrementAndGet()==1)release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4400);assertTrue("화면 응답 지연이 지속 탐지를 종료하면 안 됨: "+h.svc.logText(),h.svc.running);assertEquals(0,taps.get());release.countDown();h.waitFor(()->taps.get()==1,7000,"새 조회 복구");assertTrue(queries.get()>=2);assertTrue(h.svc.watching);
+ }
+ @Test public void stopWhileAccessIsBlockedIsImmediateAndDoesNotQueueAnotherQuery()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4300);assertTrue(h.svc.running);h.main(()->h.svc.stop());assertFalse(h.svc.running);assertEquals(1,queries.get());release.countDown();SystemClock.sleep(400);assertEquals(0,taps.get());
+ }
+ @Test public void expandedHudKeepsSameViewVisibilityAndOpacityDuringCaptureAndTouch()throws Exception{
+  Macro m=new Macro();m.rounds=15;Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);h.main(()->h.svc.start(m));h.waitFor(()->h.svc.progressText()!=null,3000,"실행 시작");SystemClock.sleep(400);
+  Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());assertNotNull(hud);Method e=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);e.setAccessible(true);h.main(()->{try{e.invoke(hud,true);}catch(Exception x){throw new RuntimeException(x);}});h.in.waitForIdleSync();View view=hud.gestureView();float alpha=view.getAlpha();
+  for(int i=0;i<5;i++){h.main(()->h.svc.controller().setCaptureMode(true));assertSame(view,hud.gestureView());assertEquals("캡처 중 진행창이 사라짐",View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(true);hud.visible(true);});assertEquals("자동 터치 때도 깜빡이지 않음",alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(false);h.svc.controller().setCaptureMode(false);});}
+ }
+ @Test public void focusedInputGivesTwelvePixelTextThreeTimesSampling(){Bitmap raw=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);new Canvas(raw).drawColor(Color.WHITE);Step p=new Step();p.left=40;p.right=50;p.top=40;p.bottom=45;OcrInput in=OcrInput.prepare(raw,p);try{assertTrue("좁은 영역 작은 글자 3배 확대",in.scaleX>=2.99);assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}}
+
+ @Test public void finiteTextWaitStillEndsOnItsConfiguredDeadline()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});Macro m=new Macro();m.startDelay=0;Step text=new Step("TEXT_WAIT");text.source="ACCESS";text.text="안내 대상";text.timeout=1500;text.waitForever=false;m.steps.add(text);h.main(()->h.svc.start(m));h.waitFor(()->queries.get()==1,4000,"유한 조회 시작");h.waitFor(()->!h.svc.running,4000,"유한 설정 시간 보존");assertEquals(0,taps.get());assertTrue(h.svc.logText(),h.svc.logText().contains("설정한 글자 대기 시간"));
+ }
+ @Test public void permissionFailureIsNotDisguisedAsTemporaryTimeout()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{throw new SecurityException("검사 권한 거부");});watch();h.waitFor(()->!h.svc.running,4000,"권한 오류 구분");assertEquals(0,taps.get());assertTrue(h.svc.logText().contains("검사 권한 거부"));assertFalse(h.svc.logText().contains("화면 정보 응답 복구 대기"));
+ }
+ @Test public void overlayAbaMovementInvalidatesAnOtherwiseIdenticalCapture()throws Exception{
+  OverlaySnapshot[] frames=new OverlaySnapshot[2];h.main(()->{frames[0]=h.svc.controller().captureMask();h.svc.controller().overlayChanged();h.svc.controller().overlayChanged();frames[1]=h.svc.controller().captureMask();});assertEquals(frames[0].areas,frames[1].areas);assertFalse("같은 좌표로 돌아와도 중간 변경은 폐기",frames[0].same(frames[1]));
+ }
+ @Test public void overlayMaskErasesOnlyCoveredPixelsAndTracksUnknownArea(){
+  Bitmap image=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLACK);OverlaySnapshot mask=new OverlaySnapshot(100,100,java.util.Arrays.asList(new Rect(20,30,50,60)));mask.mask(image);assertEquals(Color.WHITE,image.getPixel(30,40));assertEquals(Color.BLACK,image.getPixel(10,10));assertTrue(mask.intersects(new Rect(40,50,60,70)));assertFalse(mask.intersects(new Rect(0,0,10,10)));image.recycle();
+ }
+
+ @Test public void capturePreparationCreatesHudBeforeItsFirstScreenshot()throws Exception{Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{h.svc.controller().close();h.svc.running=true;h.svc.controller().setVisible(true);h.svc.controller().show();h.svc.controller().captureLayoutPending();});assertNotNull("첫 캡처 전에 생성",field.get(h.svc.controller()));h.in.waitForIdleSync();View view=((RunHud)field.get(h.svc.controller())).gestureView();h.waitFor(()->view.getWidth()>0&&view.getHeight()>0,2000,"첫 회피 전 실제 레이아웃");assertEquals(View.VISIBLE,view.getVisibility());h.main(()->assertFalse(h.svc.controller().captureLayoutPending()));Field mode=FloatingController.class.getDeclaredField("captureMode");mode.setAccessible(true);assertFalse("준비만으로 캡처 모드를 켜지 않음",mode.getBoolean(h.svc.controller()));}
+
+}
--- /dev/null
+++ 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/VisibleControls39PatchTest.java
@@ -0,0 +1,137 @@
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
+public class VisibleControls39PatchTest {
+    private final GuidedFlowTest h=new GuidedFlowTest();
+
+    @Test public void selectedAreaKeepsControlsDuringRealCaptures() throws Exception {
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
+            Macro macro=new Macro();macro.name="39차 수정본 화면 제어 실측";
+            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
+            WatchConfig watch=new WatchConfig();
+            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
+            watch.rule.left=20;watch.rule.right=80;watch.rule.top=25;watch.rule.bottom=43;
+            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
+            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
+            h.main(()->{Store.put(h.a,macro);WatchStore.save(h.a,watch);});
+            h.svc.showControls();
+            // This fixture stays inside PXE and bypasses the normal Activity.onPause.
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
+            Rect[] before=new Rect[1];
+            AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
+            h.main(()->{
+                assertEquals("0/3",h.svc.compactCounter());
+                assertFalse(h.svc.controller().detectionNotificationOnly());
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
+            assertHeader(play,pause,stop,expand);
+            h.screenshot("39p_selected_area.png");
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
+            h.screenshot("39p_expanded_details.png");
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
+            android.util.Log.i("PXE_CONTROLS39P_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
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
--- 39차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
+++ 47차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
@@ -23,7 +23,7 @@
         h.fixture();
         h.main(() -> {
             h.svc.controller().close();
-            Ui.prefs(h.a).edit().putBoolean("hud_expanded", true)
+            Ui.prefs(h.a).edit().putBoolean("hud_details_expanded", true)
                 .putInt("hud_x", Math.round(h.screenX(170))).putInt("hud_y", Math.round(h.screenY(900))).commit();
             Macro macro = new Macro();
             macro.rounds = 3;
@@ -42,7 +42,7 @@
 
     @After public void close() {
         h.end();
-        h.main(() -> Ui.prefs(h.a).edit().remove("hud_expanded").remove("hud_x").remove("hud_y").commit());
+        h.main(() -> Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("hud_x").remove("hud_y").commit());
     }
 
     @Test public void statusSymbolUpdatesBesideLiveCounter() throws Exception {
--- 39차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 47차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -28,7 +28,16 @@
   if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
   owner.restartWatch(WatchStore.load(owner));
  }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible&&!detectionNotificationOnly);}}
+ void playDetection(){
+  if(recording)return;
+  if(owner.running){if(owner.paused)owner.togglePause();return;}
+  try{startDetection();}catch(Exception e){toast(e.getMessage());}
+ }
+ private void updateHud(){
+  if(panel==null)return;
+  if(hud==null&&(owner.running||owner.hasRunStats()||Ui.prefs(owner).contains("watch_config")))hud=new RunHud(owner);
+  if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible&&!detectionNotificationOnly);}
+ }
  public void showSetupCoach(String kind){
   if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
   show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
@@ -145,11 +154,13 @@
   if(hudTarget!=null&&!hudTarget.equals(hudBox))hud.moveForDetection(hudTarget.left-hudBox.left,hudTarget.top-hudBox.top);
   return true;
  }
- boolean ensureDetectionWidgetsClear(){
+ boolean detectionWidgetsOverlap(){
   if(detectionRegions.isEmpty()||detectionNotificationOnly)return false;
   View hudView=hud==null?null:hud.gestureView();
-  if(intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView)))return switchDetectionToNotification();
-  return false;
+  return intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView));
+ }
+ boolean ensureDetectionWidgetsClear(){
+  return detectionWidgetsOverlap()&&switchDetectionToNotification();
  }
  private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
  boolean canMoveDuringDetection(View widget,int dx,int dy){
--- 39차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 47차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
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
+++ 47차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -1,146 +1,181 @@
-package kr.yunseok.touchmacro;
-import android.content.*;
-import android.graphics.PixelFormat;
-import android.text.TextUtils;
-import android.view.*;
-import android.widget.*;
-
-/** 반복 수만 보이는 이동식 위젯이며, 화살표를 눌렀을 때만 상세를 펼칩니다. */
-public final class RunHud {
-    private final MacroService owner;
-    private final WindowManager wm;
-    private LinearLayout view,details,shortcuts;
-    private ScrollView detailScroll;
-    private TextView indicator,counter,phase,reader,previous,next,cycle,total;
-    private ImageButton expand;
-    private Button target;
-    private WindowManager.LayoutParams params;
-    private boolean expanded,gesturePassThrough;
-    private boolean darkTheme;
-    private String shortcutState="",watchState="",wordState="",activeState="";
-    private int screenWidth,screenHeight;
-    public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
-    private int dp(float value){return Ui.dp(owner,value);}
-    private ImageButton icon(Context c,int drawable,String description){
-        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setColorFilter(Ui.ink(c));b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,10));b.setContentDescription(description);return b;
-    }
-    private void build(boolean visible){
-        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_expanded",false);
-        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
-        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
-        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
-        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
-        header.addView(indicator,new LinearLayout.LayoutParams(dp(22),-1));drag(indicator);
-        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
-        expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(36),-1));expand.setOnClickListener(v->setExpanded(!expanded));
-        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
-        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
-        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
-        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
-        phase=detailRow(c,"현재");
-        reader=detailRow(c,"인식");
-        previous=detailRow(c,"직전");
-        next=detailRow(c,"대기");
-        cycle=detailRow(c,"한 바퀴");
-        total=detailRow(c,"전체");
-        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);target.setMaxLines(1);target.setEllipsize(TextUtils.TruncateAt.END);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
-        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
-        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
-        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
-        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
-        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
-    }
-    private TextView detailRow(Context context,String caption){
-        LinearLayout row=new LinearLayout(context);
-        row.setGravity(Gravity.CENTER_VERTICAL);
-        row.setBaselineAligned(true);
-        row.setPadding(0,dp(2),0,dp(2));
-        float fontScale=context.getResources().getConfiguration().fontScale;
-        details.addView(row,new LinearLayout.LayoutParams(-1,dp(23*Math.max(1f,fontScale))));
-        TextView label=new TextView(context);
-        label.setText(caption);
-        label.setTextSize(12);
-        label.setTextColor(Ui.muted(context));
-        label.setLines(1);
-        row.addView(label,new LinearLayout.LayoutParams(dp(48*Math.min(1.6f,fontScale)),-2));
-
-        TextView value=new TextView(context);
-        value.setTextSize(13);
-        value.setTextColor(Ui.ink(context));
-        value.setLines(1);
-        value.setEllipsize(TextUtils.TruncateAt.END);
-        row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
-        return value;
-    }
-    private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
-    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
-    private void applyExpanded(){detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);expand.setRotation(expanded?270:90);expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");}
-    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
-    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
-    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
-    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
-        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
-            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
-            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){int beforeX=params.x,beforeY=params.y;params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();
-                if(!owner.controller().canMoveDuringDetection(view,params.x-beforeX,params.y-beforeY)){params.x=beforeX;params.y=beforeY;return true;}
-                owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
-            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
-            case MotionEvent.ACTION_CANCEL:return true;
-            default:return false;
-        }}
-    });}
-    void moveForDetection(int dx,int dy){
-        if(view==null||!view.isAttachedToWindow())return;
-        params.x+=dx;params.y+=dy;
-        owner.controller().overlayChanged();
-        wm.updateViewLayout(view,params);
-    }
-    void restoreDetectionPosition(){
-        if(view==null||!view.isAttachedToWindow())return;
-        params.x=Ui.prefs(owner).getInt("hud_x",dp(12));
-        params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));
-        clamp();
-        wm.updateViewLayout(view,params);
-    }
-    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});}
-    private String updateIndicator(){
-        String status=owner.status;
-        String label,symbol;
-        int color;
-        if(owner.paused){label="일시정지";symbol="Ⅱ";color=Ui.accent(owner);}
-        else if(owner.running){
-            boolean searching=owner.watching&&!"매크로 실행".equals(owner.watchPhase);
-            label=searching?"탐지 또는 대기 중":"실행 중";
-            symbol=searching?"◉":"▶";color=Ui.accent(owner);
-        }else if(status.startsWith("탐지 중단")||status.startsWith("중단")){
-            label="오류로 중단";symbol="!";color=Ui.ink(owner);
-        }else if("완료".equals(status)){label="완료";symbol="✓";color=Ui.ink(owner);}
-        else{label="정지";symbol="■";color=Ui.muted(owner);}
-        Ui.textIfChanged(indicator,symbol);
-        if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
-        return label;
-    }
-    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);int color=owner.paused?Ui.muted(owner):Ui.ink(owner);if(counter.getCurrentTextColor()!=color)counter.setTextColor(color);android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
-    public void update(boolean visible){
-        if(view!=null&&darkTheme!=Ui.dark(owner))close();
-        if(view==null)build(visible);
-        if(view==null)return;
-        fitScreen();
-        refreshState();
-        if(expanded){
-            Ui.textIfChanged(phase,owner.hudPhase());
-            Ui.textIfChanged(reader,owner.hudReader());
-            Ui.textIfChanged(previous,owner.hudPrevious());
-            Ui.textIfChanged(next,owner.hudNext());
-            Ui.textIfChanged(cycle,owner.hudCycle());
-            Ui.textIfChanged(total,owner.hudTotal());
-        }
-        visible(visible);
-    }
-    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
-    View gestureView(){return view;}
-    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
-    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
-}
+package kr.yunseok.touchmacro;
+import android.content.*;
+import android.graphics.PixelFormat;
+import android.text.TextUtils;
+import android.view.*;
+import android.widget.*;
+
+/** 이동식 조작부. 상세 내용은 화살표로 열고 닫습니다. */
+public final class RunHud {
+    private final MacroService owner;
+    private final WindowManager wm;
+    private LinearLayout view,details,shortcuts;
+    private ScrollView detailScroll;
+    private TextView indicator,counter,phase,reader,previous,next,cycle,total;
+    private ImageButton expand, play, pause, stop;
+    private Button target;
+    private WindowManager.LayoutParams params;
+    private boolean expanded,gesturePassThrough;
+    private boolean darkTheme;
+    private String shortcutState="",watchState="",wordState="",activeState="";
+    private int screenWidth,screenHeight;
+    public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
+    private int dp(float value){return Ui.dp(owner,value);}
+    private ImageButton icon(Context c,int drawable,String description){
+        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setColorFilter(Ui.ink(c));b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,10));b.setContentDescription(description);return b;
+    }
+    private void build(boolean visible){
+        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_details_expanded",false);
+        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
+        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
+        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
+        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
+        header.addView(indicator,new LinearLayout.LayoutParams(dp(16),-1));drag(indicator);
+        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1.25f));drag(counter);
+        play=headerButton(c,header,R.drawable.pxe_control_play,"글자 탐지 시작");
+        play.setOnClickListener(v->owner.controller().playDetection());
+        pause=headerButton(c,header,R.drawable.pxe_control_pause,"일시정지");
+        pause.setOnClickListener(v->{if(owner.running&&!owner.paused)owner.togglePause();});
+        stop=headerButton(c,header,R.drawable.pxe_control_stop,"정지");
+        stop.setOnClickListener(v->owner.stop());
+        expand=headerButton(c,header,R.drawable.pxe_dropdown,"진행 상세 펼치기");
+        expand.setOnClickListener(v->setExpanded(!expanded));
+        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
+        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
+        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
+        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
+        phase=detailRow(c,"현재");
+        reader=detailRow(c,"인식");
+        previous=detailRow(c,"직전");
+        next=detailRow(c,"대기");
+        cycle=detailRow(c,"한 바퀴");
+        total=detailRow(c,"전체");
+        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);target.setMaxLines(1);target.setEllipsize(TextUtils.TruncateAt.END);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
+        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
+        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
+        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
+        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
+        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
+    }
+    private TextView detailRow(Context context,String caption){
+        LinearLayout row=new LinearLayout(context);
+        row.setGravity(Gravity.CENTER_VERTICAL);
+        row.setBaselineAligned(true);
+        row.setPadding(0,dp(2),0,dp(2));
+        float fontScale=context.getResources().getConfiguration().fontScale;
+        details.addView(row,new LinearLayout.LayoutParams(-1,dp(23*Math.max(1f,fontScale))));
+        TextView label=new TextView(context);
+        label.setText(caption);
+        label.setTextSize(12);
+        label.setTextColor(Ui.muted(context));
+        label.setLines(1);
+        row.addView(label,new LinearLayout.LayoutParams(dp(48*Math.min(1.6f,fontScale)),-2));
+
+        TextView value=new TextView(context);
+        value.setTextSize(13);
+        value.setTextColor(Ui.ink(context));
+        value.setLines(1);
+        value.setEllipsize(TextUtils.TruncateAt.END);
+        row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
+        return value;
+    }
+    private ImageButton headerButton(Context c,LinearLayout header,int drawable,String description){
+        ImageButton button=icon(c,drawable,description);
+        button.setPadding(dp(8),dp(10),dp(8),dp(10));
+        header.addView(button,new LinearLayout.LayoutParams(0,-1,1));
+        return button;
+    }
+    private int width(){
+        return Math.min(dp(expanded?280:192),owner.size()[0]-dp(16));
+    }
+    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
+    private void applyExpanded(){
+        detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);
+        expand.setImageResource(expanded?R.drawable.pxe_fold_up:R.drawable.pxe_dropdown);
+        expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");
+    }
+    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_details_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
+    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
+    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
+    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
+        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
+            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
+            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){int beforeX=params.x,beforeY=params.y;params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();
+                if(!owner.controller().canMoveDuringDetection(view,params.x-beforeX,params.y-beforeY)){params.x=beforeX;params.y=beforeY;return true;}
+                owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
+            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
+            case MotionEvent.ACTION_CANCEL:return true;
+            default:return false;
+        }}
+    });}
+    void moveForDetection(int dx,int dy){
+        if(view==null||!view.isAttachedToWindow())return;
+        int[] location=new int[2];
+        view.getLocationOnScreen(location);
+        params.x=location[0]+dx;
+        params.y=location[1]+dy;
+        clamp();
+        owner.controller().overlayChanged();
+        wm.updateViewLayout(view,params);
+    }
+    void restoreDetectionPosition(){
+        if(view==null||!view.isAttachedToWindow())return;
+        params.x=Ui.prefs(owner).getInt("hud_x",dp(12));
+        params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));
+        clamp();
+        wm.updateViewLayout(view,params);
+    }
+    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});}
+    private String updateIndicator(){
+        String status=owner.status;
+        String label,symbol;
+        int color;
+        if(owner.paused){label="일시정지";symbol="Ⅱ";color=Ui.accent(owner);}
+        else if(owner.running){
+            boolean searching=owner.watching&&!"매크로 실행".equals(owner.watchPhase);
+            label=searching?"탐지 또는 대기 중":"실행 중";
+            symbol=searching?"◉":"▶";color=Ui.accent(owner);
+        }else if(status.startsWith("탐지 중단")||status.startsWith("중단")){
+            label="오류로 중단";symbol="!";color=Ui.ink(owner);
+        }else if("완료".equals(status)){label="완료";symbol="✓";color=Ui.ink(owner);}
+        else{label="정지";symbol="■";color=Ui.muted(owner);}
+        Ui.textIfChanged(indicator,symbol);
+        if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
+        return label;
+    }
+    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);int color=owner.paused?Ui.muted(owner):Ui.ink(owner);if(counter.getCurrentTextColor()!=color)counter.setTextColor(color);android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
+    public void update(boolean visible){
+        if(view!=null&&darkTheme!=Ui.dark(owner))close();
+        if(view==null)build(visible);
+        if(view==null)return;
+        fitScreen();
+        refreshState();
+        boolean running=owner.running;
+        boolean paused=owner.paused;
+        updateButton(play,!owner.controller().recording&&(!running||paused));
+        updateButton(pause,running&&!paused);
+        updateButton(stop,running);
+        String playLabel=running?"계속 실행":"글자 탐지 시작";
+        if(!TextUtils.equals(play.getContentDescription(),playLabel))play.setContentDescription(playLabel);
+        if(expanded){
+            Ui.textIfChanged(phase,owner.hudPhase());
+            Ui.textIfChanged(reader,owner.hudReader());
+            Ui.textIfChanged(previous,owner.hudPrevious());
+            Ui.textIfChanged(next,owner.hudNext());
+            Ui.textIfChanged(cycle,owner.hudCycle());
+            Ui.textIfChanged(total,owner.hudTotal());
+        }
+        visible(visible);
+    }
+    private void updateButton(ImageButton button,boolean enabled){
+        if(button.isEnabled()==enabled)return;
+        button.setEnabled(enabled);
+        button.setAlpha(enabled?1f:0.52f);
+    }
+    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
+    View gestureView(){return view;}
+    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
+    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
+}
--- /dev/null
+++ 47차/source/app/src/main/res/drawable/pxe_fold_up.xml
@@ -0,0 +1 @@
+<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#00000000" android:strokeColor="#17243B" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M6,15L12,9L18,15"/></vector>
--- 39차/source/tools/project_paths.py
+++ 47차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""39차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""47차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '39차':
+if _source.parent.name == '47차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build39' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build39patch' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('39차 기준 소스 또는 실제 build39 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '39차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build39/source')))
-DELIVERY = PROJECT / '39차'
+    raise RuntimeError('47차 기준 소스 또는 실제 build39patch 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '47차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build47/source')))
+DELIVERY = PROJECT / '47차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
