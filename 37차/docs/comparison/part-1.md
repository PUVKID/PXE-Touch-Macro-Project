# Source comparison

```diff
--- 36차/source/README.md
+++ 37차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 36차 · 3.6.0 소스
+# PXE 37차 · 3.7.0 소스
 
-반복 표시 왼쪽에 현재 실행 상태를 표시합니다. OCR 영역과 PXE 위젯이 겹치면 먼저 진행창의 빈자리를 찾고, 겹침이 남으면 해당 위젯만 캡처 직전에 잠깐 투명하게 처리합니다. 픽셀을 얻은 뒤 원래 표시를 복원하고 OCR을 수행합니다.
+캡처에 가린 영역은 글자 부재로 판정하지 않습니다. PXE 위젯 아래는 캡처 순간에 읽고, 설정창 등으로 계속 가려지면 실행을 유지하며 새 화면을 기다립니다. Android가 실행 중 제스처를 취소하면 해당 동작을 재전송하지 않고 다음 단계로 진행합니다.
 
-빌드 방법은 [빌드방법.txt](빌드방법.txt)를 참조하세요. Android SDK 35, Java 17, Gradle 8.13을 사용합니다. 서명키는 빌드 환경에서 별도로 공급합니다.
+[빌드 방법](빌드방법.txt)을 참조하세요. Android SDK 35, Java 17, Gradle 8.13을 사용합니다. 서명키는 별도 빌드 환경에서 공급합니다.
--- 36차/source/app/build.gradle
+++ 37차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 36; versionName '3.6.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 37; versionName '3.7.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- /dev/null
+++ 37차/source/app/src/androidTest/java/kr/yunseok/touchmacro/InterruptRecovery37Test.java
@@ -0,0 +1,143 @@
+package kr.yunseok.touchmacro;
+
+import android.content.Context;
+import android.graphics.Color;
+import android.graphics.PixelFormat;
+import android.graphics.Rect;
+import android.os.SystemClock;
+import android.view.Gravity;
+import android.view.View;
+import android.view.WindowManager;
+import android.widget.TextView;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.lang.reflect.Field;
+import java.util.concurrent.atomic.AtomicInteger;
+import static org.junit.Assert.*;
+
+@RunWith(AndroidJUnit4.class)
+public class InterruptRecovery37Test {
+    private final GuidedFlowTest h=new GuidedFlowTest();
+    private final AtomicInteger taps=new AtomicInteger();
+    private TextView coveringWindow;
+    private WindowManager wm;
+    private Field gestureField;
+    private MacroService.GestureSource original;
+
+    @Before public void boot() throws Exception {
+        h.boot();h.fixture();
+        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
+    }
+
+    @After public void close() throws Exception {
+        h.end();
+        h.main(this::uncover);
+        if(gestureField!=null)gestureField.set(h.svc,original);
+    }
+
+    private void cover() {
+        Rect target=h.bounds(h.entry);
+        wm=(WindowManager)h.svc.getSystemService(Context.WINDOW_SERVICE);
+        coveringWindow=new TextView(h.svc);
+        coveringWindow.setBackgroundColor(Color.WHITE);
+        WindowManager.LayoutParams params=new WindowManager.LayoutParams(
+            target.width(),target.height(),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
+            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
+                |WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.OPAQUE);
+        params.gravity=Gravity.TOP|Gravity.LEFT;params.x=target.left;params.y=target.top;
+        wm.addView(coveringWindow,params);
+    }
+
+    private void uncover(){
+        if(coveringWindow!=null){wm.removeViewImmediate(coveringWindow);coveringWindow=null;}
+    }
+
+    private Step tap(){
+        Step step=new Step("TAP");Rect[] bounds=new Rect[1];
+        h.main(()->bounds[0]=h.bounds(h.entry));
+        int[] size=h.svc.size();
+        step.x=bounds[0].exactCenterX()*100.0/size[0];step.y=bounds[0].exactCenterY()*100.0/size[1];
+        step.after=0;
+        return step;
+    }
+
+    private Macro textMacro(boolean adaptive,String word){
+        Macro macro=new Macro();macro.startDelay=0;macro.adaptiveWait=adaptive;
+        Step step=new Step("TEXT_TAP");step.text=word;step.source="OCR";step.timeout=700;
+        step.waitForever=false;step.immediate=true;step.after=0;
+        macro.steps.add(step);return macro;
+    }
+
+    private void checkCoverRecovery(boolean adaptive) throws Exception {
+        Macro macro=textMacro(adaptive,"안내 대상");
+        h.main(this::cover);h.in.waitForIdleSync();
+        h.main(()->h.svc.start(macro));
+        h.waitFor(()->h.svc.progressText().contains("화면 가림 해소 대기"),9000,"가림을 부재로 취급하지 않음");
+        SystemClock.sleep(1200);
+        assertTrue(h.svc.logText(),h.svc.running);
+        assertEquals(0,taps.get());
+        h.main(this::uncover);
+        h.waitFor(()->!h.svc.running,10000,"가림 해소 뒤 새 화면에서 실행");
+        assertEquals(h.svc.logText(),1,taps.get());
+    }
+
+    @Test public void finiteLegacyStepWaitsBeyondTimeoutWhileCovered() throws Exception {
+        checkCoverRecovery(false);
+    }
+
+    @Test public void finiteAdaptiveStepWaitsBeyondTimeoutWhileCovered() throws Exception {
+        checkCoverRecovery(true);
+    }
+
+    @Test public void visibleMissingTextStillObeysConfiguredLimit() throws Exception {
+        Macro macro=textMacro(false,"없는검증문자열");
+        h.main(()->h.svc.start(macro));
+        h.waitFor(()->!h.svc.running,9000,"실제 부재는 원래 대기 제한 적용");
+        assertEquals(0,taps.get());
+        assertTrue(h.svc.logText(),h.svc.logText().contains("글자를 찾지 못했습니다"));
+    }
+
+    @Test public void cancelledGestureSkipsOnlyThatActionAndNextTapStillWorks() throws Exception {
+        gestureField=MacroService.class.getDeclaredField("gestureSource");gestureField.setAccessible(true);
+        original=(MacroService.GestureSource)gestureField.get(h.svc);
+        AtomicInteger dispatched=new AtomicInteger();
+        h.main(()->{
+            try{gestureField.set(h.svc,(MacroService.GestureSource)(gesture,callback,handler)->{
+                if(dispatched.incrementAndGet()==1){handler.post(()->callback.onCancelled(gesture));return true;}
+                return original.send(gesture,callback,handler);
+            });}catch(IllegalAccessException e){throw new AssertionError(e);}
+        });
+        Macro macro=new Macro();macro.startDelay=0;macro.steps.add(tap());macro.steps.add(tap());
+        h.main(()->h.svc.start(macro));
+        h.waitFor(()->!h.svc.running,8000,"취소 이후 다음 실제 동작까지 완료");
+        assertEquals(2,dispatched.get());
+        assertEquals(1,taps.get());
+        assertTrue(h.svc.logText(),h.svc.logText().contains("입력 겹침으로 건너뜀"));
+        assertTrue(h.svc.logText(),h.svc.logText().contains("2번 좌표 터치 완료"));
+    }
+
+    @Test public void realManualTapDuringMacroWaitDoesNotStopIt() throws Exception {
+        Macro macro=new Macro();macro.startDelay=0;
+        Step wait=new Step("WAIT");wait.duration=2200;wait.after=0;
+        macro.steps.add(wait);macro.steps.add(tap());
+        Rect[] bounds={null};
+        h.main(()->{bounds[0]=h.bounds(h.entry);h.svc.start(macro);});
+        h.waitFor(()->h.svc.logText().contains("1/2 대기"),2500,"대기 실행 확인");
+        h.tap(bounds[0].exactCenterX(),bounds[0].exactCenterY());
+        assertEquals("실제 수동 터치",1,taps.get());
+        assertTrue(h.svc.running);
+        h.waitFor(()->!h.svc.running,7000,"수동 터치 뒤 자동 터치");
+        assertEquals("수동 1회와 자동 1회",2,taps.get());
+    }
+
+    @Test public void systemFeedbackInterruptDoesNotStopMacro() throws Exception {
+        Macro macro=new Macro();macro.startDelay=0;Step wait=new Step("WAIT");wait.duration=1200;wait.after=0;
+        macro.steps.add(wait);macro.steps.add(tap());
+        h.main(()->h.svc.start(macro));
+        h.main(()->h.svc.onInterrupt());
+        assertTrue(h.svc.running);
+        h.waitFor(()->!h.svc.running,8000,"피드백 중단 뒤 매크로 완료");
+        assertEquals(1,taps.get());
+    }
+}
--- 36차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 37차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -131,12 +131,26 @@
  void overlayChanged(){overlayRevision++;}
  boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
  boolean avoidCaptureScopes(Step[] scopes){if(hud==null)return false;int[] size=owner.size();Rect[] boxes=new Rect[scopes.length];for(int i=0;i<scopes.length;i++)boxes[i]=OcrInput.region(scopes[i],size[0],size[1]);return hud.avoid(boxes);}
+ boolean hasOtherOverlayIn(Step scope){
+  int[] size=owner.size();
+  Rect area=OcrInput.region(scope,size[0],size[1]);
+  View hudView=hud==null?null:hud.gestureView();
+  for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){
+   if(v==panel||v==hudView||v==highlight||markers.contains(v)||!isAccessibilityOverlay(v))continue;
+   Rect bounds=captureBounds(v);
+   if(bounds!=null&&Rect.intersects(area,bounds))return true;
+  }
+  return false;
+ }
+ private boolean isAccessibilityOverlay(View v){
+  return v.getLayoutParams() instanceof WindowManager.LayoutParams
+      &&((WindowManager.LayoutParams)v.getLayoutParams()).type==WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
+ }
  OverlaySnapshot captureMask(){
   int[] size=owner.size();
   ArrayList<Rect> boxes=new ArrayList<>();
   for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){
-   if(!(v.getLayoutParams() instanceof WindowManager.LayoutParams)
-       ||((WindowManager.LayoutParams)v.getLayoutParams()).type!=WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)continue;
+   if(!isAccessibilityOverlay(v))continue;
    Rect bounds=captureBounds(v);if(bounds!=null)boxes.add(bounds);
   }
   return new OverlaySnapshot(size[0],size[1],boxes,overlayRevision,owner.windowEpoch(),owner.windowEventDetail());
--- 36차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 37차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -77,7 +77,9 @@
         if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED){if((event.getWindowChanges()&AccessibilityEvent.WINDOWS_CHANGE_REMOVED)!=0)windowPackages.remove(id,time);return;}
         if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED){CharSequence name=event.getPackageName();if(name!=null)windowPackages.observe(id,name.toString(),time);}
     }
-    @Override public void onInterrupt(){stop();}
+    @Override public void onInterrupt(){
+        // This callback stops accessibility feedback. Connection loss is handled by onUnbind/onDestroy.
+    }
     @Override public void onConfigurationChanged(android.content.res.Configuration cfg){super.onConfigurationChanged(cfg);if(running){stop();log("화면 방향 변경 · 정지");}if(controller!=null){controller.cancelRegion();if(controller.recording)controller.endRecording();controller.refresh();}}
     @Override public synchronized void onDestroy(){
         destroyed=true;releaseConnection("");if(recognizer!=null)recognizer.close();worker.shutdownNow();screenReader.close();windowReader.close();super.onDestroy();
@@ -286,9 +288,9 @@
         finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;paused=false;clearNotification();ui.post(()->{if(controller!=null)controller.update();});}}}
     }
     private void runSequence(Macro m,long token)throws Exception{
-        runSequence(m,token,"");
-    }
-    private void runSequence(Macro m,long token,String entryTarget)throws Exception{
+        runSequence(m,token,"","");
+    }
+    private void runSequence(Macro m,long token,String entryTarget,String watchTarget)throws Exception{
             for(int round=1;m.rounds==0||round<=m.rounds;round++){
                 ready(token);hudRound=round;hudTotal=m.rounds;
                 if(!watching)cycleStartedAt=SystemClock.elapsedRealtime();
@@ -301,7 +303,16 @@
                         execution.entryTarget=entryTarget;
                         entryTarget="";
                         pending=null;
-                        recognitionStage(s.textAction()?"실행 동작 "+(index+1):"");ExecutionMetrics measured=executionMetrics;measured.beginStep(activeTime());try{jump=execute(s,token,execution);}finally{measured.endStep(activeTime());}recognitionStage("");lastAction=(index+1)+"번 "+s.name()+" 완료"+(s.repeat>1?" ("+(r+1)+"/"+s.repeat+")":"");log(lastAction);
+                        recognitionStage(s.textAction()?"실행 동작 "+(index+1):"");ExecutionMetrics measured=executionMetrics;measured.beginStep(activeTime());boolean interrupted=false;
+                        try{jump=execute(s,token,execution);}
+                        catch(GestureInterrupted cancelled){
+                            interrupted=true;sleep(150,token);
+                            if(!watchTarget.isEmpty())requireRecognitionTarget(watchTarget,token);
+                        }
+                        finally{measured.endStep(activeTime());}
+                        recognitionStage("");
+                        lastAction=(index+1)+"번 "+s.name()+(interrupted?" · 입력 겹침으로 건너뜀":" 완료")+(s.repeat>1?" ("+(r+1)+"/"+s.repeat+")":"");
+                        log(lastAction);
                         String next=jump!=null?(jump+1)+"번으로 이동":r+1<s.repeat?"같은 동작 반복":index+1<m.steps.size()?(index+2)+"번 "+m.steps.get(index+1).name():m.rounds==0||round<m.rounds?"다음 전체 반복":watching?"뒤로가기 준비":"매크로 완료";
                         liveAction="완료 → "+next;pending=execution.outgoing;
                         if(s.canWaitForever()&&s.immediate)ready(token);
@@ -357,7 +368,14 @@
                 if(foreground.isEmpty()||!p.targetPackage.equals(foreground)){for(WatchGate gate:gates)gate.interruptAbsence();watchPhase=foreground.isEmpty()?"대상 앱 확인 대기 · 대상 앱을 한 번 터치하세요":"대상 앱 대기";sleep(500,token);continue;}
                 if(SystemClock.elapsedRealtime()>=watchNextRefresh){
                     long refreshAt=SystemClock.elapsedRealtime();watchPhase="새로고침";log("탐지 · "+(p.direction.equals("PULL_DOWN")?"아래로 당겨 새로고침":"목록 아래로 스크롤"));
-                    gesture(50,p.swipeStartY(),50,p.swipeEndY(),ScrollMotion.DURATION_MS,token);lastAction="목록 새로고침 완료";watchPhase="새로고침 완료 · 화면 대기";sleep(p.settleMs,token);
+                    try{gesture(50,p.swipeStartY(),50,p.swipeEndY(),ScrollMotion.DURATION_MS,token);}
+                    catch(GestureInterrupted cancelled){
+                        watchPhase="입력 겹침 · 목록 다시 확인";
+                        watchNextRefresh=SystemClock.elapsedRealtime()+p.intervalSeconds*1000L;
+                        // An interrupted refresh does not release a run that was waiting for a refresh.
+                        sleep(150,token);continue;
+                    }
+                    lastAction="목록 새로고침 완료";watchPhase="새로고침 완료 · 화면 대기";sleep(p.settleMs,token);
                     watchNextRefresh=refreshAt+p.intervalSeconds*1000L;armed=true;
                 }
                 if(armed){
@@ -404,7 +422,7 @@
                                 WatchStore.blocked(this,areaConfigs[selected],true);
                                 gates[selected].reserve();
                             }
-                            configuredSleep(m.startDelay,token);runSequence(m,token,entryTarget);
+                            configuredSleep(m.startDelay,token);runSequence(m,token,entryTarget,p.targetPackage);
                             lastAction="매크로 "+p.repetitions+"회 완료";liveAction="전체 반복 완료 → 뒤로가기 대기";sleep(p.beforeBackMs,token);
                             ready(token);deadline=overall;watchPhase="뒤로가기";log("매크로 완료 · 탐지 화면으로 뒤로가기");
                             for(int i=0;i<p.backCount;i++){global(GLOBAL_ACTION_BACK,token);lastAction="뒤로가기 "+(i+1)+"/"+p.backCount+"회 완료";watchPhase="뒤로가기 완료 · 목록 대기";sleep(p.returnMs,token);}
@@ -413,7 +431,7 @@
                             watchPhase=waitRefresh?"완료 후 쉬는 중":"글자 찾는 중";log("탐지 "+watchCompleted+"회 완료 · 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0)+" · "+(waitRefresh?"다음 새로고침 대기":"바로 다시 탐지"));
                         }
                     }
-                    }catch(StaleCapture|TargetChanged e){deadline=overall;cycleStartedAt=0;currentPriority=0;watchPhase="글자 찾는 중";liveAction="대상 화면 다시 확인";for(WatchGate gate:gates)gate.interruptAbsence();continue;}
+                    }catch(StaleCapture|TargetChanged|GestureInterrupted e){deadline=overall;cycleStartedAt=0;currentPriority=0;watchPhase="글자 찾는 중";liveAction="대상 화면 다시 확인";for(WatchGate gate:gates)gate.interruptAbsence();if(e instanceof GestureInterrupted)sleep(150,token);continue;}
                 }
                 long remaining=Math.max(1,watchNextRefresh-SystemClock.elapsedRealtime());
                 sleep(Math.min(armed?100:2000,remaining),token);
@@ -460,7 +478,13 @@
                     }
                     long scanRevision=pauseRevision.get();
                     TextObservation observation=waitText(s,token,touchTarget,execution);Hit hit=observation.hit;ScanFrame confirmed=observation.frame;
-                    if(hit!=null&&s.type.equals("TEXT_TAP")&&!s.immediate&&execution.entryTarget.isEmpty()){ready(token);confirmed=new ScanFrame(touchTarget);hit=find(s,token,confirmed);}
+                    if(hit!=null&&s.type.equals("TEXT_TAP")&&!s.immediate&&execution.entryTarget.isEmpty()){
+                        do{
+                            ready(token);confirmed=new ScanFrame(touchTarget);hit=find(s,token,confirmed);
+                            if(hit!=null||confirmed.observed(s))break;
+                            awaitOverlayClear(s,token);
+                        }while(scanRevision==pauseRevision.get());
+                    }
                     ready(token);if(scanRevision!=pauseRevision.get())continue;
                     // 계속 기다리기에서는 재확인 때 사라진 글자도 같은 대상 앱에서 새로 탐색합니다.
                     if(hit==null&&s.type.equals("TEXT_TAP")&&s.waitForever){liveAction="다음 글자 대기 · 재확인 글자 없음";sleep(100,token);continue;}
@@ -475,7 +499,7 @@
                         if(s.type.equals("TEXT_BRANCH"))return s.found==0?null:s.found-1;
                         return null;
                     }
-                    if(confirmed!=null&&!confirmed.observed(s))throw new ConfiguredTextWait("설정한 글자 대기 시간 종료 · 진행창에 가린 영역을 옮겨 확인하세요");
+
                     if(s.type.equals("TEXT_BRANCH"))return s.missing==0?null:s.missing-1;
                     if(attempt<s.retries&&Arrays.asList("BACK_RETRY","RETRY","SCROLL_RETRY").contains(s.failure)){if("BACK_RETRY".equals(s.failure)){log("글자 없음 · 뒤로가기 "+(attempt+1)+"/"+s.retries);global(GLOBAL_ACTION_BACK,token);}else if("SCROLL_RETRY".equals(s.failure)){log("글자 없음 · 스크롤 "+(attempt+1)+"/"+s.retries);gesture(50,ScrollMotion.START_Y,50,ScrollMotion.END_Y,ScrollMotion.DURATION_MS,token);}else log("글자 없음 · 재확인 "+(attempt+1)+"/"+s.retries);sleep(s.retryDelay,token);attempt++;continue;}
                     if("SKIP".equals(s.failure)){log("글자 없음 · 다음 동작");return null;}
@@ -508,6 +532,11 @@
     private void settleGestureWindow(long token)throws Exception{
         CompletableFuture<Boolean> committed=onUi(()->controller.gestureWindowsApplied(),token);await(committed,token,2000);gestureFrames(token);
     }
+    interface GestureSource {
+        boolean send(GestureDescription gesture,GestureResultCallback callback,Handler handler);
+    }
+    private GestureSource gestureSource=this::dispatchGesture;
+    private static final class GestureInterrupted extends IllegalStateException {}
     private void multiGesture(org.json.JSONArray strokes,int variation,long token,String target,long revision)throws Exception{
         boolean hidden=onUi(()->controller.prepareGesture(strokes,initialW,initialH),token);
         try{if(hidden)settleGestureWindow(token);else sleep(20,token);ready(token);GestureDescription g=description(strokes,initialW,initialH,variation);CompletableFuture<Boolean> result=new CompletableFuture<>();
@@ -519,8 +548,8 @@
                 if(permitWindow!=windowRevision.get())throw new TargetChanged();
             }
             // 창 조회는 위 worker에서 끝내고, 실제 전달 직전에는 세대 숫자만 대조합니다.
-            Runnable dispatch=new Runnable(){@Override public void run(){try{if(result.isDone())return;check(token);if(!target.isEmpty()){if(paused||revision!=pauseRevision.get())throw new StaleCapture();if(permitWindow!=windowRevision.get())throw new TargetChanged();}if(paused){ui.postDelayed(this,70);return;}if(!dispatchGesture(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){result.complete(true);}@Override public void onCancelled(GestureDescription d){result.complete(false);}},ui))result.complete(false);}catch(Exception e){result.completeExceptionally(e);}}};ui.post(dispatch);
-            try{if(!await(result,token,65000))throw new IllegalStateException("제스처가 취소되었습니다");if(hidden)settleGestureWindow(token);else gestureFrames(token);}
+            Runnable dispatch=new Runnable(){@Override public void run(){try{if(result.isDone())return;check(token);if(!target.isEmpty()){if(paused||revision!=pauseRevision.get())throw new StaleCapture();if(permitWindow!=windowRevision.get())throw new TargetChanged();}if(paused){ui.postDelayed(this,70);return;}if(!gestureSource.send(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){result.complete(true);}@Override public void onCancelled(GestureDescription d){result.complete(false);}},ui))result.completeExceptionally(new IllegalStateException("Android가 터치 요청을 거부했습니다"));}catch(Exception e){result.completeExceptionally(e);}}};ui.post(dispatch);
+            try{if(!await(result,token,65000))throw new GestureInterrupted();if(hidden)settleGestureWindow(token);else gestureFrames(token);}
             catch(Exception error){for(Throwable cause=error;cause!=null;cause=cause.getCause()){if(cause instanceof TargetChanged)throw (TargetChanged)cause;if(cause instanceof StaleCapture)throw (StaleCapture)cause;}throw error;}
         }finally{if(hidden)ui.post(()->{if(controller!=null&&(!running||token==generation.get()))controller.finishGesture();});}
     }
@@ -559,17 +588,28 @@
                     if(target.isEmpty()||!target.equals(foreground))throw new TargetChanged();
                     liveAction=leadingUntil>activeTime()?"다음 글자 조건 대기 · 준비되면 진행":"다음 글자 대기 · 인식되면 바로 진행";
                 }
+                long scanStarted=activeTime();
                 ScanFrame frame=new ScanFrame(target);Hit hit=find(s,token,frame);ready(token);
                 if(revision!=pauseRevision.get())throw new StaleCapture();
                 if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))throw new TargetChanged();
                 if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
                 if(hit!=null)return new TextObservation(hit,frame);
+                if(!frame.observed(s)){
+                    awaitOverlayClear(s,token);
+                    long blocked=activeTime()-Math.max(scanStarted,leadingUntil);
+                    if(blocked>0)started=Math.max(started,leadingUntil)+blocked;
+                    continue;
+                }
                 long now=activeTime(),elapsed=AdaptiveWaitPolicy.timeoutElapsed(started,leadingUntil,now);
                 if(!s.waitForever&&now>=leadingUntil&&elapsed>=s.timeout)return new TextObservation(null,frame);
                 long remaining=now<leadingUntil?leadingUntil-now:s.waitForever?100:s.timeout-elapsed;
                 sleep(Math.min(100,Math.max(1,remaining)),token);
             }
         }finally{measured.endConfigured(activeTime());}
+    }
+    private void awaitOverlayClear(Step scope,long token)throws Exception{
+        liveAction="화면 가림 해소 대기 · 열려 있는 창을 닫으면 계속";
+        do{sleep(150,token);}while(onUi(()->controller.hasOtherOverlayIn(scope),token));
     }
     private TextObservation waitTextLegacy(Step s,long token,String target,boolean fastEntry)throws Exception{
         long elapsed=0;
@@ -586,6 +626,7 @@
             if(revision!=pauseRevision.get())throw new StaleCapture();
             if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))continue;
             if(h!=null)return new TextObservation(h,frame);
+            if(!frame.observed(s)){awaitOverlayClear(s,token);continue;}
             elapsed+=SystemClock.elapsedRealtime()-before;if(!s.waitForever&&elapsed>=s.timeout)return new TextObservation(null,frame);
             long delay=s.waitForever?100:Math.min(s.immediate||fastEntry?100:600,s.timeout-elapsed);sleep(delay,token);elapsed+=delay;
         }while(true);
--- 36차/source/tools/project_paths.py
+++ 37차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""36차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""37차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '36차':
+if _source.parent.name == '37차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build36' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build37' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('36차 기준 소스 또는 실제 build36 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '36차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build36/source')))
-DELIVERY = PROJECT / '36차'
+    raise RuntimeError('37차 기준 소스 또는 실제 build37 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '37차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build37/source')))
+DELIVERY = PROJECT / '37차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
