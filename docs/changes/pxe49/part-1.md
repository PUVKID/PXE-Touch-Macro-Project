# PXE 48 → 49 · 전체 비교 1

[비교 목차](../pxe49.md)

~~~~~~~~diff
--- 48차/source/app/build.gradle
+++ 49차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 48; versionName '4.8.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 49; versionName '4.9.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AdaptiveWaitBenchmarkTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AdaptiveWaitBenchmarkTest.java
@@ -55,7 +55,7 @@
         return "font_sp=24, font_scale="+h.a.getResources().getConfiguration().fontScale+", density_dpi="+h.a.getResources().getDisplayMetrics().densityDpi+", glyph_count="+count+", min_ink="+minWidth+"x"+minHeight+", "+sizes;
     }
     void measure(boolean adaptive)throws Exception {
-        Macro value=new Macro();value.name="실제 OCR 15회 비교";value.startDelay=0;value.gap=0;value.rounds=15;value.maxMinutes=0;
+        Macro value=new Macro();value.name="실제 OCR 15회 비교";value.startDelay=0;value.gap=0;value.rounds=15;
         for(String label:labels){Step step=new Step("TEXT_TAP");step.text=label;step.match="EXACT";step.source="OCR";step.timeout=12000;step.after=2000;value.steps.add(step);}
         org.json.JSONObject stored=value.json();stored.put("adaptiveWait",adaptive);Macro run=new Macro(stored);
         final String[] glyph={""};h.main(()->glyph[0]=glyphMetrics());int[] screen=h.svc.size();report("PXE16_BENCHMARK_GEOMETRY screen="+screen[0]+"x"+screen[1]+", "+glyph[0]);
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AdaptiveWaitFlowTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AdaptiveWaitFlowTest.java
@@ -46,7 +46,7 @@
         step.timeout=4000;step.after=after;return step;
     }
     Macro macro(boolean adaptive,Step... steps)throws Exception {
-        Macro value=new Macro();value.name="적응 대기 실제 전환 검사";value.startDelay=0;value.gap=0;value.maxMinutes=0;
+        Macro value=new Macro();value.name="적응 대기 실제 전환 검사";value.startDelay=0;value.gap=0;
         for(Step step:steps)value.steps.add(step);
         org.json.JSONObject stored=value.json();stored.put("adaptiveWait",adaptive);return new Macro(stored);
     }
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AnyText33FlowTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AnyText33FlowTest.java
@@ -16,8 +16,8 @@
  @Test public void realOcrMultipleWordsAndAreasShareOneCapture()throws Exception{WatchConfig p=config("OCR","불가능단어\nAdobe");h.main(()->lower.setText("없는 대상"));h.in.waitForIdleSync();h.screenshot("33_single_capture_fixture.png");source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);original=(MacroService.ScreenshotSource)source.get(h.svc);source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});start(p);h.waitFor(()->topTaps==1,20000,"실제 OCR 두 번째 검색어");assertEquals(0,bottomTaps);assertEquals("검색어별 추가 캡처 없음",1,captures.get());assertEquals(2,priority());}
  @Test public void sixthPriorityCanSelectOneOfManyWords()throws Exception{WatchConfig p=config("ACCESS","다른검색어\nAdobe");h.main(()->{p.priorityAreas.clear();for(int i=0;i<5;i++)p.priorityAreas.add(new WatchArea(0,5+i*3,8,7+i*3));p.priorityAreas.add(area(h.entry));});start(p);h.waitFor(()->topTaps==1,8000,"6순위 검색어 선택");assertEquals(6,priority());assertEquals(0,bottomTaps);}
  @Test public void rejectedEntryRestoresUnlimitedWatchBudgetAndDoesNotReserveWord()throws Exception{
-  WatchConfig p=config("ACCESS","교육용번들\nAdobe");p.preventDuplicate=true;Macro m=Store.library(h.a).get(p.macroName);m.maxMinutes=1;h.main(()->{Store.put(h.a,m);for(int a=0;a<p.areaCount();a++)for(String word:p.effectiveTexts())WatchStore.blocked(h.a,p.areaConfig(a).forText(word),false);});
+  WatchConfig p=config("ACCESS","교육용번들\nAdobe");p.preventDuplicate=true;Macro m=Store.library(h.a).get(p.macroName);h.main(()->{Store.put(h.a,m);for(int a=0;a<p.areaCount();a++)for(String word:p.effectiveTexts())WatchStore.blocked(h.a,p.areaConfig(a).forText(word),false);});
   Field field=MacroService.class.getDeclaredField("windowSource");field.setAccessible(true);MacroService.WindowSource window=(MacroService.WindowSource)field.get(h.svc);java.util.concurrent.atomic.AtomicBoolean rejected=new java.util.concurrent.atomic.AtomicBoolean();
-  try{field.set(h.svc,(MacroService.WindowSource)()->{if(rejected.get()||"매크로 실행".equals(h.svc.watchPhase)){rejected.set(true);return java.util.Collections.emptyList();}return window.read();});start(p);h.waitFor(rejected::get,8000,"진입 직전 대상 창 거절을 재현하지 못함");SystemClock.sleep(300);Field budget=MacroService.class.getDeclaredField("deadline");budget.setAccessible(true);Field cycle=MacroService.class.getDeclaredField("cycleStartedAt");cycle.setAccessible(true);assertEquals("무제한 탐지에 매크로 제한이 남음",0,budget.getLong(h.svc));assertEquals(0,cycle.getLong(h.svc));assertEquals(0,priority());assertEquals(0,topTaps+bottomTaps);assertEquals(0,h.svc.watchCompleted);assertTrue(h.svc.running);assertFalse(WatchStore.blocked(h.a,p.areaConfig(0).forText("교육용번들")));}finally{h.main(()->h.svc.stop());field.set(h.svc,window);}
+  try{field.set(h.svc,(MacroService.WindowSource)()->{if(rejected.get()||"매크로 실행".equals(h.svc.watchPhase)){rejected.set(true);return java.util.Collections.emptyList();}return window.read();});start(p);h.waitFor(rejected::get,8000,"진입 직전 대상 창 거절을 재현하지 못함");SystemClock.sleep(300);Field cycle=MacroService.class.getDeclaredField("cycleStartedAt");cycle.setAccessible(true);assertEquals(0,cycle.getLong(h.svc));assertEquals(0,priority());assertEquals(0,topTaps+bottomTaps);assertEquals(0,h.svc.watchCompleted);assertTrue(h.svc.running);assertFalse(WatchStore.blocked(h.a,p.areaConfig(0).forText("교육용번들")));}finally{h.main(()->h.svc.stop());field.set(h.svc,window);}
  }
 }
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ContinuousOcrTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ContinuousOcrTest.java
@@ -26,7 +26,7 @@
     }
     @After public void end()throws Exception{h.end();if(source!=null&&original!=null)source.set(h.svc,original);}
     Step text(String value,String mode){Step s=new Step("TEXT_TAP");s.text=value;s.match="EXACT";s.source=mode;s.timeout=0;s.waitForever=true;s.immediate=true;s.after=60000;return s;}
-    void start(Step... steps){Macro m=new Macro();m.name="계속 기다리기 검증";m.startDelay=0;m.maxMinutes=0;for(Step s:steps)m.steps.add(s);h.main(()->h.svc.start(m));}
+    void start(Step... steps){Macro m=new Macro();m.name="계속 기다리기 검증";m.startDelay=0;for(Step s:steps)m.steps.add(s);h.main(()->h.svc.start(m));}
     void delayFirst()throws Exception{source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{if(captures.incrementAndGet()==1){callbackExecutor=executor;delayed=callback;}else original.take(executor,callback);});}
     void releaseDelayed(){h.main(()->original.take(callbackExecutor,delayed));}
     @Test public void delayedTextThenNextTextRunsWithoutSavedSixtySecondDelay()throws Exception{
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Control28Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Control28Test.java
@@ -13,7 +13,7 @@
  final GuidedFlowTest h=new GuidedFlowTest();
  @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->Ui.prefs(h.a).edit().putBoolean("hud_expanded",false).putInt("hud_x",30).putInt("hud_y",1500).putInt("hud_opacity",95).putString("word_match","EXACT").apply());}
  @After public void end(){h.end();}
- Macro waiting(int rounds,int duration){Macro m=new Macro();m.name="제어 검증";m.rounds=rounds;m.startDelay=0;m.gap=0;m.maxMinutes=0;Step s=new Step("WAIT");s.duration=duration;s.after=0;m.steps.add(s);return m;}
+ Macro waiting(int rounds,int duration){Macro m=new Macro();m.name="제어 검증";m.rounds=rounds;m.startDelay=0;m.gap=0;Step s=new Step("WAIT");s.duration=duration;s.after=0;m.steps.add(s);return m;}
  AccessibilityNodeInfo desc(AccessibilityNodeInfo node,String value){if(node==null)return null;if(value.contentEquals(node.getContentDescription()==null?"":node.getContentDescription()))return AccessibilityNodeInfo.obtain(node);for(int i=0;i<node.getChildCount();i++){AccessibilityNodeInfo child=node.getChild(i),found=desc(child,value);if(child!=null)child.recycle();if(found!=null)return found;}return null;}
  AccessibilityNodeInfo desc(String value){for(AccessibilityWindowInfo w:h.auto.getWindows()){AccessibilityNodeInfo root=w.getRoot(),found=desc(root,value);if(root!=null)root.recycle();if(found!=null)return found;}return null;}
  void control(String name){h.waitFor(()->{AccessibilityNodeInfo n=desc(name);if(n==null)return false;n.recycle();return true;},4000,"제어 없음 "+name);AccessibilityNodeInfo n=desc(name);assertTrue(name,n.performAction(AccessibilityNodeInfo.ACTION_CLICK));n.recycle();h.in.waitForIdleSync();}
@@ -24,7 +24,7 @@
  }
  @Test public void newWordStartsWithoutPressingStop()throws Exception{
   AtomicInteger taps=new AtomicInteger();h.main(()->{h.entry.setText("새 글자");h.entry.setOnClickListener(v->taps.incrementAndGet());});h.in.waitForIdleSync();
-  Macro old=new Macro();old.name="이전 글자 대기";old.startDelay=0;old.maxMinutes=0;Step s=new Step("TEXT_TAP");s.text="이전 글자";s.source="ACCESS";s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;old.steps.add(s);
+  Macro old=new Macro();old.name="이전 글자 대기";old.startDelay=0;Step s=new Step("TEXT_TAP");s.text="이전 글자";s.source="ACCESS";s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;old.steps.add(s);
   h.waitFor(()->h.find("새 글자")!=null,4000,"실제 새 글자 fixture 없음");
   h.main(()->h.svc.start(old));h.waitFor(()->h.svc.running,4000,"이전 실행 시작");SystemClock.sleep(350);
 
@@ -42,7 +42,7 @@
  @Test public void macroTapPassesThroughHudAtSamePosition()throws Exception{
   AtomicInteger touches=new AtomicInteger();h.main(()->{h.entry.setOnClickListener(v->touches.incrementAndGet());h.svc.start(waiting(15,60000));});h.waitFor(()->h.find("1/15")!=null,5000,"진행 위젯 없음");
   Rect[] button={null};h.main(()->button[0]=h.bounds(h.entry));AccessibilityNodeInfo counter=h.find("1/15");Rect start=new Rect();counter.getBoundsInScreen(start);counter.recycle();h.drag(start.exactCenterX(),start.exactCenterY(),button[0].exactCenterX(),button[0].exactCenterY());SystemClock.sleep(300);
-  int[] size=h.svc.size();Macro m=new Macro();m.startDelay=0;m.maxMinutes=0;Step tap=new Step("TAP");tap.x=button[0].exactCenterX()*100.0/size[0];tap.y=button[0].exactCenterY()*100.0/size[1];tap.duration=70;tap.after=0;m.steps.add(tap);h.main(()->h.svc.restart(m));h.waitFor(()->touches.get()==1&&!h.svc.running,6000,"위젯이 자동 터치를 가로챔");assertEquals(1,touches.get());
+  int[] size=h.svc.size();Macro m=new Macro();m.startDelay=0;Step tap=new Step("TAP");tap.x=button[0].exactCenterX()*100.0/size[0];tap.y=button[0].exactCenterY()*100.0/size[1];tap.duration=70;tap.after=0;m.steps.add(tap);h.main(()->h.svc.restart(m));h.waitFor(()->touches.get()==1&&!h.svc.running,6000,"위젯이 자동 터치를 가로챔");assertEquals(1,touches.get());
  }
  @Test public void rotatingScreenKeepsHudInsideAndStopsExecution()throws Exception{
   h.main(()->h.svc.start(waiting(15,60000)));h.waitFor(()->h.find("1/15")!=null,5000,"진행 위젯 없음");
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ControlVisibilityTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ControlVisibilityTest.java
@@ -23,7 +23,7 @@
         boolean[] hidden={false};h.main(()->{try{View panel=(View)ControlDiagnostics.field(h.svc.controller(),"panel");hidden[0]=Boolean.FALSE.equals(ControlDiagnostics.field(h.svc.controller(),"visible"))&&panel!=null&&panel.getVisibility()==View.GONE;}catch(Exception error){throw new RuntimeException(error);}});
         assertTrue("실제 미완료 설정 재개가 숨김 상태를 만들지 못했습니다\n"+ControlDiagnostics.capture(h,"setup-hidden"),hidden[0]);h.fixture();
     }
-    Macro macro(){Macro m=new Macro();m.name="정지 컨트롤 표시 검사";m.startDelay=0;m.maxMinutes=0;Step step=new Step("TEXT_WAIT");step.text="진단 화면에 없는 글자";step.source="ACCESS";step.waitForever=true;step.immediate=true;step.timeout=0;step.after=0;m.steps.add(step);return m;}
+    Macro macro(){Macro m=new Macro();m.name="정지 컨트롤 표시 검사";m.startDelay=0;Step step=new Step("TEXT_WAIT");step.text="진단 화면에 없는 글자";step.source="ACCESS";step.waitForever=true;step.immediate=true;step.timeout=0;step.after=0;m.steps.add(step);return m;}
     void assertStopAndClick(String name){
         ControlDiagnostics.expandControls(h);
         long deadline=SystemClock.elapsedRealtime()+3000;
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DeviceFlowTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DeviceFlowTest.java
@@ -21,7 +21,7 @@
  private TextView find(View v,String t){if(v instanceof TextView&&((TextView)v).getText().toString().equals(t))return (TextView)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){TextView result=find(g.getChildAt(i),t);if(result!=null)return result;}}return null;}
  private boolean has(String text){final boolean[] result={false};main(()->result[0]=find(activity.getWindow().getDecorView(),text)!=null);return result[0];}
  private Step textStep(String source,String target){Step s=new Step("TEXT_TAP");s.text=target;s.source=source;s.match="EXACT";s.after=100;s.timeout=4000;return s;}
- private Macro macro(Step... steps){Macro m=new Macro();m.startDelay=100;m.maxMinutes=2;for(Step s:steps)m.steps.add(s);return m;}
+ private Macro macro(Step... steps){Macro m=new Macro();m.startDelay=100;for(Step s:steps)m.steps.add(s);return m;}
  private void start(Macro m){main(()->svc.start(m));}
  private void done(){long until=SystemClock.elapsedRealtime()+30000;while(svc.running&&SystemClock.elapsedRealtime()<until)SystemClock.sleep(100);assertFalse("Macro never finished: "+svc.logText(),svc.running);SystemClock.sleep(200);}
  private void completed(){done();assertEquals(svc.logText(),"완료",svc.status);}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/EntrySpeed35Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/EntrySpeed35Test.java
@@ -1,108 +1,126 @@
-package kr.yunseok.touchmacro;
-
-import android.app.AlertDialog;
-import android.graphics.Rect;
-import android.os.SystemClock;
-import android.view.View;
-import android.widget.Button;
-import android.widget.LinearLayout;
-import androidx.test.ext.junit.runners.AndroidJUnit4;
-import org.junit.*;
-import org.junit.runner.RunWith;
-import java.util.concurrent.atomic.AtomicInteger;
-import static org.junit.Assert.*;
-
-@RunWith(AndroidJUnit4.class)
-public class EntrySpeed35Test {
-    private final GuidedFlowTest h = new GuidedFlowTest();
-
-    @Before public void boot() throws Exception {
-        h.boot();
-        h.fixture();
-    }
-
-    @After public void close() {
-        h.end();
-    }
-
-    @Test public void delayedEntryTextStartsFifteenRealOcrTapsWithoutFixedEntryWait() throws Exception {
-        final int configuredEntryMs = 5000;
-        final long revealDelayMs = 900;
-        int[] size = h.svc.size();
-        Rect[] entryBounds = new Rect[1];
-        long[] entryAt = new long[1], revealedAt = new long[1], tapTimes = new long[15];
-        AtomicInteger entries = new AtomicInteger(), taps = new AtomicInteger(), backs = new AtomicInteger();
-        h.main(() -> {
-            h.entry.setText("Adobe");
-            entryBounds[0] = h.bounds(h.entry);
-            LinearLayout body = new LinearLayout(h.a);
-            body.setPadding(40, 100, 40, 100);
-            Button action = new Button(h.a);
-            action.setText("실행 확인");
-            action.setVisibility(View.INVISIBLE);
-            action.setOnClickListener(v -> {
-                int n = taps.get();
-                if (n < tapTimes.length) tapTimes[n] = SystemClock.elapsedRealtime();
-                taps.incrementAndGet();
-            });
-            body.addView(action, new LinearLayout.LayoutParams(-1, Ui.dp(h.a, 80)));
-            h.detail = new AlertDialog.Builder(h.a).setTitle("검사 작업 화면").setView(body).create();
-            h.detail.setOnDismissListener(d -> backs.incrementAndGet());
-            h.entry.setOnClickListener(v -> {
-                entryAt[0] = SystemClock.elapsedRealtime();
-                entries.incrementAndGet();
-                h.detail.show();
-                action.postDelayed(() -> {
-                    revealedAt[0] = SystemClock.elapsedRealtime();
-                    action.setVisibility(View.VISIBLE);
-                }, revealDelayMs);
-            });
-        });
-
-        Macro macro = new Macro();
-        macro.name = "35차 15회 속도 측정";
-        Step step = new Step("TEXT_TAP");
-        step.text = "실행 확인";
-        step.source = "OCR";
-        step.waitForever = true;
-        step.after = 0;
-        macro.steps.add(step);
-        WatchConfig watch = new WatchConfig();
-        watch.rule.text = "Adobe";
-        watch.rule.source = "OCR";
-        watch.rule.immediate = true;
-        Rect area = entryBounds[0];
-        watch.rule.left = (area.left - 2) * 100.0 / size[0];
-        watch.rule.top = (area.top - 2) * 100.0 / size[1];
-        watch.rule.right = (area.right + 2) * 100.0 / size[0];
-        watch.rule.bottom = (area.bottom + 2) * 100.0 / size[1];
-        watch.targetPackage = h.a.getPackageName();
-        watch.macroName = macro.name;
-        watch.startMs = 0;
-        watch.entryMs = configuredEntryMs;
-        watch.repetitions = 15;
-        watch.repeatGapMs = 0;
-        watch.returnMs = 300;
-        watch.intervalSeconds = 60;
-        watch.cooldownMs = 600000;
-
-        long launchAt = SystemClock.elapsedRealtime();
-        h.main(() -> {
-            Store.put(h.a, macro);
-            h.svc.startWatch(watch);
-        });
-        h.waitFor(() -> h.svc.watchCompleted == 1, 120000, "진입, 실제 OCR 터치 15회, 뒤로가기");
-        assertEquals(1, entries.get());
-        assertEquals(15, taps.get());
-        assertEquals(1, backs.get());
-        assertTrue("글자가 나타나기 전에는 터치하지 않음", revealedAt[0] >= entryAt[0] + revealDelayMs && tapTimes[0] >= revealedAt[0]);
-        assertTrue("설정한 5초 진입 대기를 거치면 안 됨: " + (tapTimes[0] - entryAt[0]), tapTimes[0] - entryAt[0] < configuredEntryMs);
-        assertTrue("켜져 있던 접근성 서비스 유지", h.svc.running);
-        android.util.Log.i("PXE_ENTRY35_QA", "taps=" + taps.get() + " entries=" + entries.get()
-            + " backs=" + backs.get() + " revealMs=" + (revealedAt[0] - entryAt[0])
-            + " firstTapAfterRevealMs=" + (tapTimes[0] - revealedAt[0])
-            + " entryToFirstMs=" + (tapTimes[0] - entryAt[0])
-            + " entryTo15Ms=" + (tapTimes[14] - entryAt[0])
-            + " launchTo15Ms=" + (tapTimes[14] - launchAt));
-    }
-}
+package kr.yunseok.touchmacro;
+
+import android.app.AlertDialog;
+import android.graphics.Rect;
+import android.os.SystemClock;
+import android.view.View;
+import android.widget.Button;
+import android.widget.LinearLayout;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class EntrySpeed35Test {
+    private final GuidedFlowTest h = new GuidedFlowTest();
+
+    @Before public void boot() throws Exception {
+        h.boot();
+        h.fixture();
+    }
+
+    @After public void close() {
+        h.end();
+    }
+
+    @Test public void delayedEntryTextStartsFifteenRealOcrTapsWithoutFixedEntryWait() throws Exception {
+        runFifteen(false);
+    }
+
+    @Test public void expandedWidgetStaysVisibleForFifteenTaps() throws Exception {
+        runFifteen(true);
+    }
+
+    private void runFifteen(boolean expanded) throws Exception {
+        final int configuredEntryMs = 5000;
+        final long revealDelayMs = 900;
+        int[] size = h.svc.size();
+        Rect[] entryBounds = new Rect[1];
+        long[] entryAt = new long[1], revealedAt = new long[1], tapTimes = new long[15];
+        AtomicInteger entries = new AtomicInteger(), taps = new AtomicInteger(), backs = new AtomicInteger();
+        h.main(() -> {
+            h.entry.setText("Adobe");
+            entryBounds[0] = h.bounds(h.entry);
+            LinearLayout body = new LinearLayout(h.a);
+            body.setPadding(40, 100, 40, 100);
+            Button action = new Button(h.a);
+            action.setText("실행 확인");
+            action.setVisibility(View.INVISIBLE);
+            action.setOnClickListener(v -> {
+                int n = taps.get();
+                if (n < tapTimes.length) tapTimes[n] = SystemClock.elapsedRealtime();
+                taps.incrementAndGet();
+            });
+            body.addView(action, new LinearLayout.LayoutParams(-1, Ui.dp(h.a, 80)));
+            h.detail = new AlertDialog.Builder(h.a).setTitle("검사 작업 화면").setView(body).create();
+            h.detail.setOnDismissListener(d -> backs.incrementAndGet());
+            h.entry.setOnClickListener(v -> {
+                entryAt[0] = SystemClock.elapsedRealtime();
+                entries.incrementAndGet();
+                h.detail.show();
+                action.postDelayed(() -> {
+                    revealedAt[0] = SystemClock.elapsedRealtime();
+                    action.setVisibility(View.VISIBLE);
+                }, revealDelayMs);
+            });
+        });
+
+        Macro macro = new Macro();
+        macro.name = "35차 15회 속도 측정";
+        Step step = new Step("TEXT_TAP");
+        step.text = "실행 확인";
+        step.source = "OCR";
+        step.waitForever = true;
+        step.after = 0;
+        macro.steps.add(step);
+        WatchConfig watch = new WatchConfig();
+        watch.rule.text = "Adobe";
+        watch.rule.source = "OCR";
+        watch.rule.immediate = true;
+        Rect area = entryBounds[0];
+        watch.rule.left = (area.left - 2) * 100.0 / size[0];
+        watch.rule.top = (area.top - 2) * 100.0 / size[1];
+        watch.rule.right = (area.right + 2) * 100.0 / size[0];
+        watch.rule.bottom = (area.bottom + 2) * 100.0 / size[1];
+        watch.targetPackage = h.a.getPackageName();
+        watch.macroName = macro.name;
+        watch.startMs = 0;
+        watch.entryMs = configuredEntryMs;
+        watch.repetitions = 15;
+        watch.repeatGapMs = 0;
+        watch.returnMs = 300;
+        watch.intervalSeconds = 60;
+        watch.cooldownMs = 600000;
+
+        ExpandedWidgetTrace trace = expanded ? new ExpandedWidgetTrace(h) : null;
+        if (trace != null) trace.open(watch);
+        try {
+        long launchAt = SystemClock.elapsedRealtime();
+        h.main(() -> {
+            Store.put(h.a, macro);
+            h.svc.startWatch(watch);
+        });
+        if (trace != null) {
+            h.waitFor(() -> entries.get() == 1 && revealedAt[0] != 0, 10000, "목록 진입과 첫 글자 표시");
+            h.screenshot("expanded49_first.png");
+            h.waitFor(() -> taps.get() > 0, 6000, "펼친 상태 첫 터치");
+        }
+        h.waitFor(() -> h.svc.watchCompleted == 1, 120000, "진입, 실제 OCR 터치 15회, 뒤로가기");
+        assertEquals(1, entries.get());
+        assertEquals(15, taps.get());
+        assertEquals(1, backs.get());
+        assertTrue("글자가 나타나기 전에는 터치하지 않음", revealedAt[0] >= entryAt[0] + revealDelayMs && tapTimes[0] >= revealedAt[0]);
+        assertTrue("설정한 5초 진입 대기를 거치면 안 됨: " + (tapTimes[0] - entryAt[0]), tapTimes[0] - entryAt[0] < configuredEntryMs);
+        assertTrue("켜져 있던 접근성 서비스 유지", h.svc.running);
+        if(trace!=null) trace.verify();
+        android.util.Log.i("PXE_ENTRY35_QA", "taps=" + taps.get() + " entries=" + entries.get()
+            + " backs=" + backs.get() + " revealMs=" + (revealedAt[0] - entryAt[0])
+            + " firstTapAfterRevealMs=" + (tapTimes[0] - revealedAt[0])
+            + " entryToFirstMs=" + (tapTimes[0] - entryAt[0])
+            + " entryTo15Ms=" + (tapTimes[14] - entryAt[0])
+            + " launchTo15Ms=" + (tapTimes[14] - launchAt));
+        } finally { if(trace!=null)trace.close(); }
+    }
+}
--- /dev/null
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ExpandedWidgetTrace.java
@@ -0,0 +1,73 @@
+package kr.yunseok.touchmacro;
+
+import android.view.Choreographer;
+import android.view.View;
+import java.lang.reflect.Field;
+import static org.junit.Assert.*;
+
+final class ExpandedWidgetTrace implements Choreographer.FrameCallback {
+    private final GuidedFlowTest h;
+    private RunHud hud;
+    private View details, root, play, pause, stop;
+    private int frames, lost;
+    private boolean observing;
+
+    ExpandedWidgetTrace(GuidedFlowTest h) { this.h=h; }
+
+    private Object field(Object owner,String name) {
+        try {
+            Field f=owner.getClass().getDeclaredField(name);
+            f.setAccessible(true);
+            return f.get(owner);
+        } catch(ReflectiveOperationException e){throw new AssertionError(e);}
+    }
+
+    void open(WatchConfig watch) {
+        h.main(()->{
+            h.svc.controller().close();
+            Ui.prefs(h.a).edit().putBoolean("hud_details_expanded",true)
+                .putString("target_words","[\"예시\",\"추가 항목\",\"긴 이름의 단축 글자\"]").commit();
+            WatchStore.save(h.a,watch);
+            h.svc.controller().show();
+            h.svc.controller().setVisible(true);
+        });
+        h.in.waitForIdleSync();
+        h.main(()->{
+            hud=(RunHud)field(h.svc.controller(),"hud");
+            details=(View)field(hud,"detailScroll");
+            root=hud.gestureView();
+            play=(View)field(hud,"play");
+            pause=(View)field(hud,"pause");
+            stop=(View)field(hud,"stop");
+            assertTrue(details.isShown());
+            observing=true;
+            Choreographer.getInstance().postFrameCallback(this);
+        });
+    }
+
+    @Override public void doFrame(long time) {
+        if(!observing)return;
+        frames++;
+        View panel=(View)field(h.svc.controller(),"panel");
+        if(panel==null||!panel.isShown()||!details.isShown()||!play.isShown()||!pause.isShown()||
+                !stop.isShown()||root!=hud.gestureView()||root.getAlpha()<=0||root.getTransitionAlpha()!=1f)lost++;
+        Choreographer.getInstance().postFrameCallback(this);
+    }
+
+    void verify(){
+        h.main(()->{
+            android.util.Log.i("PXE_HUD49_QA","frames="+frames+" lost="+lost);
+            assertTrue(frames>60);
+            assertEquals("펼친 위젯 또는 조작부가 사라진 프레임",0,lost);
+        });
+    }
+
+    void close(){
+        h.main(()->{
+            observing=false;
+            Choreographer.getInstance().removeFrameCallback(this);
+            h.svc.controller().close();
+            Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("target_words").apply();
+        });
+    }
+}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/GestureLease33Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/GestureLease33Test.java
@@ -4,7 +4,7 @@
  final GuidedFlowTest h=new GuidedFlowTest();
  @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->h.svc.start(waiting()));h.waitFor(()->h.find("1/15")!=null,5000,"HUD 준비");}
  @After public void end(){h.end();}
- Macro waiting(){Macro m=new Macro();m.rounds=15;m.startDelay=0;m.maxMinutes=0;Step s=new Step("WAIT");s.duration=60000;s.after=0;m.steps.add(s);return m;}
+ Macro waiting(){Macro m=new Macro();m.rounds=15;m.startDelay=0;Step s=new Step("WAIT");s.duration=60000;s.after=0;m.steps.add(s);return m;}
  Object field(Object o,String n){try{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new AssertionError(e);}}
  View panel(){return (View)field(h.svc.controller(),"panel");}RunHud hud(){return (RunHud)field(h.svc.controller(),"hud");}View hudView(){return (View)field(hud(),"view");}
  boolean touchable(Object o){return (((WindowManager.LayoutParams)field(o,"params")).flags&WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)==0;}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/NexFeatureTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/NexFeatureTest.java
@@ -12,7 +12,7 @@
  Rect bounds(View v){int[] location=new int[2];v.getLocationOnScreen(location);return new Rect(location[0],location[1],location[0]+v.getWidth(),location[1]+v.getHeight());}
  Rect canvas(){Rect[] out={null};main(()->{ViewGroup content=activity.findViewById(android.R.id.content);ViewGroup box=(ViewGroup)content.getChildAt(0);out[0]=bounds(box.getChildAt(4));});return out[0];}
  Step word(String type,String source,String text){Step s=new Step(type);s.text=text;s.source=source;s.match="EXACT";s.timeout=0;s.after=100;return s;}
- Macro macro(Step... steps){Macro m=new Macro();m.startDelay=100;m.maxMinutes=2;for(Step s:steps)m.steps.add(s);return m;}
+ Macro macro(Step... steps){Macro m=new Macro();m.startDelay=100;for(Step s:steps)m.steps.add(s);return m;}
  void start(Macro m){main(()->svc.start(m));}
  void done(){long end=SystemClock.elapsedRealtime()+20000;while(svc.running&&SystemClock.elapsedRealtime()<end)SystemClock.sleep(100);assertFalse("Run hung: "+svc.logText(),svc.running);SystemClock.sleep(200);}
  void complete(){done();assertEquals(svc.logText(),"완료",svc.status);}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OcrAccuracyCorpusTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OcrAccuracyCorpusTest.java
@@ -125,7 +125,7 @@
         }
         report("PXE16_CORPUS frames=1, queries=100, positive="+positive+", negative="+negative+", correct="+correct+", font_sp=22, fixed_regions=10, independent_frames=false, input="+inputWidth+"x"+inputHeight+", preparation_captures="+preparationCaptures+", preparation_ms="+preparationMs+", pixel_pairs=10, contrast_threshold=48, minimum_contrast="+minimumContrast+", preparation_ocr=0");
         assertEquals("통제된 한 프레임의 원문 일치 100조건\n"+errors,100,correct);
-        Macro macro=new Macro();macro.name="원래 좌표와 영역밖 무터치 검사";macro.startDelay=0;macro.gap=0;macro.maxMinutes=0;
+        Macro macro=new Macro();macro.name="원래 좌표와 영역밖 무터치 검사";macro.startDelay=0;macro.gap=0;
         for(int row=0;row<labels.length;row++)macro.steps.add(rule(row));
         Step outside=rule(0);outside.left=0;outside.right=1;outside.failure="SKIP";macro.steps.add(outside);
         h.main(()->h.svc.start(macro));h.waitFor(()->!h.svc.running,60000,"실제 새 OCR 좌표 터치가 완료되지 않았습니다");
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OcrStallRecoveryTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OcrStallRecoveryTest.java
@@ -40,7 +40,7 @@
     }
     Field field(String name)throws Exception{Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);return f;}
     Step text(){Step s=new Step("TEXT_TAP");s.text="안내 대상";s.match="EXACT";s.source="OCR";s.timeout=0;s.waitForever=true;s.immediate=true;s.after=0;return s;}
-    void start(){Macro m=new Macro();m.name="인식 지연 복구 검사";m.startDelay=0;m.maxMinutes=0;m.steps.add(text());h.main(()->h.svc.start(m));}
+    void start(){Macro m=new Macro();m.name="인식 지연 복구 검사";m.startDelay=0;m.steps.add(text());h.main(()->h.svc.start(m));}
     void countCaptures()throws Exception{
         screenshotField.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();originalScreenshot.take(executor,callback);});
     }
@@ -122,7 +122,7 @@
             if(recognitions.incrementAndGet()!=2)return actual;
             actual.addOnSuccessListener(firstText::set).addOnFailureListener(delayedText::trySetException);return delayedText.getTask();
         }));
-        Step step=text();step.immediate=false;Macro m=new Macro();m.name="재확인 대상 전환 검사";m.startDelay=0;m.maxMinutes=0;m.steps.add(step);
+        Step step=text();step.immediate=false;Macro m=new Macro();m.name="재확인 대상 전환 검사";m.startDelay=0;m.steps.add(step);
         h.main(()->h.svc.start(m));h.waitFor(()->firstText.get()!=null,18000,"두 번째 실제 OCR 시작 실패");
         assertEquals(2,captures.get());assertEquals(2,recognitions.get());
         h.main(()->h.a.startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
@@ -139,7 +139,7 @@
             // 대상 창을 아직 모르는 유한 대기에서는 새 OCR이나 다른 앱 터치를 시작하지 않습니다.
             window.set(h.svc,(MacroService.WindowSource)java.util.Collections::emptyList);
             Step finite=text();finite.immediate=false;finite.waitForever=false;finite.timeout=400;
-            Macro bounded=new Macro();bounded.name="미확정 대상 유한 대기 검사";bounded.startDelay=0;bounded.maxMinutes=0;bounded.steps.add(finite);
+            Macro bounded=new Macro();bounded.name="미확정 대상 유한 대기 검사";bounded.startDelay=0;bounded.steps.add(finite);
             h.main(()->h.svc.start(bounded));h.waitFor(()->!h.svc.running,2000,"미확정 대상에서 유한 timeout이 지켜지지 않았습니다");
             assertEquals(2,captures.get());assertEquals(2,recognitions.get());assertEquals(0,taps.get());
             assertTrue(h.svc.logText(),h.svc.logText().contains("대상 앱 확인 시간이 초과"));
@@ -148,7 +148,7 @@
     @Test public void finiteTargetChangeDoesNotBackRetryOnAnotherApp()throws Exception{
         h.main(()->h.entry.setText("아직 나타나지 않은 글자"));countCaptures();delayFirstRecognition();
         Step step=text();step.immediate=false;step.waitForever=false;step.timeout=400;step.failure="BACK_RETRY";step.retries=2;step.retryDelay=300;
-        Macro m=new Macro();m.name="유한 대기 대상 전환 검사";m.startDelay=0;m.maxMinutes=0;m.steps.add(step);
+        Macro m=new Macro();m.name="유한 대기 대상 전환 검사";m.startDelay=0;m.steps.add(step);
         h.main(()->h.svc.start(m));h.waitFor(()->firstText.get()!=null,18000,"유한 대기의 첫 실제 OCR 준비 실패");
         h.main(()->h.a.startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));
         h.waitFor(()->"com.android.settings".equals(h.svc.activePackage()),5000,"Settings 대상 전환 실패");
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/PxeRedesignTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/PxeRedesignTest.java
@@ -33,7 +33,7 @@
         h.main(()->{Rect visible=new Rect(),navVisible=new Rect();h.a.getWindow().getDecorView().getWindowVisibleDisplayFrame(visible);View nav=described("탐지");assertTrue(nav.getGlobalVisibleRect(navVisible));assertEquals(h.bounds(nav),navVisible);assertTrue("키보드 위의 탐색 영역",navVisible.bottom<=visible.bottom);});h.screenshot("PXE14_글자_키보드_탐색.png");review.tab("탐지",4);
     }
     @Test public void dockReadsLiveServiceWithoutReplacingViewsAndCleansCallbacks()throws Exception{
-        final View[] before={null};h.main(()->{Macro m=new Macro();m.startDelay=0;m.maxMinutes=1;Step wait=new Step("WAIT");wait.duration=4000;m.steps.add(wait);h.svc.start(m);h.svc.togglePause();h.a.refreshSetup();before[0]=described("실행 상태");});h.waitFor(()->h.svc.running,2000,"실행이 시작되지 않았습니다");SystemClock.sleep(600);
+        final View[] before={null};h.main(()->{Macro m=new Macro();m.startDelay=0;Step wait=new Step("WAIT");wait.duration=4000;m.steps.add(wait);h.svc.start(m);h.svc.togglePause();h.a.refreshSetup();before[0]=described("실행 상태");});h.waitFor(()->h.svc.running,2000,"실행이 시작되지 않았습니다");SystemClock.sleep(600);
         h.main(()->{assertSame(before[0],described("실행 상태"));assertEquals(h.svc.progressText(),((TextView)before[0]).getText().toString());assertTrue(((TextView)described("실행 시간")).getText().toString().contains("전체 경과"));h.svc.stop();});SystemClock.sleep(400);
         h.main(()->{assertSame(before[0],described("실행 상태"));assertEquals(h.svc.progressText(),((TextView)before[0]).getText().toString());h.a.finish();});h.in.waitForIdleSync();
         java.lang.reflect.Field handler=MainActivity.class.getDeclaredField("connectionUi"),callback=MainActivity.class.getDeclaredField("watchConnection");handler.setAccessible(true);callback.setAccessible(true);assertFalse(((Handler)handler.get(h.a)).hasCallbacks((Runnable)callback.get(h.a)));
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/RecognitionModeTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/RecognitionModeTest.java
@@ -34,7 +34,7 @@
         if(captureField!=null)captureField.set(h.svc,originalCapture);
     }
     Field field(String name)throws Exception{Field value=MacroService.class.getDeclaredField(name);value.setAccessible(true);return value;}
-    Macro macro(Step step){Macro value=new Macro();value.name="인식 방식 범위 검사";value.startDelay=0;value.maxMinutes=0;value.steps.add(step);return value;}
+    Macro macro(Step step){Macro value=new Macro();value.name="인식 방식 범위 검사";value.startDelay=0;value.steps.add(step);return value;}
     WatchConfig profile(Macro macro)throws Exception{
         Rect[] region={null};h.main(()->region[0]=h.bounds(h.entry));int[] size=h.svc.size();
         WatchConfig value=new WatchConfig();value.rule.text="안내 대상";value.rule.match="EXACT";value.rule.source="ACCESS";
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/RecognitionRegionTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/RecognitionRegionTest.java
@@ -46,7 +46,7 @@
     }
     Field field(String name)throws Exception{Field value=MacroService.class.getDeclaredField(name);value.setAccessible(true);return value;}
     Step text(){Step value=new Step("TEXT_TAP");value.text="안내 대상";value.match="EXACT";value.source="OCR";value.timeout=0;value.immediate=true;value.after=0;return value;}
-    Macro macro(Step step){Macro value=new Macro();value.name="실제 OCR 영역 검사";value.startDelay=0;value.maxMinutes=0;value.steps.add(step);return value;}
+    Macro macro(Step step){Macro value=new Macro();value.name="실제 OCR 영역 검사";value.startDelay=0;value.steps.add(step);return value;}
     Rect bounds(){Rect[] result={null};h.main(()->result[0]=h.bounds(h.entry));return result[0];}
     void region(Step step,Rect rectangle){int[] size=h.svc.size();step.left=rectangle.left*100.0/size[0];step.top=rectangle.top*100.0/size[1];step.right=rectangle.right*100.0/size[0];step.bottom=rectangle.bottom*100.0/size[1];}
     String normalized(String value){return value.replaceAll("\\s+","").toLowerCase(java.util.Locale.ROOT);}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/SearchContains32Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/SearchContains32Test.java
@@ -5,7 +5,7 @@
  @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setAllCaps(false);h.entry.setTextSize(24);h.entry.setContentDescription("Adobe");h.entry.setText("어도비");h.entry.setOnClickListener(v->taps++);h.svc.controller().minimize();});}
  @After public void end(){h.end();}
  void verify(String source)throws Exception{
-  Macro m=new Macro();m.name="포함 검색";m.startDelay=0;m.maxMinutes=0;Step s=new Step("TEXT_TAP");s.text="Adobe";s.source=source;s.match="EXACT";s.ignoreSpaces=false;s.ignoreCase=false;s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);
+  Macro m=new Macro();m.name="포함 검색";m.startDelay=0;Step s=new Step("TEXT_TAP");s.text="Adobe";s.source=source;s.match="EXACT";s.ignoreSpaces=false;s.ignoreCase=false;s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);
   h.main(()->h.svc.start(m));SystemClock.sleep(1500);assertEquals("어도비/접근성 설명으로 Adobe를 대신하지 않음",0,taps);
   h.main(()->h.entry.setText("AdobePro Creative 15"));h.waitFor(()->!h.svc.running,12000,"긴 문구 안 Adobe 포함 검색");assertEquals(1,taps);
   h.main(()->{h.entry.setText("상품 교육용 번들 15개");s.text="교육용번들";h.svc.start(m);});h.waitFor(()->!h.svc.running,12000,"한글 공백 포함 검색");assertEquals(2,taps);
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ServiceLifecycleTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ServiceLifecycleTest.java
@@ -21,7 +21,7 @@
         h.waitFor(()->MacroService.get()!=null&&MacroService.get()!=previous,12000,"새 접근성 서비스 연결 실패");h.svc=MacroService.get();h.fixture();
     }
     @After public void end(){h.end();}
-    Macro macro(){Macro m=new Macro();m.name="접근성 연결 수명 검사";m.startDelay=0;m.maxMinutes=0;Step s=new Step("WAIT");s.duration=600000;s.after=0;m.steps.add(s);return m;}
+    Macro macro(){Macro m=new Macro();m.name="접근성 연결 수명 검사";m.startDelay=0;Step s=new Step("WAIT");s.duration=600000;s.after=0;m.steps.add(s);return m;}
     void start(){h.main(()->h.svc.start(macro()));ControlDiagnostics.expandControls(h);h.waitFor(()->ControlDiagnostics.stopShown(h),3000,"실행 중 정지 컨트롤 표시 실패");}
     boolean shown(FloatingController c){boolean[] value={false};h.main(()->value[0]=c.shown());return value[0];}
     void oldCallbacks(FloatingController c){h.main(()->{c.show();c.refresh();c.update();});}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/SmallTextFlow31Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/SmallTextFlow31Test.java
@@ -24,7 +24,7 @@
    });h.in.waitForIdleSync();SystemClock.sleep(180);
    Rect[] screen={null};h.main(()->{int[] xy=new int[2];fixture[0].getLocationOnScreen(xy);screen[0]=new Rect(target[0]);screen[0].offset(xy[0],xy[1]);});int[] size=h.svc.size();Rect r=screen[0];
    Step s=new Step("TEXT_TAP");s.text=label;s.source="OCR";s.waitForever=true;s.immediate=true;s.after=0;s.left=(r.left-15)*100.0/size[0];s.right=(r.right+15)*100.0/size[0];s.top=(r.top-15)*100.0/size[1];s.bottom=(r.bottom+15)*100.0/size[1];
-   Macro m=new Macro();m.name="12px 실제 좌표";m.startDelay=0;m.rounds=1;m.maxMinutes=0;m.steps.add(s);long start=SystemClock.elapsedRealtime();h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,15000,"작은 글자 터치 실패: "+label+" theme"+theme);
+   Macro m=new Macro();m.name="12px 실제 좌표";m.startDelay=0;m.rounds=1;m.steps.add(s);long start=SystemClock.elapsedRealtime();h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,15000,"작은 글자 터치 실패: "+label+" theme"+theme);
    assertEquals(label,1,taps.get());assertEquals("다른 위치 터치",0,wrong.get());assertEquals("동일 화면 반복 캡처 없음",1,captures.get());android.util.Log.i("PXE_SMALL31",label+" theme="+theme+" cycleMs="+(SystemClock.elapsedRealtime()-start));
   }
  }
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/StrictRecognition28Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/StrictRecognition28Test.java
@@ -5,7 +5,7 @@
  @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setAllCaps(false);h.entry.setText("어도비");h.entry.setContentDescription("Adobe");h.entry.setOnClickListener(v->taps++);h.svc.controller().minimize();});}
  @After public void end(){h.end();}
  void verify(String source)throws Exception{
-  Macro m=new Macro();m.name="원문 완전 일치";m.startDelay=0;m.gap=0;m.maxMinutes=0;m.rounds=1;Step s=new Step("TEXT_TAP");s.source=source;s.text="Adobe";s.match="CONTAINS";s.ignoreCase=true;s.ignoreSpaces=true;s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);
+  Macro m=new Macro();m.name="원문 완전 일치";m.startDelay=0;m.gap=0;m.rounds=1;Step s=new Step("TEXT_TAP");s.source=source;s.text="Adobe";s.match="CONTAINS";s.ignoreCase=true;s.ignoreSpaces=true;s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);
   h.main(()->h.svc.start(m));SystemClock.sleep(2500);assertEquals("한글/접근성 설명을 영문으로 터치하면 안 됨",0,taps);assertTrue(h.svc.running);
   h.main(()->h.entry.setText("AdobePro"));SystemClock.sleep(2200);assertEquals("붙은 단어 일부를 터치하면 안 됨",0,taps);
   h.main(()->h.entry.setText("Adobe"));h.waitFor(()->!h.svc.running,12000,"원문 일치 미실행");assertEquals(1,taps);SystemClock.sleep(500);assertEquals(1,taps);
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Sustained26Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Sustained26Test.java
@@ -18,13 +18,13 @@
     volatile int taps;
     @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setText("Adobe");h.entry.setOnClickListener(v->taps++);h.svc.controller().minimize();});h.in.waitForIdleSync();}
     @After public void end(){h.end();}
-    Macro macro(){Macro m=new Macro();m.name="연속 OCR 검증";m.rounds=15;m.startDelay=0;m.gap=0;m.maxMinutes=0;Step s=new Step("TEXT_TAP");s.source="OCR";s.text="Adobe";s.match="EXACT";s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);return m;}
+    Macro macro(){Macro m=new Macro();m.name="연속 OCR 검증";m.rounds=15;m.startDelay=0;m.gap=0;Step s=new Step("TEXT_TAP");s.source="OCR";s.text="Adobe";s.match="EXACT";s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);return m;}
     @Test public void fiveEntryOcrRepeatBackRefreshCyclesKeepSameService()throws Exception{
         final int[] entries={0},backs={0};final android.widget.Button[] action={null};
         h.main(()->{LinearLayout body=new LinearLayout(h.a);body.setPadding(40,100,40,100);action[0]=new Button(h.a);action[0].setText("실행 확인");action[0].setOnClickListener(v->taps++);body.addView(action[0],new LinearLayout.LayoutParams(-1,Ui.dp(h.a,80)));h.detail=new AlertDialog.Builder(h.a).setTitle("검사 작업 화면").setView(body).create();h.detail.setOnDismissListener(d->backs[0]++);h.entry.setOnClickListener(v->{entries[0]++;h.detail.show();});});h.in.waitForIdleSync();
         Rect[] region={null};h.main(()->region[0]=h.bounds(h.entry));int[] size=h.svc.size();
         Macro m=macro();m.name="창 전환 연속 검증";m.steps.get(0).text="실행 확인";
-        WatchConfig p=new WatchConfig();p.rule.text="Adobe";p.rule.source="OCR";p.rule.match="EXACT";p.rule.immediate=true;p.rule.left=(region[0].left-2)*100.0/size[0];p.rule.top=(region[0].top-2)*100.0/size[1];p.rule.right=(region[0].right+2)*100.0/size[0];p.rule.bottom=(region[0].bottom+2)*100.0/size[1];p.targetPackage=h.a.getPackageName();p.macroName=m.name;p.startMs=0;p.repetitions=15;p.repeatGapMs=0;p.beforeBackMs=100;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.intervalSeconds=1;p.cooldownMs=1000;p.preventDuplicate=false;p.waitForRefresh=true;p.maxMinutes=0;
+        WatchConfig p=new WatchConfig();p.rule.text="Adobe";p.rule.source="OCR";p.rule.match="EXACT";p.rule.immediate=true;p.rule.left=(region[0].left-2)*100.0/size[0];p.rule.top=(region[0].top-2)*100.0/size[1];p.rule.right=(region[0].right+2)*100.0/size[0];p.rule.bottom=(region[0].bottom+2)*100.0/size[1];p.targetPackage=h.a.getPackageName();p.macroName=m.name;p.startMs=0;p.repetitions=15;p.repeatGapMs=0;p.beforeBackMs=100;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.intervalSeconds=1;p.cooldownMs=1000;p.preventDuplicate=false;p.waitForRefresh=true;
         MacroService service=h.svc;int process=android.os.Process.myPid();long began=SystemClock.elapsedRealtime();
         h.main(()->{Store.put(h.a,m);h.svc.startWatch(p);});
         for(int cycle=1;cycle<=5;cycle++){
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/TargetWords28Test.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/TargetWords28Test.java
@@ -13,7 +13,7 @@
     final GuidedFlowTest h=new GuidedFlowTest();final Control28Test controls=new Control28Test();
     @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->Ui.prefs(h.a).edit().putString("target_words","[]").putString("word_match","EXACT").putBoolean("hud_expanded",false).apply());}
     @After public void end(){h.end();}
-    Macro waitMacro(){Macro m=new Macro();m.name="글자 전환 동작";m.startDelay=0;m.maxMinutes=0;Step s=new Step("WAIT");s.duration=100;s.after=0;m.steps.add(s);return m;}
+    Macro waitMacro(){Macro m=new Macro();m.name="글자 전환 동작";m.startDelay=0;Step s=new Step("WAIT");s.duration=100;s.after=0;m.steps.add(s);return m;}
     @Test public void savedShortcutsDeduplicateDeleteAndDoNotRewriteMacro(){
         h.main(()->{String before=Store.load(h.a).json().toString();TargetWords.add(h.a," Adobe ");TargetWords.add(h.a,"Adobe");TargetWords.add(h.a,"배");assertEquals(2,TargetWords.items(h.a).size());TargetWords.select(h.a,"Adobe");assertEquals("Adobe",WatchStore.load(h.a).rule.text);assertEquals("Adobe",Ui.prefs(h.a).getString("word",""));assertEquals(before,Store.load(h.a).json().toString());TargetWords.remove(h.a,"배");assertEquals(java.util.Collections.singletonList("Adobe"),TargetWords.items(h.a));});
     }
@@ -26,14 +26,14 @@
         h.waitFor(()->h.svc.watching,4000,"탐지 실행 시작");long old=h.svc.runRevision();h.main(()->TargetWords.select(h.a,"새대상"));assertTrue(h.svc.runRevision()>old);assertFalse(h.svc.paused);assertEquals(19,WatchStore.load(h.a).intervalSeconds);assertEquals(15,WatchStore.load(h.a).repetitions);h.waitFor(()->taps.get()==1,10000,"새 단축키 글자 실제 터치");h.main(()->h.svc.stop());assertEquals(1,taps.get());
     }
     @Test public void activeSingleWordIsShownAndShortcutReplacesItWithoutOldTap()throws Exception{
-        AtomicInteger taps=new AtomicInteger();h.main(()->{h.entry.setText("단일새글자");h.entry.setOnClickListener(v->taps.incrementAndGet());WatchConfig saved=new WatchConfig();saved.rule.text="예전탐지";WatchStore.save(h.a,saved);Macro m=new Macro();m.name="PXE 글자 모드";m.startDelay=0;m.maxMinutes=0;Step word=new Step("TEXT_TAP");word.text="단일이전글자";word.source="ACCESS";word.waitForever=true;word.timeout=0;word.after=0;m.steps.add(word);h.svc.restartWord(m);assertEquals("단일이전글자",TargetWords.current(h.a));});
+        AtomicInteger taps=new AtomicInteger();h.main(()->{h.entry.setText("단일새글자");h.entry.setOnClickListener(v->taps.incrementAndGet());WatchConfig saved=new WatchConfig();saved.rule.text="예전탐지";WatchStore.save(h.a,saved);Macro m=new Macro();m.name="PXE 글자 모드";m.startDelay=0;Step word=new Step("TEXT_TAP");word.text="단일이전글자";word.source="ACCESS";word.waitForever=true;word.timeout=0;word.after=0;m.steps.add(word);h.svc.restartWord(m);assertEquals("단일이전글자",TargetWords.current(h.a));});
         long before=h.svc.runRevision();h.main(()->TargetWords.select(h.a,"단일새글자"));assertTrue(h.svc.runRevision()>before);h.waitFor(()->taps.get()==1&&!h.svc.running,10000,"단일 글자 교체 터치");SystemClock.sleep(300);assertEquals(1,taps.get());assertEquals("단일새글자",TargetWords.current(h.a));
     }
     @Test public void ordinaryMacroWithTheSameNameIsNotRestartedOrRewritten(){
         h.main(()->{Macro m=waitMacro();m.name="PXE 글자 모드";m.rounds=0;m.gap=0;Store.save(h.a,m);String before=Store.load(h.a).json().toString();h.svc.start(m);long revision=h.svc.runRevision();TargetWords.select(h.a,"보존대상");assertTrue(h.svc.running);assertEquals(revision,h.svc.runRevision());assertEquals(before,Store.load(h.a).json().toString());});
     }
     @Test public void missingTextScrollUsesActualSlowHalfDistanceGesture()throws Exception{
-        long[] down={0},elapsed={0};float[] first={0},travel={0};h.main(()->{((android.view.View)h.entry.getParent()).setOnTouchListener((v,event)->{if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){down[0]=event.getEventTime();first[0]=event.getRawY();}if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP){elapsed[0]=event.getEventTime()-down[0];travel[0]=first[0]-event.getRawY();v.performClick();}return true;});Macro m=new Macro();m.startDelay=0;m.maxMinutes=0;Step word=new Step("TEXT_TAP");word.text="없는글자";word.source="ACCESS";word.timeout=300;word.failure="SCROLL_RETRY";word.retries=1;word.retryDelay=300;word.after=0;m.steps.add(word);h.svc.start(m);});
+        long[] down={0},elapsed={0};float[] first={0},travel={0};h.main(()->{((android.view.View)h.entry.getParent()).setOnTouchListener((v,event)->{if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){down[0]=event.getEventTime();first[0]=event.getRawY();}if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP){elapsed[0]=event.getEventTime()-down[0];travel[0]=first[0]-event.getRawY();v.performClick();}return true;});Macro m=new Macro();m.startDelay=0;Step word=new Step("TEXT_TAP");word.text="없는글자";word.source="ACCESS";word.timeout=300;word.failure="SCROLL_RETRY";word.retries=1;word.retryDelay=300;word.after=0;m.steps.add(word);h.svc.start(m);});
         h.waitFor(()->elapsed[0]>0&&!h.svc.running,10000,"글자 없음 자동 스크롤");assertTrue("완만한 실제 제스처 "+elapsed[0],elapsed[0]>=700&&elapsed[0]<3000);assertEquals(h.svc.size()[1]*.225,travel[0],30);
     }
     @Test public void invalidTargetAndCancelledEditorKeepOldExecution()throws Exception{
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/TextConfirmationTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/TextConfirmationTest.java
@@ -46,7 +46,7 @@
     }
     Field field(String name)throws Exception{Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);return f;}
     Step text(){Step s=new Step("TEXT_TAP");s.text="안내 대상";s.match="EXACT";s.source="OCR";s.timeout=6000;s.waitForever=true;s.immediate=false;s.after=0;return s;}
-    void start(Step step){Macro m=new Macro();m.name="글자 재확인 대기 검사";m.startDelay=0;m.maxMinutes=0;m.steps.add(step);h.main(()->h.svc.start(m));}
+    void start(Step step){Macro m=new Macro();m.name="글자 재확인 대기 검사";m.startDelay=0;m.steps.add(step);h.main(()->h.svc.start(m));}
     String evidence(){return "캡처="+captures.get()+", OCR="+recognitions.get()+", 터치="+taps.get()+", 실행="+h.svc.running+"\n재확인="+confirmationText.get()+"\n"+h.svc.progressText()+"\n"+h.svc.logText();}
     void confirmActualMissingFrame(){
         h.waitFor(()->confirmationText.get()!=null,18000,"두 번째 실제 OCR 결과가 없습니다");
--- /dev/null
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/UnlimitedRun49Test.java
@@ -0,0 +1,44 @@
+package kr.yunseok.touchmacro;
+
+import android.os.SystemClock;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.Test;
+import org.junit.runner.RunWith;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class UnlimitedRun49Test {
+    @Test public void importedOneMinuteLimitDoesNotStopWatchOrMacro() throws Exception {
+        GuidedFlowTest h=new GuidedFlowTest();
+        h.boot();
+        try {
+            h.fixture();
+            Macro saved=new Macro();
+            saved.name="이전 실행 시간 설정 확인";
+            saved.startDelay=0;
+            Step wait=new Step("WAIT");
+            wait.duration=90000;
+            saved.steps.add(wait);
+            Macro macro=new Macro(saved.json().put("maxMinutes",1));
+            WatchConfig config=new WatchConfig();
+            config.rule.source="ACCESS";
+            config.rule.text="안내 대상";
+            config.startMs=0;
+            config.tapFound=false;
+            config.targetPackage=h.a.getPackageName();
+            config.macroName=macro.name;
+            WatchConfig watch=new WatchConfig(config.json().put("maxMinutes",1));
+            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
+            h.waitFor(()->"매크로 실행".equals(h.svc.watchPhase),10000,"매크로 진입");
+            SystemClock.sleep(62000);
+            assertTrue(h.svc.logText(),h.svc.running);
+            assertEquals("매크로 실행",h.svc.watchPhase);
+            h.main(()->h.svc.togglePause());
+            assertTrue(h.svc.paused);
+            h.main(()->h.svc.togglePause());
+            assertFalse(h.svc.paused);
+            h.main(()->h.svc.stop());
+            h.waitFor(()->!h.svc.running,3000,"직접 정지");
+        } finally {h.end();}
+    }
+}
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/WatchFlowTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/WatchFlowTest.java
@@ -25,8 +25,8 @@
             activity.setContentView(box);svc.showControls();svc.controller().minimize();
         });in.waitForIdleSync();SystemClock.sleep(600);
         Rect[] region={null},button={null};main(()->{region[0]=bounds(target);button[0]=bounds(action);});int[] size=svc.size();
-        Macro m=new Macro();m.name="탐지 검증";m.startDelay=0;m.maxMinutes=1;Step tap=new Step("TAP");tap.x=button[0].exactCenterX()*100.0/size[0];tap.y=button[0].exactCenterY()*100.0/size[1];tap.after=200;m.steps.add(tap);
-        WatchConfig p=new WatchConfig();p.cooldownMs=2000;p.preventDuplicate=false;p.repetitions=1;p.tapFound=false;p.rule.text="감지 대상";p.rule.match="EXACT";p.rule.source="ACCESS";p.rule.left=5;p.rule.right=95;p.rule.top=(region[0].top+10)*100.0/size[1];p.rule.bottom=(region[0].bottom-10)*100.0/size[1];p.intervalSeconds=3;p.waitForRefresh=true;p.settleMs=300;p.returnMs=300;p.maxMinutes=1;
+        Macro m=new Macro();m.name="탐지 검증";m.startDelay=0;Step tap=new Step("TAP");tap.x=button[0].exactCenterX()*100.0/size[0];tap.y=button[0].exactCenterY()*100.0/size[1];tap.after=200;m.steps.add(tap);
+        WatchConfig p=new WatchConfig();p.cooldownMs=2000;p.preventDuplicate=false;p.repetitions=1;p.tapFound=false;p.rule.text="감지 대상";p.rule.match="EXACT";p.rule.source="ACCESS";p.rule.left=5;p.rule.right=95;p.rule.top=(region[0].top+10)*100.0/size[1];p.rule.bottom=(region[0].bottom-10)*100.0/size[1];p.intervalSeconds=3;p.waitForRefresh=true;p.settleMs=300;p.returnMs=300;
         main(()->Store.save(activity,m));main(()->svc.startWatch(p));SystemClock.sleep(4100);assertEquals("Outside-region accessibility text triggered",0,taps);main(()->svc.stop());
         // Only the canvas text is inside the region: this proves the OCR path triggers the macro.
         p.rule.source="OCR";main(()->svc.startWatch(p));waitFor(()->svc.watchCompleted>=1,30000,"No OCR-triggered macro/back cycle");assertEquals(1,taps);assertEquals(1,backs);assertTrue(svc.watching);assertTrue(svc.controller().isCollapsed());
--- 48차/source/app/src/androidTest/java/kr/yunseok/touchmacro/WatchPresetTest.java
+++ 49차/source/app/src/androidTest/java/kr/yunseok/touchmacro/WatchPresetTest.java
@@ -47,7 +47,7 @@
         });in.waitForIdleSync();SystemClock.sleep(500);
         Rect[] actionRect={null},entryRect={null};main(()->{actionRect[0]=bounds(action);detail.dismiss();});in.waitForIdleSync();main(()->entryRect[0]=bounds(entry));
         main(()->detail.setOnDismissListener(d->{backs++;if(backs==1)firstBack=SystemClock.elapsedRealtime();}));
-        int[] size=svc.size();Macro m=new Macro();m.name="15회 검증 매크로";m.rounds=15;m.startAt=2;m.startDelay=0;m.gap=0;m.maxMinutes=1;
+        int[] size=svc.size();Macro m=new Macro();m.name="15회 검증 매크로";m.rounds=15;m.startAt=2;m.startDelay=0;m.gap=0;
         Step wait=new Step("WAIT");wait.duration=1;wait.after=0;m.steps.add(wait);
         Step tap=new Step("TAP");tap.x=actionRect[0].exactCenterX()*100/size[0];tap.y=actionRect[0].exactCenterY()*100/size[1];tap.duration=70;tap.after=30;m.steps.add(tap);
         WatchConfig p=new WatchConfig();p.cooldownMs=10000;p.preventDuplicate=false;p.repeatGapMs=0;p.rule.text="예약 가능";p.rule.source="ACCESS";p.rule.match="EXACT";p.rule.left=(entryRect[0].left-2)*100.0/size[0];p.rule.top=(entryRect[0].top-2)*100.0/size[1];p.rule.right=(entryRect[0].right+2)*100.0/size[0];p.rule.bottom=(entryRect[0].bottom+2)*100.0/size[1];p.macroName=m.name;p.entryMs=300;p.settleMs=300;p.returnMs=300;
--- 48차/source/app/src/main/java/kr/yunseok/touchmacro/ExecutionMetrics.java
+++ 49차/source/app/src/main/java/kr/yunseok/touchmacro/ExecutionMetrics.java
@@ -1,26 +1,51 @@
-package kr.yunseok.touchmacro;
-
-/** 활성 시간만 측정합니다. 단계에는 OCR·캡처가 포함되므로 서로 더하지 않습니다. */
-final class ExecutionMetrics {
-    private final long[] totals=new long[4],began={-1,-1,-1,-1},limits=new long[4];
-    private int steps,ocrCount;
-    private boolean finished;
-    private void begin(int index,long now,long limit){if(!finished){began[index]=now;limits[index]=limit;}}
-    private long duration(int index,long now){return began[index]<0?0:Math.max(0,(limits[index]>0?Math.min(now,limits[index]):now)-began[index]);}
-    private void end(int index,long now){if(!finished&&began[index]>=0){totals[index]+=duration(index,now);began[index]=-1;if(index==0)steps++;if(index==1)ocrCount++;}}
-    synchronized void beginStep(long now){begin(0,now,0);}
-    synchronized void endStep(long now){end(0,now);}
-    synchronized void beginOcr(long now){begin(1,now,0);}
-    synchronized void endOcr(long now){end(1,now);}
-    synchronized void beginCapture(long now){begin(2,now,0);}
-    synchronized void endCapture(long now){end(2,now);}
-    synchronized void beginConfigured(long now,long limit){begin(3,now,limit);}
-    synchronized void endConfigured(long now){end(3,now);}
-    synchronized void finish(long now){if(finished)return;for(int i=0;i<4;i++){totals[i]+=duration(i,now);began[i]=-1;}finished=true;}
-    synchronized Snapshot snapshot(long now){return new Snapshot(totals[0]+duration(0,now),steps,totals[1]+duration(1,now),ocrCount,totals[2]+duration(2,now),totals[3]+duration(3,now));}
-    static final class Snapshot {
-        final long stepMs,ocrMs,captureMs,configuredMs;
-        final int steps,ocrCount;
-        Snapshot(long stepMs,int steps,long ocrMs,int ocrCount,long captureMs,long configuredMs){this.stepMs=stepMs;this.steps=steps;this.ocrMs=ocrMs;this.ocrCount=ocrCount;this.captureMs=captureMs;this.configuredMs=configuredMs;}
-    }
-}
+package kr.yunseok.touchmacro;
+

~~~~~~~~
