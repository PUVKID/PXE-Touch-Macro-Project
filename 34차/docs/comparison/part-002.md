# 33차 → 34차 · 2

```diff
ll||params==null||!visible?null:new RectF(params.x,params.y,params.x+Math.max(panel.getWidth(),params.width),params.y+Math.max(panel.getHeight(),params.height));RectF hudBox=hud==null?null:hud.touchBounds();boolean hidePanel=false,hideHud=hudBox==null||hudBox.width()<=0||hudBox.height()<=0;
   try{for(int i=0;i<strokes.length();i++){JSONArray points=strokes.getJSONObject(i).getJSONArray("points");float minX=width,minY=height,maxX=0,maxY=0;for(int k=0;k<points.length();k++){JSONArray p=points.getJSONArray(k);float x=(float)p.getDouble(0)*width/100,y=(float)p.getDouble(1)*height/100;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);}RectF bounds=new RectF(minX-dp(5),minY-dp(5),maxX+dp(5),maxY+dp(5));hidePanel|=panelBox!=null&&RectF.intersects(panelBox,bounds);hideHud|=hudBox!=null&&RectF.intersects(hudBox,bounds);}}catch(Exception ignored){hidePanel=true;hideHud=true;}
@@ -91,10 +92,15 @@
   ArrayList<java.util.concurrent.CompletableFuture<Boolean>> frames=new ArrayList<>();for(View view:new View[]{gesturePassThrough?panel:null,!hudGesturePassThrough||hud==null?null:hud.gestureView()}){if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()||!view.isHardwareAccelerated())continue;java.util.concurrent.CompletableFuture<Boolean> done=new java.util.concurrent.CompletableFuture<>();frames.add(done);view.getViewTreeObserver().registerFrameCommitCallback(()->done.complete(true));view.postInvalidateOnAnimation();}
   return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
  }
- public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(on&&gesturePassThrough?0f:Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on&&!captureMode);}}
- public void setCaptureMode(boolean on){captureMode=on;setVisible(visible);}
+ public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
+ public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
+ private long overlayRevision=0;
+ void overlayChanged(){overlayRevision++;}
+ boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
+ boolean avoidCaptureScopes(Step[] scopes){if(hud==null)return false;int[] size=owner.size();Rect[] boxes=new Rect[scopes.length];for(int i=0;i<scopes.length;i++)boxes[i]=OcrInput.region(scopes[i],size[0],size[1]);return hud.avoid(boxes);}
+ OverlaySnapshot captureMask(){int[] size=owner.size();ArrayList<Rect> boxes=new ArrayList<>();for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){if(!(v.getLayoutParams() instanceof WindowManager.LayoutParams)||((WindowManager.LayoutParams)v.getLayoutParams()).type!=WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY||v.getVisibility()!=View.VISIBLE||!v.isAttachedToWindow()||v.getAlpha()<=0||v.getWidth()==0||v.getHeight()==0)continue;int[] at=new int[2];v.getLocationOnScreen(at);int pad=dp(8);boxes.add(new Rect(at[0]-pad,at[1]-pad,at[0]+v.getWidth()+pad,at[1]+v.getHeight()+pad));}return new OverlaySnapshot(size[0],size[1],boxes,overlayRevision,owner.windowEpoch(),owner.windowEventDetail());}
  public boolean shown(){return panel!=null;}
- private void removePanel(){if(panel!=null){try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
+ private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
  public void close(){gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
  // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
  void dispose(){disposed=true;close();}
--- 33차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -33,12 +33,13 @@
     private final AtomicReference<RecognitionRequest> pendingRecognition=new AtomicReference<>();
     private volatile String capturePhase="";
     private volatile String windowPhase="";
+    private final ThreadLocal<OverlaySnapshot> captureOverlay=new ThreadLocal<>();
     private final ThreadLocal<Long> windowWaitLimit=ThreadLocal.withInitial(()->0L);
     private volatile String recognitionPhase="";
     private volatile String recognitionStage="",requestedSource="",actualSource="",recognitionNote="";
     interface ScreenshotSource {void take(java.util.concurrent.Executor executor,TakeScreenshotCallback callback);}
     private ScreenshotSource screenshotSource=(executor,callback)->takeScreenshot(Display.DEFAULT_DISPLAY,executor,callback);
-    private final AtomicLong generation=new AtomicLong();private final AtomicLong pauseRevision=new AtomicLong();private final AtomicLong windowRevision=new AtomicLong();
+    private final AtomicLong generation=new AtomicLong();private final AtomicLong pauseRevision=new AtomicLong();private final AtomicLong windowRevision=new AtomicLong();private volatile String lastCaptureWindowEvent="";
     public volatile boolean running=false, paused=false, watching=false; public volatile int watchCompleted=0; public volatile String watchPhase=""; private volatile long watchNextRefresh=0;
     public volatile String status="준비";
     private WindowManager wm;private FloatingController controller;
@@ -52,7 +53,7 @@
     private volatile long pauseStartedAt=0,pausedTotalMs=0;
     private volatile ExecutionMetrics executionMetrics=new ExecutionMetrics();
     private final ArrayDeque<String> logs=new ArrayDeque<>();
-    private volatile TextRecognizer recognizer;
+    private volatile TextRecognizer recognizer;private volatile OcrInput lastOcrInput;
     private int initialW,initialH;private long deadline;
     private volatile boolean destroyed=false,connected=false;private boolean logUpdateQueued=false;
     private ErrorJournal errorJournal;
@@ -70,6 +71,7 @@
     @Override public void onAccessibilityEvent(AccessibilityEvent event){
         if(event==null)return;
         int type=event.getEventType(),id=event.getWindowId();long time=event.getEventTime();
+        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){lastCaptureWindowEvent="type="+type+", changes="+event.getWindowChanges()+", content="+event.getContentChangeTypes()+", id="+id+", event="+time+", receive="+SystemClock.uptimeMillis()+", package="+event.getPackageName();}
         // 창 전환 뒤 대기열에 남은 글자 터치 허가를 메인 스레드에서 기다림 없이 폐기합니다.
         if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)windowRevision.incrementAndGet();
         if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED){if((event.getWindowChanges()&AccessibilityEvent.WINDOWS_CHANGE_REMOVED)!=0)windowPackages.remove(id,time);return;}
@@ -101,7 +103,7 @@
     private String errorKind(Exception error){
         for(Throwable cause=error;cause!=null;cause=cause.getCause()){
             if(cause instanceof CaptureFailure)return "OCR_CAPTURE_ERROR_"+((CaptureFailure)cause).error;
-            if(cause instanceof ScreenReadFailure)return "SCREEN_INFORMATION_TIMEOUT";
+            if(cause instanceof ScreenReadFailure)return ((ScreenReadFailure)cause).recoverable?"SCREEN_INFORMATION_TIMEOUT":"SCREEN_INFORMATION_ERROR";
         }
         String message=error.getMessage()==null?"":error.getMessage();
         if(message.contains("OCR 인식 응답"))return "OCR_RECOGNITION_TIMEOUT";
@@ -147,7 +149,7 @@
     public boolean hasRunStats(){return startedAt>0;}
     private void checkWindowDeadline(long started){
         long limit=windowWaitLimit.get();
-        if(limit>0&&activeTime()-started>=limit)throw new IllegalStateException("설정한 글자 대기 시간 안에 대상 앱 창 응답을 받지 못했습니다");
+        if(limit>0&&activeTime()-started>=limit)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 대상 앱 확인 불가");
     }
     private synchronized long activeTime(){long now=SystemClock.elapsedRealtime();return now-pausedTotalMs-(paused&&pauseStartedAt>0?Math.max(0,now-pauseStartedAt):0);}
     private synchronized boolean resetStats(long token){
@@ -225,6 +227,8 @@
         if(replaceWatch)restartWatch(next);else if(replacement!=null)restartWord(replacement);
         else if(controller!=null)controller.update();
     }
+    long windowEpoch(){return windowRevision.get();}
+    String windowEventDetail(){return lastCaptureWindowEvent;}
     long runRevision(){return generation.get();}
     public synchronized void stop(){generation.incrementAndGet();if(running)finishStats();running=false;paused=false;watching=false;watchPhase="";clearNotification();log("정지");}
     private void check(long token)throws Exception {
@@ -240,30 +244,36 @@
     }
     private void configuredSleep(long ms,long token)throws Exception{ExecutionMetrics measured=executionMetrics;measured.beginConfigured(activeTime(),0);try{sleep(ms,token);}finally{measured.endConfigured(activeTime());}}
     private <T> T await(CompletableFuture<T> f,long token,long max)throws Exception{
-        return await(f,token,max,"화면 응답 시간이 초과되었습니다");
+        return awaitResponse(f,token,max);
     }
     private <T> T await(CompletableFuture<T> f,long token,long max,String timeoutMessage)throws Exception{
         long activeElapsed=0,last=SystemClock.elapsedRealtime();
-        while(true){check(token);long now=SystemClock.elapsedRealtime();if(!paused)activeElapsed+=now-last;last=now;try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException e){if(activeElapsed>max){IllegalStateException timeout=new IllegalStateException(timeoutMessage);f.completeExceptionally(timeout);throw timeout;}}catch(ExecutionException e){Throwable cause=e.getCause();throw new IllegalStateException(cause.getMessage(),cause);}}
+        while(true){check(token);long now=SystemClock.elapsedRealtime();if(!paused)activeElapsed+=now-last;last=now;try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException e){if(activeElapsed>max){ResponseTimeout timeout=new ResponseTimeout(timeoutMessage);f.completeExceptionally(timeout);throw timeout;}}catch(ExecutionException e){Throwable cause=e.getCause();throw new IllegalStateException(cause.getMessage(),cause);}}
+    }
+    private static final class ConfiguredTextWait extends IllegalStateException {ConfiguredTextWait(String message){super(message);}}
+    private static final class ResponseTimeout extends IllegalStateException {ResponseTimeout(String message){super(message);}}
+    private static final class ScreenQueryDelay extends IllegalStateException {ScreenQueryDelay(){super("화면 정보 응답 지연");}ScreenQueryDelay(String message){super(message);}}
+    private <T> T awaitResponse(CompletableFuture<T> f,long token,long warning)throws Exception{
+        long started=activeTime();boolean reported=false;try{while(true){ready(token);long limit=windowWaitLimit.get();if(limit>0&&activeTime()-started>=limit)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 화면 처리 확인 불가");try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException waiting){if(!reported&&activeTime()-started>=warning){recordError("UI_RESPONSE_DELAY");log("화면 처리 응답 대기 · 중복 터치 없이 대기 · 정지 가능");reported=true;}}catch(ExecutionException failed){Throwable cause=failed.getCause();if(cause instanceof CancellationException)throw (CancellationException)cause;throw new IllegalStateException(cause.getMessage(),cause);}}}finally{f.cancel(false);}
     }
     private <T> T onUi(Callable<T> action,long token)throws Exception{
-        ready(token);CompletableFuture<T> f=new CompletableFuture<>();Runnable task=new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}f.complete(action.call());}catch(Exception e){f.completeExceptionally(e);}}};ui.post(task);return await(f,token,5000);
-    }
-    private <T> T readScreen(Callable<T> action,long token)throws Exception{
+        ready(token);CompletableFuture<T> f=new CompletableFuture<>();Runnable task=new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}f.complete(action.call());}catch(Exception e){f.completeExceptionally(e);}}};ui.post(task);return awaitResponse(f,token,5000);
+    }
+    private <T> T readScreen(Callable<T> action,long token,long budget)throws Exception{
         ready(token);queryStartedAt=SystemClock.elapsedRealtime();
         CompletableFuture<T> result=null;
         try{
             // 글자 교체 직후 이전 세대의 플랫폼 조회가 끝날 때까지 기다리고 새 조회를 쌓지 않습니다.
             long started=activeTime();
-            while(screenReader.busy()){ready(token);if(activeTime()-started>=3500)throw new IllegalStateException("이전 화면 정보 응답이 아직 끝나지 않았습니다");sleep(70,token);}
+            while(screenReader.busy()){ready(token);if(activeTime()-started>=budget)throw new ScreenQueryDelay();sleep(70,token);}
             result=screenReader.submit(()->{check(token);return action.call();});
-            return await(result,token,3500);
+            return await(result,token,Math.max(1,budget-(activeTime()-started)),"화면 정보 조회 응답 지연");
         }
         catch(CancellationException e){throw e;}
-        catch(Exception e){throw new ScreenReadFailure("화면 정보 응답 지연 · 화면 정보 모드를 완료하지 못했습니다 ("+e.getMessage()+")",e);}
+        catch(Exception e){throw new ScreenReadFailure("화면 정보 읽기 실패 ("+e.getMessage()+")",e);}
         finally{if(result!=null)result.cancel(false);queryStartedAt=0;}
     }
-    private static final class ScreenReadFailure extends IllegalStateException {ScreenReadFailure(String message,Throwable cause){super(message,cause);}}
+    private static final class ScreenReadFailure extends IllegalStateException {final boolean recoverable;ScreenReadFailure(String message,Throwable cause){super(message,cause);boolean delayed=false;for(Throwable c=cause;c!=null;c=c.getCause())if(c instanceof ResponseTimeout||c instanceof ScreenQueryDelay)delayed=true;recoverable=delayed;}}
     @SuppressWarnings("deprecation") private void run(Macro m,long token){
         PowerManager.WakeLock lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(Ui.prefs(this).getBoolean("keep_screen",true)?PowerManager.SCREEN_DIM_WAKE_LOCK:PowerManager.PARTIAL_WAKE_LOCK,"PXE:run");
         try{
@@ -346,13 +356,13 @@
                 }
                 if(armed){
                     try{
-                    watchPhase="글자 찾는 중";Step[] scopes=new Step[areaConfigs.length];for(int i=0;i<scopes.length;i++)scopes[i]=areaConfigs[i].rule;ScanFrame frame=new ScanFrame(p.targetPackage,OcrInput.union(scopes),true);
+                    watchPhase="글자 찾는 중";Step[] scopes=new Step[p.areaCount()];for(int i=0;i<scopes.length;i++)scopes[i]=areaConfigs[i*wordsPerArea].rule;ScanFrame frame=new ScanFrame(p.targetPackage,OcrInput.union(scopes),true);frame.regions=scopes;
                     long scanRevision=pauseRevision.get();Hit hit=null;int selected=-1;boolean anyBlocked=false;
                     for(int area=0;area<gates.length;area++){
                         watchPhase=(area/wordsPerArea+1)+"순위 확인";recognitionStage("목록 탐지 "+(area/wordsPerArea+1)+"순위");Hit candidate=find(areaConfigs[area].rule,token,frame);ready(token);
                         lastAction=(area/wordsPerArea+1)+"순위 · "+(candidate==null?"글자 없음":"글자 발견");
                         if(scanRevision!=pauseRevision.get())break;
-                        WatchGate gate=gates[area];boolean wasBlocked=gate.blocked();
+                        if(frame.interrupted){for(WatchGate interrupted:gates)interrupted.interruptAbsence();frame.interrupted=false;}WatchGate gate=gates[area];if(candidate==null&&!frame.observed(areaConfigs[area].rule)){gate.interruptAbsence();anyBlocked|=gate.blocked();lastAction="위젯에 가린 부분 · 미관측";continue;}boolean wasBlocked=gate.blocked();
                         boolean allowed=!p.preventDuplicate||gate.observe(candidate!=null,SystemClock.elapsedRealtime(),p.rearmMs);
                         if(p.preventDuplicate&&wasBlocked&&!gate.blocked()){WatchStore.blocked(this,areaConfigs[area],false);log((area/wordsPerArea+1)+"순위 글자 사라짐 확인 · 다시 나타나면 실행");}
                         anyBlocked|=gate.blocked();if(allowed&&candidate!=null){hit=candidate;selected=area;break;}
@@ -439,6 +449,7 @@
                         if(s.type.equals("TEXT_BRANCH"))return s.found==0?null:s.found-1;
                         return null;
                     }
+                    if(confirmed!=null&&!confirmed.observed(s))throw new ConfiguredTextWait("설정한 글자 대기 시간 종료 · 진행창에 가린 영역을 옮겨 확인하세요");
                     if(s.type.equals("TEXT_BRANCH"))return s.missing==0?null:s.missing-1;
                     if(attempt<s.retries&&Arrays.asList("BACK_RETRY","RETRY","SCROLL_RETRY").contains(s.failure)){if("BACK_RETRY".equals(s.failure)){log("글자 없음 · 뒤로가기 "+(attempt+1)+"/"+s.retries);global(GLOBAL_ACTION_BACK,token);}else if("SCROLL_RETRY".equals(s.failure)){log("글자 없음 · 스크롤 "+(attempt+1)+"/"+s.retries);gesture(50,ScrollMotion.START_Y,50,ScrollMotion.END_Y,ScrollMotion.DURATION_MS,token);}else log("글자 없음 · 재확인 "+(attempt+1)+"/"+s.retries);sleep(s.retryDelay,token);attempt++;continue;}
                     if("SKIP".equals(s.failure)){log("글자 없음 · 다음 동작");return null;}
@@ -495,9 +506,9 @@
     private TextTransition prepareTransition(Step current,Step next,Hit hit,ScanFrame frame,String target,long token,long revision){
         if(next==null||frame==null||target.isEmpty()||revision!=pauseRevision.get()||token!=generation.get())return null;
         Hit nextHit=null;boolean known=false;
-        if("OCR".equals(next.source)&&frame.text!=null&&frame.covers(next)){nextHit=ocrHit(next,frame.text,frame.geometry,frame.input);known=frame.input==null||frame.input.fullScreen();}
+        if("OCR".equals(next.source)&&frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}
         else if("ACCESS".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);known=true;}
-        else if("AUTO".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);if(nextHit!=null)known=true;else if(frame.text!=null&&frame.covers(next)){nextHit=ocrHit(next,frame.text,frame.geometry,frame.input);known=frame.input==null||frame.input.fullScreen();}}
+        else if("AUTO".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);if(nextHit!=null)known=true;else if(frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}}
         // 이미 있던 다른 조건과 아직 평가하지 않은 인식 방식을 새 화면의 증거로 쓰지 않습니다.
         boolean same=nextHit!=null&&"TEXT_TAP".equals(next.type)&&nextHit.rect.equals(hit.rect);
         boolean early=known&&nextHit==null&&current.afterJitter==0&&!current.immediate&&current.after>0;
@@ -525,7 +536,7 @@
                 ScanFrame frame=new ScanFrame(target);Hit hit=find(s,token,frame);ready(token);
                 if(revision!=pauseRevision.get())throw new StaleCapture();
                 if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))throw new TargetChanged();
-                if(incoming!=null&&incoming.gate!=null&&!incoming.gate.observe(hit!=null))hit=null;
+                if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
                 if(hit!=null)return new TextObservation(hit,frame);
                 long now=activeTime(),elapsed=AdaptiveWaitPolicy.timeoutElapsed(started,leadingUntil,now);
                 if(!s.waitForever&&now>=leadingUntil&&elapsed>=s.timeout)return new TextObservation(null,frame);
@@ -554,25 +565,26 @@
         }while(true);
     }
     private static final class ScanFrame {
-        final String targetPackage;final Step scope;final boolean continuous;com.google.mlkit.vision.text.Text text;OcrWordGeometry geometry;OcrInput input;ArrayList<Hit> accessible;
+        final String targetPackage;final Step scope;final boolean continuous;Step[] regions;boolean interrupted;OverlaySnapshot overlay;OcrSearchIndex index;com.google.mlkit.vision.text.Text text;OcrWordGeometry geometry;OcrInput input;ArrayList<Hit> accessible;
         ScanFrame(){this("");}ScanFrame(String targetPackage){this(targetPackage,null);}ScanFrame(String targetPackage,Step scope){this(targetPackage,scope,false);}ScanFrame(String targetPackage,Step scope,boolean continuous){this.targetPackage=targetPackage;this.scope=scope;this.continuous=continuous;}
         boolean covers(Step s){return input==null||input.covers(s);}
+        boolean observed(Step s){return overlay==null||!overlay.intersects(OcrInput.region(s,overlay.width,overlay.height));}
     }
     private Hit find(Step s,long token)throws Exception{return find(s,token,new ScanFrame());}
     private Hit find(Step s,long token,ScanFrame frame)throws Exception{
         ready(token);requestedSource=s.source;actualSource="";recognitionNote="";Hit hit=null;
         if(!s.source.equals("OCR")&&(!accessibleFallback||s.source.equals("ACCESS"))){
             actualSource="ACCESS";
-            try{if(frame.accessible==null)frame.accessible=readScreen(()->accessibilitySource.read(token),token);hit=accessibleHit(s,frame.accessible);if(frame.accessible.isEmpty())recognitionNote="읽을 수 있는 화면 글자 없음";}
+            try{if(frame.accessible==null){int delays=0;long readStarted=activeTime();while(true){long remaining=frame.continuous||s.waitForever?3500:Math.max(1500,s.timeout)-(activeTime()-readStarted);if(remaining<=0)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 화면 정보 미관측");try{frame.accessible=readScreen(()->accessibilitySource.read(token),token,Math.min(3500,remaining));break;}catch(ScreenReadFailure failure){if(!failure.recoverable||!s.source.equals("ACCESS"))throw failure;frame.interrupted=true;recordError("SCREEN_READ_DELAY");recognitionPhase="화면 정보 응답 복구 대기 · 터치하지 않음 · 정지 가능";if(delays++==0)log(recognitionPhase);sleep(250,token);requireRecognitionTarget(frame.targetPackage,token);}}recognitionPhase="";}hit=accessibleHit(s,frame.accessible);if(frame.accessible.isEmpty())recognitionNote="읽을 수 있는 화면 글자 없음";}
             catch(ScreenReadFailure e){
-                if(s.source.equals("ACCESS"))throw e;
+                if(s.source.equals("ACCESS")||!e.recoverable)throw e;frame.interrupted=true;
                 accessibleFallback=true;ready(token);log("화면 정보 응답 지연 · 이 실행은 화면 OCR로 전환합니다");
             }
         }
         if(hit!=null||s.source.equals("ACCESS"))return hit;
         actualSource="OCR";recognitionNote="";
-        if(frame.text!=null&&frame.covers(s))return ocrHit(s,frame.text,frame.geometry,frame.input);
-        frame.text=recognizeText(token,frame.targetPackage,frame,s);return ocrHit(s,frame.text,frame.geometry,frame.input);
+        if(frame.text!=null&&frame.covers(s))return frameHit(s,frame);
+        frame.text=recognizeText(token,frame.targetPackage,frame,s);return frameHit(s,frame);
     }
     private static final class RecognitionRequest {
         final Bitmap bitmap;final long revision;OcrWordGeometry geometry;
@@ -617,7 +629,9 @@
                 while(pendingRecognition.get()!=null){requireRecognitionTarget(targetPackage,token);recognitionPhase="OCR 인식 응답 복구 대기 · 계속 미응답이면 접근성을 껐다 켜세요 · 정지 가능";sleep(100,token);}
                 if(scanRevision!=pauseRevision.get())throw new StaleCapture();
                 requireRecognitionTarget(targetPackage,token);
-                Bitmap captured=screenshot(token);OcrInput input=OcrInput.prepare(captured,frame.scope==null?rule:frame.scope);Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
+                if(onUi(()->controller.captureLayoutPending(),token))gestureFrames(token);
+                if(onUi(()->controller.avoidCaptureScopes(frame.regions==null?new Step[]{frame.scope==null?rule:frame.scope}:frame.regions),token))gestureFrames(token);
+                Bitmap captured=screenshot(token);frame.overlay=captureOverlay.get();OcrInput input=frame.regions==null?OcrInput.prepare(captured,frame.scope==null?rule:frame.scope):OcrInput.prepareRegions(captured,frame.regions);lastOcrInput=input;Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
                 try{
                     ready(token);requireRecognitionTarget(targetPackage,token);pendingRecognition.set(request);recognitionPhase="한글 OCR 인식 중 · 정지 가능";
                     request.measured.beginOcr(activeTime());com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text> task=recognizer.process(InputImage.fromBitmap(bitmap,0));
@@ -649,15 +663,14 @@
     private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t){return ocrHit(s,t,null);}
     private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t,OcrWordGeometry geometry){return ocrHit(s,t,geometry,null);}
     private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t,OcrWordGeometry geometry,OcrInput input){
-            TextRules.Prepared rule=TextRules.prepareSearch(s.text);
-            ArrayList<Hit> candidates=new ArrayList<>();
-            for(com.google.mlkit.vision.text.Text.TextBlock block:t.getTextBlocks()){
-                for(com.google.mlkit.vision.text.Text.Line line:block.getLines())appendSearchHits(rule,s.text,line.getText(),line.getElements(),candidates);
-                {ArrayList<com.google.mlkit.vision.text.Text.Element> elements=new ArrayList<>();for(com.google.mlkit.vision.text.Text.Line line:block.getLines())elements.addAll(line.getElements());appendSearchHits(rule,s.text,block.getText(),elements,candidates);}
-            }
+            return indexedHit(s,new OcrSearchIndex(t),input,null);
+    }
+    private Hit frameHit(Step s,ScanFrame frame){if(frame.index==null)frame.index=new OcrSearchIndex(frame.text);return indexedHit(s,frame.index,frame.input,frame.overlay);}
+    private Hit indexedHit(Step s,OcrSearchIndex index,OcrInput input,OverlaySnapshot overlay){
+            ArrayList<Hit> candidates=index.find(s.text);
             if(input!=null)candidates.removeIf(a->input.clippedWord(a.rect));
             if(input!=null)for(int i=0;i<candidates.size();i++){Hit a=candidates.get(i);candidates.set(i,new Hit(input.screen(a.rect),a.text));}
-            candidates.removeIf(a->!inside(s,a.rect));
+            candidates.removeIf(a->!inside(s,a.rect)||overlay!=null&&overlay.intersects(a.rect));
             candidates.sort(Comparator.comparingInt((Hit a)->a.rect.top).thenComparingInt(a->a.rect.left));
             return candidates.size()>=s.occurrence?candidates.get(s.occurrence-1):null;
     }
@@ -702,14 +715,14 @@
     }
     private void collect(AccessibilityNodeInfo n,ArrayList<Hit> out,int depth,int[] visited,long until,long token)throws Exception{
         if(token!=generation.get()||destroyed)throw new CancellationException();
-        if(depth>70||++visited[0]>2000||SystemClock.elapsedRealtime()>until)throw new IllegalStateException("화면 항목이 너무 많거나 응답이 느립니다");
+        if(depth>70||++visited[0]>2000||SystemClock.elapsedRealtime()>until)throw new ScreenQueryDelay("화면 항목이 너무 많거나 응답이 느립니다");
         if(n.isVisibleToUser()){
             CharSequence txt=n.getText();String value=txt==null?"":txt.toString();
             Rect r=new Rect();n.getBoundsInScreen(r);
             if(!value.isEmpty()&&!r.isEmpty()&&r.intersect(0,0,initialW,initialH))out.add(new Hit(r,value));
         }
         int children=n.getChildCount();for(int i=0;i<children;i++){
-            if(SystemClock.elapsedRealtime()>until||token!=generation.get())throw new IllegalStateException("화면 정보 읽기를 마치지 못했습니다");
+            if(SystemClock.elapsedRealtime()>until||token!=generation.get())throw new ScreenQueryDelay("화면 정보 읽기를 마치지 못했습니다");
             AccessibilityNodeInfo child=n.getChild(i);if(child!=null){try{collect(child,out,depth+1,visited,until,token);}finally{child.recycle();}}
         }
     }
@@ -745,24 +758,25 @@
         final int error;CaptureFailure(int error){super(captureError(error));this.error=error;}
     }
     private Bitmap captureOnce(long token)throws Exception{
-        onUi(()->{controller.setCaptureMode(true);return true;},token);
         try{
+            onUi(()->{controller.setCaptureMode(true);return true;},token);
             // 덮개가 사라지는 시간과 이전 캡처의 간격 대기를 겹칩니다.
             // 150ms의 화면 안정화와 응답 기준 최소 간격은 모두 유지합니다.
             sleep(150,token);
             long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
+            OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
             CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
             ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
                 long requestId=captureRequests.begin();if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
                 try{screenshotSource.take(getMainExecutor(),new TakeScreenshotCallback(){
                 @Override public void onSuccess(ScreenshotResult r){
                     capturePacer.responded(SystemClock.elapsedRealtime());captureRequests.complete(requestId);
-                    Bitmap copy=null;try{if(token!=generation.get()||f.isDone()){f.cancel(false);return;}if(paused||revision!=pauseRevision.get()){f.completeExceptionally(new StaleCapture());return;}Bitmap hardware=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());if(hardware==null)throw new IllegalStateException("화면 이미지가 비었습니다");copy=hardware.copy(Bitmap.Config.ARGB_8888,false);hardware.recycle();if(!f.complete(copy))copy.recycle();}catch(Exception e){if(copy!=null&&!copy.isRecycled())copy.recycle();f.completeExceptionally(e);}finally{r.getHardwareBuffer().close();}
+                    Bitmap copy=null;try{if(token!=generation.get()||f.isDone()){f.cancel(false);return;}if(paused||revision!=pauseRevision.get()){f.completeExceptionally(new StaleCapture());return;}Bitmap hardware=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());if(hardware==null)throw new IllegalStateException("화면 이미지가 비었습니다");copy=hardware.copy(Bitmap.Config.ARGB_8888,true);hardware.recycle();if(!f.complete(copy))copy.recycle();}catch(Exception e){if(copy!=null&&!copy.isRecycled())copy.recycle();f.completeExceptionally(e);}finally{r.getHardwareBuffer().close();}
                 }
                 @Override public void onFailure(int error){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);CaptureFailure failure=new CaptureFailure(error);if(!f.completeExceptionally(failure))recordError("OCR_CAPTURE_LATE_ERROR_"+error,captureDetail);}
             });}catch(Exception e){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);throw e;}
             }catch(Exception e){f.completeExceptionally(e);}}});
-            try{return await(f,token,8000,"OCR 화면 캡처 응답 시간이 초과되었습니다");}catch(Exception e){f.thenAccept(b->{if(b!=null&&!b.isRecycled())b.recycle();});f.completeExceptionally(e);if("OCR 화면 캡처 응답 시간이 초과되었습니다".equals(e.getMessage()))throw new CaptureTimeout(e);for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw e;}
+            try{Bitmap image=await(f,token,8000,"OCR 화면 캡처 응답 시간이 초과되었습니다");try{OverlaySnapshot after=onUi(()->controller.captureMask(),token);if(!mask.same(after)){recordError("OCR_CAPTURE_OVERLAY_CHANGED","before="+mask.revision+"/"+mask.windowRevision+" "+mask.areas+", after="+after.revision+"/"+after.windowRevision+" "+after.areas+", beforeAt="+mask.observedAt+", afterAt="+after.observedAt+", event="+after.windowEvent);throw new StaleCapture();}mask.mask(image);captureOverlay.set(mask);return image;}catch(Exception invalid){image.recycle();throw invalid;}}catch(Exception e){f.thenAccept(b->{if(b!=null&&!b.isRecycled())b.recycle();});f.completeExceptionally(e);if("OCR 화면 캡처 응답 시간이 초과되었습니다".equals(e.getMessage()))throw new CaptureTimeout(e);for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw e;}
         }finally{ui.post(()->{if(controller!=null)controller.setCaptureMode(false);});}
     }
     static String captureError(int error){
--- 33차/source/app/src/main/java/kr/yunseok/touchmacro/OcrInput.java
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/OcrInput.java
@@ -1,70 +1,203 @@
-package kr.yunseok.touchmacro;
-
-import android.graphics.*;
-
-/** 한 캡처를 요청 영역의 문맥과 함께 확대합니다. 좌표만 역변환하며 원문은 바꾸지 않습니다. */
-final class OcrInput {
-    static final long MAX_PIXELS=4_000_000;
-    interface Allocator {Bitmap create(int width,int height);}
-    final Bitmap bitmap;
-    final Rect source;
-    final int screenWidth,screenHeight,inputWidth,inputHeight;
-    final double scaleX,scaleY;
-    final boolean inverted;
-    private OcrInput(Bitmap bitmap,Rect source,int width,int height){
-        this(bitmap,source,width,height,false);
-    }
-    private OcrInput(Bitmap bitmap,Rect source,int width,int height,boolean inverted){
-        this.bitmap=bitmap;this.source=new Rect(source);screenWidth=width;screenHeight=height;
-        this.inverted=inverted;
-        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=inputWidth/(double)source.width();scaleY=inputHeight/(double)source.height();
-    }
-    static Rect region(Step s,int width,int height){
-        int l=(int)Math.floor(Math.max(0,Math.min(100,s.left))*width/100.0),t=(int)Math.floor(Math.max(0,Math.min(100,s.top))*height/100.0);
-        int r=(int)Math.ceil(Math.max(0,Math.min(100,s.right))*width/100.0),b=(int)Math.ceil(Math.max(0,Math.min(100,s.bottom))*height/100.0);
-        return new Rect(Math.min(l,width-1),Math.min(t,height-1),Math.max(Math.min(width,r),Math.min(l,width-1)+1),Math.max(Math.min(height,b),Math.min(t,height-1)+1));
-    }
-    /** 원본의 소유권을 넘겨받으며 성공/실패 모두 더 이상 필요 없는 원본을 해제합니다. */
-    static OcrInput prepare(Bitmap original,Step scope){return prepare(original,scope,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
-    static OcrInput prepare(Bitmap original,Step scope,Allocator allocator){
-        Bitmap output=null;
-        try{
-            int width=original.getWidth(),height=original.getHeight();Rect r=region(scope,width,height);
-            int px=Math.max(64,(256-r.width()+1)/2),py=Math.max(48,(96-r.height()+1)/2);
-            r.inset(-px,-py);if(!r.intersect(0,0,width,height))throw new IllegalArgumentException("탐지 영역이 화면 밖입니다");
-            double factor=Math.max(1,Math.min(2,Math.sqrt(MAX_PIXELS/(double)((long)r.width()*r.height()))));
-            int ow=Math.max(1,(int)Math.floor(r.width()*factor)),oh=Math.max(1,(int)Math.floor(r.height()*factor));
-            boolean invert=darkBackground(original,r);
-            if(!invert&&r.left==0&&r.top==0&&r.right==width&&r.bottom==height&&ow==width&&oh==height)return new OcrInput(original,r,width,height);
-            output=allocator.create(ow,oh);
-            Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
-            if(invert)paint.setColorFilter(new ColorMatrixColorFilter(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0}));
-            new Canvas(output).drawBitmap(original,r,new Rect(0,0,ow,oh),paint);
-            OcrInput result=new OcrInput(output,r,width,height,invert);original.recycle();return result;
-        }catch(OutOfMemoryError memory){
-            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();
-            if(original.isRecycled())throw memory;
-            android.util.Log.w("PXE_OCR","확대 메모리 부족 · 같은 원본 1회 인식으로 전환");
-            return new OcrInput(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
-        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
-    }
-    private static boolean darkBackground(Bitmap original,Rect r){
-        int[] light=new int[64];int i=0;
-        for(int y=0;y<8;y++)for(int x=0;x<8;x++){
-            int pixel=original.getPixel(r.left+(int)((x+.5)*r.width()/8),r.top+(int)((y+.5)*r.height()/8));
-            light[i++]=(Color.red(pixel)*299+Color.green(pixel)*587+Color.blue(pixel)*114)/1000;
-        }
-        java.util.Arrays.sort(light);return light[32]<96;
-    }
-    Rect screen(Rect r){Rect mapped=new Rect(source.left+(int)Math.floor(r.left/scaleX),source.top+(int)Math.floor(r.top/scaleY),source.left+(int)Math.ceil(r.right/scaleX),source.top+(int)Math.ceil(r.bottom/scaleY));if(!mapped.intersect(source))mapped.setEmpty();return mapped;}
-    boolean covers(Step s){return source.contains(region(s,screenWidth,screenHeight));}
-    boolean fullScreen(){return source.left==0&&source.top==0&&source.right==screenWidth&&source.bottom==screenHeight;}
-    boolean clippedWord(Rect r){
-        double margin=3*Math.max(scaleX,scaleY);
-        return source.left>0&&r.left<=margin||source.right<screenWidth&&r.right>=inputWidth-margin;
-    }
-    static Step union(Step[] rules){
-        Step scope=new Step("TEXT_WAIT");scope.left=100;scope.top=100;scope.right=0;scope.bottom=0;
-        for(Step s:rules){scope.left=Math.min(scope.left,s.left);scope.top=Math.min(scope.top,s.top);scope.right=Math.max(scope.right,s.right);scope.bottom=Math.max(scope.bottom,s.bottom);}return scope;
-    }
-}
+package kr.yunseok.touchmacro;
+
+import android.graphics.*;
+
+/** 한 캡처를 요청 영역의 문맥과 함께 확대합니다. 좌표만 역변환하며 원문은 바꾸지 않습니다. */
+final class OcrInput {
+    static final long MAX_PIXELS=4_000_000;
+    interface Allocator {Bitmap create(int width,int height);}
+    final Bitmap bitmap;
+    final Rect source;
+    final int screenWidth,screenHeight,inputWidth,inputHeight;
+    final double scaleX,scaleY;
+    final boolean inverted;
+    private final Tile[] tiles;private Rect coverage;
+    private static final int TILE_GAP=32;
+    private static final class Tile {
+        final Rect source,input;final double sx,sy;
+        Tile(Rect source,Rect input){this.source=new Rect(source);this.input=new Rect(input);sx=input.width()/(double)source.width();sy=input.height()/(double)source.height();}
+    }
+    private OcrInput(Bitmap bitmap,Rect source,int width,int height){
+        this(bitmap,source,width,height,false);
+    }
+    private OcrInput(Bitmap bitmap,Rect source,int width,int height,boolean inverted){
+        this.bitmap=bitmap;this.source=new Rect(source);coverage=new Rect(source);screenWidth=width;screenHeight=height;
+        this.inverted=inverted;
+        tiles=null;
+        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=inputWidth/(double)source.width();scaleY=inputHeight/(double)source.height();
+    }
+    /** atlas의 source는 원본 합집합, 공개 배율은 첫 타일 대표값이며 실제 변환은 타일별로 합니다. */
+    private OcrInput(Bitmap bitmap,Rect source,int width,int height,boolean inverted,Tile[] tiles){
+        this.bitmap=bitmap;this.source=new Rect(source);coverage=new Rect(source);screenWidth=width;screenHeight=height;this.inverted=inverted;this.tiles=tiles;
+        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=tiles[0].sx;scaleY=tiles[0].sy;
+    }
+    static Rect region(Step s,int width,int height){
+        int l=(int)Math.floor(Math.max(0,Math.min(100,s.left))*width/100.0),t=(int)Math.floor(Math.max(0,Math.min(100,s.top))*height/100.0);
+        int r=(int)Math.ceil(Math.max(0,Math.min(100,s.right))*width/100.0),b=(int)Math.ceil(Math.max(0,Math.min(100,s.bottom))*height/100.0);
+        return new Rect(Math.min(l,width-1),Math.min(t,height-1),Math.max(Math.min(width,r),Math.min(l,width-1)+1),Math.max(Math.min(height,b),Math.min(t,height-1)+1));
+    }
+    /** 원본의 소유권을 넘겨받으며 성공/실패 모두 더 이상 필요 없는 원본을 해제합니다. */
+    static OcrInput prepare(Bitmap original,Step scope){return prepare(original,scope,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
+    static OcrInput prepare(Bitmap original,Step scope,Allocator allocator){
+        Bitmap output=null;
+        try{
+            int width=original.getWidth(),height=original.getHeight();Rect r=region(scope,width,height);
+            int px=Math.max(64,(256-r.width()+1)/2),py=Math.max(48,(96-r.height()+1)/2);
+            r.inset(-px,-py);if(!r.intersect(0,0,width,height))throw new IllegalArgumentException("탐지 영역이 화면 밖입니다");
+            Rect covered=new Rect(r);if(r.left==0&&r.top==0&&r.right==width&&r.bottom==height)r=trimUniformRows(original,r);
+            double factor=Math.max(1,Math.min(3,Math.sqrt(MAX_PIXELS/(double)((long)r.width()*r.height()))));
+            int ow=Math.max(1,(int)Math.floor(r.width()*factor)),oh=Math.max(1,(int)Math.floor(r.height()*factor));
+            boolean invert=darkBackground(original,r);
+            if(!invert&&r.left==0&&r.top==0&&r.right==width&&r.bottom==height&&ow==width&&oh==height)return new OcrInput(original,r,width,height);
+            output=allocator.create(ow,oh);
+            Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
+            if(invert)paint.setColorFilter(new ColorMatrixColorFilter(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0}));
+            new Canvas(output).drawBitmap(original,r,new Rect(0,0,ow,oh),paint);
+            OcrInput result=new OcrInput(output,r,width,height,invert);result.coverage=covered;original.recycle();return result;
+        }catch(OutOfMemoryError memory){
+            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();
+            if(original.isRecycled())throw memory;
+            android.util.Log.w("PXE_OCR","확대 메모리 부족 · 같은 원본 1회 인식으로 전환");
+            return new OcrInput(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
+        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
+    }
+    static OcrInput prepareRegions(Bitmap original,Step[] scopes){return prepareRegions(original,scopes,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
+    /** 중복 검색어는 같은 타일을 공유하며, 출력 예산이 부족하면 영역을 누락하지 않고 합집합을 사용합니다. */
+    static OcrInput prepareRegions(Bitmap original,Step[] scopes,Allocator allocator){
+        Bitmap output=null;
+        try{
+            int width=original.getWidth(),height=original.getHeight();
+            if(scopes==null||scopes.length==0)return prepare(original,new Step(),allocator);
+            java.util.ArrayList<Rect> regions=new java.util.ArrayList<>();
+            for(Step s:scopes){
+                Rect r=region(s,width,height);int px=Math.max(64,(256-r.width()+1)/2),py=Math.max(48,(96-r.height()+1)/2);
+                r.inset(-px,-py);if(!r.intersect(0,0,width,height))throw new IllegalArgumentException("탐지 영역이 화면 밖입니다");
+                // 병합으로 넓어진 사각형이 앞선 영역과 다시 겹칠 수 있어 처음부터 재검사합니다.
+                for(int i=0;i<regions.size();){Rect old=regions.get(i);if(old.equals(r)||Rect.intersects(old,r)){r.union(old);regions.remove(i);i=0;}else i++;}
+                regions.add(r);
+            }
+            if(regions.size()>6||regions.size()==1&&regions.get(0).equals(new Rect(0,0,width,height)))return prepare(original,union(scopes),allocator);
+            AtlasLayout layout = chooseAtlasLayout(regions);
+            if (layout == null) return prepare(original, union(scopes), allocator);
+            output=allocator.create((int)layout.width,(int)layout.height);output.eraseColor(Color.WHITE);Canvas canvas=new Canvas(output);Tile[] tiles=new Tile[regions.size()];Rect bounds=new Rect();boolean inverted=false;
+            for(int i=0;i<regions.size();i++){
+                Rect r=regions.get(i);
+                Rect target=layout.target(i,r);tiles[i]=new Tile(r,target);bounds.union(r);boolean invert=darkBackground(original,r);inverted|=invert;
+                Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);if(invert)paint.setColorFilter(new ColorMatrixColorFilter(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0}));
+                canvas.drawBitmap(original,r,target,paint);
+            }
+            OcrInput result=new OcrInput(output,bounds,width,height,inverted,tiles);original.recycle();return result;
+        }catch(OutOfMemoryError memory){
+            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();if(original.isRecycled())throw memory;
+            android.util.Log.w("PXE_OCR","atlas 메모리 부족 · 같은 원본 1회 인식으로 전환");
+            return new OcrInput(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
+        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
+    }
+    /** 배율을 우선하고 같은 배율이면 출력의 긴 변이 짧은 배치를 사용합니다. */
+    private static AtlasLayout chooseAtlasLayout(java.util.List<Rect> regions) {
+        AtlasLayout best = null;
+        for (int columns = 1; columns <= Math.min(3, regions.size()); columns++) {
+            AtlasLayout candidate = new AtlasLayout(columns, regions.size());
+            candidate.measure(regions, 1);
+            if (!candidate.fits()) continue;
+            candidate.measure(regions, 3);
+            if (!candidate.fits()) {
+                double low = 1, high = 3;
+                for (int i = 0; i < 40; i++) {
+                    double mid = (low + high) / 2;
+                    candidate.measure(regions, mid);
+                    if (candidate.fits()) low = mid;
+                    else high = mid;
+                }
+                candidate.measure(regions, low);
+            }
+            if (best == null || candidate.factor > best.factor
+                    || (candidate.factor == best.factor && candidate.longestSide() < best.longestSide())) {
+                best = candidate;
+            }
+        }
+        return best;
+    }
+
+    private static final class AtlasLayout {
+        private final int[] columnWidths, rowHeights;
+        private long width, height;
+        private double factor;
+
+        AtlasLayout(int columns, int count) {
+            columnWidths = new int[columns];
+            rowHeights = new int[(count + columns - 1) / columns];
+        }
+
+        void measure(java.util.List<Rect> regions, double factor) {
+            this.factor = factor;
+            java.util.Arrays.fill(columnWidths, 0);
+            java.util.Arrays.fill(rowHeights, 0);
+            for (int i = 0; i < regions.size(); i++) {
+                Rect region = regions.get(i);
+                int column = i % columnWidths.length, row = i / columnWidths.length;
+                columnWidths[column] = Math.max(columnWidths[column], scaledSize(region.width()));
+                rowHeights[row] = Math.max(rowHeights[row], scaledSize(region.height()));
+            }
+            width = TILE_GAP * (columnWidths.length - 1L);
+            for (int size : columnWidths) width += size;
+            height = TILE_GAP * (rowHeights.length - 1L);
+            for (int size : rowHeights) height += size;
+        }
+
+        boolean fits() {
+            return width <= MAX_PIXELS / height;
+        }
+
+        long longestSide() {
+            return Math.max(width, height);
+        }
+
+        Rect target(int index, Rect region) {
+            int x = 0, y = 0;
+            int column = index % columnWidths.length, row = index / columnWidths.length;
+            for (int i = 0; i < column; i++) x += columnWidths[i] + TILE_GAP;
+            for (int i = 0; i < row; i++) y += rowHeights[i] + TILE_GAP;
+            return new Rect(x, y, x + scaledSize(region.width()), y + scaledSize(region.height()));
+        }
+
+        private int scaledSize(int size) {
+            return Math.max(1, (int) Math.floor(size * factor));
+        }
+    }
+    /** 색 차이가 단 한 픽셀이라도 있으면 보존합니다. 임계값이나 글자 추정은 사용하지 않습니다. */
+    private static Rect trimUniformRows(Bitmap image,Rect original){
+        int[] row=new int[original.width()];int top=original.top,bottom=original.bottom;
+        int base=image.getPixel(original.left,bottom-1);
+        while(bottom>top){image.getPixels(row,0,row.length,original.left,bottom-1,row.length,1);boolean same=true;for(int color:row)if(color!=base){same=false;break;}if(!same)break;bottom--;}
+        if(bottom==top)return original;
+        base=image.getPixel(original.left,top);
+        while(top<bottom){image.getPixels(row,0,row.length,original.left,top,row.length,1);boolean same=true;for(int color:row)if(color!=base){same=false;break;}if(!same)break;top++;}
+        Rect trimmed=new Rect(original.left,Math.max(original.top,top-96),original.right,Math.min(original.bottom,bottom+96));
+        return trimmed.height()<original.height()*.75?trimmed:original;
+    }
+    private static boolean darkBackground(Bitmap original,Rect r){
+        int[] light=new int[64];int i=0;
+        for(int y=0;y<8;y++)for(int x=0;x<8;x++){
+            int pixel=original.getPixel(r.left+(int)((x+.5)*r.width()/8),r.top+(int)((y+.5)*r.height()/8));
+            light[i++]=(Color.red(pixel)*299+Color.green(pixel)*587+Color.blue(pixel)*114)/1000;
+        }
+        java.util.Arrays.sort(light);return light[32]<96;
+    }
+    private Tile containingTile(Rect r){if(r.isEmpty())return null;for(Tile t:tiles)if(t.input.contains(r))return t;return null;}
+    Rect screen(Rect r){
+        if(tiles!=null){Tile t=containingTile(r);if(t==null)return new Rect();Rect mapped=new Rect(t.source.left+(int)Math.floor((r.left-t.input.left)/t.sx),t.source.top+(int)Math.floor((r.top-t.input.top)/t.sy),t.source.left+(int)Math.ceil((r.right-t.input.left)/t.sx),t.source.top+(int)Math.ceil((r.bottom-t.input.top)/t.sy));if(!mapped.intersect(t.source))mapped.setEmpty();return mapped;}
+        Rect mapped=new Rect(source.left+(int)Math.floor(r.left/scaleX),source.top+(int)Math.floor(r.top/scaleY),source.left+(int)Math.ceil(r.right/scaleX),source.top+(int)Math.ceil(r.bottom/scaleY));if(!mapped.intersect(source))mapped.setEmpty();return mapped;
+    }
+    boolean covers(Step s){Rect r=region(s,screenWidth,screenHeight);if(tiles==null)return coverage.contains(r);for(Tile t:tiles)if(t.source.contains(r))return true;return false;}
+    boolean fullScreen(){return tiles==null&&coverage.left==0&&coverage.top==0&&coverage.right==screenWidth&&coverage.bottom==screenHeight;}
+    boolean clippedWord(Rect r){
+        if(tiles!=null){Tile t=containingTile(r);if(t==null)return true;double margin=3*Math.max(t.sx,t.sy);return t.source.left>0&&r.left<=t.input.left+margin||t.source.right<screenWidth&&r.right>=t.input.right-margin||t.source.top>0&&r.top<=t.input.top+margin||t.source.bottom<screenHeight&&r.bottom>=t.input.bottom-margin;}
+        double margin=3*Math.max(scaleX,scaleY);
+        return source.left>0&&r.left<=margin||source.right<screenWidth&&r.right>=inputWidth-margin;
+    }
+    static Step union(Step[] rules){
+        Step scope=new Step("TEXT_WAIT");scope.left=100;scope.top=100;scope.right=0;scope.bottom=0;
+        for(Step s:rules){scope.left=Math.min(scope.left,s.left);scope.top=Math.min(scope.top,s.top);scope.right=Math.max(scope.right,s.right);scope.bottom=Math.max(scope.bottom,s.bottom);}return scope;
+    }
+}
--- /dev/null
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/OcrSearchIndex.java
@@ -0,0 +1,20 @@
+package kr.yunseok.touchmacro;
+import android.graphics.Rect;import com.google.mlkit.vision.text.Text;import java.util.*;
+/** OCR 결과 한 장의 원문·기호 좌표를 공유합니다. 다음 캡처에는 재사용하지 않습니다. */
+final class OcrSearchIndex {
+ private final ArrayList<Row> rows=new ArrayList<>();private final Map<String,ArrayList<Rect>> cache=new HashMap<>();
+ OcrSearchIndex(Text text){for(Text.TextBlock block:text.getTextBlocks()){ArrayList<Text.Element> all=new ArrayList<>();for(Text.Line line:block.getLines()){rows.add(new Row(line.getText(),line.getElements()));all.addAll(line.getElements());}rows.add(new Row(block.getText(),all));}}
+ ArrayList<MacroService.Hit> find(String wanted){String key=TextRules.searchKey(wanted);ArrayList<Rect> found=cache.get(key);if(found==null){found=new ArrayList<>();TextRules.Prepared rule=TextRules.prepareSearch(wanted);for(Row row:rows)row.find(rule,found);cache.put(key,found);}ArrayList<MacroService.Hit> result=new ArrayList<>();for(Rect box:found)result.add(new MacroService.Hit(new Rect(box),wanted));return result;}
+ static void add(ArrayList<Rect> output,Rect box){if(box==null||box.isEmpty())return;for(Rect old:output)if(old.equals(box))return;output.add(new Rect(box));}
+ private static final class Piece {final int from,to;final Rect box;Piece(int from,int to,Rect box){this.from=from;this.to=to;this.box=box==null?null:new Rect(box);}}
+ private static final class Element {
+  final String text;final TextRules.SearchSource source;final Rect box;final ArrayList<Piece> symbols=new ArrayList<>();final int from,to;boolean mapped;
+  Element(Text.Element element,int start){text=element.getText();source=TextRules.searchSource(text);box=element.getBoundingBox()==null?null:new Rect(element.getBoundingBox());from=start;to=start+text.length();int offset=0;mapped=!element.getSymbols().isEmpty();for(Text.Symbol symbol:element.getSymbols()){String value=symbol.getText();if(value.isEmpty()||!text.startsWith(value,offset)){mapped=false;break;}symbols.add(new Piece(start+offset,start+offset+value.length(),symbol.getBoundingBox()));offset+=value.length();}if(offset!=text.length())mapped=false;}
+  Rect matching(int left,int right){if(!mapped)return box;Rect result=null;for(Piece p:symbols)if(p.from<right&&p.to>left){if(p.box==null||p.box.isEmpty())return box;if(result==null)result=new Rect(p.box);else result.union(p.box);}return result;}
+ }
+ private static final class Row {
+  final TextRules.SearchSource source;final ArrayList<Element> elements=new ArrayList<>();final boolean mapped;
+  Row(String text,List<Text.Element> input){source=TextRules.searchSource(text);ArrayList<String> parts=new ArrayList<>();for(Text.Element element:input)parts.add(element.getText());int[] starts=TextRules.elementStarts(text,parts);mapped=starts!=null;for(int i=0;i<input.size();i++)elements.add(new Element(input.get(i),mapped?starts[i]:0));}
+  void find(TextRules.Prepared rule,ArrayList<Rect> output){List<int[]> matches=rule.spans(source);if(matches.isEmpty())return;if(!mapped){for(Element element:elements)if(!rule.spans(element.source).isEmpty())add(output,element.box);return;}for(int[] match:matches){Rect box=null;for(Element element:elements){if(element.from>=match[1]||element.to<=match[0])continue;Rect piece=element.matching(match[0],match[1]);if(piece!=null&&!piece.isEmpty()){if(box==null)box=new Rect(piece);else box.union(piece);}}add(output,box);}}
+ }
+}
--- /dev/null
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/OverlaySnapshot.java
@@ -0,0 +1,20 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.*;
+import java.util.*;
+
+/** 캡처에 함께 찍힌 자체 컨트롤은 글자가 없는 영역이 아니라 미관측 영역입니다. */
+final class OverlaySnapshot {
+    final int width,height;final long revision,windowRevision,observedAt;final String windowEvent;
+    final java.util.List<Rect> areas;
+    OverlaySnapshot(int width,int height,java.util.List<Rect> source){this(width,height,source,0,0);}
+    OverlaySnapshot(int width,int height,java.util.List<Rect> source,long revision,long windowRevision){this(width,height,source,revision,windowRevision,"");}
+    OverlaySnapshot(int width,int height,java.util.List<Rect> source,long revision,long windowRevision,String windowEvent){this.revision=revision;this.windowRevision=windowRevision;this.observedAt=android.os.SystemClock.uptimeMillis();this.windowEvent=windowEvent;
+        this.width=width;this.height=height;ArrayList<Rect> copy=new ArrayList<>();
+        for(Rect r:source){Rect box=new Rect(r);if(box.intersect(0,0,width,height))copy.add(box);}
+        copy.sort(Comparator.comparingInt((Rect r)->r.left).thenComparingInt(r->r.top).thenComparingInt(r->r.right).thenComparingInt(r->r.bottom));areas=Collections.unmodifiableList(copy);
+    }
+    boolean intersects(Rect box){for(Rect area:areas)if(Rect.intersects(area,box))return true;return false;}
+    boolean same(OverlaySnapshot other){return other!=null&&revision==other.revision&&windowRevision==other.windowRevision&&width==other.width&&height==other.height&&areas.equals(other.areas);}
+    void mask(Bitmap image){Canvas canvas=new Canvas(image);Paint paint=new Paint();paint.setColor(Color.WHITE);for(Rect area:areas)canvas.drawRect(area,paint);}
+}
--- 33차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -1,6 +1,7 @@
 package kr.yunseok.touchmacro;
 import android.content.*;
 import android.graphics.PixelFormat;
+import android.graphics.Rect;
 import android.view.*;
 import android.widget.*;
 
@@ -25,7 +26,7 @@
     }
     private void build(boolean visible){
         Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_expanded",false);
-        view=new LinearLayout(c);view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
+        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
         LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
         counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(dp(8),0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
         expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(40),-1));expand.setOnClickListener(v->setExpanded(!expanded));
@@ -36,27 +37,27 @@
         LinearLayout state=new LinearLayout(c);state.setGravity(Gravity.CENTER_VERTICAL);details.addView(state);
         ImageView symbol=new ImageView(c);symbol.setImageResource(R.drawable.pxe_sun);symbol.setColorFilter(Ui.accent(c));symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);state.addView(symbol,new LinearLayout.LayoutParams(dp(20),dp(20)));
         TextView title=new TextView(c);title.setText("현재 실행");title.setTextSize(13);title.setTextColor(Ui.ink(c));title.setPadding(dp(8),0,0,0);state.addView(title);
-        progress=new TextView(c);progress.setTextSize(13);progress.setTextColor(Ui.ink(c));LinearLayout.LayoutParams progressSize=new LinearLayout.LayoutParams(-1,-2);progressSize.setMargins(0,dp(8),0,dp(8));details.addView(progress,progressSize);
-        times=new TextView(c);times.setTextSize(11);times.setTextColor(Ui.muted(c));LinearLayout.LayoutParams timingSize=new LinearLayout.LayoutParams(-1,-2);timingSize.bottomMargin=dp(8);details.addView(times,timingSize);
+        progress=new TextView(c);progress.setMinLines(3);progress.setTextSize(13);progress.setTextColor(Ui.ink(c));LinearLayout.LayoutParams progressSize=new LinearLayout.LayoutParams(-1,-2);progressSize.setMargins(0,dp(8),0,dp(8));details.addView(progress,progressSize);
+        times=new TextView(c);times.setMinLines(2);times.setTextSize(11);times.setTextColor(Ui.muted(c));LinearLayout.LayoutParams timingSize=new LinearLayout.LayoutParams(-1,-2);timingSize.bottomMargin=dp(8);details.addView(times,timingSize);
         target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
         shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
         Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
-        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(visible&&gesturePassThrough?0f:Ui.prefs(owner).getInt("hud_opacity",95)/100f);
+        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
         try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
         view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
     }
     private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
     private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
     private void applyExpanded(){detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);expand.setRotation(expanded?270:90);expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");}
-    private void setExpanded(boolean value){if(view==null)return;expanded=value;Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
     private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
     // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
     android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
-    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
     private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
         public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
             case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
-            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();if(view.isAttachedToWindow())wm.update
```
