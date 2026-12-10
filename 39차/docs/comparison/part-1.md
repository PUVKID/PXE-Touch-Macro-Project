# Source comparison

```diff
--- 38차/source/README.md
+++ 39차/source/README.md
@@ -1,7 +1,5 @@
-# PXE 38차 · 3.8.0 소스
+# PXE 39차 · 3.9.0 소스
 
-캡처와 자동 터치 동안 진행창은 같은 위치·불투명도를 유지합니다. 실제 보이는 픽셀만 OCR에 사용합니다. 픽셀이 위젯 뒤에 있고 앱이 화면 정보로 글자를 제공하지 않으면 가림 해제 뒤 이어집니다.
-
-확장 진행창은 단계·인식·직전 동작과 시간 정보를 고정 행에 표시합니다. 자세한 실행 기록은 앱에 남습니다.
+실행 전에 글자 인식에 쓰는 모든 설정 영역을 피해서 진행창과 단축창을 배치합니다. 두 창이 들어갈 공간이 부족하면 같은 실행이 끝날 때까지 Android 알림에서 진행 상태와 제어를 제공합니다.
 
 [빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 38차/source/app/build.gradle
+++ 39차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 38; versionName '3.8.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 39; versionName '3.9.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- /dev/null
+++ 39차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
@@ -0,0 +1,63 @@
+package kr.yunseok.touchmacro;
+
+import android.app.Notification;
+import android.app.NotificationManager;
+import android.graphics.Rect;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.util.Arrays;
+import java.util.List;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class DetectionLayout39Test {
+    private final GuidedFlowTest h=new GuidedFlowTest();
+
+    @Test public void sixPriorityAreasRemainClearAndPlacementIsStable() {
+        Rect screen=new Rect(0,0,320,600);
+        List<Rect> priorities=Arrays.asList(new Rect(0,0,200,110),new Rect(0,120,200,220),
+            new Rect(0,230,200,330),new Rect(0,340,200,420),new Rect(0,430,200,510),new Rect(0,520,200,600));
+        Rect candidate=DetectionPlacement.nearest(new Rect(12,230,112,390),screen,priorities);
+        assertNotNull(candidate);
+        assertFalse(DetectionPlacement.intersects(candidate,priorities));
+        assertEquals(candidate,DetectionPlacement.nearest(candidate,screen,priorities));
+        assertNull(DetectionPlacement.nearest(new Rect(12,20,112,180),screen,Arrays.asList(screen)));
+    }
+
+    @Test public void fullScreenReadsAndNotificationActionsControlTheSameRun() throws Exception {
+        h.boot();h.fixture();
+        try {
+            AtomicInteger taps=new AtomicInteger();
+            h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
+            Macro m=new Macro();m.startDelay=0;
+            Step text=new Step("TEXT_TAP");text.source="OCR";text.text="안내 대상";
+            text.immediate=true;text.waitForever=true;text.after=0;m.steps.add(text);
+            Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);
+            h.main(()->h.svc.start(m));
+            h.waitFor(()->taps.get()==1,12000,"가림 없는 전체 화면 실제 OCR 클릭");
+            h.main(()->{
+                assertTrue(h.svc.controller().detectionNotificationOnly());
+                assertTrue(h.svc.controller().captureMask().areas.isEmpty());
+            });
+            NotificationManager manager=h.a.getSystemService(NotificationManager.class);
+            Notification[] ongoing=new Notification[1];
+            h.waitFor(()->{
+                for(android.service.notification.StatusBarNotification entry:manager.getActiveNotifications())
+                    if(entry.getId()==20&&entry.getNotification().actions!=null){ongoing[0]=entry.getNotification();return true;}
+                return false;
+            },4000,"실행 알림");
+            Notification.Action pause=ongoing[0].actions[0],stop=ongoing[0].actions[1];
+            assertEquals("일시정지 / 계속",pause.title.toString());
+            assertEquals("정지",stop.title.toString());
+            pause.actionIntent.send();
+            h.waitFor(()->h.svc.paused,2500,"알림 일시정지");
+            pause.actionIntent.send();
+            h.waitFor(()->!h.svc.paused,2500,"알림 계속");
+            stop.actionIntent.send();
+            h.waitFor(()->!h.svc.running,2500,"알림 정지");
+            assertEquals(1,taps.get());
+        } finally {h.end();}
+    }
+}
--- 38차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
+++ 39차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
@@ -5,8 +5,21 @@
  @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());});screen=MacroService.class.getDeclaredField("screenshotSource");screen.setAccessible(true);original=(MacroService.ScreenshotSource)screen.get(h.svc);engine=MacroService.class.getDeclaredField("recognizer");engine.setAccessible(true);originalEngine=(com.google.mlkit.vision.text.TextRecognizer)engine.get(h.svc);engine.set(h.svc,Proxy.newProxyInstance(com.google.mlkit.vision.text.TextRecognizer.class.getClassLoader(),new Class<?>[]{com.google.mlkit.vision.text.TextRecognizer.class},(proxy,method,args)->{Object result=method.invoke(originalEngine,args);if(method.getName().equals("process")){recognitions.incrementAndGet();((com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>)result).addOnSuccessListener(Runnable::run,text->latestText=text.getText());}return result;}));screen.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});}
  @After public void close()throws Exception{if(h.a!=null){h.screenshot("34_overlay_"+caseName.getMethodName()+".png");org.json.JSONObject data=new org.json.JSONObject().put("captures",captures.get()).put("recognitions",recognitions.get()).put("ocr",latestText).put("entry_text",h.entry.getText().toString()).put("entry_attached",h.entry.isAttachedToWindow()).put("entry_shown",h.entry.isShown()).put("log",h.svc==null?"":h.svc.logText());Field input=MacroService.class.getDeclaredField("lastOcrInput");input.setAccessible(true);OcrInput last=(OcrInput)input.get(h.svc);if(last!=null)data.put("input_source",last.source.toString()).put("input_width",last.inputWidth).put("input_height",last.inputHeight).put("scale_x",last.scaleX);try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_overlay_"+caseName.getMethodName()+".json"))){out.write(data.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}h.end();if(engine!=null&&h.svc!=null)engine.set(h.svc,originalEngine);if(screen!=null&&h.svc!=null)screen.set(h.svc,original);if(profile!=null)WatchStore.blocked(h.a,profile,false);}
  void start(boolean blocked,boolean narrow)throws Exception{Macro m=new Macro();m.name="가림 검사";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);profile=new WatchConfig();profile.rule.text="ZXQ991실험";profile.rule.match="CONTAINS";profile.rule.source="OCR";profile.rule.immediate=true;profile.targetPackage=h.a.getPackageName();profile.macroName=m.name;profile.startMs=0;profile.entryMs=300;profile.returnMs=300;profile.settleMs=300;profile.intervalSeconds=60;profile.repetitions=1;profile.rearmMs=1000;profile.preventDuplicate=blocked;if(narrow){profile.rule.left=18;profile.rule.top=25;profile.rule.right=85;profile.rule.bottom=42;}h.main(()->{Store.put(h.a,m);WatchStore.blocked(h.a,profile,blocked);h.svc.startWatch(profile);});h.waitFor(()->captures.get()>=1,12000,"캡처 시작");Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{try{RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);Method expand=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);expand.setAccessible(true);expand.invoke(hud,true);}catch(Exception e){throw new RuntimeException(e);}});}
- @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false,false);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001||view.getTransitionAlpha()!=1f)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
- @Test public void maskedAbsenceKeepsLockUntilUserMovesOrHidesHud()throws Exception{start(true,false);h.waitFor(()->captures.get()>=3,12000,"가림 관측");assertTrue(WatchStore.blocked(h.a,profile));h.main(()->h.svc.controller().setVisible(false));h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"가림 없는 실제 부재 확인");h.main(()->h.entry.setText("ZXQ991실험"));h.waitFor(()->taps.get()==1,12000,"진짜 재등장 · OCR="+latestText);assertEquals(1,taps.get());}
+ @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false,true);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001||view.getTransitionAlpha()!=1f)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
+ @Test public void fullScreenAbsenceRearmsWithoutTouchingOverlayControls()throws Exception{
+  start(true,false);
+  h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"전체 화면 실제 부재 관측");
+  h.main(()->h.entry.setText("ZXQ991실험"));
+  h.waitFor(()->taps.get()==1,12000,"실제 재등장 · OCR="+latestText);
+  assertEquals(1,taps.get());
+ }
 
- @Test public void finiteBranchWaitsForActualUncoveredAbsence()throws Exception{Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.waitForever=false;m.steps.add(branch);Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);h.main(()->h.svc.start(m));h.waitFor(()->h.svc.progressText().contains("가림 해소 대기"),12000,"가린 화면에서 분기 보류");assertEquals(0,taps.get());h.main(()->h.svc.controller().setVisible(false));h.waitFor(()->!h.svc.running,12000,"가림 해소 뒤 유한 분기");assertEquals("실제로 가림을 해소한 화면에서 없음 분기 실행",1,taps.get());}
+ @Test public void finiteBranchUsesUncoveredFullScreen()throws Exception{
+  Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");
+  branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;m.steps.add(branch);
+  Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));
+  tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);
+  h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"가림 없는 전체 화면의 없음 분기");
+  assertEquals(1,taps.get());
+ }
 }
--- 38차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
+++ 39차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
@@ -57,57 +57,46 @@
         h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
     }
 
-    @Test public void coveredOcrWaitsWithVisibleHudThenUsesFreshFrameAfterDrag() throws Exception {
-        AtomicInteger taps = new AtomicInteger();
-        Button[] button = new Button[1];
-        h.main(() -> {
+    @Test public void narrowProtectedAreaRelocatesHudOnceThenTapsRealText() throws Exception {
+        AtomicInteger taps=new AtomicInteger();
+        Button[] button=new Button[1];
+        Rect[] originallyCovered=new Rect[1];
+        h.main(()->{
             h.svc.stop();
-            FrameLayout fixture = new FrameLayout(h.a); fixture.setBackgroundColor(0xfffafafa);
+            FrameLayout fixture=new FrameLayout(h.a);fixture.setBackgroundColor(0xfffafafa);
             h.a.setContentView(fixture);
-            Rect overlay = h.bounds(hud.gestureView());
-            int[] origin = new int[2]; fixture.getLocationOnScreen(origin);
-            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
-                Math.round(h.screenX(300)), Math.round(h.screenY(110)));
-            layout.leftMargin = overlay.left + Math.round(h.screenX(45))-origin[0];
-            layout.topMargin = overlay.top + Math.round(h.screenY(115))-origin[1];
-            button[0] = new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
-            button[0].setOnClickListener(v -> taps.incrementAndGet());fixture.addView(button[0],layout);
+            Rect overlay=h.bounds(hud.gestureView());
+            int[] origin=new int[2];fixture.getLocationOnScreen(origin);
+            FrameLayout.LayoutParams layout=new FrameLayout.LayoutParams(
+                Math.round(h.screenX(300)),Math.round(h.screenY(110)));
+            layout.leftMargin=overlay.left+Math.round(h.screenX(45))-origin[0];
+            layout.topMargin=overlay.top+Math.round(h.screenY(115))-origin[1];
+            button[0]=new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
+            button[0].setOnClickListener(v->taps.incrementAndGet());fixture.addView(button[0],layout);
         });
         h.in.waitForIdleSync();
-        h.main(() -> {
-            Rect overlay=h.bounds(hud.gestureView()), target=h.bounds(button[0]);
-            assertTrue(overlay+" physically covers "+target,overlay.contains(target.centerX(),target.centerY()));
+        h.main(()->{
+            originallyCovered[0]=h.bounds(button[0]);
+            assertTrue(h.bounds(hud.gestureView()).contains(originallyCovered[0].centerX(),originallyCovered[0].centerY()));
         });
-        Macro macro = new Macro();macro.startDelay=0;
-        Step text = new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";
-        text.waitForever=true;text.immediate=true;text.after=0;macro.steps.add(text);
-        h.main(() -> h.svc.start(macro));
-        h.waitFor(() -> h.svc.progressText().contains("가림 해소 대기"),12000,"실제 OCR 뒤 가림 대기");
-        Rect[] start=new Rect[1];
-        h.main(()->start[0]=h.bounds(hud.gestureView()));
-        float alpha=hud.gestureView().getAlpha();
-        AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
-        java.util.concurrent.atomic.AtomicBoolean active=new java.util.concurrent.atomic.AtomicBoolean(true);
-        h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){
-            public void doFrame(long timestamp){
-                if(!active.get())return;
-                View v=hud.gestureView();
-                frames.incrementAndGet();
-                if(v.getVisibility()!=View.VISIBLE||v.getTransitionAlpha()!=1f||v.getAlpha()!=alpha||!start[0].equals(h.bounds(v)))changes.incrementAndGet();
-                android.view.Choreographer.getInstance().postFrameCallback(this);
-            }
-        }));
-        SystemClock.sleep(2000);
-        active.set(false);
-        assertTrue(frames.get()>=30);
-        assertEquals("캡처 동안 가시성·불투명도·좌표 유지",0,changes.get());
-        assertEquals(0,taps.get());
-        assertTrue(h.svc.running);
-        Rect b=start[0];
-        h.drag(b.centerX(),b.top+Ui.dp(h.a,18),b.centerX(),b.top+Math.round(h.screenY(610)));
-        h.waitFor(() -> !h.svc.running,15000,"위젯 이동 후 실제 글자 터치");
-        assertEquals(h.svc.logText(),1,taps.get());
-        android.util.Log.i("PXE_HUD38_QA","frames="+frames.get()+" changes="+changes.get()+" taps="+taps.get());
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
+            assertFalse(h.svc.controller().detectionNotificationOnly());
+            placed[0]=h.bounds(hud.gestureView());
+            assertFalse(Rect.intersects(desired,placed[0]));
+            assertFalse(h.svc.controller().captureMask().intersects(desired));
+        });
+        SystemClock.sleep(400);
+        h.main(()->assertEquals(placed[0],h.bounds(hud.gestureView())));
     }
 
     @Test public void detailRowsKeepColumnAndHeightWithLongMessage() throws Exception {
--- /dev/null
+++ 39차/source/app/src/main/java/kr/yunseok/touchmacro/DetectionPlacement.java
@@ -0,0 +1,43 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.Rect;
+import java.util.List;
+import java.util.TreeSet;
+
+final class DetectionPlacement {
+    private DetectionPlacement() {}
+
+    static boolean intersects(Rect bounds, List<Rect> areas) {
+        for (Rect area : areas) if (Rect.intersects(bounds, area)) return true;
+        return false;
+    }
+
+    static Rect nearest(Rect preferred, Rect screen, List<Rect> reserved) {
+        int width = preferred.width(), height = preferred.height();
+        if (width <= 0 || height <= 0 || width > screen.width() || height > screen.height()) return null;
+        if (screen.contains(preferred) && !intersects(preferred, reserved)) return new Rect(preferred);
+
+        TreeSet<Integer> xs = new TreeSet<>(), ys = new TreeSet<>();
+        xs.add(screen.left); xs.add(screen.right - width);
+        ys.add(screen.top); ys.add(screen.bottom - height);
+        xs.add(Math.max(screen.left, Math.min(preferred.left, screen.right - width)));
+        ys.add(Math.max(screen.top, Math.min(preferred.top, screen.bottom - height)));
+        for (Rect area : reserved) {
+            xs.add(area.left - width); xs.add(area.right);
+            ys.add(area.top - height); ys.add(area.bottom);
+        }
+        Rect best = null;
+        long bestDistance = Long.MAX_VALUE;
+        for (int x : xs) for (int y : ys) {
+            Rect candidate = new Rect(x, y, x + width, y + height);
+            if (!screen.contains(candidate) || intersects(candidate, reserved)) continue;
+            long dx = x - (long) preferred.left, dy = y - (long) preferred.top;
+            long distance = dx * dx + dy * dy;
+            if (distance < bestDistance) {
+                best = candidate;
+                bestDistance = distance;
+            }
+        }
+        return best;
+    }
+}
--- 38차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 39차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -10,7 +10,9 @@
 public final class FloatingController {
  private final MacroService owner;private final WindowManager wm;private final Handler h=new Handler(Looper.getMainLooper());
  private View panel,capture,highlight;private RegionPicker regionPicker;private TextView status;private Button play;private SetupCoach coach;private boolean guidedRecording=false;private RunHud hud;
- private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false;
+ private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionNotificationOnly=false;
+ private final ArrayList<Rect> detectionRegions=new ArrayList<>();
+ private String notificationState="";
  public boolean recording=false;private boolean once=false;private int replace=-1;private long session=0;private boolean collapsed=true, visible=true,disposed=false,gesturePassThrough=false,hudGesturePassThrough=false;private long lastReplayEnd=0;private int lastRecorded=-1;
  public FloatingController(MacroService s){owner=s;wm=(WindowManager)s.getSystemService(Context.WINDOW_SERVICE);}
  private Context ctx(){return Ui.themed(owner);}private int dp(float v){return Ui.dp(owner,v);}private int scaled(float v){return dp(v*Ui.prefs(owner).getInt("scale",100)/100f);}
@@ -20,13 +22,13 @@
  private boolean usable(){return !disposed&&owner.connectionActive();}
  public void show(){if(!usable()||panel!=null)return;KeepAliveService.show(owner);build();if(panel!=null)h.post(ticker);}
  public void refresh(){if(!usable()||panel==null)return;removePanel();build();}
- private final Runnable ticker=new Runnable(){@Override public void run(){if(!usable()||panel==null)return;if(builtRunning!=owner.running)refresh();if(!usable()||panel==null)return;Ui.textIfChanged(status,caption());updatePlay();updateHud();h.postDelayed(this,250);}};
+ private final Runnable ticker=new Runnable(){@Override public void run(){if(!usable()||panel==null)return;if(builtRunning!=owner.running)refresh();if(!usable()||panel==null)return;Ui.textIfChanged(status,caption());updatePlay();updateHud();updateDetectionNotification();h.postDelayed(this,250);}};
  private void updatePlay(){if(play!=null){if(recording){Ui.textIfChanged(play,"완료");}else Ui.controlIcon(play,!owner.running||owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);String description=recording?"녹화 완료":!owner.running?"글자 탐지 시작":owner.paused?"계속 실행":"일시정지";if(!android.text.TextUtils.equals(play.getContentDescription(),description))play.setContentDescription(description);}}
  private void startDetection(){
   if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
   owner.restartWatch(WatchStore.load(owner));
  }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible);}}
+ private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible&&!detectionNotificationOnly);}}
  public void showSetupCoach(String kind){
   if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
   show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
@@ -65,7 +67,7 @@
   panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
   // 시스템의 토큰 제거가 해제 콜백보다 먼저 도착하면 해당 연결을 종료합니다.
   try{wm.addView(panel,params);}catch(WindowManager.BadTokenException error){panel=null;status=null;play=null;owner.overlayTokenInvalid(error);return;}
-  if(!visible)setVisible(false);rebuildMarkers();
+  if(!visible||detectionNotificationOnly)setVisible(visible);rebuildMarkers();
  }
  private void openSettings(boolean watch){Intent i=new Intent(owner,MainActivity.class).putExtra(watch?"watch":"settings",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);owner.startActivity(i);}
  private void moreMenu(){choices("PXE",new String[]{"글자 탐지 시작","화면에서 탐지 영역 지정","탐지 설정","글자 찾아 터치","동작 / 녹화","실행 상태","앱 설정","컨트롤 닫기"},i->{switch(i){
@@ -81,7 +83,7 @@
  }
  private LinearLayout row(LinearLayout b){LinearLayout r=new LinearLayout(ctx());b.addView(r);return r;}
  private Button button(LinearLayout r,String text,Runnable action){Button b=Ui.button(ctx(),text);b.setTextSize(10);b.setPadding(0,0,0,0);b.setBackgroundColor(Color.TRANSPARENT);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,scaled(44),1);p.setMargins(0,0,0,0);r.addView(b,p);b.setOnClickListener(v->action.run());return b;}
- @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){overlayChanged();int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));params.y=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
+ @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){int[] s=owner.size();int nextX=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));int nextY=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(!canMoveDuringDetection(panel,nextX-params.x,nextY-params.y))return true;overlayChanged();params.x=nextX;params.y=nextY;if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
  public boolean prepareGesture(JSONArray strokes,int width,int height){
   RectF panelBox=panel==null||params==null||!visible?null:new RectF(params.x,params.y,params.x+Math.max(panel.getWidth(),params.width),params.y+Math.max(panel.getHeight(),params.height));RectF hudBox=hud==null?null:hud.touchBounds();boolean hidePanel=false,hideHud=hudBox==null||hudBox.width()<=0||hudBox.height()<=0;
   try{for(int i=0;i<strokes.length();i++){JSONArray points=strokes.getJSONObject(i).getJSONArray("points");float minX=width,minY=height,maxX=0,maxY=0;for(int k=0;k<points.length();k++){JSONArray p=points.getJSONArray(k);float x=(float)p.getDouble(0)*width/100,y=(float)p.getDouble(1)*height/100;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}RectF bounds=new RectF(minX-dp(5),minY-dp(5),maxX+dp(5),maxY+dp(5));hidePanel|=panelBox!=null&&RectF.intersects(panelBox,bounds);hideHud|=hudBox!=null&&RectF.intersects(hudBox,bounds);}}catch(Exception ignored){hidePanel=true;hideHud=true;}
@@ -92,7 +94,7 @@
   ArrayList<java.util.concurrent.CompletableFuture<Boolean>> frames=new ArrayList<>();for(View view:new View[]{gesturePassThrough?panel:null,!hudGesturePassThrough||hud==null?null:hud.gestureView()}){if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()||!view.isHardwareAccelerated())continue;java.util.concurrent.CompletableFuture<Boolean> done=new java.util.concurrent.CompletableFuture<>();frames.add(done);view.getViewTreeObserver().registerFrameCommitCallback(()->done.complete(true));view.postInvalidateOnAnimation();}
   return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
  }
- public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
+ public void setVisible(boolean on){visible=on;on=on&&!detectionNotificationOnly;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
  public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
  private long overlayRevision=0;
  private Rect captureBounds(View view){
@@ -114,6 +116,75 @@
   }
   return false;
  }
+ void setDetectionRegions(java.util.List<Step> scopes){
+  endDetectionLayout();
+  if(scopes.isEmpty())return;
+  int[] size=owner.size();
+  for(Step scope:scopes)detectionRegions.add(OcrInput.region(scope,size[0],size[1]));
+  updateHud();
+ }
+
+ boolean placeDetectionWidgets(){
+  if(detectionRegions.isEmpty()||!visible||detectionNotificationOnly)return false;
+  View hudView=hud==null?null:hud.gestureView();
+  Rect panelBox=captureBounds(panel),hudBox=captureBounds(hudView);
+  if(!intersectsDetection(panelBox)&&!intersectsDetection(hudBox))return false;
+  int[] size=owner.size();
+  Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
+  Rect panelTarget=panelBox==null?null:DetectionPlacement.nearest(panelBox,screen,detectionRegions);
+  ArrayList<Rect> occupied=new ArrayList<>(detectionRegions);
+  if(panelTarget!=null)occupied.add(panelTarget);
+  Rect hudTarget=hudBox==null?null:DetectionPlacement.nearest(hudBox,screen,occupied);
+  if(panelBox!=null&&panelTarget==null||hudBox!=null&&hudTarget==null){
+   return switchDetectionToNotification();
+  }
+  if(panelTarget!=null&&!panelTarget.equals(panelBox)){
+   params.x+=panelTarget.left-panelBox.left;params.y+=panelTarget.top-panelBox.top;
+   overlayChanged();wm.updateViewLayout(panel,params);
+  }
+  if(hudTarget!=null&&!hudTarget.equals(hudBox))hud.moveForDetection(hudTarget.left-hudBox.left,hudTarget.top-hudBox.top);
+  return true;
+ }
+ boolean ensureDetectionWidgetsClear(){
+  if(detectionRegions.isEmpty()||detectionNotificationOnly)return false;
+  View hudView=hud==null?null:hud.gestureView();
+  if(intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView)))return switchDetectionToNotification();
+  return false;
+ }
+ private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
+ boolean canMoveDuringDetection(View widget,int dx,int dy){
+  if(detectionRegions.isEmpty())return true;
+  Rect affected=captureBounds(widget);
+  if(affected==null)return true;
+  affected.offset(dx,dy);
+  return !intersectsDetection(affected);
+ }
+ boolean detectionNotificationOnly(){return detectionNotificationOnly;}
+ private boolean switchDetectionToNotification(){
+  if(detectionNotificationOnly)return false;
+  detectionNotificationOnly=true;notificationState="";overlayChanged();setVisible(visible);
+  updateDetectionNotification();
+  return true;
+ }
+ private void updateDetectionNotification(){
+  if(!detectionNotificationOnly||!owner.running)return;
+  String next=owner.compactCounter()+" · "+owner.hudPhase();
+  if(next.equals(notificationState))return;
+  notificationState=next;
+  KeepAliveService.update(owner,next);
+ }
+ private void endDetectionLayout(){
+  if(detectionRegions.isEmpty()&&!detectionNotificationOnly)return;
+  detectionRegions.clear();detectionNotificationOnly=false;notificationState="";
+  if(hud!=null)hud.restoreDetectionPosition();
+  if(panel!=null){
+   int[] size=owner.size();
+   params.x=Math.max(0,Math.min(size[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));
+   params.y=Math.max(dp(30),Math.min(size[1]-scaled(60),Ui.prefs(owner).getInt("panel_y",dp(95))));
+   if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);
+  }
+  overlayChanged();setVisible(visible);
+ }
  private boolean isAccessibilityOverlay(View v){
   return v.getLayoutParams() instanceof WindowManager.LayoutParams
       &&((WindowManager.LayoutParams)v.getLayoutParams()).type==WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
@@ -129,11 +200,11 @@
  }
  public boolean shown(){return panel!=null;}
  private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
- public void close(){gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
+ public void close(){detectionRegions.clear();detectionNotificationOnly=false;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
  // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
  void dispose(){disposed=true;close();}
  private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
- public void update(){if(!usable())return;if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();KeepAliveService.update(owner,owner.status);}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
+ public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionNotificationOnly)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
  private void openApp(){owner.startActivity(new Intent(owner,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
  private void toast(String message){Toast.makeText(owner,message==null?"설정을 확인하세요":message,Toast.LENGTH_LONG).show();}
  private AlertDialog dialog(String title,View body,String positive,Runnable action){
@@ -198,7 +269,7 @@
   @Override protected void onDraw(Canvas c){super.onDraw(c);paint.setColor(Ui.accent(owner));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(3));for(Track t:ended)drawTrack(c,t);for(Track t:active.values())drawTrack(c,t);}
  }
  public void rebuildMarkers(){
-  clearMarkers();if(panel==null||recording||collapsed||owner.watching||!Ui.prefs(owner).getBoolean("markers",true))return;
+  clearMarkers();if(panel==null||recording||collapsed||owner.running||!Ui.prefs(owner).getBoolean("markers",true))return;
   Macro m=Store.load(owner);int[] sz=owner.size();
   for(int i=0;i<Math.min(40,m.steps.size());i++){final int index=i;Step s=m.steps.get(i);if(!s.enabled||!Arrays.asList("TAP","DOUBLE","LONG","SWIPE","CURVE","PINCH_IN","PINCH_OUT","GESTURE").contains(s.type))continue;
    if(s.type.equals("GESTURE")&&s.strokes.length()>0){JSONArray p0=s.strokes.optJSONObject(0).optJSONArray("points").optJSONArray(0);s.x=p0.optDouble(0);s.y=p0.optDouble(1);}
--- 38차/source/app/src/main/java/kr/yunseok/touchmacro/KeepAliveService.java
+++ 39차/source/app/src/main/java/kr/yunseok/touchmacro/KeepAliveService.java
@@ -1,26 +1,27 @@
-package kr.yunseok.touchmacro;
-import android.app.*;
-import android.content.*;
-import android.os.IBinder;
-public class KeepAliveService extends Service {
- private static final int ID=20;
- private static boolean requested;private static KeepAliveService active;private boolean foreground;
- public static Notification note(Context c,String status){
-  NotificationManager nm=(NotificationManager)c.getSystemService(NOTIFICATION_SERVICE);nm.createNotificationChannel(new NotificationChannel("nex_control","PXE 화면 위 컨트롤",NotificationManager.IMPORTANCE_LOW));
-  PendingIntent open=PendingIntent.getActivity(c,20,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
-  PendingIntent stop=PendingIntent.getBroadcast(c,21,new Intent(c,StopReceiver.class).setAction("STOP"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
-  PendingIntent close=PendingIntent.getBroadcast(c,22,new Intent(c,StopReceiver.class).setAction("CLOSE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
-  return new Notification.Builder(c,"nex_control").setSmallIcon(R.drawable.ic_stat_nex).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
- }
- public static void show(Context c){if(requested)return;requested=true;try{c.startForegroundService(new Intent(c,KeepAliveService.class));}catch(RuntimeException e){requested=false;throw e;}}
- public static void update(Context c,String s){((NotificationManager)c.getSystemService(NOTIFICATION_SERVICE)).notify(ID,note(c,s));}
- public static void close(Context c){requested=false;
-  // 아직 onStartCommand가 오지 않은 foreground 시작 요청은 stopService로 취소하지 않는다.
-  // 먼저 startForeground를 이행한 뒤 아래 onStartCommand에서 같은 startId를 종료한다.
-  KeepAliveService service=active;if(service!=null&&service.foreground)service.stopSelf();
- }
- @Override public void onCreate(){super.onCreate();active=this;}
- @Override public int onStartCommand(Intent i,int flags,int startId){startForeground(ID,note(this,"준비 · 알림에서 정지할 수 있습니다"));foreground=true;if(!requested)stopSelfResult(startId);return START_NOT_STICKY;}
- @Override public IBinder onBind(Intent i){return null;}
- @Override public void onDestroy(){foreground=false;if(active==this)active=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
-}
+package kr.yunseok.touchmacro;
+import android.app.*;
+import android.content.*;
+import android.os.IBinder;
+public class KeepAliveService extends Service {
+ private static final int ID=20;
+ private static boolean requested;private static KeepAliveService active;private boolean foreground;
+ public static Notification note(Context c,String status){
+  NotificationManager nm=(NotificationManager)c.getSystemService(NOTIFICATION_SERVICE);nm.createNotificationChannel(new NotificationChannel("nex_control","PXE 화면 위 컨트롤",NotificationManager.IMPORTANCE_LOW));
+  PendingIntent open=PendingIntent.getActivity(c,20,new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
+  PendingIntent stop=PendingIntent.getBroadcast(c,21,new Intent(c,StopReceiver.class).setAction("STOP"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
+  PendingIntent close=PendingIntent.getBroadcast(c,22,new Intent(c,StopReceiver.class).setAction("CLOSE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
+  PendingIntent pause=PendingIntent.getBroadcast(c,23,new Intent(c,StopReceiver.class).setAction("PAUSE_TOGGLE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
+  return new Notification.Builder(c,"nex_control").setSmallIcon(R.drawable.ic_stat_nex).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"일시정지 / 계속",pause).build()).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
+ }
+ public static void show(Context c){if(requested)return;requested=true;try{c.startForegroundService(new Intent(c,KeepAliveService.class));}catch(RuntimeException e){requested=false;throw e;}}
+ public static void update(Context c,String s){((NotificationManager)c.getSystemService(NOTIFICATION_SERVICE)).notify(ID,note(c,s));}
+ public static void close(Context c){requested=false;
+  // 아직 onStartCommand가 오지 않은 foreground 시작 요청은 stopService로 취소하지 않는다.
+  // 먼저 startForeground를 이행한 뒤 아래 onStartCommand에서 같은 startId를 종료한다.
+  KeepAliveService service=active;if(service!=null&&service.foreground)service.stopSelf();
+ }
+ @Override public void onCreate(){super.onCreate();active=this;}
+ @Override public int onStartCommand(Intent i,int flags,int startId){startForeground(ID,note(this,"준비 · 알림에서 정지할 수 있습니다"));foreground=true;if(!requested)stopSelfResult(startId);return START_NOT_STICKY;}
+ @Override public IBinder onBind(Intent i){return null;}
+ @Override public void onDestroy(){foreground=false;if(active==this)active=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
+}
--- 38차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 39차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -319,6 +319,7 @@
         try{
             if(!resetStats(token))return;hudRound=0;hudTotal=m.rounds;int[] sz=size();initialW=sz[0];initialH=sz[1];watchCompleted=0;deadline=m.maxMinutes==0?0:SystemClock.elapsedRealtime()+m.maxMinutes*60000L;
             lock.acquire(m.maxMinutes==0?24*60*60000L:m.maxMinutes*60000L+10000);
+            prepareDetectionWidgets(m,null,token);
             liveAction="시작 대기";log("시작까지 "+Times.label(m.startDelay));configuredSleep(m.startDelay,token);
             runSequence(m,token);
             if(token==generation.get())log("완료");
@@ -391,6 +392,7 @@
             if(!resetStats(token))return;hudRound=0;hudTotal=m.rounds;int[] sz=size();initialW=sz[0];initialH=sz[1];
             overall=p.maxMinutes==0?0:startedAt+p.maxMinutes*60000L;deadline=overall;
             lock.acquire(p.maxMinutes==0?24*60*60000L:p.maxMinutes*60000L+10000);
+            prepareDetectionWidgets(m,p,token);
             log("탐지 시작까지 "+Times.label(p.startMs)+" · 원하는 앱으로 이동하세요");sleep(p.startMs,token);
             watchNextRefresh=SystemClock.elapsedRealtime()+p.intervalSeconds*1000L;
             log("글자 탐지 중 · "+p.targetSummary());boolean armed=true;
@@ -424,7 +426,7 @@
                         watchPhase=(area/wordsPerArea+1)+"순위 확인";recognitionStage("목록 탐지 "+(area/wordsPerArea+1)+"순위");Hit candidate=find(areaConfigs[area].rule,token,frame);ready(token);
                         lastAction=(area/wordsPerArea+1)+"순위 · "+(candidate==null?"글자 없음":"글자 발견");
                         if(scanRevision!=pauseRevision.get())break;
-                        if(frame.interrupted){for(WatchGate interrupted:gates)interrupted.interruptAbsence();frame.interrupted=false;}WatchGate gate=gates[area];if(candidate==null&&!frame.observed(areaConfigs[area].rule)){gate.interruptAbsence();anyBlocked|=gate.blocked();lastAction="위젯에 가린 부분 · 미관측";continue;}boolean wasBlocked=gate.blocked();
+                        if(frame.interrupted){for(WatchGate interrupted:gates)interrupted.interruptAbsence();frame.interrupted=false;}WatchGate gate=gates[area];if(candidate==null&&!frame.observed(areaConfigs[area].rule)){gate.interruptAbsence();anyBlocked|=gate.blocked();lastAction="화면 가림 대기";continue;}boolean wasBlocked=gate.blocked();
                         boolean allowed=!p.preventDuplicate||gate.observe(candidate!=null,SystemClock.elapsedRealtime(),p.rearmMs);
                         if(p.preventDuplicate&&wasBlocked&&!gate.blocked()){WatchStore.blocked(this,areaConfigs[area],false);log((area/wordsPerArea+1)+"순위 글자 사라짐 확인 · 다시 나타나면 실행");}
                         anyBlocked|=gate.blocked();if(allowed&&candidate!=null){hit=candidate;selected=area;break;}
@@ -830,6 +832,17 @@
             AccessibilityNodeInfo child=n.getChild(i);if(child!=null){try{collect(child,out,depth+1,visited,until,token);}finally{child.recycle();}}
         }
     }
+    private void prepareDetectionWidgets(Macro macro,WatchConfig watch,long token)throws Exception{
+        ArrayList<Step> scopes=new ArrayList<>();
+        if(watch!=null&&!"ACCESS".equals(watch.rule.source))
+            for(int i=0;i<watch.areaCount();i++)scopes.add(watch.areaConfig(i).rule);
+        for(Step step:macro.steps)if(step.enabled&&step.textAction()&&!"ACCESS".equals(step.source))scopes.add(step);
+        onUi(()->{controller.setDetectionRegions(scopes);return true;},token);
+        if(scopes.isEmpty())return;
+        gestureFrames(token);
+        if(onUi(()->controller.placeDetectionWidgets(),token))gestureFrames(token);
+        if(onUi(()->controller.ensureDetectionWidgetsClear(),token))gestureFrames(token);
+    }
     private Bitmap screenshot(long token)throws Exception{
         ExecutionMetrics measured=executionMetrics;measured.beginCapture(activeTime());
         try{
@@ -868,6 +881,7 @@
             // 150ms의 화면 안정화와 응답 기준 최소 간격은 모두 유지합니다.
             sleep(150,token);
             long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
+            if(onUi(()->controller.ensureDetectionWidgetsClear(),token))gestureFrames(token);
             OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
             CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
             ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
--- 38차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 39차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -83,13 +83,28 @@
     private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
         public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
             case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
-            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){owner.controller().overlayChanged();params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
+            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){int beforeX=params.x,beforeY=params.y;params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();
+                if(!owner.controller().canMoveDuringDetection(view,params.x-beforeX,params.y-beforeY)){params.x=beforeX;params.y=beforeY;return true;}
+                owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
             case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
             case MotionEvent.ACTION_CANCEL:return true;
             default:return false;
         }}
     });}
-    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    void moveForDetection(int dx,int dy){
+        if(view==null||!view.isAttachedToWindow())return;
+        params.x+=dx;params.y+=dy;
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
     private String updateIndicator(){
         String status=owner.status;
         String label,symbol;
--- 38차/source/app/src/main/java/kr/yunseok/touchmacro/StopReceiver.java
+++ 39차/source/app/src/main/java/kr/yunseok/touchmacro/StopReceiver.java
@@ -1 +1,22 @@
-package kr.yunseok.touchmacro; import android.content.*; public class StopReceiver extends BroadcastReceiver { @Override public void onReceive(Context c,Intent i){MacroService s=MacroService.get();if(s!=null){s.stop();if("CLOSE".equals(i.getAction()))s.hideControls();if(s.controller().recording)s.controller().endRecording();}else KeepAliveService.close(c);} }
+package kr.yunseok.touchmacro;
+
+import android.content.BroadcastReceiver;
+import android.content.Context;
+import android.content.Intent;
+
+public class StopReceiver extends BroadcastReceiver {
+    @Override public void onReceive(Context context, Intent intent) {
+        MacroService service = MacroService.get();
+        if (service == null) {
+            KeepAliveService.close(context);
+            return;
+        }
+        if ("PAUSE_TOGGLE".equals(intent.getAction())) {
+            service.togglePause();
+            return;
+        }
+        service.stop();
+        if ("CLOSE".equals(intent.getAction())) service.hideControls();
+        if (service.controller().recording) service.controller().endRecording();
+    }
+}
--- 38차/source/tools/project_paths.py
+++ 39차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""38차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""39차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '38차':
+if _source.parent.name == '39차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build38' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build39' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('38차 기준 소스 또는 실제 build38 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '38차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build38/source')))
-DELIVERY = PROJECT / '38차'
+    raise RuntimeError('39차 기준 소스 또는 실제 build39 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '39차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build39/source')))
+DELIVERY = PROJECT / '39차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
