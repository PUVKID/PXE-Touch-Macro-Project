# Source comparison

```diff
--- 41차/source/README.md
+++ 45차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 41차 · 4.1.0 소스
-
-탐지 중 화면의 조작 배지를 유지합니다. 가능한 경우 모든 인식 영역을 피하고, 화면 전체 탐지처럼 빈 공간이 없으면 덜 가리는 모서리에 초소형 배지를 한 번 배치한 뒤 유지합니다. 배지에 가린 픽셀로 글자 없음이나 중복 해제를 추정하지 않습니다.
-
-[빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
+# PXE 45차 · 4.5.0 소스
+
+41차 원본에 화면 위 조작부만 수정했습니다. 재생·일시정지·정지와 상세 화살표를 각각 표시합니다. 목록 및 글자 탐지, 스크롤, 매크로 실행 소스는 41차와 같습니다.
+
+[빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 41차/source/app/build.gradle
+++ 45차/source/app/build.gradle
@@ -1,15 +1,15 @@
-plugins { id 'com.android.application' }
-def signingProps = new Properties()
-def signingDir = System.getenv('NEX_SIGNING_DIR') ?: '../../work/signing'
-def signingFile = rootProject.file(signingDir + '/key.properties')
-if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
-android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
- namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 41; versionName '4.1.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
- // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
- lint { disable 'ChromeOsAbiSupport' }
- testBuildType 'release'
- compileOptions { sourceCompatibility JavaVersion.VERSION_17; targetCompatibility JavaVersion.VERSION_17 }
- buildTypes { release { minifyEnabled true; shrinkResources true; proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'; signingConfig (signingFile.exists() ? signingConfigs.personal : signingConfigs.debug); ndk { if(project.hasProperty('NEX_PC')) { abiFilters 'arm64-v8a','x86_64' } else { abiFilters 'arm64-v8a' } } } }
-}
-dependencies { implementation 'com.google.mlkit:text-recognition-korean:16.0.1'; testImplementation 'junit:junit:4.13.2'; testImplementation 'org.json:json:20240303'; androidTestImplementation 'androidx.test:runner:1.7.0'; androidTestImplementation 'androidx.test.ext:junit:1.3.0' }
+plugins { id 'com.android.application' }
+def signingProps = new Properties()
+def signingDir = System.getenv('NEX_SIGNING_DIR') ?: '../../work/signing'
+def signingFile = rootProject.file(signingDir + '/key.properties')
+if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
+android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
+ namespace 'kr.yunseok.touchmacro'; compileSdk 35
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 45; versionName '4.5.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
+ lint { disable 'ChromeOsAbiSupport' }
+ testBuildType 'release'
+ compileOptions { sourceCompatibility JavaVersion.VERSION_17; targetCompatibility JavaVersion.VERSION_17 }
+ buildTypes { release { minifyEnabled true; shrinkResources true; proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'; signingConfig (signingFile.exists() ? signingConfigs.personal : signingConfigs.debug); ndk { if(project.hasProperty('NEX_PC')) { abiFilters 'arm64-v8a','x86_64' } else { abiFilters 'arm64-v8a' } } } }
+}
+dependencies { implementation 'com.google.mlkit:text-recognition-korean:16.0.1'; testImplementation 'junit:junit:4.13.2'; testImplementation 'org.json:json:20240303'; androidTestImplementation 'androidx.test:runner:1.7.0'; androidTestImplementation 'androidx.test.ext:junit:1.3.0' }
--- 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/BadgeWatch41Test.java
+++ 45차/source/app/src/androidTest/java/kr/yunseok/touchmacro/BadgeWatch41Test.java
@@ -1,88 +1,134 @@
-package kr.yunseok.touchmacro;
-
-import android.graphics.Rect;
-import android.os.SystemClock;
-import android.view.Choreographer;
-import android.view.MotionEvent;
-import android.view.View;
-import android.view.ViewConfiguration;
-import androidx.test.ext.junit.runners.AndroidJUnit4;
-import org.junit.*;
-import org.junit.runner.RunWith;
-import java.lang.reflect.Field;
-import java.util.concurrent.atomic.AtomicBoolean;
-import java.util.concurrent.atomic.AtomicInteger;
-import static org.junit.Assert.*;
-
-@RunWith(AndroidJUnit4.class)
-public class BadgeWatch41Test {
-    private final GuidedFlowTest h=new GuidedFlowTest();
-
-    @Test public void fullScreenWatchKeepsVisibleControlsDuringRealCaptures() throws Exception {
-        h.boot();h.fixture();
-        AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();
-        Field source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);
-        MacroService.ScreenshotSource original=(MacroService.ScreenshotSource)source.get(h.svc);
-        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{
-            captures.incrementAndGet();original.take(executor,callback);
-        });
-        AtomicBoolean trace=new AtomicBoolean(true);
-        try {
-            h.main(()->{
-                h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());
-                h.svc.controller().close();
-                Ui.prefs(h.a).edit().putBoolean("hud_expanded",true).commit();
-            });
-            Macro macro=new Macro();macro.name="41차 화면 배지 실측";
-            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
-            WatchConfig watch=new WatchConfig();
-            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
-            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
-            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
-            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
-            h.waitFor(()->captures.get()>=2,12000,"아직 글자가 없는 상태로 반복 캡처");
-            Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);
-            RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);
-            View view=hud.gestureView();
-            Rect[] before=new Rect[1];
-            AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
-            h.main(()->{
-                assertEquals("0/3",h.svc.compactCounter());
-                assertTrue(h.svc.controller().detectionEdgeBadge());
-                assertEquals(View.VISIBLE,view.getVisibility());
-                before[0]=h.bounds(view);
-                assertTrue(before[0].width()>0);
-                float alpha=view.getAlpha();
-                Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback(){
-                    public void doFrame(long timestamp){
-                        if(!trace.get())return;
-                        frames.incrementAndGet();
-                        if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||view.getAlpha()!=alpha
-                            ||view.getTransitionAlpha()!=1f||!before[0].equals(h.bounds(view)))changes.incrementAndGet();
-                        Choreographer.getInstance().postFrameCallback(this);
-                    }
-                });
-            });
-            h.screenshot("41_full_screen_scan.png");
-            SystemClock.sleep(2200);
-            trace.set(false);
-            assertTrue(frames.get()>=60);
-            assertEquals("탐지 중 표시·좌표·불투명도 변동",0,changes.get());
-            assertEquals(0,taps.get());
-            h.main(()->h.entry.setText("연결 검사"));
-            h.waitFor(()->taps.get()==1,10000,"글자가 나타나면 배지를 유지하면서 실제 터치");
-            Field action=RunHud.class.getDeclaredField("compactAction");action.setAccessible(true);
-            View button=(View)action.get(hud);Rect[] target=new Rect[1];h.main(()->target[0]=h.bounds(button));
-            int x=target[0].centerX(),y=target[0].centerY();
-            h.tap(x,y);h.waitFor(()->h.svc.paused,2000,"배지 일시정지");
-            h.tap(x,y);h.waitFor(()->!h.svc.paused,2000,"배지 계속");
-            long down=SystemClock.uptimeMillis();
-            h.touch(x,y,MotionEvent.ACTION_DOWN,down);SystemClock.sleep(ViewConfiguration.getLongPressTimeout()+200L);
-            h.touch(x,y,MotionEvent.ACTION_UP,down);h.waitFor(()->!h.svc.running,2000,"배지 길게 눌러 정지");
-            android.util.Log.i("PXE_EDGE41_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
-        } finally {
-            trace.set(false);h.end();source.set(h.svc,original);
-            h.main(()->Ui.prefs(h.a).edit().remove("hud_expanded").commit());
-        }
-    }
-}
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
+                Ui.prefs(h.a).edit().remove("hud_details_expanded").commit();
+            });
+            Macro macro=new Macro();macro.name="45차 화면 제어 실측";
+            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
+            WatchConfig watch=new WatchConfig();
+            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
+            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
+            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
+            h.main(()->{Store.put(h.a,macro);WatchStore.save(h.a,watch);});
+            h.svc.showControls();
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
+            assertHeader(play,pause,stop,expand);
+            h.screenshot("45_full_screen_scan.png");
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
+            h.screenshot("45_expanded_details.png");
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
+            android.util.Log.i("PXE_CONTROLS45_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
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
+                assertTrue(view.isShown());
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
--- 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/CompactControl40Test.java
+++ 45차/source/app/src/androidTest/java/kr/yunseok/touchmacro/CompactControl40Test.java
@@ -1,89 +1,77 @@
-package kr.yunseok.touchmacro;
-
-import android.graphics.Rect;
-import android.os.SystemClock;
-import android.view.MotionEvent;
-import android.view.View;
-import androidx.test.ext.junit.runners.AndroidJUnit4;
-import org.junit.*;
-import org.junit.runner.RunWith;
-import java.lang.reflect.Field;
-import java.util.concurrent.atomic.AtomicInteger;
-import static org.junit.Assert.*;
-
-@RunWith(AndroidJUnit4.class)
-public class CompactControl40Test {
-    private final GuidedFlowTest h=new GuidedFlowTest();
-
-    @Before public void boot() throws Exception {
-        h.boot();h.fixture();
-        h.main(()->{
-            h.svc.controller().close();
-            Ui.prefs(h.a).edit().putBoolean("hud_expanded",true).commit();
-        });
-    }
-
-    @After public void close(){
-        h.end();
-        h.main(()->Ui.prefs(h.a).edit().remove("hud_expanded").commit());
-    }
-
-    private View fieldView(RunHud hud,String name) throws Exception {
-        Field f=RunHud.class.getDeclaredField(name);f.setAccessible(true);
-        return (View)f.get(hud);
-    }
-
-    private RunHud startInNarrowSpace(double right,int style) throws Exception {
-        AtomicInteger taps=new AtomicInteger();
-        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
-        Macro macro=new Macro();macro.startDelay=0;macro.rounds=3;
-        Step text=new Step("TEXT_TAP");text.text="안내 대상";text.source="OCR";
-        text.right=right;text.immediate=true;text.waitForever=true;text.after=0;
-        macro.steps.add(text);
-        Step wait=new Step("WAIT");wait.duration=60000;macro.steps.add(wait);
-        h.main(()->h.svc.start(macro));
-        h.waitFor(()->taps.get()==1,12000,"영역 클릭 후 작은 표시 확인");
-        Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);
-        RunHud hud=(RunHud)f.get(h.svc.controller());
-        h.main(()->{
-            assertFalse("화면 표시가 사라지면 안 됨",h.svc.controller().detectionEdgeBadge());
-            assertEquals(style,h.svc.controller().detectionCompactStyle());
-            assertEquals(View.VISIBLE,hud.gestureView().getVisibility());
-            int[] s=h.svc.size();
-            assertFalse("작은 제어창도 OCR 영역에 겹치지 않음",h.svc.controller().captureMask().intersects(OcrInput.region(text,s[0],s[1])));
-        });
-        assertEquals(1,taps.get());
-        return hud;
-    }
-
-    private Rect bounds(View view){
-        Rect[] r=new Rect[1];h.main(()->r[0]=h.bounds(view));return r[0];
-    }
-
-    @Test public void shortStripShowsCountAndSeparatePauseResumeStopActions() throws Exception {
-        RunHud hud=startInNarrowSpace(59,1);
-        Rect action=bounds(fieldView(hud,"compactAction")),stop=bounds(fieldView(hud,"compactStop"));
-        h.screenshot("40_compact_controls.png");
-        h.tap(action.centerX(),action.centerY());
-        h.waitFor(()->h.svc.paused,2500,"작은 표시 일시정지");
-        h.tap(action.centerX(),action.centerY());
-        h.waitFor(()->!h.svc.paused,2500,"작은 표시 계속");
-        h.tap(stop.centerX(),stop.centerY());
-        h.waitFor(()->!h.svc.running,2500,"작은 표시 정지");
-    }
-
-    @Test public void tinyStripStillShowsCountAndUsesLongPressForStop() throws Exception {
-        RunHud hud=startInNarrowSpace(73,2);
-        Rect action=bounds(fieldView(hud,"compactAction"));
-        h.screenshot("40_tiny_controls.png");
-        h.tap(action.centerX(),action.centerY());
-        h.waitFor(()->h.svc.paused,2500,"초소형 표시 일시정지");
-        h.tap(action.centerX(),action.centerY());
-        h.waitFor(()->!h.svc.paused,2500,"초소형 표시 계속");
-        long down=SystemClock.uptimeMillis();
-        h.touch(action.centerX(),action.centerY(),MotionEvent.ACTION_DOWN,down);
-        SystemClock.sleep(android.view.ViewConfiguration.getLongPressTimeout()+200L);
-        h.touch(action.centerX(),action.centerY(),MotionEvent.ACTION_UP,down);
-        h.waitFor(()->!h.svc.running,2500,"초소형 표시 길게 눌러 정지");
-    }
-}
+package kr.yunseok.touchmacro;
+
+import android.graphics.Rect;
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
+            Ui.prefs(h.a).edit().remove("hud_details_expanded").commit();
+        });
+    }
+
+    @After public void close(){
+        h.end();
+        h.main(()->Ui.prefs(h.a).edit().remove("hud_details_expanded").commit());
+    }
+
+    private View fieldView(RunHud hud,String name) throws Exception {
+        Field f=RunHud.class.getDeclaredField(name);f.setAccessible(true);
+        return (View)f.get(hud);
+    }
+
+    private RunHud startInNarrowSpace(boolean fullScreen) throws Exception {
+        AtomicInteger taps=new AtomicInteger();
+        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
+        Macro macro=new Macro();macro.startDelay=0;macro.rounds=3;
+        Step text=new Step("TEXT_TAP");text.text="안내 대상";text.source="OCR";
+        if(!fullScreen){text.left=20;text.right=80;text.top=25;text.bottom=43;}
+        text.immediate=true;text.waitForever=true;text.after=0;
+        macro.steps.add(text);
+        Step wait=new Step("WAIT");wait.duration=60000;macro.steps.add(wait);
+        h.main(()->h.svc.start(macro));
+        h.waitFor(()->taps.get()==1,12000,"영역 클릭 후 작은 표시 확인");
+        Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);
+        RunHud hud=(RunHud)f.get(h.svc.controller());
+        h.main(()->{
+            assertEquals(fullScreen,h.svc.controller().detectionEdgeBadge());
+            assertEquals(View.VISIBLE,hud.gestureView().getVisibility());
+            int[] s=h.svc.size();
+            assertEquals(fullScreen,h.svc.controller().captureMask().intersects(OcrInput.region(text,s[0],s[1])));
+        });
+        assertEquals(1,taps.get());
+        return hud;
+    }
+
+    private Rect bounds(View view){
+        Rect[] r=new Rect[1];h.main(()->r[0]=h.bounds(view));return r[0];
+    }
+
+    private void exerciseControls(boolean fullScreen) throws Exception {
+        RunHud hud=startInNarrowSpace(fullScreen);
+        Rect pause=bounds(fieldView(hud,"pause")),play=bounds(fieldView(hud,"play")),stop=bounds(fieldView(hud,"stop"));
+        h.tap(pause.centerX(),pause.centerY());
+        h.waitFor(()->h.svc.paused&&fieldEnabled(hud,"play"),2500,"일시정지");
+        h.tap(play.centerX(),play.centerY());
+        h.waitFor(()->!h.svc.paused,2500,"계속");
+        h.tap(stop.centerX(),stop.centerY());
+        h.waitFor(()->!h.svc.running,2500,"정지");
+    }
+    private boolean fieldEnabled(RunHud hud,String name){
+        try{return fieldView(hud,name).isEnabled();}
+        catch(Exception e){throw new AssertionError(e);}
+    }
+    @Test public void controlsStayVisibleOutsideSelectedRegion() throws Exception {exerciseControls(false);}
+    @Test public void controlsStayVisibleInFullScreen() throws Exception {exerciseControls(true);}
+}
--- 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
+++ 45차/source/app/src/androidTest/java/kr/yunseok/touchmacro/DetectionLayout39Test.java
@@ -1,70 +1,69 @@
-package kr.yunseok.touchmacro;
-
-import android.app.Notification;
-import android.app.NotificationManager;
-import android.graphics.Rect;
-import androidx.test.ext.junit.runners.AndroidJUnit4;
-import org.junit.*;
-import org.junit.runner.RunWith;
-import java.util.Arrays;
-import java.util.List;
-import java.util.concurrent.atomic.AtomicInteger;
-import static org.junit.Assert.*;
-
-@RunWith(AndroidJUnit4.class)
-public class DetectionLayout39Test {
-    private final GuidedFlowTest h=new GuidedFlowTest();
-
-    @Test public void sixPriorityAreasRemainClearAndPlacementIsStable() {
-        Rect screen=new Rect(0,0,320,600);
-        List<Rect> priorities=Arrays.asList(new Rect(0,0,200,110),new Rect(0,120,200,220),
-            new Rect(0,230,200,330),new Rect(0,340,200,420),new Rect(0,430,200,510),new Rect(0,520,200,600));
-        Rect candidate=DetectionPlacement.nearest(new Rect(12,230,112,390),screen,priorities);
-        assertNotNull(candidate);
-        assertFalse(DetectionPlacement.intersects(candidate,priorities));
-        assertEquals(candidate,DetectionPlacement.nearest(candidate,screen,priorities));
-        assertNull(DetectionPlacement.nearest(new Rect(12,20,112,180),screen,Arrays.asList(screen)));
-    }
-
-    @Test public void fullScreenReadsWithVisibleBadgeAndNotificationControls() throws Exception {
-        h.boot();h.fixture();
-        try {
-            AtomicInteger taps=new AtomicInteger();
-            h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
-            Macro m=new Macro();m.startDelay=0;
-            Step text=new Step("TEXT_TAP");text.source="OCR";text.text="안내 대상";
-            text.immediate=true;text.waitForever=true;text.after=0;m.steps.add(text);
-            Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);
-            h.main(()->h.svc.start(m));
-            h.waitFor(()->taps.get()==1,12000,"가림 없는 전체 화면 실제 OCR 클릭");
-            h.main(()->{
-                assertTrue(h.svc.controller().detectionEdgeBadge());
-                assertEquals(2,h.svc.controller().detectionCompactStyle());
-                assertEquals(1,h.svc.controller().captureMask().areas.size());
-            });
-            NotificationManager manager=h.a.getSystemService(NotificationManager.class);
-            Notification[] ongoing=new Notification[1];
-            h.waitFor(()->{
-                for(android.service.notification.StatusBarNotification entry:manager.getActiveNotifications())
-                    if(entry.getId()==20&&entry.getNotification().actions!=null){ongoing[0]=entry.getNotification();return true;}
-                return false;
-            },4000,"실행 알림");
-            assertEquals(R.drawable.pxe_control_play,ongoing[0].getSmallIcon().getResId());
-            Notification.Action pause=ongoing[0].actions[0],stop=ongoing[0].actions[1];
-            assertEquals("일시정지 / 계속",pause.title.toString());
-            assertEquals("정지",stop.title.toString());
-            pause.actionIntent.send();
-            h.waitFor(()->h.svc.paused,2500,"알림 일시정지");
-            h.waitFor(()->{
-                for(android.service.notification.StatusBarNotification n:manager.getActiveNotifications())
-                    if(n.getId()==20&&n.getNotification().getSmallIcon().getResId()==R.drawable.pxe_control_pause)return true;
-                return false;
-            },2500,"상태 바 일시정지 아이콘");
-            pause.actionIntent.send();
-            h.waitFor(()->!h.svc.paused,2500,"알림 계속");
-            stop.actionIntent.send();
-            h.waitFor(()->!h.svc.running,2500,"알림 정지");
-            assertEquals(1,taps.get());
-        } finally {h.end();}
-    }
-}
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
+    @Test public void fullScreenReadsWithVisibleBadgeAndNotificationControls() throws Exception {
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
+                assertTrue(h.svc.controller().detectionEdgeBadge());
+                assertEquals(1,h.svc.controller().captureMask().areas.size());
+            });
+            NotificationManager manager=h.a.getSystemService(NotificationManager.class);
+            Notification[] ongoing=new Notification[1];
+            h.waitFor(()->{
+                for(android.service.notification.StatusBarNotification entry:manager.getActiveNotifications())
+                    if(entry.getId()==20&&entry.getNotification().actions!=null){ongoing[0]=entry.getNotification();return true;}
+                return false;
+            },4000,"실행 알림");
+            assertEquals(R.drawable.pxe_control_play,ongoing[0].getSmallIcon().getResId());
+            Notification.Action pause=ongoing[0].actions[0],stop=ongoing[0].actions[1];
+            assertEquals("일시정지 / 계속",pause.title.toString());
+            assertEquals("정지",stop.title.toString());
+            pause.actionIntent.send();
+            h.waitFor(()->h.svc.paused,2500,"알림 일시정지");
+            h.waitFor(()->{
+                for(android.service.notification.StatusBarNotification n:manager.getActiveNotifications())
+                    if(n.getId()==20&&n.getNotification().getSmallIcon().getResId()==R.drawable.pxe_control_pause)return true;
+                return false;
+            },2500,"상태 바 일시정지 아이콘");
+            pause.actionIntent.send();
+            h.waitFor(()->!h.svc.paused,2500,"알림 계속");
+            stop.actionIntent.send();
+            h.waitFor(()->!h.svc.running,2500,"알림 정지");
+            assertEquals(1,taps.get());
+        } finally {h.end();}
+    }
+}
--- 41차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
+++ 45차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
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
-            Ui.prefs(h.a).edit().putBoolean("hud_expanded", true)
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
-        h.main(() -> Ui.prefs(h.a).edit().remove("hud_expanded").remove("hud_x").remove("hud_y").commit());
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
-            assertFalse(h.svc.controller().detectionEdgeBadge());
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
--- 41차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 45차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -1,311 +1,309 @@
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
- private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionEdgeBadge=false;
- private int detectionCompactStyle;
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
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.setDetectionStyle(detectionCompactStyle);hud.update(visible);}}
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
-  if(!visible||detectionCompactStyle>0)setVisible(visible);rebuildMarkers();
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
- public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on&&detectionCompactStyle==0?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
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
-  if(detectionRegions.isEmpty()||!visible||detectionEdgeBadge)return false;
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
-   if(hudView!=null&&detectionCompactStyle<2){
-    detectionCompactStyle++;
-    hud.setDetectionStyle(detectionCompactStyle);
-    setVisible(visible);
-    updateDetectionNotification();
-    return true;
-   }
-   return pinDetectionBadge();
-  }
-  if(panelTarget!=null&&!panelTarget.equals(panelBox)){
-   params.x+=panelTarget.left-panelBox.left;params.y+=panelTarget.top-panelBox.top;
-   overlayChanged();wm.updateViewLayout(panel,params);
-  }
-  if(hudTarget!=null&&!hudTarget.equals(hudBox))hud.moveForDetection(hudTarget.left-hudBox.left,hudTarget.top-hudBox.top);
-  return true;
- }
- boolean detectionWidgetsOverlap(){
-  if(detectionRegions.isEmpty()||detectionEdgeBadge)return false;
-  View hudView=hud==null?null:hud.gestureView();
-  return intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView));
- }
- boolean ensureDetectionWidgetsClear(){
-  return detectionWidgetsOverlap()&&pinDetectionBadge();
- }
- int detectionCompactStyle(){return detectionCompactStyle;}
- private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
- boolean canMoveDuringDetection(View widget,int dx,int dy){
-  if(detectionRegions.isEmpty()||detectionEdgeBadge)return true;
-  Rect affected=captureBounds(widget);
-  if(affected==null)return true;
-  affected.offset(dx,dy);
-  return !intersectsDetection(affected);
- }
- boolean detectionEdgeBadge(){return detectionEdgeBadge;}
- private boolean pinDetectionBadge(){
-  if(detectionEdgeBadge)return false;
-  detectionEdgeBadge=true;
-  detectionCompactStyle=2;
-  notificationState="";
-  overlayChanged();
-  if(hud!=null){
-   Rect before=captureBounds(hud.gestureView());
-   hud.setDetectionStyle(detectionCompactStyle);
-   int[] size=owner.size();int pad=dp(8);
-   Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
-   Rect corner=DetectionPlacement.leastCoveredCorner(
-       Math.min(dp(88),size[0]-dp(16))+2*pad,dp(44)+2*pad,screen,detectionRegions);
-   if(before!=null&&corner!=null)hud.moveForDetection(corner.left-before.left,corner.top-before.top);
-  }
-  setVisible(visible);
-  updateDetectionNotification();
-  return true;
- }
- private void updateDetectionNotification(){
-  if((!detectionEdgeBadge&&detectionCompactStyle==0)||!owner.running)return;
-  String next=owner.compactCounter()+" · "+owner.hudPhase();
-  if(next.equals(notificationState))return;
-  notificationState=next;
-  KeepAliveService.update(owner,next);
- }
- private void endDetectionLayout(){
-  if(detectionRegions.isEmpty()&&!detectionEdgeBadge)return;
-  detectionRegions.clear();detectionEdgeBadge=false;detectionCompactStyle=0;notificationState="";
-  if(hud!=null){hud.setDetectionStyle(0);hud.restoreDetectionPosition();}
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
- public void close(){detectionRegions.clear();detectionEdgeBadge=false;detectionCompactStyle=0;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
- // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
- void dispose(){disposed=true;close();}
- private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
- public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionEdgeBadge&&detectionCompactStyle==0)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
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
-  LinearLayout f=form();Edit
```
