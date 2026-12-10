# Source comparison

```diff
--- 34차/source/README.md
+++ 35차/source/README.md
@@ -1,17 +1,17 @@
-# PXE 34차 · 3.4.0 소스
-
-| 구성 | 역할 |
-|---|---|
-| MacroService | 화면 읽기 지연 복구, 실제 터치와 OCR 단일 실행, 정지/일시정지 |
-| RunHud / FloatingController | 표시를 유지하는 이동식 진행창, 입력 통과, 자동 빈자리 배치 |
-| OverlaySnapshot | 자체 창 OCR 제외, 변경 세대 검사, 가림 미관측 보호 |
-| OcrInput | 작은 영역 최대3배, 단색 바깥 여백 축소, 분리된1~6영역 단일 atlas, 원좌표 복원 |
-| OcrSearchIndex / TextRules | 프레임 한정 원문·좌표 색인 공유, 한글 자모·영문·숫자 포함 검색 |
-
-기존 단일/다중 검색어·영역 순위·녹화·분기·초 단위 대기·반복·자주 쓰는 글자·라이트/다크를 유지합니다. AI/LLM은 추가하지 않습니다.
-
-빌드: `tools/project_paths.py`의 환경 경로와 `tools/sync_build.py`로 기준 소스를 일반 빌드 사본에 동기화합니다. Android SDK35/Java17 바이트코드/Gradle8.13, 기존 서명은 외부 `NEX_SIGNING_DIR`에서만 읽습니다. 키·비밀번호는 소스에 포함하지 않습니다.
-
-atlas 출력은4MP 예산이며, 기존 원본 유지 fallback은 화면 원본 크기가4MP를 넘을 수 있습니다. 확대는 손실된 원본 획을 복원하지 않습니다. 진행창이 물리적으로 가린 픽셀은 OCR에서 미관측으로 처리합니다. 인식할 영역과 겹치지 않게 이동시키면 됩니다. 가능한 빈자리는 자동 배치합니다. 권한 해제·보안 캡처 제한·명시한 유한 대기/실행 제한을 무시하지 않습니다.
-
-이전33차 원본은 별도 보존합니다. 최종 검사 범위·실측 수치는 차수 폴더 검증 문서를 확인하세요.
+# PXE 35차 · 3.5.0 소스
+
+| 구성 | 역할 |
+|---|---|
+| MacroService | 화면 읽기 지연 복구, 실제 터치와 OCR 단일 실행, 정지/일시정지 |
+| RunHud / FloatingController | 표시를 유지하는 이동식 진행창, 입력 통과, 자동 빈자리 배치 |
+| OverlaySnapshot | 자체 창 OCR 제외, 변경 세대 검사, 가림 미관측 보호 |
+| OcrInput | 작은 영역 최대3배, 단색 바깥 여백 축소, 분리된1~6영역 단일 atlas, 원좌표 복원 |
+| OcrSearchIndex / TextRules | 프레임 한정 원문·좌표 색인 공유, 한글 자모·영문·숫자 포함 검색 |
+
+기존 단일/다중 검색어·영역 순위·녹화·분기·초 단위 대기·반복·자주 쓰는 글자·라이트/다크를 유지합니다. AI/LLM은 추가하지 않습니다.
+
+빌드: `tools/project_paths.py`의 환경 경로와 `tools/sync_build.py`로 기준 소스를 일반 빌드 사본에 동기화합니다. Android SDK35/Java17 바이트코드/Gradle8.13, 기존 서명은 외부 `NEX_SIGNING_DIR`에서만 읽습니다. 키·비밀번호는 소스에 포함하지 않습니다.
+
+atlas 출력은4MP 예산이며, 기존 원본 유지 fallback은 화면 원본 크기가4MP를 넘을 수 있습니다. 확대는 손실된 원본 획을 복원하지 않습니다. 진행창이 물리적으로 가린 픽셀은 OCR에서 미관측으로 처리합니다. 인식할 영역과 겹치지 않게 이동시키면 됩니다. 가능한 빈자리는 자동 배치합니다. 권한 해제·보안 캡처 제한·명시한 유한 대기/실행 제한을 무시하지 않습니다.
+
+이전33차 원본은 별도 보존합니다. 최종 검사 범위·실측 수치는 차수 폴더 검증 문서를 확인하세요.
--- 34차/source/app/build.gradle
+++ 35차/source/app/build.gradle
@@ -1,15 +1,15 @@
-plugins { id 'com.android.application' }
-def signingProps = new Properties()
-def signingDir = System.getenv('NEX_SIGNING_DIR') ?: '../../work/signing'
-def signingFile = rootProject.file(signingDir + '/key.properties')
-if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
-android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
- namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 34; versionName '3.4.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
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
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 35; versionName '3.5.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
+ lint { disable 'ChromeOsAbiSupport' }
+ testBuildType 'release'
+ compileOptions { sourceCompatibility JavaVersion.VERSION_17; targetCompatibility JavaVersion.VERSION_17 }
+ buildTypes { release { minifyEnabled true; shrinkResources true; proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'; signingConfig (signingFile.exists() ? signingConfigs.personal : signingConfigs.debug); ndk { if(project.hasProperty('NEX_PC')) { abiFilters 'arm64-v8a','x86_64' } else { abiFilters 'arm64-v8a' } } } }
+}
+dependencies { implementation 'com.google.mlkit:text-recognition-korean:16.0.1'; testImplementation 'junit:junit:4.13.2'; testImplementation 'org.json:json:20240303'; androidTestImplementation 'androidx.test:runner:1.7.0'; androidTestImplementation 'androidx.test.ext:junit:1.3.0' }
--- /dev/null
+++ 35차/source/app/src/androidTest/java/kr/yunseok/touchmacro/EntrySpeed35Test.java
@@ -0,0 +1,108 @@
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
+        long launchAt = SystemClock.elapsedRealtime();
+        h.main(() -> {
+            Store.put(h.a, macro);
+            h.svc.startWatch(watch);
+        });
+        h.waitFor(() -> h.svc.watchCompleted == 1, 120000, "진입, 실제 OCR 터치 15회, 뒤로가기");
+        assertEquals(1, entries.get());
+        assertEquals(15, taps.get());
+        assertEquals(1, backs.get());
+        assertTrue("글자가 나타나기 전에는 터치하지 않음", revealedAt[0] >= entryAt[0] + revealDelayMs && tapTimes[0] >= revealedAt[0]);
+        assertTrue("설정한 5초 진입 대기를 거치면 안 됨: " + (tapTimes[0] - entryAt[0]), tapTimes[0] - entryAt[0] < configuredEntryMs);
+        assertTrue("켜져 있던 접근성 서비스 유지", h.svc.running);
+        android.util.Log.i("PXE_ENTRY35_QA", "taps=" + taps.get() + " entries=" + entries.get()
+            + " backs=" + backs.get() + " revealMs=" + (revealedAt[0] - entryAt[0])
+            + " firstTapAfterRevealMs=" + (tapTimes[0] - revealedAt[0])
+            + " entryToFirstMs=" + (tapTimes[0] - entryAt[0])
+            + " entryTo15Ms=" + (tapTimes[14] - entryAt[0])
+            + " launchTo15Ms=" + (tapTimes[14] - launchAt));
+    }
+}
--- 34차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 35차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -1,791 +1,817 @@
-package kr.yunseok.touchmacro;
-import android.accessibilityservice.*;
-import android.app.*;
-import android.content.*;
-import android.graphics.*;
-import android.os.*;
-import android.view.*;
-import android.view.accessibility.*;
-import android.widget.*;
-import com.google.mlkit.vision.common.InputImage;
-import com.google.mlkit.vision.text.*;
-import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
-import java.util.*;
-import java.util.concurrent.*;
-import java.util.concurrent.atomic.*;
-import java.util.function.*;
-public class MacroService extends AccessibilityService {
-    private static volatile java.lang.ref.WeakReference<MacroService> current=new java.lang.ref.WeakReference<>(null);
-    public static MacroService get(){return current.get();}
-    private final Handler ui=new Handler(Looper.getMainLooper());
-    private final ExecutorService worker=Executors.newSingleThreadExecutor();
-    private final QueryLane screenReader=new QueryLane();
-    private final QueryLane windowReader=new QueryLane();
-    private final WindowPackages windowPackages=new WindowPackages();
-    interface WindowSource {List<WindowPackages.Window> read();}
-    private WindowSource windowSource=this::windowSnapshot;
-    interface ScreenSource {ArrayList<Hit> read(long token)throws Exception;}
-    private ScreenSource accessibilitySource=this::accessibleSnapshot;
-    private volatile boolean accessibleFallback=false;
-    private volatile long queryStartedAt=0;
-    private final CapturePacer capturePacer=new CapturePacer(SystemClock.elapsedRealtime(),Build.VERSION.SDK_INT<=30?1100:500);
-    private final CaptureRequests captureRequests=new CaptureRequests();
-    private final AtomicReference<RecognitionRequest> pendingRecognition=new AtomicReference<>();
-    private volatile String capturePhase="";
-    private volatile String windowPhase="";
-    private final ThreadLocal<OverlaySnapshot> captureOverlay=new ThreadLocal<>();
-    private final ThreadLocal<Long> windowWaitLimit=ThreadLocal.withInitial(()->0L);
-    private volatile String recognitionPhase="";
-    private volatile String recognitionStage="",requestedSource="",actualSource="",recognitionNote="";
-    interface ScreenshotSource {void take(java.util.concurrent.Executor executor,TakeScreenshotCallback callback);}
-    private ScreenshotSource screenshotSource=(executor,callback)->takeScreenshot(Display.DEFAULT_DISPLAY,executor,callback);
-    private final AtomicLong generation=new AtomicLong();private final AtomicLong pauseRevision=new AtomicLong();private final AtomicLong windowRevision=new AtomicLong();private volatile String lastCaptureWindowEvent="";
-    public volatile boolean running=false, paused=false, watching=false; public volatile int watchCompleted=0; public volatile String watchPhase=""; private volatile long watchNextRefresh=0;
-    public volatile String status="준비";
-    private WindowManager wm;private FloatingController controller;
-    private volatile long startedAt=0,finishedAt=0,cycleStartedAt=0,lastCycleMs=0,delayUntil=0;
-    private volatile String liveAction="준비";
-    private volatile String lastAction="";
-    private volatile int currentPriority=0;
-    private volatile int hudRound=0,hudTotal=0;
-    private volatile Macro singleWordRun;
-    private volatile String activeTargetWord="";
-    private volatile long pauseStartedAt=0,pausedTotalMs=0;
-    private volatile ExecutionMetrics executionMetrics=new ExecutionMetrics();
-    private final ArrayDeque<String> logs=new ArrayDeque<>();
-    private volatile TextRecognizer recognizer;private volatile OcrInput lastOcrInput;
-    private int initialW,initialH;private long deadline;
-    private volatile boolean destroyed=false,connected=false;private boolean logUpdateQueued=false;
-    private ErrorJournal errorJournal;
-    private void notification(){if(controller!=null)controller.show();}
-    private void clearNotification(){}
-    @Override protected synchronized void onServiceConnected(){if(controller!=null)controller.dispose();if(recognizer!=null)recognizer.close();connected=true;current=new java.lang.ref.WeakReference<>(this);errorJournal=new ErrorJournal(getFilesDir());wm=(WindowManager)getSystemService(WINDOW_SERVICE);controller=new FloatingController(this);recognizer=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());log("접근성 서비스 연결됨");}
-    boolean connectionActive(){return connected&&!destroyed&&get()==this;}
-    private void releaseConnection(String reason){
-        connected=false;if(get()==this)current=new java.lang.ref.WeakReference<>(null);stop();if(controller!=null)controller.dispose();if(!reason.isEmpty())log(reason);
-    }
-    @Override public boolean onUnbind(Intent intent){releaseConnection("접근성 연결 해제됨");return super.onUnbind(intent);}
-    void overlayTokenInvalid(WindowManager.BadTokenException error){
-        recordError("ACCESSIBILITY_OVERLAY_TOKEN_INVALID",error.toString());releaseConnection("접근성 창 연결을 사용할 수 없어 정지 · PXE 접근성을 다시 켜세요");
-    }
-    @Override public void onAccessibilityEvent(AccessibilityEvent event){
-        if(event==null)return;
-        int type=event.getEventType(),id=event.getWindowId();long time=event.getEventTime();
-        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){lastCaptureWindowEvent="type="+type+", changes="+event.getWindowChanges()+", content="+event.getContentChangeTypes()+", id="+id+", event="+time+", receive="+SystemClock.uptimeMillis()+", package="+event.getPackageName();}
-        // 창 전환 뒤 대기열에 남은 글자 터치 허가를 메인 스레드에서 기다림 없이 폐기합니다.
-        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)windowRevision.incrementAndGet();
-        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED){if((event.getWindowChanges()&AccessibilityEvent.WINDOWS_CHANGE_REMOVED)!=0)windowPackages.remove(id,time);return;}
-        if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED){CharSequence name=event.getPackageName();if(name!=null)windowPackages.observe(id,name.toString(),time);}
-    }
-    @Override public void onInterrupt(){stop();}
-    @Override public void onConfigurationChanged(android.content.res.Configuration cfg){super.onConfigurationChanged(cfg);if(running){stop();log("화면 방향 변경 · 정지");}if(controller!=null){controller.cancelRegion();if(controller.recording)controller.endRecording();controller.refresh();}}
-    @Override public synchronized void onDestroy(){
-        destroyed=true;releaseConnection("");if(recognizer!=null)recognizer.close();worker.shutdownNow();screenReader.close();windowReader.close();super.onDestroy();
-    }
-    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
-    private void font(View v){if(v instanceof TextView)((TextView)v).setTypeface(getResources().getFont(R.font.nanum_gothic_bold));if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)font(((ViewGroup)v).getChildAt(i));}
-    public synchronized String logText(){return String.join("\n",logs);}
-    public synchronized void log(String s){
-        String line=new java.text.SimpleDateFormat("HH:mm:ss",Locale.KOREA).format(new java.util.Date())+"  "+s;
-        logs.addLast(line);while(logs.size()>150)logs.removeFirst();status=s;
-        if(!logUpdateQueued){logUpdateQueued=true;ui.postDelayed(()->{synchronized(MacroService.this){getSharedPreferences("macros",0).edit().putString("last_log",String.join("\n",logs)).apply();logUpdateQueued=false;}if(connectionActive()&&controller!=null)controller.update();},250);}
-    }
-    public FloatingController controller(){return controller;}
-    private void recordError(String kind){recordError(kind,recognitionDetail());}
-    private void recognitionStage(String stage){recognitionStage=stage;requestedSource="";actualSource="";recognitionNote="";}
-    private String recognitionDetail(){return requestedSource.isEmpty()?"":"recognition_stage="+recognitionStage+", requested_source="+requestedSource+", actual_source="+actualSource;}
-    private String recognitionSummary(){return actualSource.isEmpty()?"":recognitionStage+" · "+("ACCESS".equals(actualSource)?"화면 정보":"한글 OCR")+("AUTO".equals(requestedSource)?" (자동)":"")+(recognitionNote.isEmpty()?"":" · "+recognitionNote);}
-    private String recognitionFailure(Exception error){String message=error.getMessage()==null?error.toString():error.getMessage();String summary=recognitionSummary();return message+(summary.isEmpty()?"":" · "+summary);}
-    private void recordError(String kind,String detail){
-        try{if(errorJournal!=null)errorJournal.append(kind,"실행="+running+", 일시정지="+paused+", 캡처대기="+captureRequests.size()+", 인식대기="+(pendingRecognition.get()!=null)+", 단계="+(watching?watchPhase:liveAction)+(detail.isEmpty()?"":"\n"+detail));}
-        catch(java.io.IOException e){log("오류 기록 파일 저장 실패 · 저장 공간을 확인하세요");}
-    }
-    private String errorKind(Exception error){
-        for(Throwable cause=error;cause!=null;cause=cause.getCause()){
-            if(cause instanceof CaptureFailure)return "OCR_CAPTURE_ERROR_"+((CaptureFailure)cause).error;
-            if(cause instanceof ScreenReadFailure)return ((ScreenReadFailure)cause).recoverable?"SCREEN_INFORMATION_TIMEOUT":"SCREEN_INFORMATION_ERROR";
-        }
-        String message=error.getMessage()==null?"":error.getMessage();
-        if(message.contains("OCR 인식 응답"))return "OCR_RECOGNITION_TIMEOUT";
-        if(message.contains("대상 앱 창 확인"))return "TARGET_WINDOW_TIMEOUT";
-        return "RUN_STOP_"+error.getClass().getSimpleName();
-    }
-    public String activePackage(){return windowPackages.resolve(windowSource.read(),getPackageName());}
-    private List<WindowPackages.Window> windowSnapshot(){
-        List<AccessibilityWindowInfo> windows=getWindows();ArrayList<WindowPackages.Window> result=new ArrayList<>();
-        try{for(AccessibilityWindowInfo window:windows)result.add(new WindowPackages.Window(window.getId(),window.getType(),window.isActive(),window.isFocused()));}
-        finally{for(AccessibilityWindowInfo window:windows)window.recycle();}return result;
-    }
-    private String foregroundPackage(long token)throws Exception{
-        long windowStarted=activeTime();
-        try{
-            while(true){
-                ready(token);long revision=pauseRevision.get();
-                // 취소할 수 없는 이전 조회가 끝나기 전에 새 조회를 쌓지 않습니다.
-                while(windowReader.busy()){checkWindowDeadline(windowStarted);windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";sleep(70,token);}
-                CompletableFuture<List<WindowPackages.Window>> result=windowReader.submit(windowSource::read);
-                long started=activeTime();boolean reported=false;
-                try{
-                    while(true){
-                        ready(token);if(revision!=pauseRevision.get())break;
-                        try{
-                            List<WindowPackages.Window> windows=result.get(70,TimeUnit.MILLISECONDS);
-                            ready(token);if(revision!=pauseRevision.get())break;
-                            return windowPackages.resolve(windows,getPackageName());
-                        }catch(TimeoutException waiting){
-                            checkWindowDeadline(windowStarted);
-                            if(activeTime()-started>=1500){
-                                windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";
-                                if(!reported){recordError("TARGET_WINDOW_DELAY");reported=true;}
-                            }
-                        }catch(ExecutionException failed){
-                            Throwable cause=failed.getCause();throw new IllegalStateException(cause.getMessage(),cause);
-                        }
-                    }
-                }finally{result.cancel(false);}
-            }
-        }finally{windowPhase="";}
-    }
-    public boolean hasRunStats(){return startedAt>0;}
-    private void checkWindowDeadline(long started){
-        long limit=windowWaitLimit.get();
-        if(limit>0&&activeTime()-started>=limit)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 대상 앱 확인 불가");
-    }
-    private synchronized long activeTime(){long now=SystemClock.elapsedRealtime();return now-pausedTotalMs-(paused&&pauseStartedAt>0?Math.max(0,now-pauseStartedAt):0);}
-    private synchronized boolean resetStats(long token){
-        // 이전 실행의 제한 시간은 확인하지 않고, 정지한 큐 작업의 초기화부터 차단합니다.
-        if(token!=generation.get()||!connectionActive()||!running)return false;
-        startedAt=SystemClock.elapsedRealtime();finishedAt=0;cycleStartedAt=0;lastCycleMs=0;delayUntil=0;currentPriority=0;liveAction="시작 준비";lastAction="";
-        if(!paused)pauseStartedAt=0;else if(pauseStartedAt==0)pauseStartedAt=startedAt;
-        pausedTotalMs=0;executionMetrics=new ExecutionMetrics();recognitionStage("");return true;
-    }
-    private void finishStats(){executionMetrics.finish(activeTime());finishedAt=SystemClock.elapsedRealtime();delayUntil=0;}
-    public String performanceText(){ExecutionMetrics.Snapshot measured=executionMetrics.snapshot(activeTime());return String.format(Locale.KOREA,"단계 %d회 · %.1f초 (하위 시간 포함)\nOCR %d회 · %.1f초 · 캡처·간격 %.1f초\n설정 대기 %.1f초",measured.steps,measured.stepMs/1000.0,measured.ocrCount,measured.ocrMs/1000.0,measured.captureMs/1000.0,measured.configuredMs/1000.0);}
-    private String remainingText(long ms){long seconds=Math.max(0,(ms+999)/1000);return seconds>=60?(seconds/60)+"분 "+(seconds%60)+"초":seconds+"초";}
-    public String progressText(){
-        String phase=watching&&!watchPhase.equals("매크로 실행")?watchPhase:liveAction;
-        if(watching&&currentPriority>0)phase=currentPriority+"순위 · "+phase;
-        if(running&&queryStartedAt>0)phase+=" · 화면 정보 읽는 중 "+String.format(Locale.KOREA,"%.1f초",(SystemClock.elapsedRealtime()-queryStartedAt)/1000.0);
-        if(running&&!windowPhase.isEmpty())phase+=" · "+windowPhase;
-        if(running&&!capturePhase.isEmpty())phase+=" · "+capturePhase+(delayUntil>SystemClock.elapsedRealtime()?" · "+remainingText(delayUntil-SystemClock.elapsedRealtime()):"");
-        if(running&&!recognitionPhase.isEmpty())phase+=" · "+recognitionPhase;
-        if(running&&!actualSource.isEmpty())phase+=" · "+recognitionSummary();
-        if(!running)phase=status;if(paused)return "일시정지 · "+phase;
-        boolean refreshWait=watching&&(watchPhase.equals("완료 후 쉬는 중")||watchPhase.equals("새로고침 대기")||watchPhase.equals("중복 차단 · 사라짐 대기"));
-        if(refreshWait)phase+=" · 새로고침까지 "+remainingText(watchNextRefresh-SystemClock.elapsedRealtime());
-        else if(running&&delayUntil>SystemClock.elapsedRealtime()&&(!watching||watchPhase.equals("매크로 실행")||watchPhase.startsWith("새로고침")||watchPhase.equals("시작 대기")||watchPhase.startsWith("뒤로가기 완료")))phase+=" · "+String.format(Locale.KOREA,"%.1f초 남음",(delayUntil-SystemClock.elapsedRealtime())/1000.0);
-        return phase+(lastAction.isEmpty()?"":"\n직전: "+lastAction);
-    }
-    public String timingText(){long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime(),total=startedAt==0?0:Math.max(0,now-startedAt),cycle=cycleStartedAt==0?0:Math.max(0,now-cycleStartedAt);return "이번 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",cycle/1000.0)+" · 직전 "+(lastCycleMs==0?"—":String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0))+"\n전체 경과 "+(total/60000)+"분 "+(total/1000%60)+"초 · 완료 "+watchCompleted+"바퀴";}
-    // 설정 안내가 숨겼던 컨트롤도 실제 실행 중에는 정지 접근을 복원합니다.
-    public void showControls(){ui.post(()->{if(connectionActive()&&controller!=null){controller.show();if(running)controller.setVisible(true);}});}
-    public void hideControls(){ui.post(()->{if(controller!=null)controller.close();});}
-    public void pickPoint(){ui.post(()->controller.beginPoint());}
-    public int[] size(){android.util.DisplayMetrics m=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(m);return new int[]{m.widthPixels,m.heightPixels};}
-    public synchronized void togglePause(){if(!running)return;paused=!paused;if(paused)pauseStartedAt=SystemClock.elapsedRealtime();else if(pauseStartedAt>0){long duration=SystemClock.elapsedRealtime()-pauseStartedAt;pausedTotalMs+=duration;if(watching)watchNextRefresh+=duration;pauseStartedAt=0;}pauseRevision.incrementAndGet();log(paused?"일시정지":"계속 실행");}
-    public String clockText(){if(watching&&!watchPhase.equals("매크로 실행")){long seconds=Math.max(0,(watchNextRefresh-SystemClock.elapsedRealtime()+999)/1000);return "탐지 "+watchCompleted+"회 · "+watchPhase+" · 새로고침 "+seconds+"초";}if(!running)return Store.load(this).steps.size()+"개 동작 · "+(controller!=null&&controller.recording?"녹화 중":"준비");long elapsed=Math.max(0,SystemClock.elapsedRealtime()-startedAt)/1000;String time=String.format(Locale.KOREA,"%02d:%02d:%02d",elapsed/3600,elapsed/60%60,elapsed%60);if(deadline>0){long rem=Math.max(0,deadline-SystemClock.elapsedRealtime())/1000;return time+" · 남은 "+String.format(Locale.KOREA,"%02d:%02d",rem/60,rem%60);}return time;}
-    public void replayRecorded(Step step,Runnable complete){
-        try{GestureDescription g=description(GesturePaths.forStep(step),size()[0],size()[1],0);if(!dispatchGesture(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){complete.run();}@Override public void onCancelled(GestureDescription d){log("녹화 제스처 재생 취소");complete.run();}},ui)){log("녹화 제스처 재생 불가");complete.run();}}catch(Exception e){log("재생 실패 · "+e.getMessage());complete.run();}
-    }
-    private void resetGestureForRun(long token){ui.post(()->{if(token==generation.get()&&running&&connectionActive()&&controller!=null)controller.finishGesture();});}
-    public synchronized void start(Macro original){
-        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
-        if(running)return;if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");original.validate();
-        Macro m=new Macro(original.json());singleWordRun=null;activeTargetWord="";long token=generation.incrementAndGet();accessibleFallback=false;running=true;paused=false;resetGestureForRun(token);showControls();notification();
-        worker.execute(()->run(m,token));
-    }
-    // 잘못된 새 설정은 현재 실행을 끊지 않고, 유효할 때만 이전 세대를 폐기합니다.
-    public synchronized void restart(Macro original){
-        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
-        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
-        Macro next=new Macro(original.json());next.validate();
-        if(running)stop();start(next);
-    }
-    public synchronized void restartWatch(WatchConfig original){
-        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
-        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
-        WatchConfig next=new WatchConfig(original.json());next.validate();WatchStore.resolve(this,next);
-        if(running)stop();startWatch(next);
-    }
-    // 사용자 매크로 이름과 무관하게 단독 글자 화면의 시작 경로에서만 표시합니다.
-    public synchronized void restartWord(Macro original){
-        Macro next=new Macro(original.json());next.validate();
-        if(next.steps.size()!=1||!java.util.Arrays.asList("TEXT_TAP","TEXT_CHECK").contains(next.steps.get(0).type))throw new IllegalArgumentException("단독 글자 동작을 확인하세요");
-        restart(next);singleWordRun=new Macro(next.json());activeTargetWord=next.steps.get(0).text;
-    }
-    public String compactCounter(){return Math.max(0,hudRound)+"/"+(hudTotal==0?"∞":hudTotal);}
-    String activeTargetWord(){return running?activeTargetWord:"";}
-    // 새 글자와 실행 준비를 먼저 확인한 뒤 한 번의 저장과 새 실행으로 교체합니다.
-    public synchronized void replaceTargetWord(String text){
-        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
-        WatchConfig next=WatchStore.load(this);next.selectSingleText(text);next.validate();
-        Step single=FloatingController.wordStep(this);single.text=text;single.validate(1);
-        boolean replaceWatch=running&&watching;Macro replacement=running&&singleWordRun!=null?new Macro(singleWordRun.json()):null;
-        if(replaceWatch){if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");WatchStore.resolve(this,next);}
-        if(replacement!=null){replacement.steps.get(0).text=text;replacement.validate();}
-        if(!Ui.prefs(this).edit().putString("word",text).putString("watch_config",next.json().toString()).commit())throw new IllegalStateException("찾을 글자를 저장하지 못했습니다");
-        if(replaceWatch)restartWatch(next);else if(replacement!=null)restartWord(replacement);
-        else if(controller!=null)controller.update();
-    }
-    long windowEpoch(){return windowRevision.get();}
-    String windowEventDetail(){return lastCaptureWindowEvent;}
-    long runRevision(){return generation.get();}
-    public synchronized void stop(){generation.incrementAndGet();if(running)finishStats();running=false;paused=false;watching=false;watchPhase="";clearNotification();log("정지");}
-    private void check(long token)throws Exception {
-        if(token!=generation.get()||!connectionActive())throw new CancellationException();
-        if(deadline>0&&SystemClock.elapsedRealtime()>deadline)throw new IllegalStateException("최대 실행 시간에 도달했습니다");
-        if(!((PowerManager)getSystemService(POWER_SERVICE)).isInteractive())throw new IllegalStateException("화면이 꺼져 실행을 중단했습니다");
-        if(((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked())throw new IllegalStateException("잠금 화면에서는 실행할 수 없습니다");
-        int[] s=size();if(initialW>0&&(initialW!=s[0]||initialH!=s[1]))throw new IllegalStateException("화면 방향이 바뀌었습니다. 같은 방향에서 다시 실행하세요");
-    }
-    private void ready(long token)throws Exception{check(token);while(paused){Thread.sleep(70);check(token);}}
-    private void sleep(long ms,long token)throws Exception{
-        long remaining=ms;delayUntil=SystemClock.elapsedRealtime()+remaining;try{while(remaining>0){ready(token);delayUntil=SystemClock.elapsedRealtime()+remaining;long chunk=Math.min(70,remaining),before=SystemClock.elapsedRealtime();Thread.sleep(chunk);if(!paused)remaining-=Math.max(1,SystemClock.elapsedRealtime()-before);}ready(token);}finally{delayUntil=0;}
-    }
-    private void configuredSleep(long ms,long token)throws Exception{ExecutionMetrics measured=executionMetrics;measured.beginConfigured(activeTime(),0);try{sleep(ms,token);}finally{measured.endConfigured(activeTime());}}
-    private <T> T await(CompletableFuture<T> f,long token,long max)throws Exception{
-        return awaitResponse(f,token,max);
-    }
-    private <T> T await(CompletableFuture<T> f,long token,long max,String timeoutMessage)throws Exception{
-        long activeElapsed=0,last=SystemClock.elapsedRealtime();
-        while(true){check(token);long now=SystemClock.elapsedRealtime();if(!paused)activeElapsed+=now-last;last=now;try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException e){if(activeElapsed>max){ResponseTimeout timeout=new ResponseTimeout(timeoutMessage);f.completeExceptionally(timeout);throw timeout;}}catch(ExecutionException e){Throwable cause=e.getCause();throw new IllegalStateException(cause.getMessage(),cause);}}
-    }
-    private static final class ConfiguredTextWait extends IllegalStateException {ConfiguredTextWait(String message){super(message);}}
-    private static final class ResponseTimeout extends IllegalStateException {ResponseTimeout(String message){super(message);}}
-    private static final class ScreenQueryDelay extends IllegalStateException {ScreenQueryDelay(){super("화면 정보 응답 지연");}ScreenQueryDelay(String message){super(message);}}
-    private <T> T awaitResponse(CompletableFuture<T> f,long token,long warning)throws Exception{
-        long started=activeTime();boolean reported=false;try{while(true){ready(token);long limit=windowWaitLimit.get();if(limit>0&&activeTime()-started>=limit)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 화면 처리 확인 불가");try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException waiting){if(!reported&&activeTime()-started>=warning){recordError("UI_RESPONSE_DELAY");log("화면 처리 응답 대기 · 중복 터치 없이 대기 · 정지 가능");reported=true;}}catch(ExecutionException failed){Throwable cause=failed.getCause();if(cause instanceof CancellationException)throw (CancellationException)cause;throw new IllegalStateException(cause.getMessage(),cause);}}}finally{f.cancel(false);}
-    }
-    private <T> T onUi(Callable<T> action,long token)throws Exception{
-        ready(token);CompletableFuture<T> f=new CompletableFuture<>();Runnable task=new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}f.complete(action.call());}catch(Exception e){f.completeExceptionally(e);}}};ui.post(task);return awaitResponse(f,token,5000);
-    }
-    private <T> T readScreen(Callable<T> action,long token,long budget)throws Exception{
-        ready(token);queryStartedAt=SystemClock.elapsedRealtime();
-        CompletableFuture<T> result=null;
-        try{
-            // 글자 교체 직후 이전 세대의 플랫폼 조회가 끝날 때까지 기다리고 새 조회를 쌓지 않습니다.
-            long started=activeTime();
-            while(screenReader.busy()){ready(token);if(activeTime()-started>=budget)throw new ScreenQueryDelay();sleep(70,token);}
-            result=screenReader.submit(()->{check(token);return action.call();});
-            return await(result,token,Math.max(1,budget-(activeTime()-started)),"화면 정보 조회 응답 지연");
-        }
-        catch(CancellationException e){throw e;}
-        catch(Exception e){throw new ScreenReadFailure("화면 정보 읽기 실패 ("+e.getMessage()+")",e);}
-        finally{if(result!=null)result.cancel(false);queryStartedAt=0;}
-    }
-    private static final class ScreenReadFailure extends IllegalStateException {final boolean recoverable;ScreenReadFailure(String message,Throwable cause){super(message,cause);boolean delayed=false;for(Throwable c=cause;c!=null;c=c.getCause())if(c instanceof ResponseTimeout||c instanceof ScreenQueryDelay)delayed=true;recoverable=delayed;}}
-    @SuppressWarnings("deprecation") private void run(Macro m,long token){
-        PowerManager.WakeLock lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(Ui.prefs(this).getBoolean("keep_screen",true)?PowerManager.SCREEN_DIM_WAKE_LOCK:PowerManager.PARTIAL_WAKE_LOCK,"PXE:run");
-        try{
-            if(!resetStats(token))return;hudRound=0;hudTotal=m.rounds;int[] sz=size();initialW=sz[0];initialH=sz[1];watchCompleted=0;deadline=m.maxMinutes==0?0:SystemClock.elapsedRealtime()+m.maxMinutes*60000L;
-            lock.acquire(m.maxMinutes==0?24*60*60000L:m.maxMinutes*60000L+10000);
-            liveAction="시작 대기";log("시작까지 "+Times.label(m.startDelay));configuredSleep(m.startDelay,token);
-            runSequence(m,token);
-            if(token==generation.get())log("완료");
-        }catch(CancellationException ignored){}catch(Exception e){if(token==generation.get()){recordError(errorKind(e));log("중단 · "+recognitionFailure(e));}}
-        finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;paused=false;clearNotification();ui.post(()->{if(controller!=null)controller.update();});}}}
-    }
-    private void runSequence(Macro m,long token)throws Exception{
-            for(int round=1;m.rounds==0||round<=m.rounds;round++){
-                ready(token);hudRound=round;hudTotal=m.rounds;
-                if(!watching)cycleStartedAt=SystemClock.elapsedRealtime();
-                TextTransition pending=null;int index=round==1?m.startAt-1:0;while(index<m.steps.size()){
-                    ready(token);Step s=m.steps.get(index);if(!s.enabled){index++;continue;}
-                    log(round+"회 · "+(index+1)+"/"+m.steps.size()+" "+s.name());
-                    Integer jump=null;for(int r=0;r<s.repeat;r++){
-                        ready(token);liveAction="매크로 "+round+"/"+(m.rounds==0?"∞":m.rounds)+"회 · "+(index+1)+"번 "+s.name()+(s.repeat>1?" "+(r+1)+"/"+s.repeat:"");
-                        Step nextStep=nextEnabled(m,index);StepExecution execution=new StepExecution(m.adaptiveWait,AdaptiveWaitPolicy.eligible(m,s,nextStep)?nextStep:null,r==0&&pending!=null&&pending.next==s?pending:null);pending=null;
-                        recognitionStage(s.textAction()?"실행 동작 "+(index+1):"");ExecutionMetrics measured=executionMetrics;measured.beginStep(activeTime());try{jump=execute(s,token,execution);}finally{measured.endStep(activeTime());}recognitionStage("");lastAction=(index+1)+"번 "+s.name()+" 완료"+(s.repeat>1?" ("+(r+1)+"/"+s.repeat+")":"");log(lastAction);
-                        String next=jump!=null?(jump+1)+"번으로 이동":r+1<s.repeat?"같은 동작 반복":index+1<m.steps.size()?(index+2)+"번 "+m.steps.get(index+1).name():m.rounds==0||round<m.rounds?"다음 전체 반복":watching?"뒤로가기 준비":"매크로 완료";
-                        liveAction="완료 → "+next;pending=execution.outgoing;
-                        if(s.canWaitForever()&&s.immediate)ready(token);
-                        else if(pending!=null&&pending.early){pending.leadingUntil=activeTime()+s.after;ready(token);}
-                        else configuredSleep(s.after==0&&s.afterJitter==0?0:jitter(s.after,s.afterJitter,600000),token);
-                        if(jump!=null)break;
-                    }
-                    index=jump==null?index+1:jump;
-                }
-                if(!watching){lastCycleMs=SystemClock.elapsedRealtime()-cycleStartedAt;cycleStartedAt=0;watchCompleted++;}
-                if(m.rounds==0||round<m.rounds){liveAction="다음 반복 대기 · "+round+"회 완료";configuredSleep(m.gap,token);}
-            }
-
-    }
-    private Step nextEnabled(Macro macro,int index){for(int i=index+1;i<macro.steps.size();i++)if(macro.steps.get(i).enabled)return macro.steps.get(i);return null;}
-    private static final class TextTransition {
-        final Step next;final String target;final long token;final boolean early;final AdaptiveWaitPolicy.Reappearance gate;
-        long revision,leadingUntil;
-        TextTransition(Step next,String target,long token,long revision,boolean early,boolean same){this.next=next;this.target=target;this.token=token;this.revision=revision;this.early=early;gate=same?new AdaptiveWaitPolicy.Reappearance():null;}
-    }
-    private static final class StepExecution {
-        final boolean adaptive;final Step next;final TextTransition incoming;TextTransition outgoing;
-        StepExecution(boolean adaptive,Step next,TextTransition incoming){this.adaptive=adaptive;this.next=next;this.incoming=incoming;}
-    }
-    public synchronized void startWatch(WatchConfig original){
-        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
-        if(running)throw new IllegalStateException("먼저 실행을 정지하세요");
-        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
-        original.validate();Macro m=WatchStore.resolve(this,original);WatchConfig p=new WatchConfig(original.json());
-        singleWordRun=null;activeTargetWord=p.rule.text;long token=generation.incrementAndGet();accessibleFallback=false;watching=true;running=true;paused=false;watchCompleted=0;watchPhase="시작 대기";
-        resetGestureForRun(token);showControls();ui.post(()->{if(controller!=null)controller.minimize();});
-        worker.execute(()->runWatch(p,m,token));
-    }
-    @SuppressWarnings("deprecation") private void runWatch(WatchConfig p,Macro m,long token){
-        PowerManager.WakeLock lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(Ui.prefs(this).getBoolean("keep_screen",true)?PowerManager.SCREEN_DIM_WAKE_LOCK:PowerManager.PARTIAL_WAKE_LOCK,"PXE:watch");
-        long overall=0;
-        try{
-            if(!resetStats(token))return;hudRound=0;hudTotal=m.rounds;int[] sz=size();initialW=sz[0];initialH=sz[1];
-            overall=p.maxMinutes==0?0:startedAt+p.maxMinutes*60000L;deadline=overall;
-            lock.acquire(p.maxMinutes==0?24*60*60000L:p.maxMinutes*60000L+10000);
-            log("탐지 시작까지 "+Times.label(p.startMs)+" · 원하는 앱으로 이동하세요");sleep(p.startMs,token);
-            watchNextRefresh=SystemClock.elapsedRealtime()+p.intervalSeconds*1000L;
-            log("글자 탐지 중 · "+p.targetSummary());boolean armed=true;
-            java.util.List<String> words=p.effectiveTexts();int wordsPerArea=words.size();
-            WatchGate[] gates=new WatchGate[p.areaCount()*wordsPerArea];WatchConfig[] areaConfigs=new WatchConfig[gates.length];
-            for(int i=0;i<gates.length;i++){areaConfigs[i]=p.areaConfig(i/wordsPerArea).forText(words.get(i%wordsPerArea));gates[i]=new WatchGate(p.preventDuplicate&&WatchStore.blocked(this,areaConfigs[i]));}
-            long observedRevision=pauseRevision.get();
-            while(true){
-                ready(token);
-                if(observedRevision!=pauseRevision.get()){for(WatchGate gate:gates)gate.interruptAbsence();observedRevision=pauseRevision.get();}
-                String foreground=foregroundPackage(token);
-                if(p.targetPackage.isEmpty()&&!foreground.isEmpty())p.targetPackage=foreground;
-                if(foreground.isEmpty()||!p.targetPackage.equals(foreground)){for(WatchGate gate:gates)gate.interruptAbsence();watchPhase=foreground.isEmpty()?"대상 앱 확인 대기 · 대상 앱을 한 번 터치하세요":"대상 앱 대기";sleep(500,token);continue;}
-                if(SystemClock.elapsedRealtime()>=watchNextRefresh){
-                    long refreshAt=SystemClock.elapsedRealtime();watchPhase="새로고침";log("탐지 · "+(p.direction.equals("PULL_DOWN")?"아래로 당겨 새로고침":"목록 아래로 스크롤"));
-                    gesture(50,p.swipeStartY(),50,p.swipeEndY(),ScrollMotion.DURATION_MS,token);lastAction="목록 새로고침 완료";watchPhase="새로고침 완료 · 화면 대기";sleep(p.settleMs,token);
-                    watchNextRefresh=refreshAt+p.intervalSeconds*1000L;armed=true;
-                }
-                if(armed){
-                    try{
-                    watchPhase="글자 찾는 중";Step[] scopes=new Step[p.areaCount()];for(int i=0;i<scopes.length;i++)scopes[i]=areaConfigs[i*wordsPerArea].rule;ScanFrame frame=new ScanFrame(p.targetPackage,OcrInput.union(scopes),true);frame.regions=scopes;
-                    long scanRevision=pauseRevision.get();Hit hit=null;int selected=-1;boolean anyBlocked=false;
-                    for(int area=0;area<gates.length;area++){
-                        watchPhase=(area/wordsPerArea+1)+"순위 확인";recognitionStage("목록 탐지 "+(area/wordsPerArea+1)+"순위");Hit candidate=find(areaConfigs[area].rule,token,frame);ready(token);
-                        lastAction=(area/wordsPerArea+1)+"순위 · "+(candidate==null?"글자 없음":"글자 발견");
-                        if(scanRevision!=pauseRevision.get())break;
-                        if(frame.interrupted){for(WatchGate interrupted:gates)interrupted.interruptAbsence();frame.interrupted=false;}WatchGate gate=gates[area];if(candidate==null&&!frame.observed(areaConfigs[area].rule)){gate.interruptAbsence();anyBlocked|=gate.blocked();lastAction="위젯에 가린 부분 · 미관측";continue;}boolean wasBlocked=gate.blocked();
-                        boolean allowed=!p.preventDuplicate||gate.observe(candidate!=null,SystemClock.elapsedRealtime(),p.rearmMs);
-                        if(p.preventDuplicate&&wasBlocked&&!gate.blocked()){WatchStore.blocked(this,areaConfigs[area],false);log((area/wordsPerArea+1)+"순위 글자 사라짐 확인 · 다시 나타나면 실행");}
-                        anyBlocked|=gate.blocked();if(allowed&&candidate!=null){hit=candidate;selected=area;break;}
-                    }
-                    ready(token);if(scanRevision!=pauseRevision.get()){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
-                    if(!p.targetPackage.equals(foregroundPackage(token))){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
-                    watchPhase=anyBlocked?"중복 차단 · 사라짐 대기":"글자 찾는 중";
-                    if(hit!=null){
-                        ready(token);if(p.tapFound&&!areaConfigs[selected].rule.immediate)hit=find(areaConfigs[selected].rule,token,new ScanFrame(p.targetPackage,null,true));ready(token);if(scanRevision!=pauseRevision.get())continue;
-                        if(!p.targetPackage.equals(foregroundPackage(token))){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
-                        if(hit!=null){
-                            for(WatchGate gate:gates)gate.interruptAbsence();
-                            hudRound=0;currentPriority=selected/wordsPerArea+1;cycleStartedAt=SystemClock.elapsedRealtime();watchPhase="매크로 실행";liveAction="글자 터치 · 들어가기";log((selected/wordsPerArea+1)+"순위에서 발견 · "+areaConfigs[selected].rule.text+" → "+m.name+" "+p.repetitions+"회");
-                            deadline=m.watchDeadline(SystemClock.elapsedRealtime(),overall);
-                            if(p.tapFound){double x=hit.rect.exactCenterX()*100.0/initialW,y=hit.rect.exactCenterY()*100.0/initialH;gesture(x,y,x,y,100,token,p.targetPackage,scanRevision);if(p.preventDuplicate){WatchStore.blocked(this,areaConfigs[selected],true);gates[selected].reserve();}liveAction="들어간 화면 대기";sleep(p.entryMs,token);}else{if(p.preventDuplicate){WatchStore.blocked(this,areaConfigs[selected],true);gates[selected].reserve();}}
-                            configuredSleep(m.startDelay,token);runSequence(m,token);
-                            lastAction="매크로 "+p.repetitions+"회 완료";liveAction="전체 반복 완료 → 뒤로가기 대기";sleep(p.beforeBackMs,token);
-                            ready(token);deadline=overall;watchPhase="뒤로가기";log("매크로 완료 · 탐지 화면으로 뒤로가기");
-                            for(int i=0;i<p.backCount;i++){global(GLOBAL_ACTION_BACK,token);lastAction="뒤로가기 "+(i+1)+"/"+p.backCount+"회 완료";watchPhase="뒤로가기 완료 · 목록 대기";sleep(p.returnMs,token);}
-                            lastCycleMs=SystemClock.elapsedRealtime()-cycleStartedAt;cycleStartedAt=0;currentPriority=0;
-                            boolean waitRefresh=p.waitForRefresh||p.preventDuplicate;watchCompleted++;armed=!waitRefresh;if(waitRefresh)watchNextRefresh=SystemClock.elapsedRealtime()+p.cooldownMs;
-                            watchPhase=waitRefresh?"완료 후 쉬는 중":"글자 찾는 중";log("탐지 "+watchCompleted+"회 완료 · 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0)+" · "+(waitRefresh?"다음 새로고침 대기":"바로 다시 탐지"));
-                        }
-                    }
-                    }catch(StaleCapture|TargetChanged e){deadline=overall;cycleStartedAt=0;currentPriority=0;watchPhase="글자 찾는 중";liveAction="대상 화면 다시 확인";for(WatchGate gate:gates)gate.interruptAbsence();continue;}
-                }
-                long remaining=Math.max(1,watchNextRefresh-SystemClock.elapsedRealtime());
-                sleep(Math.min(armed?100:2000,remaining),token);
-            }
-        }catch(CancellationException ignored){}catch(Exception e){if(token==generation.get()){recordError(errorKind(e));log("탐지 중단 · "+recognitionFailure(e));}}
-        finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;watching=false;paused=false;watchPhase="";ui.post(()->{if(controller!=null)controller.update();});}}}
-    }
-    private Integer execute(Step s,long token,StepExecution execution)throws Exception{
-        long previous=windowWaitLimit.get();
-        boolean text=Arrays.asList("TEXT_TAP","TEXT_WAIT","TEXT_BRANCH","TEXT_CHECK").contains(s.type);
-        if(text&&!s.waitForever)windowWaitLimit.set(Math.max(1500L,s.timeout));
-        try{return executeStep(s,token,execution);}finally{windowWaitLimit.set(previous);}
-    }
-    private Integer executeStep(Step s,long token,StepExecution execution)throws Exception{
-        switch(s.type){
-            case "TAP":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
-            case "DOUBLE":gesture(s.x,s.y,s.x,s.y,60,token);sleep(100,token);gesture(s.x,s.y,s.x,s.y,60,token);break;
-            case "LONG":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
-            case "SWIPE":gesture(s.x,s.y,s.x2,s.y2,Math.min(59000,s.duration),token);break;
-            case "CURVE":case "PINCH_IN":case "PINCH_OUT":case "MULTI_TAP":case "GESTURE":multiGesture(GesturePaths.forStep(s),s.durationJitter,token);break;
-            case "NOTIFICATIONS":global(GLOBAL_ACTION_NOTIFICATIONS,token);break;
-            case "WAIT":configuredSleep(jitter(s.duration,s.durationJitter,600000),token);break;
-            case "BACK":global(GLOBAL_ACTION_BACK,token);break;
-            case "HOME":global(GLOBAL_ACTION_HOME,token);break;
-            case "RECENTS":global(GLOBAL_ACTION_RECENTS,token);break;
-            case "INPUT":input(s.text,token);break;
-            case "APP":onUi(()->{Intent i=getPackageManager().getLaunchIntentForPackage(s.packageName);if(i==null)throw new IllegalStateException("앱을 찾을 수 없습니다: "+s.packageName);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);return true;},token);break;
-            case "GOTO":return s.target-1;
-            case "STOP":stop();throw new CancellationException();
-            case "TEXT_TAP":case "TEXT_WAIT":case "TEXT_BRANCH":case "TEXT_CHECK":
-                TextTransition incoming=execution.incoming;String touchTarget=incoming==null?"":incoming.target;long targetWaitElapsed=0;
-                for(int attempt=0;;){
-                    try{
-                    // 첫 탐지와 재확인, 실제 터치가 같은 앱에 속하도록 이 동작의 대상을 보존합니다.
-                    if(s.type.equals("TEXT_TAP")||execution.adaptive&&s.canWaitForever()){
-                        long beforeTarget=execution.adaptive?activeTime():SystemClock.elapsedRealtime();String foreground=foregroundPackage(token);
-                        if(touchTarget.isEmpty()&&!foreground.isEmpty())touchTarget=foreground;
-                        if(touchTarget.isEmpty()||!touchTarget.equals(foreground)){
-                            liveAction="다음 글자 대기 · 대상 앱 확인 대기";if(incoming!=null&&incoming.leadingUntil>0){invalidateTransition(incoming,token);beforeTarget=activeTime();}sleep(100,token);targetWaitElapsed+=(execution.adaptive?activeTime():SystemClock.elapsedRealtime())-beforeTarget;
-                            if(!s.waitForever&&targetWaitElapsed>=s.timeout)throw new IllegalStateException("대상 앱 확인 시간이 초과되어 글자 터치를 정지합니다");
-                            continue;
-                        }
-                        targetWaitElapsed=0;
-                    }
-                    long scanRevision=pauseRevision.get();
-                    TextObservation observation=waitText(s,token,touchTarget,execution);Hit hit=observation.hit;ScanFrame confirmed=observation.frame;
-                    if(hit!=null&&s.type.equals("TEXT_TAP")&&!s.immediate){ready(token);confirmed=new ScanFrame(touchTarget);hit=find(s,token,confirmed);}
-                    ready(token);if(scanRevision!=pauseRevision.get())continue;
-                    // 계속 기다리기에서는 재확인 때 사라진 글자도 같은 대상 앱에서 새로 탐색합니다.
-                    if(hit==null&&s.type.equals("TEXT_TAP")&&s.waitForever){liveAction="다음 글자 대기 · 재확인 글자 없음";sleep(100,token);continue;}
-                    if(hit!=null){
-                        ready(token);final Hit foundHit=hit;log("인식 성공 · “"+hit.text+"”");if(s.type.equals("TEXT_CHECK"))onUi(()->{controller.showHit(foundHit.rect,s.text);return true;},token);
-                        if(s.type.equals("TEXT_TAP")){
-                            TextTransition outgoing=prepareTransition(s,execution.next,hit,confirmed,touchTarget,token,scanRevision);
-                            requireRecognitionTarget(touchTarget,token);
-                            gesture(Math.max(0,Math.min(100,hit.rect.exactCenterX()*100.0/initialW+s.offsetX)),Math.max(0,Math.min(100,hit.rect.exactCenterY()*100.0/initialH+s.offsetY)),hit.rect.exactCenterX()*100.0/initialW,hit.rect.exactCenterY()*100.0/initialH,100,token,touchTarget,scanRevision);
-                            if(scanRevision==pauseRevision.get())execution.outgoing=outgoing;
-                        }
-                        if(s.type.equals("TEXT_BRANCH"))return s.found==0?null:s.found-1;
-                        return null;
-                    }
-                    if(confirmed!=null&&!confirmed.observed(s))throw new ConfiguredTextWait("설정한 글자 대기 시간 종료 · 진행창에 가린 영역을 옮겨 확인하세요");
-                    if(s.type.equals("TEXT_BRANCH"))return s.missing==0?null:s.missing-1;
-                    if(attempt<s.retries&&Arrays.asList("BACK_RETRY","RETRY","SCROLL_RETRY").contains(s.failure)){if("BACK_RETRY".equals(s.failure)){log("글자 없음 · 뒤로가기 "+(attempt+1)+"/"+s.retries);global(GLOBAL_ACTION_BACK,token);}else if("SCROLL_RETRY".equals(s.failure)){log("글자 없음 · 스크롤 "+(attempt+1)+"/"+s.retries);gesture(50,ScrollMotion.START_Y,50,ScrollMotion.END_Y,ScrollMotion.DURATION_MS,token);}else log("글자 없음 · 재확인 "+(attempt+1)+"/"+s.retries);sleep(s.retryDelay,token);attempt++;continue;}
-                    if("SKIP".equals(s.failure)){log("글자 없음 · 다음 동작");return null;}
-                    recordError("TEXT_NOT_FOUND","source="+s.source+", match="+s.match+", 영역="+s.left+","+s.top+","+s.right+","+s.bottom+", waitForever="+s.waitForever+", immediate="+s.immediate+", timeout_ms="+s.timeout+", "+recognitionDetail());
-                    throw new IllegalStateException("글자를 찾지 못했습니다: "+s.text);
-                    }catch(StaleCapture|TargetChanged e){invalidateTransition(incoming,token);ready(token);}
-                }
-        }return null;
-    }
-    private void global(int action,long token)throws Exception{if(!onUi(()->performGlobalAction(action),token))throw new IllegalStateException("시스템 동작을 실행하지 못했습니다");}
-    private long jitter(long value,int range,long max){if(range==0)return Math.max(1,value);return Math.max(1,Math.min(max,value+java.util.concurrent.ThreadLocalRandom.current().nextLong(-range,(long)range+1)));}
-    private GestureDescription description(org.json.JSONArray strokes,int width,int height,int jitter)throws Exception{
-        GesturePaths.validate(strokes);long base=0;for(int i=0;i<strokes.length();i++){org.json.JSONObject o=strokes.getJSONObject(i);base=Math.max(base,o.getInt("start")+o.getInt("duration"));}
-        double scale=jitter==0?1:jitter(base,jitter,59000)/(double)base;GestureDescription.Builder builder=new GestureDescription.Builder();
-        for(int i=0;i<strokes.length();i++){org.json.JSONObject o=strokes.getJSONObject(i);org.json.JSONArray points=o.getJSONArray("points");Path p=new Path();for(int k=0;k<points.length();k++){org.json.JSONArray a=points.getJSONArray(k);float x=(float)Math.min(width-1,a.getDouble(0)*width/100),y=(float)Math.min(height-1,a.getDouble(1)*height/100);if(k==0)p.moveTo(x,y);else p.lineTo(x,y);}long start=(long)(o.getInt("start")*scale),duration=Math.max(1,(long)(o.getInt("duration")*scale));builder.addStroke(new GestureDescription.StrokeDescription(p,start,duration));}
-        return builder.build();
-    }
-    private void gesture(double x,double y,double x2,double y2,long duration,long token)throws Exception{
-        gesture(x,y,x2,y2,duration,token,"",0);
-    }
-    private void gesture(double x,double y,double x2,double y2,long duration,long token,String target,long revision)throws Exception{
-        org.json.JSONArray points=new org.json.JSONArray();points.put(GesturePaths.point(x,y));if(x!=x2||y!=y2)points.put(GesturePaths.point(x2,y2));org.json.JSONArray strokes=new org.json.JSONArray();strokes.put(GesturePaths.stroke(points,0,(int)duration));multiGesture(strokes,0,token,target,revision);
-    }
-    private void multiGesture(org.json.JSONArray strokes,int variation,long token)throws Exception{
-        multiGesture(strokes,variation,token,"",0);
-    }
-    private void gestureFrames(long token)throws Exception{
-        CompletableFuture<Boolean> applied=onUi(()->{CompletableFuture<Boolean> frame=new CompletableFuture<>();android.view.Choreographer.getInstance().postFrameCallback(t->android.view.Choreographer.getInstance().postFrameCallback(next->frame.complete(true)));return frame;},token);await(applied,token,2000);
-    }
-    private void settleGestureWindow(long token)throws Exception{
-        CompletableFuture<Boolean> committed=onUi(()->controller.gestureWindowsApplied(),token);await(committed,token,2000);gestureFrames(token);
-    }
-    private void multiGesture(org.json.JSONArray strokes,int variation,long token,String target,long revision)throws Exception{
-        boolean hidden=onUi(()->controller.prepareGesture(strokes,initialW,initialH),token);
-        try{if(hidden)settleGestureWindow(token);else sleep(20,token);ready(token);GestureDescription g=description(strokes,initialW,initialH,variation);CompletableFuture<Boolean> result=new CompletableFuture<>();
-            final long permitWindow=windowRevision.get();
-            if(!target.isEmpty()){
-                if(revision!=pauseRevision.get())throw new StaleCapture();
-                requireRecognitionTarget(target,token);
-                if(revision!=pauseRevision.get())throw new StaleCapture();
-                if(permitWindow!=windowRevision.get())throw new TargetChanged();
-            }
-            // 창 조회는 위 worker에서 끝내고, 실제 전달 직전에는 세대 숫자만 대조합니다.
-            Runnable dispatch=new Runnable(){@Override public void run(){try{if(result.isDone())return;check(token);if(!target.isEmpty()){if(paused||revision!=pauseRevision.get())throw new StaleCapture();if(permitWindow!=windowRevision.get())throw new TargetChanged();}if(paused){ui.postDelayed(this,70);return;}if(!dispatchGesture(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){result.complete(true);}@Override public void onCancelled(GestureDescription d){result.complete(false);}},ui))result.complete(false);}catch(Exception e){result.completeExceptionally(e);}}};ui.post(dispatch);
-            try{if(!await(result,token,65000))throw new IllegalStateException("제스처가 취소되었습니다");if(hidden)settleGestureWindow(token);else gestureFrames(token);}
-            catch(Exception error){for(Throwable cause=error;cause!=null;cause=cause.getCause()){if(cause instanceof TargetChanged)throw (TargetChanged)cause;if(cause instanceof StaleCapture)throw (StaleCapture)cause;}throw error;}
-        }finally{if(hidden)ui.post(()->{if(controller!=null&&(!running||token==generation.get()))controller.finishGesture();});}
-    }
-    static final class Hit {final Rect rect;final String text;Hit(Rect r,String t){rect=new Rect(r);text=t;}}
-    private static final class TextObservation {
-        final Hit hit;final ScanFrame frame;
-        TextObservation(Hit hit,ScanFrame frame){this.hit=hit;this.frame=frame;}
-    }
-    private TextTransition prepareTransition(Step current,Step next,Hit hit,ScanFrame frame,String target,long token,long revision){
-        if(next==null||frame==null||target.isEmpty()||revision!=pauseRevision.get()||token!=generation.get())return null;
-        Hit nextHit=null;boolean known=false;
-        if("OCR".equals(next.source)&&frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}
-        else if("ACCESS".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);known=true;}
-        else if("AUTO".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);if(nextHit!=null)known=true;else if(frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}}
-        // 이미 있던 다른 조건과 아직 평가하지 않은 인식 방식을 새 화면의 증거로 쓰지 않습니다.
-        boolean same=nextHit!=null&&"TEXT_TAP".equals(next.type)&&nextHit.rect.equals(hit.rect);
-        boolean early=known&&nextHit==null&&current.afterJitter==0&&!current.immediate&&current.after>0;
-        return same||early?new TextTransition(next,target,token,revision,early,same):null;
-    }
-    private void invalidateTransition(TextTransition transition,long token)throws Exception{
-        if(transition==null)return;long remaining=Math.max(0,transition.leadingUntil-activeTime());transition.leadingUntil=0;
-        if(transition.gate!=null)transition.gate.interrupt();transition.revision=pauseRevision.get();
-        if(remaining>0)configuredSleep(remaining,token);
-    }
-    private TextObservation waitText(Step s,long token,String target,StepExecution execution)throws Exception{
-        if(!execution.adaptive||!s.canWaitForever())return waitTextLegacy(s,token,target);
-        TextTransition incoming=execution.incoming;long started=activeTime();
-        long leadingUntil=incoming==null?0:incoming.leadingUntil;ExecutionMetrics measured=executionMetrics;
-        if(leadingUntil>activeTime())measured.beginConfigured(activeTime(),leadingUntil);
-        try{
-            while(true){
-                ready(token);long revision=pauseRevision.get();
-                if(incoming!=null&&incoming.revision!=revision){measured.endConfigured(activeTime());invalidateTransition(incoming,token);leadingUntil=0;started=activeTime();}
-                if(s.canWaitForever()||!target.isEmpty()){
-                    String foreground=foregroundPackage(token);if(target.isEmpty()&&!foreground.isEmpty())target=foreground;
-                    if(target.isEmpty()||!target.equals(foreground))throw new TargetChanged();
-                    liveAction=leadingUntil>activeTime()?"다음 글자 조건 대기 · 준비되면 진행":"다음 글자 대기 · 인식되면 바로 진행";
-                }
-                ScanFrame frame=new ScanFrame(target);Hit hit=find(s,token,frame);ready(token);
-                if(revision!=pauseRevision.get())throw new StaleCapture();
-                if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))throw new TargetChanged();
-                if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
-                if(hit!=null)return new TextObservation(hit,frame);
-                long now=activeTime()
```
