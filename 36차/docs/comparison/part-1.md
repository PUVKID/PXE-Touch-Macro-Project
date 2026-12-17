# Source comparison

```diff
--- 35차/source/README.md
+++ 36차/source/README.md
@@ -1,17 +1,5 @@
-# PXE 35차 · 3.5.0 소스
+# PXE 36차 · 3.6.0 소스
 
-| 구성 | 역할 |
-|---|---|
-| MacroService | 화면 읽기 지연 복구, 실제 터치와 OCR 단일 실행, 정지/일시정지 |
-| RunHud / FloatingController | 표시를 유지하는 이동식 진행창, 입력 통과, 자동 빈자리 배치 |
-| OverlaySnapshot | 자체 창 OCR 제외, 변경 세대 검사, 가림 미관측 보호 |
-| OcrInput | 작은 영역 최대3배, 단색 바깥 여백 축소, 분리된1~6영역 단일 atlas, 원좌표 복원 |
-| OcrSearchIndex / TextRules | 프레임 한정 원문·좌표 색인 공유, 한글 자모·영문·숫자 포함 검색 |
+반복 표시 왼쪽에 현재 실행 상태를 표시합니다. OCR 영역과 PXE 위젯이 겹치면 먼저 진행창의 빈자리를 찾고, 겹침이 남으면 해당 위젯만 캡처 직전에 잠깐 투명하게 처리합니다. 픽셀을 얻은 뒤 원래 표시를 복원하고 OCR을 수행합니다.
 
-기존 단일/다중 검색어·영역 순위·녹화·분기·초 단위 대기·반복·자주 쓰는 글자·라이트/다크를 유지합니다. AI/LLM은 추가하지 않습니다.
-
-빌드: `tools/project_paths.py`의 환경 경로와 `tools/sync_build.py`로 기준 소스를 일반 빌드 사본에 동기화합니다. Android SDK35/Java17 바이트코드/Gradle8.13, 기존 서명은 외부 `NEX_SIGNING_DIR`에서만 읽습니다. 키·비밀번호는 소스에 포함하지 않습니다.
-
-atlas 출력은4MP 예산이며, 기존 원본 유지 fallback은 화면 원본 크기가4MP를 넘을 수 있습니다. 확대는 손실된 원본 획을 복원하지 않습니다. 진행창이 물리적으로 가린 픽셀은 OCR에서 미관측으로 처리합니다. 인식할 영역과 겹치지 않게 이동시키면 됩니다. 가능한 빈자리는 자동 배치합니다. 권한 해제·보안 캡처 제한·명시한 유한 대기/실행 제한을 무시하지 않습니다.
-
-이전33차 원본은 별도 보존합니다. 최종 검사 범위·실측 수치는 차수 폴더 검증 문서를 확인하세요.
+빌드 방법은 [빌드방법.txt](빌드방법.txt)를 참조하세요. Android SDK 35, Java 17, Gradle 8.13을 사용합니다. 서명키는 빌드 환경에서 별도로 공급합니다.
--- 35차/source/app/build.gradle
+++ 36차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 35; versionName '3.5.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 36; versionName '3.6.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- 35차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
+++ 36차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
@@ -1,12 +1,12 @@
-package kr.yunseok.touchmacro;
-import android.os.*;import android.view.*;import java.lang.reflect.*;import java.util.concurrent.atomic.*;import org.junit.*;import static org.junit.Assert.*;import org.junit.runner.RunWith;import androidx.test.ext.junit.runners.AndroidJUnit4;
-@RunWith(AndroidJUnit4.class) public class OverlayWatch34Test {
- final GuidedFlowTest h=new GuidedFlowTest();final AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();Field screen,engine;MacroService.ScreenshotSource original;com.google.mlkit.vision.text.TextRecognizer originalEngine;final AtomicInteger recognitions=new AtomicInteger();volatile String latestText="";WatchConfig profile;@Rule public org.junit.rules.TestName caseName=new org.junit.rules.TestName();
- @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());});screen=MacroService.class.getDeclaredField("screenshotSource");screen.setAccessible(true);original=(MacroService.ScreenshotSource)screen.get(h.svc);engine=MacroService.class.getDeclaredField("recognizer");engine.setAccessible(true);originalEngine=(com.google.mlkit.vision.text.TextRecognizer)engine.get(h.svc);engine.set(h.svc,Proxy.newProxyInstance(com.google.mlkit.vision.text.TextRecognizer.class.getClassLoader(),new Class<?>[]{com.google.mlkit.vision.text.TextRecognizer.class},(proxy,method,args)->{Object result=method.invoke(originalEngine,args);if(method.getName().equals("process")){recognitions.incrementAndGet();((com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>)result).addOnSuccessListener(Runnable::run,text->latestText=text.getText());}return result;}));screen.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});}
- @After public void close()throws Exception{if(h.a!=null){h.screenshot("34_overlay_"+caseName.getMethodName()+".png");org.json.JSONObject data=new org.json.JSONObject().put("captures",captures.get()).put("recognitions",recognitions.get()).put("ocr",latestText).put("entry_text",h.entry.getText().toString()).put("entry_attached",h.entry.isAttachedToWindow()).put("entry_shown",h.entry.isShown()).put("log",h.svc==null?"":h.svc.logText());Field input=MacroService.class.getDeclaredField("lastOcrInput");input.setAccessible(true);OcrInput last=(OcrInput)input.get(h.svc);if(last!=null)data.put("input_source",last.source.toString()).put("input_width",last.inputWidth).put("input_height",last.inputHeight).put("scale_x",last.scaleX);try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_overlay_"+caseName.getMethodName()+".json"))){out.write(data.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}h.end();if(engine!=null&&h.svc!=null)engine.set(h.svc,originalEngine);if(screen!=null&&h.svc!=null)screen.set(h.svc,original);if(profile!=null)WatchStore.blocked(h.a,profile,false);}
- void start(boolean blocked)throws Exception{Macro m=new Macro();m.name="가림 검사";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);profile=new WatchConfig();profile.rule.text="ZXQ991실험";profile.rule.match="CONTAINS";profile.rule.source="OCR";profile.rule.immediate=true;profile.targetPackage=h.a.getPackageName();profile.macroName=m.name;profile.startMs=0;profile.entryMs=300;profile.returnMs=300;profile.settleMs=300;profile.intervalSeconds=60;profile.repetitions=1;profile.rearmMs=1000;profile.preventDuplicate=blocked;h.main(()->{Store.put(h.a,m);WatchStore.blocked(h.a,profile,blocked);h.svc.startWatch(profile);});h.waitFor(()->captures.get()>=1,12000,"캡처 시작");Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{try{RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);Method expand=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);expand.setAccessible(true);expand.invoke(hud,true);}catch(Exception e){throw new RuntimeException(e);}});}
- @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
- @Test public void maskedAbsenceDoesNotUnlockUntilARealUncoveredAbsenceIsObserved()throws Exception{start(true);h.waitFor(()->captures.get()>=3,12000,"가림 관측");SystemClock.sleep(1600);assertTrue("가림을 사라짐으로 취급하면 안 됨",WatchStore.blocked(h.a,profile));h.main(()->h.svc.controller().setVisible(false));h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"가림 없는 실제 부재 확인");h.main(()->{h.entry.setText("ZXQ991실험");h.svc.controller().setVisible(true);});h.waitFor(()->taps.get()==1,12000,"진짜 재등장 · OCR="+latestText+" · 캡처="+captures+" · 추론="+recognitions);assertEquals(1,taps.get());}
-
- @Test public void coveredFiniteBranchNeverExecutesTheMissingAction()throws Exception{Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.waitForever=false;m.steps.add(branch);Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"미관측 유한 분기 종료");assertEquals("가린 영역에서 missing 분기를 실행하면 안 됨",0,taps.get());assertTrue(h.svc.logText(),h.svc.logText().contains("가린 영역"));}
-}
+package kr.yunseok.touchmacro;
+import android.os.*;import android.view.*;import java.lang.reflect.*;import java.util.concurrent.atomic.*;import org.junit.*;import static org.junit.Assert.*;import org.junit.runner.RunWith;import androidx.test.ext.junit.runners.AndroidJUnit4;
+@RunWith(AndroidJUnit4.class) public class OverlayWatch34Test {
+ final GuidedFlowTest h=new GuidedFlowTest();final AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();Field screen,engine;MacroService.ScreenshotSource original;com.google.mlkit.vision.text.TextRecognizer originalEngine;final AtomicInteger recognitions=new AtomicInteger();volatile String latestText="";WatchConfig profile;@Rule public org.junit.rules.TestName caseName=new org.junit.rules.TestName();
+ @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());});screen=MacroService.class.getDeclaredField("screenshotSource");screen.setAccessible(true);original=(MacroService.ScreenshotSource)screen.get(h.svc);engine=MacroService.class.getDeclaredField("recognizer");engine.setAccessible(true);originalEngine=(com.google.mlkit.vision.text.TextRecognizer)engine.get(h.svc);engine.set(h.svc,Proxy.newProxyInstance(com.google.mlkit.vision.text.TextRecognizer.class.getClassLoader(),new Class<?>[]{com.google.mlkit.vision.text.TextRecognizer.class},(proxy,method,args)->{Object result=method.invoke(originalEngine,args);if(method.getName().equals("process")){recognitions.incrementAndGet();((com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>)result).addOnSuccessListener(Runnable::run,text->latestText=text.getText());}return result;}));screen.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});}
+ @After public void close()throws Exception{if(h.a!=null){h.screenshot("34_overlay_"+caseName.getMethodName()+".png");org.json.JSONObject data=new org.json.JSONObject().put("captures",captures.get()).put("recognitions",recognitions.get()).put("ocr",latestText).put("entry_text",h.entry.getText().toString()).put("entry_attached",h.entry.isAttachedToWindow()).put("entry_shown",h.entry.isShown()).put("log",h.svc==null?"":h.svc.logText());Field input=MacroService.class.getDeclaredField("lastOcrInput");input.setAccessible(true);OcrInput last=(OcrInput)input.get(h.svc);if(last!=null)data.put("input_source",last.source.toString()).put("input_width",last.inputWidth).put("input_height",last.inputHeight).put("scale_x",last.scaleX);try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_overlay_"+caseName.getMethodName()+".json"))){out.write(data.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}h.end();if(engine!=null&&h.svc!=null)engine.set(h.svc,originalEngine);if(screen!=null&&h.svc!=null)screen.set(h.svc,original);if(profile!=null)WatchStore.blocked(h.a,profile,false);}
+ void start(boolean blocked,boolean narrow)throws Exception{Macro m=new Macro();m.name="가림 검사";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);profile=new WatchConfig();profile.rule.text="ZXQ991실험";profile.rule.match="CONTAINS";profile.rule.source="OCR";profile.rule.immediate=true;profile.targetPackage=h.a.getPackageName();profile.macroName=m.name;profile.startMs=0;profile.entryMs=300;profile.returnMs=300;profile.settleMs=300;profile.intervalSeconds=60;profile.repetitions=1;profile.rearmMs=1000;profile.preventDuplicate=blocked;if(narrow){profile.rule.left=18;profile.rule.top=25;profile.rule.right=85;profile.rule.bottom=42;}h.main(()->{Store.put(h.a,m);WatchStore.blocked(h.a,profile,blocked);h.svc.startWatch(profile);});h.waitFor(()->captures.get()>=1,12000,"캡처 시작");Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{try{RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);Method expand=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);expand.setAccessible(true);expand.invoke(hud,true);}catch(Exception e){throw new RuntimeException(e);}});}
+ @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false,true);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001||view.getTransitionAlpha()!=1f)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
+ @Test public void realAbsenceBehindWidgetUnlocksAndReappearanceTaps()throws Exception{start(true,false);h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"위젯을 켠 상태에서 실제 부재 확인");h.main(()->h.entry.setText("ZXQ991실험"));h.waitFor(()->taps.get()==1,12000,"진짜 재등장 · OCR="+latestText);assertEquals(1,taps.get());}
+
+ @Test public void finiteBranchUsesActualExposedAbsence()throws Exception{Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.waitForever=false;m.steps.add(branch);Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"미관측 유한 분기 종료");assertEquals("실제로 가림을 해소한 화면에서 없음 분기 실행",1,taps.get());}
+}
--- /dev/null
+++ 36차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
@@ -0,0 +1,97 @@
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
+            Ui.prefs(h.a).edit().putBoolean("hud_expanded", true)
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
+        h.main(() -> Ui.prefs(h.a).edit().remove("hud_expanded").remove("hud_x").remove("hud_y").commit());
+    }
+
+    @Test public void statusSymbolUpdatesBesideLiveCounter() throws Exception {
+        Field f = RunHud.class.getDeclaredField("indicator"); f.setAccessible(true);
+        TextView indicator = (TextView) f.get(hud);
+        assertEquals("0/3", h.svc.compactCounter());
+        h.waitFor(() -> "▶".contentEquals(indicator.getText()), 2500, "실행 표시");
+        h.screenshot("36_widget_running.png");
+        h.main(() -> h.svc.togglePause());
+        h.waitFor(() -> "Ⅱ".contentEquals(indicator.getText()), 2500, "일시정지 표시");
+        h.main(() -> h.svc.stop());
+        h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
+    }
+
+    @Test public void realOcrTapsTextOriginallyCoveredByExpandedHud() throws Exception {
+        AtomicInteger taps = new AtomicInteger();
+        Button[] button = new Button[1];
+        h.main(() -> {
+            h.svc.stop();
+            FrameLayout fixture = new FrameLayout(h.a); fixture.setBackgroundColor(0xfffafafa);
+            h.a.setContentView(fixture);
+            Rect overlay = h.bounds(hud.gestureView());
+            int[] origin = new int[2]; fixture.getLocationOnScreen(origin);
+            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
+                Math.round(h.screenX(300)), Math.round(h.screenY(110)));
+            layout.leftMargin = overlay.left + Math.round(h.screenX(45))-origin[0];
+            layout.topMargin = overlay.top + Math.round(h.screenY(115))-origin[1];
+            button[0] = new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
+            button[0].setOnClickListener(v -> taps.incrementAndGet());fixture.addView(button[0],layout);
+        });
+        h.in.waitForIdleSync();
+        h.main(() -> {
+            Rect overlay=h.bounds(hud.gestureView()), target=h.bounds(button[0]);
+            assertTrue(overlay+" physically covers "+target,overlay.contains(target.centerX(),target.centerY()));
+        });
+        Macro macro = new Macro();macro.startDelay=0;
+        Step text = new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";
+        text.waitForever=true;text.immediate=true;text.after=0;macro.steps.add(text);
+        h.main(() -> h.svc.start(macro));
+        h.waitFor(() -> !h.svc.running, 15000, "위젯에 가린 글자 실제 OCR·터치 완료");
+        assertEquals(1,taps.get());
+        h.waitFor(() -> hud.gestureView().getTransitionAlpha()==1f,2000,"캡처 뒤 위젯 복원");
+    }
+
+    @Test public void exposureRestoresAutomaticallyIfCaptureDoesNotReturn() throws Exception {
+        h.main(() -> {
+            assertTrue(h.svc.controller().exposeCaptureScopes(new Step[]{new Step()}));
+            assertEquals(0f,hud.gestureView().getTransitionAlpha(),0f);
+        });
+        h.waitFor(() -> hud.gestureView().getTransitionAlpha()==1f,2000,"응답 없는 캡처 뒤 위젯 복원");
+    }
+}
--- 35차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 36차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -1,188 +1,230 @@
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
- private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false;
- public boolean recording=false;private boolean once=false;private int replace=-1;private long session=0;private boolean collapsed=true, visible=true,disposed=false,gesturePassThrough=false,hudGesturePassThrough=false;private long lastReplayEnd=0;private int lastRecorded=-1;
- public FloatingController(MacroService s){owner=s;wm=(WindowManager)s.getSystemService(Context.WINDOW_SERVICE);}
- private Context ctx(){return Ui.themed(owner);}private int dp(float v){return Ui.dp(owner,v);}private int scaled(float v){return dp(v*Ui.prefs(owner).getInt("scale",100)/100f);}
- private WindowManager.LayoutParams layout(int w,int height,boolean touch){
-  WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,height,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|(touch?0:WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.START;return p;
- }
- private boolean usable(){return !disposed&&owner.connectionActive();}
- public void show(){if(!usable()||panel!=null)return;KeepAliveService.show(owner);build();if(panel!=null)h.post(ticker);}
- public void refresh(){if(!usable()||panel==null)return;removePanel();build();}
- private final Runnable ticker=new Runnable(){@Override public void run(){if(!usable()||panel==null)return;if(builtRunning!=owner.running)refresh();if(!usable()||panel==null)return;Ui.textIfChanged(status,caption());updatePlay();updateHud();h.postDelayed(this,250);}};
- private void updatePlay(){if(play!=null){if(recording){Ui.textIfChanged(play,"완료");}else Ui.controlIcon(play,!owner.running||owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);String description=recording?"녹화 완료":!owner.running?"글자 탐지 시작":owner.paused?"계속 실행":"일시정지";if(!android.text.TextUtils.equals(play.getContentDescription(),description))play.setContentDescription(description);}}
- private void startDetection(){
-  if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
-  owner.restartWatch(WatchStore.load(owner));
- }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(owner.progressText(),owner.timingText(),visible);}}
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
-  if(!visible)setVisible(false);rebuildMarkers();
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
- @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){overlayChanged();int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));params.y=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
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
- public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
- public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
- private long overlayRevision=0;
- void overlayChanged(){overlayRevision++;}
- boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
- boolean avoidCaptureScopes(Step[] scopes){if(hud==null)return false;int[] size=owner.size();Rect[] boxes=new Rect[scopes.length];for(int i=0;i<scopes.length;i++)boxes[i]=OcrInput.region(scopes[i],size[0],size[1]);return hud.avoid(boxes);}
- OverlaySnapshot captureMask(){int[] size=owner.size();ArrayList<Rect> boxes=new ArrayList<>();for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){if(!(v.getLayoutParams() instanceof WindowManager.LayoutParams)||((WindowManager.LayoutParams)v.getLayoutParams()).type!=WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY||v.getVisibility()!=View.VISIBLE||!v.isAttachedToWindow()||v.getAlpha()<=0||v.getWidth()==0||v.getHeight()==0)continue;int[] at=new int[2];v.getLocationOnScreen(at);int pad=dp(8);boxes.add(new Rect(at[0]-pad,at[1]-pad,at[0]+v.getWidth()+pad,at[1]+v.getHeight()+pad));}return new OverlaySnapshot(size[0],size[1],boxes,overlayRevision,owner.windowEpoch(),owner.windowEventDetail());}
- public boolean shown(){return panel!=null;}
- private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
- public void close(){gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
- // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
- void dispose(){disposed=true;close();}
- private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
- public void update(){if(!usable())return;if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();KeepAliveService.update(owner,owner.status);}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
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
-  final class Track {JSONArray points=new JSONArray();int start;int duration;void add(float x,float y){int[] s=owner.size();if(points.length()>=512){JSONArray reduced=new JSONArray();for(int i=0;i<points.length();i+=2)reduced.put(points.optJSONArray(i));reduced.put(points.optJSONArray(points.length()-1));points=reduced;}points.put(GesturePaths.point(Math.max(0,Math.min(100,x*100.0/s[0])),Math.max(0,Math.min(100,y*100.0/s[1]))));}}
-  @Override public boolean performClick(){return super.performClick();}
-  @Override public boolean onTouchEvent(MotionEvent e){
-   int action=e.getActionMasked(),index=e.getActionIndex();long now=e.getEventTime();
-   if(action==MotionEvent.ACTION_DOWN){if(lastReplayEnd>0&&lastRecorded>=0&&!once){Macro m=Store.load(owner);if(lastRecorded<m.steps.size()){m.steps.get(lastRecorded).after=(int)Math.max(0,Math.min(600000,now-lastReplayEnd));Store.save(owner,m);}}active.clear();ended.clear();failed=false;begin=now;}
-   if(now-begin>=59000){failed=true;toast("한 제스처는 최대 59초입니다");}
-   float ox=e.getRawX()-e.getX(),oy=e.getRawY()-e.getY();
-   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){Track t=new Track();t.start=(int)(now-begin);t.add(e.getX(index)+ox,e.getY(index)+oy);active.put(e.getPointerId(index),t);}
-   for(int i=0;i<e.getPointerCount();i++){Track t=active.get(e.getPointerId(i));if(t!=null){for(int j=0;j<e.getHistorySize();j++)t.add(e.getHistoricalX(i,j)+ox,e.getHistoricalY(i,j)+oy);t.add(e.getX(i)+ox,e.getY(i)+oy);}}
-   if(action==MotionEvent.ACTION_POINTER_UP||action==MotionEvent.ACTION_UP){Track t=active.remove(e.getPointerId(index));if(t!=null){t.duration=Math.max(1,(int)(now-begin)-t.start);ended.add(t);}}
-   if(action==MotionEvent.ACTION_CANCEL){active.clear();ended.clear();failed=true;}
-   if(action==MotionEvent.ACTION_UP){performClick();if(!failed){try{Step s;if(replace==-2){s=new Step("TAP");JSONArray p=ended.get(0).points.getJSONArray(0);s.x=p.getDouble(0);s.y=p.getDouble(1);}else{s=new Step("GESTURE");for(Track t:ended)s.strokes.put(GesturePaths.stroke(t.points,t.start,t.duration));GesturePaths.validate(s.strokes);}s.after=350;captured(s);}catch(Exception ex){toast(ex.getMessage());}}active.clear();ended.clear();}
-   invalidate();return true;
-  }
-  private void drawTrack(Canvas c,Track t){drawing.reset();float w=getWidth(),height=getHeight();for(int i=0;i<t.points.length();i++){JSONArray a=t.points.optJSONArray(i);float x=(float)a.optDouble(0)*w/100,y=(float)a.optDouble(1)*height/100;if(i==0)drawing.moveTo(x,y);else drawing.lineTo(x,y);}c.drawPath(drawing,paint);}
-  @Override protected void onDraw(Canvas c){super.onDraw(c);paint.setColor(Ui.accent(owner));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(3));for(Track t:ended)drawTrack(c,t);for(Track t:active.values())drawTrack(c,t);}
- }
- public void rebuildMarkers(){
-  clearMarkers();if(panel==null||recording||collapsed||owner.watching||!Ui.prefs(owner).getBoolean("markers",true))return;
-  Macro m=Store.load(owner);int[] sz=owner.size();
-  for(int i=0;i<Math.min(40,m.steps.size());i++){final int index=i;Step s=m.steps.get(i);if(!s.enabled||!Arrays.asList("TAP","DOUBLE","LONG","SWIPE","CURVE","PINCH_IN","PINCH_OUT","GESTURE").contains(s.type))continue;
-   if(s.type.equals("GESTURE")&&s.strokes.length()>0){JSONArray p0=s.strokes.optJSONObject(0).optJSONArray("points").optJSONArray(0);s.x=p0.optDouble(0);s.y=p0.optDouble(1);}
-   Button marker=Ui.button(ctx(),String.valueOf(i+1));marker.setTextSize(12);marker.setTextColor(Ui.onAccent(owner));marker.setContentDescription((i+1)+"번 터치 위치 · 끌어서 이동");marker.setBackground(Ui.rounded((Ui.accent(owner)&0x00FFFFFF)|0xDF000000,dp(24)));WindowManager.LayoutParams p=layout(dp(48),dp(48),!owner.running);p.x=(int)(s.x*sz[0]/100)-dp(24);p.y=(int)(s.y*sz[1]/100)-dp(24);
-   marker.setOnClickListener(v->sequenceDialog());dragMarker(marker,p,index);wm.addView(marker,p);if(!visible)marker.setVisibility(View.GONE);markers.add(marker);
-  }
- }
- @android.annotation.SuppressLint("ClickableViewAccessibility") private void dragMarker(View v,WindowManager.LayoutParams p,int index){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(owner.running)return false;if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;moved=false;return true;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(4);int[] z=owner.size();p.x=Math.max(-dp(24),Math.min(z[0]-dp(24),ox+(int)(e.getRawX()-sx)));p.y=Math.max(-dp(24),Math.min(z[1]-dp(24),oy+(int)(e.getRawY()-sy)));wm.updateViewLayout(view,p);return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP){if(moved){Macro m=Store.load(owner);if(index<m.steps.size()){Step s=m.steps.get(index);int[] z=owner.size();double nx=(p.x+dp(24))*100.0/z[0],ny=(p.y+dp(24))*100.0/z[1];if(s.type.equals("GESTURE")){JSONArray first=s.strokes.optJSONObject(0).optJSONArray("points").optJSONArray(0);double dx=nx-first.optDouble(0),dy=ny-first.optDouble(1);for(int j=0;j<s.strokes.length();j++){JSONArray points=s.strokes.optJSONObject(j).optJSONArray("points");for(int k=0;k<points.length();k++){JSONArray point=points.optJSONArray(k);try{point.put(0,Math.max(0,Math.min(100,point.optDouble(0)+dx)));point.put(1,Math.max(0,Math.min(100,point.optDouble(1)+dy)));}catch(Exception ignored){}}}}s.x=nx;s.y=ny;Store.save(owner,m);}}else view.performClick();return true;}return true;}});}
- private void clearMarkers(){for(View v:markers)try{wm.removeView(v);}catch(Exception ignored){}markers.clear();}
- public void showHit(Rect rect,String label){
-  if(highlight!=null)try{wm.removeView(highlight);}catch(Exception ignored){}
-  final Rect target=new Rect(rect);final RectF targetF=new RectF(target);View v=new View(ctx()){Paint p=new Paint(3);final int[] origin=new int[2];@Override protected void onDraw(Canvas c){getLocationOnScreen(origin);c.save();c.translate(-origin[0],-origin[1]);p.setColor(Ui.accent(owner));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));c.drawRoundRect(targetF,dp(7),dp(7),p);p.setStyle(Paint.Style.FILL);p.setTypeface(getResources().getFont(R.font.nanum_gothic_bold));p.setTextSize(dp(13));c.drawText(label,Math.max(dp(4),target.left),Math.max(dp(20),target.top-dp(5)),p);c.restore();}};
-  highlight=v;wm.addView(v,layout(-1,-1,false));h.postDelayed(()->{if(highlight==v){try{wm.removeView(v);}catch(Exception ignored){}highlight=null;}},2500);
- }
-}
+package kr.yunseok.touchmacro;
+import android.app.*;
+import android.content.*;
+import android.graphics.*;
+import android.os.*;
+import android.view.*;
+import android.widget.*;
+import org.json.*;
+import java.util.*;
+public final class FloatingController {
+ private final MacroService owner;private final WindowManager wm;private final Handler h=new Handler(Looper.getMainLooper());
+ private View panel,capture,highlight;private RegionPicker regionPicker;private TextView status;private Button play;private SetupCoach coach;private boolean guidedRecording=false;private RunHud hud;
+ private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false;
+ public boolean recording=false;private boolean once=false;private int replace=-1;private long session=0;private boolean collapsed=true, visible=true,disposed=false,gesturePassThrough=false,hudGesturePassThrough=false;private long lastReplayEnd=0;private int lastRecorded=-1;
+ public FloatingController(MacroService s){owner=s;wm=(WindowManager)s.getSystemService(Context.WINDOW_SERVICE);}
+ private Context ctx(){return Ui.themed(owner);}private int dp(float v){return Ui.dp(owner,v);}private int scaled(float v){return dp(v*Ui.prefs(owner).getInt("scale",100)/100f);}
+ private WindowManager.LayoutParams layout(int w,int height,boolean touch){
+  WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,height,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|(touch?0:WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.START;return p;
+ }
+ private boolean usable(){return !disposed&&owner.connectionActive();}
+ public void show(){if(!usable()||panel!=null)return;KeepAliveService.show(owner);build();if(panel!=null)h.post(ticker);}
+ public void refresh(){if(!usable()||panel==null)return;removePanel();build();}
+ private final Runnable ticker=new Runnable(){@Override public void run(){if(!usable()||panel==null)return;if(builtRunning!=owner.running)refresh();if(!usable()||panel==null)return;Ui.textIfChanged(status,caption());updatePlay();updateHud();h.postDelayed(this,250);}};
+ private void updatePlay(){if(play!=null){if(recording){Ui.textIfChanged(play,"완료");}else Ui.controlIcon(play,!owner.running||owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);String description=recording?"녹화 완료":!owner.running?"글자 탐지 시작":owner.paused?"계속 실행":"일시정지";if(!android.text.TextUtils.equals(play.getContentDescription(),description))play.setContentDescription(description);}}
+ private void startDetection(){
+  if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
+  owner.restartWatch(WatchStore.load(owner));
+ }
+ private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(owner.progressText(),owner.timingText(),visible);}}
+ public void showSetupCoach(String kind){
+  if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
+  show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
+  Runnable back=()->{closeCoach();openWizard();};
+  if(kind.equals("REGION"))coach.show("글자가 보이는 대상 앱의 목록 화면을 열고 누르세요.","영역 그리기",()->{
+   closeCoach();regionPicker=new RegionPicker(owner,r->{WatchConfig p=WatchStore.load(owner);int index=SetupFlow.areaIndex(owner);String pkg=requireTargetPackage();if(p.priorityAreas.size()>1&&!p.targetPackage.isEmpty()&&!p.targetPackage.equals(pkg))throw new IllegalArgumentException("다른 영역과 같은 대상 앱에서 지정하세요");WatchArea area=new WatchArea(r.left,r.top,r.right,r.bottom);if(index<0||index>p.priorityAreas.size()||index>=6)throw new IllegalArgumentException("영역 순서를 다시 선택하세요");if(index==p.priorityAreas.size())p.priorityAreas.add(area);else p.priorityAreas.set(index,area);p.priorityAreas.get(0).apply(p.rule);p.targetPackage=pkg;WatchStore.save(owner,p);SetupFlow.stage(owner,1);h.postDelayed(this::openWizard,150);},()->showSetupCoach("REGION"));regionPicker.show();
+  },back);
+  else if(kind.equals("RECORD"))coach.show("글자를 직접 눌러 들어간 뒤, 안에서 할 동작만 녹화하세요.","녹화 시작",()->{SetupFlow.beginDraft(owner);closeCoach();guidedRecording=true;beginRecording(false,-1);},back);
+  else coach.show("대상 앱의 목록 화면을 열고 시작하세요. 중복 방지가 적용됩니다.","이 화면에서 시작",()->{
+   WatchConfig p=WatchStore.load(owner);String pkg=requireTargetPackage();if(!p.targetPackage.isEmpty()&&!p.targetPackage.equals(pkg))throw new IllegalStateException("영역을 지정했던 대상 앱으로 이동하세요");owner.startWatch(p);SetupFlow.finished(owner);closeCoach();
+  },back);
+ }
+ private void closeCoach(){if(coach!=null){coach.close();coach=null;}setVisible(true);}
+ private String requireTargetPackage(){String pkg=owner.activePackage();if(pkg.isEmpty())throw new IllegalStateException("대상 앱을 확인하지 못했습니다. 취소 후 대상 앱을 한 번 터치하고 다시 시도하세요");return pkg;}
+ private void openWizard(){owner.startActivity(new Intent(owner,MainActivity.class).putExtra("watch",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
+ public void cancelRegion(){if(regionPicker!=null){regionPicker.close();regionPicker=null;}}
+ public void pickWatchRegion(){if(owner.running||recording){toast("먼저 실행과 녹화를 정지하세요");return;}SetupFlow.stage(owner,1);openWizard();}
+ public void minimize(){if(recording)return;collapsed=true;refresh();}
+ public boolean isCollapsed(){return collapsed;}
+ private void build(){
+  overlayChanged();
+  if(!usable())return;
+  builtRunning=owner.running;
+  Context c=ctx();LinearLayout box=new LinearLayout(c);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(0,0,0,0);box.setBackground(Ui.outline(c,Ui.card(c),12));box.setElevation(dp(2));box.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
+  LinearLayout r=row(box);
+  ImageButton logo=new ImageButton(c);logo.setImageResource(R.drawable.ic_macro);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);logo.setPadding(scaled(4),scaled(4),scaled(4),scaled(4));logo.setBackgroundColor(Color.TRANSPARENT);
+  logo.setContentDescription(collapsed?"PXE 컨트롤 펼치기 · 길게 눌러 정지":"PXE 컨트롤 바로 접기");r.addView(logo,new LinearLayout.LayoutParams(scaled(44),scaled(44)));
+  logo.setOnClickListener(v->{if(recording){toast("녹화를 먼저 끝내세요");return;}collapsed=!collapsed;refresh();});logo.setOnLongClickListener(v->{owner.stop();return true;});drag(logo);
+  if(!collapsed||recording){
+   play=button(r,recording?"완료":!owner.running?"▶":owner.paused?"▶":"Ⅱ",()->{if(recording){endRecording();return;}if(owner.running)owner.togglePause();else try{startDetection();}catch(Exception e){toast(e.getMessage());}});
+   updatePlay();play.setTextSize(recording?10:17);play.setTextColor(Ui.accentInk(c));
+   Button stop=button(r,"■",()->{owner.stop();if(recording)endRecording();});stop.setContentDescription("정지");stop.setTextSize(17);Ui.controlIcon(stop,R.drawable.pxe_control_stop);
+   Button more=button(r,"⋮",()->{if(recording){endRecording();return;}moreMenu();});Ui.controlIcon(more,R.drawable.pxe_more);more.setContentDescription(recording?"녹화 끝내기":"컨트롤 더보기");
+  }
+  params=layout(collapsed&&!recording?scaled(44):scaled(176),scaled(44),true);int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));params.y=Math.max(dp(30),Math.min(s[1]-scaled(60),Ui.prefs(owner).getInt("panel_y",dp(95))));
+  panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
+  // 시스템의 토큰 제거가 해제 콜백보다 먼저 도착하면 해당 연결을 종료합니다.
+  try{wm.addView(panel,params);}catch(WindowManager.BadTokenException error){panel=null;status=null;play=null;owner.overlayTokenInvalid(error);return;}
+  if(!visible)setVisible(false);rebuildMarkers();
+ }
+ private void openSettings(boolean watch){Intent i=new Intent(owner,MainActivity.class).putExtra(watch?"watch":"settings",true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP);owner.startActivity(i);}
+ private void moreMenu(){choices("PXE",new String[]{"글자 탐지 시작","화면에서 탐지 영역 지정","탐지 설정","글자 찾아 터치","동작 / 녹화","실행 상태","앱 설정","컨트롤 닫기"},i->{switch(i){
+  case 0:try{startDetection();}catch(Exception e){toast(e.getMessage());}break;
+  case 1:pickWatchRegion();break;case 2:openSettings(true);break;case 3:wordDialog();break;
+  case 4:toolsMenu();break;case 5:choices(owner.status+" · "+owner.clockText(),new String[]{"닫기"},n->{});break;
+  case 6:openSettings(false);break;case 7:owner.stop();close();break;}});
+ }
+ private void toolsMenu(){choices("동작 / 녹화",new String[]{"동작 추가","녹화","동작 목록","저장","편집 화면","점 표시 켜기 / 끄기","글자 탐지 없이 매크로만 실행"},i->{switch(i){
+  case 0:actionMenu();break;case 1:beginRecording(false,-1);break;case 2:sequenceDialog();break;case 3:saveDialog();break;
+  case 4:owner.stop();openApp();break;case 5:Ui.prefs(owner).edit().putBoolean("markers",!Ui.prefs(owner).getBoolean("markers",true)).apply();rebuildMarkers();break;
+  case 6:try{owner.start(Store.load(owner));minimize();}catch(Exception e){toast(e.getMessage());}break;}});
+ }
+ private LinearLayout row(LinearLayout b){LinearLayout r=new LinearLayout(ctx());b.addView(r);return r;}
+ private Button button(LinearLayout r,String text,Runnable action){Button b=Ui.button(ctx(),text);b.setTextSize(10);b.setPadding(0,0,0,0);b.setBackgroundColor(Color.TRANSPARENT);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,scaled(44),1);p.setMargins(0,0,0,0);r.addView(b,p);b.setOnClickListener(v->action.run());return b;}
+ @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){overlayChanged();int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));params.y=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
+ public boolean prepareGesture(JSONArray strokes,int width,int height){
+  RectF panelBox=panel==null||params==null||!visible?null:new RectF(params.x,params.y,params.x+Math.max(panel.getWidth(),params.width),params.y+Math.max(panel.getHeight(),params.height));RectF hudBox=hud==null?null:hud.touchBounds();boolean hidePanel=false,hideHud=hudBox==null||hudBox.width()<=0||hudBox.height()<=0;
+  try{for(int i=0;i<strokes.length();i++){JSONArray points=strokes.getJSONObject(i).getJSONArray("points");float minX=width,minY=height,maxX=0,maxY=0;for(int k=0;k<points.length();k++){JSONArray p=points.getJSONArray(k);float x=(float)p.getDouble(0)*width/100,y=(float)p.getDouble(1)*height/100;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}RectF bounds=new RectF(minX-dp(5),minY-dp(5),maxX+dp(5),maxY+dp(5));hidePanel|=panelBox!=null&&RectF.intersects(panelBox,bounds);hideHud|=hudBox!=null&&RectF.intersects(hudBox,bounds);}}catch(Exception ignored){hidePanel=true;hideHud=true;}
+  if(!hidePanel&&!hideHud)return false;gesturePassThrough=hidePanel;hudGesturePassThrough=hideHud;setVisible(visible);return true;
+ }
+ void finishGesture(){gesturePassThrough=false;hudGesturePassThrough=false;setVisible(visible);}
+ java.util.concurrent.CompletableFuture<Boolean> gestureWindowsApplied(){
+  ArrayList<java.util.concurrent.CompletableFuture<Boolean>> frames=new ArrayList<>();for(View view:new View[]{gesturePassThrough?panel:null,!hudGesturePassThrough||hud==null?null:hud.gestureView()}){if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()||!view.isHardwareAccelerated())continue;java.util.concurrent.CompletableFuture<Boolean> done=new java.util.concurrent.CompletableFuture<>();frames.add(done);view.getViewTreeObserver().registerFrameCommitCallback(()->done.complete(true));view.postInvalidateOnAnimation();}
+  return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
+ }
+ public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:marker
```
