# Source comparison

```diff
chGate gate:gates)gate.interruptAbsence();continue;}
+                    if(!p.targetPackage.equals(foregroundPackage(token))){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
+                    watchPhase=anyBlocked?"중복 차단 · 사라짐 대기":"글자 찾는 중";
+                    if(hit!=null){
+                        ready(token);if(p.tapFound&&!areaConfigs[selected].rule.immediate)hit=find(areaConfigs[selected].rule,token,new ScanFrame(p.targetPackage,null,true));ready(token);if(scanRevision!=pauseRevision.get())continue;
+                        if(!p.targetPackage.equals(foregroundPackage(token))){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
+                        if(hit!=null){
+                            for(WatchGate gate:gates)gate.interruptAbsence();
+                            hudRound=0;currentPriority=selected/wordsPerArea+1;cycleStartedAt=SystemClock.elapsedRealtime();watchPhase="매크로 실행";liveAction="글자 터치 · 들어가기";log((selected/wordsPerArea+1)+"순위에서 발견 · "+areaConfigs[selected].rule.text+" → "+m.name+" "+p.repetitions+"회");
+                            deadline=m.watchDeadline(SystemClock.elapsedRealtime(),overall);
+                            String entryTarget="";
+                            if(p.tapFound){
+                                Step first=nextEnabled(m,m.startAt-2);
+                                boolean fastEntry=first!=null&&first.type.equals("TEXT_TAP")
+                                    &&(first.waitForever||first.timeout>0)
+                                    &&!(OcrInput.region(first,initialW,initialH).contains(hit.rect.centerX(),hit.rect.centerY())
+                                        &&TextRules.prepareSearch(first.text).matches(hit.text));
+                                double x=hit.rect.exactCenterX()*100.0/initialW,y=hit.rect.exactCenterY()*100.0/initialH;
+                                gesture(x,y,x,y,100,token,p.targetPackage,scanRevision);
+                                if(p.preventDuplicate){WatchStore.blocked(this,areaConfigs[selected],true);gates[selected].reserve();}
+                                if(fastEntry){
+                                    entryTarget=p.targetPackage;
+                                    liveAction="진입 후 첫 글자 대기";
+                                }else{
+                                    liveAction="들어간 화면 대기";
+                                    sleep(p.entryMs,token);
+                                }
+                            }else if(p.preventDuplicate){
+                                WatchStore.blocked(this,areaConfigs[selected],true);
+                                gates[selected].reserve();
+                            }
+                            configuredSleep(m.startDelay,token);runSequence(m,token,entryTarget,p.targetPackage);
+                            lastAction="매크로 "+p.repetitions+"회 완료";liveAction="전체 반복 완료 → 뒤로가기 대기";sleep(p.beforeBackMs,token);
+                            ready(token);deadline=overall;watchPhase="뒤로가기";log("매크로 완료 · 탐지 화면으로 뒤로가기");
+                            for(int i=0;i<p.backCount;i++){global(GLOBAL_ACTION_BACK,token);lastAction="뒤로가기 "+(i+1)+"/"+p.backCount+"회 완료";watchPhase="뒤로가기 완료 · 목록 대기";sleep(p.returnMs,token);}
+                            lastCycleMs=SystemClock.elapsedRealtime()-cycleStartedAt;cycleStartedAt=0;currentPriority=0;
+                            boolean waitRefresh=p.waitForRefresh||p.preventDuplicate;watchCompleted++;armed=!waitRefresh;if(waitRefresh)watchNextRefresh=SystemClock.elapsedRealtime()+p.cooldownMs;
+                            watchPhase=waitRefresh?"완료 후 쉬는 중":"글자 찾는 중";log("탐지 "+watchCompleted+"회 완료 · 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0)+" · "+(waitRefresh?"다음 새로고침 대기":"바로 다시 탐지"));
+                        }
+                    }
+                    }catch(StaleCapture|TargetChanged|GestureInterrupted e){deadline=overall;cycleStartedAt=0;currentPriority=0;watchPhase="글자 찾는 중";liveAction="대상 화면 다시 확인";for(WatchGate gate:gates)gate.interruptAbsence();if(e instanceof GestureInterrupted)sleep(150,token);continue;}
+                }
+                long remaining=Math.max(1,watchNextRefresh-SystemClock.elapsedRealtime());
+                sleep(Math.min(armed?100:2000,remaining),token);
+            }
+        }catch(CancellationException ignored){}catch(Exception e){if(token==generation.get()){recordError(errorKind(e));log("탐지 중단 · "+recognitionFailure(e));}}
+        finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;watching=false;paused=false;watchPhase="";ui.post(()->{if(controller!=null)controller.update();});}}}
+    }
+    private Integer execute(Step s,long token,StepExecution execution)throws Exception{
+        long previous=windowWaitLimit.get();
+        boolean text=Arrays.asList("TEXT_TAP","TEXT_WAIT","TEXT_BRANCH","TEXT_CHECK").contains(s.type);
+        if(text&&!s.waitForever)windowWaitLimit.set(Math.max(1500L,s.timeout));
+        try{return executeStep(s,token,execution);}finally{windowWaitLimit.set(previous);}
+    }
+    private Integer executeStep(Step s,long token,StepExecution execution)throws Exception{
+        switch(s.type){
+            case "TAP":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
+            case "DOUBLE":gesture(s.x,s.y,s.x,s.y,60,token);sleep(100,token);gesture(s.x,s.y,s.x,s.y,60,token);break;
+            case "LONG":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
+            case "SWIPE":gesture(s.x,s.y,s.x2,s.y2,Math.min(59000,s.duration),token);break;
+            case "CURVE":case "PINCH_IN":case "PINCH_OUT":case "MULTI_TAP":case "GESTURE":multiGesture(GesturePaths.forStep(s),s.durationJitter,token);break;
+            case "NOTIFICATIONS":global(GLOBAL_ACTION_NOTIFICATIONS,token);break;
+            case "WAIT":configuredSleep(jitter(s.duration,s.durationJitter,600000),token);break;
+            case "BACK":global(GLOBAL_ACTION_BACK,token);break;
+            case "HOME":global(GLOBAL_ACTION_HOME,token);break;
+            case "RECENTS":global(GLOBAL_ACTION_RECENTS,token);break;
+            case "INPUT":input(s.text,token);break;
+            case "APP":onUi(()->{Intent i=getPackageManager().getLaunchIntentForPackage(s.packageName);if(i==null)throw new IllegalStateException("앱을 찾을 수 없습니다: "+s.packageName);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);return true;},token);break;
+            case "GOTO":return s.target-1;
+            case "STOP":stop();throw new CancellationException();
+            case "TEXT_TAP":case "TEXT_WAIT":case "TEXT_BRANCH":case "TEXT_CHECK":
+                TextTransition incoming=execution.incoming;String touchTarget=incoming==null?execution.entryTarget:incoming.target;long targetWaitElapsed=0;
+                for(int attempt=0;;){
+                    try{
+                    // 첫 탐지와 재확인, 실제 터치가 같은 앱에 속하도록 이 동작의 대상을 보존합니다.
+                    if(s.type.equals("TEXT_TAP")||execution.adaptive&&s.canWaitForever()){
+                        long beforeTarget=execution.adaptive?activeTime():SystemClock.elapsedRealtime();String foreground=foregroundPackage(token);
+                        if(touchTarget.isEmpty()&&!foreground.isEmpty())touchTarget=foreground;
+                        if(touchTarget.isEmpty()||!touchTarget.equals(foreground)){
+                            liveAction="다음 글자 대기 · 대상 앱 확인 대기";if(incoming!=null&&incoming.leadingUntil>0){invalidateTransition(incoming,token);beforeTarget=activeTime();}sleep(100,token);targetWaitElapsed+=(execution.adaptive?activeTime():SystemClock.elapsedRealtime())-beforeTarget;
+                            if(!s.waitForever&&targetWaitElapsed>=s.timeout)throw new IllegalStateException("대상 앱 확인 시간이 초과되어 글자 터치를 정지합니다");
+                            continue;
+                        }
+                        targetWaitElapsed=0;
+                    }
+                    long scanRevision=pauseRevision.get();
+                    TextObservation observation=waitText(s,token,touchTarget,execution);Hit hit=observation.hit;ScanFrame confirmed=observation.frame;
+                    if(hit!=null&&s.type.equals("TEXT_TAP")&&!s.immediate&&execution.entryTarget.isEmpty()){
+                        do{
+                            ready(token);confirmed=new ScanFrame(touchTarget);hit=find(s,token,confirmed);
+                            if(hit!=null||confirmed.observed(s))break;
+                            awaitOverlayClear(s,token);
+                        }while(scanRevision==pauseRevision.get());
+                    }
+                    ready(token);if(scanRevision!=pauseRevision.get())continue;
+                    // 계속 기다리기에서는 재확인 때 사라진 글자도 같은 대상 앱에서 새로 탐색합니다.
+                    if(hit==null&&s.type.equals("TEXT_TAP")&&s.waitForever){liveAction="다음 글자 대기 · 재확인 글자 없음";sleep(100,token);continue;}
+                    if(hit!=null){
+                        ready(token);final Hit foundHit=hit;log("인식 성공 · “"+hit.text+"”");if(s.type.equals("TEXT_CHECK"))onUi(()->{controller.showHit(foundHit.rect,s.text);return true;},token);
+                        if(s.type.equals("TEXT_TAP")){
+                            TextTransition outgoing=prepareTransition(s,execution.next,hit,confirmed,touchTarget,token,scanRevision);
+                            requireRecognitionTarget(touchTarget,token);
+                            gesture(Math.max(0,Math.min(100,hit.rect.exactCenterX()*100.0/initialW+s.offsetX)),Math.max(0,Math.min(100,hit.rect.exactCenterY()*100.0/initialH+s.offsetY)),hit.rect.exactCenterX()*100.0/initialW,hit.rect.exactCenterY()*100.0/initialH,100,token,touchTarget,scanRevision);
+                            if(scanRevision==pauseRevision.get())execution.outgoing=outgoing;
+                        }
+                        if(s.type.equals("TEXT_BRANCH"))return s.found==0?null:s.found-1;
+                        return null;
+                    }
+
+                    if(s.type.equals("TEXT_BRANCH"))return s.missing==0?null:s.missing-1;
+                    if(attempt<s.retries&&Arrays.asList("BACK_RETRY","RETRY","SCROLL_RETRY").contains(s.failure)){if("BACK_RETRY".equals(s.failure)){log("글자 없음 · 뒤로가기 "+(attempt+1)+"/"+s.retries);global(GLOBAL_ACTION_BACK,token);}else if("SCROLL_RETRY".equals(s.failure)){log("글자 없음 · 스크롤 "+(attempt+1)+"/"+s.retries);gesture(50,ScrollMotion.START_Y,50,ScrollMotion.END_Y,ScrollMotion.DURATION_MS,token);}else log("글자 없음 · 재확인 "+(attempt+1)+"/"+s.retries);sleep(s.retryDelay,token);attempt++;continue;}
+                    if("SKIP".equals(s.failure)){log("글자 없음 · 다음 동작");return null;}
+                    recordError("TEXT_NOT_FOUND","source="+s.source+", match="+s.match+", 영역="+s.left+","+s.top+","+s.right+","+s.bottom+", waitForever="+s.waitForever+", immediate="+s.immediate+", timeout_ms="+s.timeout+", "+recognitionDetail());
+                    throw new IllegalStateException("글자를 찾지 못했습니다: "+s.text);
+                    }catch(StaleCapture|TargetChanged e){invalidateTransition(incoming,token);ready(token);}
+                }
+        }return null;
+    }
+    private void global(int action,long token)throws Exception{if(!onUi(()->performGlobalAction(action),token))throw new IllegalStateException("시스템 동작을 실행하지 못했습니다");}
+    private long jitter(long value,int range,long max){if(range==0)return Math.max(1,value);return Math.max(1,Math.min(max,value+java.util.concurrent.ThreadLocalRandom.current().nextLong(-range,(long)range+1)));}
+    private GestureDescription description(org.json.JSONArray strokes,int width,int height,int jitter)throws Exception{
+        GesturePaths.validate(strokes);long base=0;for(int i=0;i<strokes.length();i++){org.json.JSONObject o=strokes.getJSONObject(i);base=Math.max(base,o.getInt("start")+o.getInt("duration"));}
+        double scale=jitter==0?1:jitter(base,jitter,59000)/(double)base;GestureDescription.Builder builder=new GestureDescription.Builder();
+        for(int i=0;i<strokes.length();i++){org.json.JSONObject o=strokes.getJSONObject(i);org.json.JSONArray points=o.getJSONArray("points");Path p=new Path();for(int k=0;k<points.length();k++){org.json.JSONArray a=points.getJSONArray(k);float x=(float)Math.min(width-1,a.getDouble(0)*width/100),y=(float)Math.min(height-1,a.getDouble(1)*height/100);if(k==0)p.moveTo(x,y);else p.lineTo(x,y);}long start=(long)(o.getInt("start")*scale),duration=Math.max(1,(long)(o.getInt("duration")*scale));builder.addStroke(new GestureDescription.StrokeDescription(p,start,duration));}
+        return builder.build();
+    }
+    private void gesture(double x,double y,double x2,double y2,long duration,long token)throws Exception{
+        gesture(x,y,x2,y2,duration,token,"",0);
+    }
+    private void gesture(double x,double y,double x2,double y2,long duration,long token,String target,long revision)throws Exception{
+        org.json.JSONArray points=new org.json.JSONArray();points.put(GesturePaths.point(x,y));if(x!=x2||y!=y2)points.put(GesturePaths.point(x2,y2));org.json.JSONArray strokes=new org.json.JSONArray();strokes.put(GesturePaths.stroke(points,0,(int)duration));multiGesture(strokes,0,token,target,revision);
+    }
+    private void multiGesture(org.json.JSONArray strokes,int variation,long token)throws Exception{
+        multiGesture(strokes,variation,token,"",0);
+    }
+    private void gestureFrames(long token)throws Exception{
+        CompletableFuture<Boolean> applied=onUi(()->{CompletableFuture<Boolean> frame=new CompletableFuture<>();android.view.Choreographer.getInstance().postFrameCallback(t->android.view.Choreographer.getInstance().postFrameCallback(next->frame.complete(true)));return frame;},token);await(applied,token,2000);
+    }
+    private void settleGestureWindow(long token)throws Exception{
+        CompletableFuture<Boolean> committed=onUi(()->controller.gestureWindowsApplied(),token);await(committed,token,2000);gestureFrames(token);
+    }
+    interface GestureSource {
+        boolean send(GestureDescription gesture,GestureResultCallback callback,Handler handler);
+    }
+    private GestureSource gestureSource=this::dispatchGesture;
+    private static final class GestureInterrupted extends IllegalStateException {}
+    private void multiGesture(org.json.JSONArray strokes,int variation,long token,String target,long revision)throws Exception{
+        boolean hidden=onUi(()->controller.prepareGesture(strokes,initialW,initialH),token);
+        try{if(hidden)settleGestureWindow(token);else sleep(20,token);ready(token);GestureDescription g=description(strokes,initialW,initialH,variation);CompletableFuture<Boolean> result=new CompletableFuture<>();
+            final long permitWindow=windowRevision.get();
+            if(!target.isEmpty()){
+                if(revision!=pauseRevision.get())throw new StaleCapture();
+                requireRecognitionTarget(target,token);
+                if(revision!=pauseRevision.get())throw new StaleCapture();
+                if(permitWindow!=windowRevision.get())throw new TargetChanged();
+            }
+            // 창 조회는 위 worker에서 끝내고, 실제 전달 직전에는 세대 숫자만 대조합니다.
+            Runnable dispatch=new Runnable(){@Override public void run(){try{if(result.isDone())return;check(token);if(!target.isEmpty()){if(paused||revision!=pauseRevision.get())throw new StaleCapture();if(permitWindow!=windowRevision.get())throw new TargetChanged();}if(paused){ui.postDelayed(this,70);return;}if(!gestureSource.send(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){result.complete(true);}@Override public void onCancelled(GestureDescription d){result.complete(false);}},ui))result.completeExceptionally(new IllegalStateException("Android가 터치 요청을 거부했습니다"));}catch(Exception e){result.completeExceptionally(e);}}};ui.post(dispatch);
+            try{if(!await(result,token,65000))throw new GestureInterrupted();if(hidden)settleGestureWindow(token);else gestureFrames(token);}
+            catch(Exception error){for(Throwable cause=error;cause!=null;cause=cause.getCause()){if(cause instanceof TargetChanged)throw (TargetChanged)cause;if(cause instanceof StaleCapture)throw (StaleCapture)cause;}throw error;}
+        }finally{if(hidden)ui.post(()->{if(controller!=null&&(!running||token==generation.get()))controller.finishGesture();});}
+    }
+    static final class Hit {final Rect rect;final String text;Hit(Rect r,String t){rect=new Rect(r);text=t;}}
+    private static final class TextObservation {
+        final Hit hit;final ScanFrame frame;
+        TextObservation(Hit hit,ScanFrame frame){this.hit=hit;this.frame=frame;}
+    }
+    private TextTransition prepareTransition(Step current,Step next,Hit hit,ScanFrame frame,String target,long token,long revision){
+        if(next==null||frame==null||target.isEmpty()||revision!=pauseRevision.get()||token!=generation.get())return null;
+        Hit nextHit=null;boolean known=false;
+        if("OCR".equals(next.source)&&frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}
+        else if("ACCESS".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);known=true;}
+        else if("AUTO".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);if(nextHit!=null)known=true;else if(frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}}
+        // 이미 있던 다른 조건과 아직 평가하지 않은 인식 방식을 새 화면의 증거로 쓰지 않습니다.
+        boolean same=nextHit!=null&&"TEXT_TAP".equals(next.type)&&nextHit.rect.equals(hit.rect);
+        boolean early=known&&nextHit==null&&current.afterJitter==0&&!current.immediate&&current.after>0;
+        return same||early?new TextTransition(next,target,token,revision,early,same):null;
+    }
+    private void invalidateTransition(TextTransition transition,long token)throws Exception{
+        if(transition==null)return;long remaining=Math.max(0,transition.leadingUntil-activeTime());transition.leadingUntil=0;
+        if(transition.gate!=null)transition.gate.interrupt();transition.revision=pauseRevision.get();
+        if(remaining>0)configuredSleep(remaining,token);
+    }
+    private TextObservation waitText(Step s,long token,String target,StepExecution execution)throws Exception{
+        if(!execution.adaptive||!s.canWaitForever())return waitTextLegacy(s,token,target,!execution.entryTarget.isEmpty());
+        TextTransition incoming=execution.incoming;long started=activeTime();
+        long leadingUntil=incoming==null?0:incoming.leadingUntil;ExecutionMetrics measured=executionMetrics;
+        if(leadingUntil>activeTime())measured.beginConfigured(activeTime(),leadingUntil);
+        try{
+            while(true){
+                ready(token);long revision=pauseRevision.get();
+                if(incoming!=null&&incoming.revision!=revision){measured.endConfigured(activeTime());invalidateTransition(incoming,token);leadingUntil=0;started=activeTime();}
+                if(s.canWaitForever()||!target.isEmpty()){
+                    String foreground=foregroundPackage(token);if(target.isEmpty()&&!foreground.isEmpty())target=foreground;
+                    if(target.isEmpty()||!target.equals(foreground))throw new TargetChanged();
+                    liveAction=leadingUntil>activeTime()?"다음 글자 조건 대기 · 준비되면 진행":"다음 글자 대기 · 인식되면 바로 진행";
+                }
+                long scanStarted=activeTime();
+                ScanFrame frame=new ScanFrame(target);Hit hit=find(s,token,frame);ready(token);
+                if(revision!=pauseRevision.get())throw new StaleCapture();
+                if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))throw new TargetChanged();
+                boolean matched=hit!=null;
+                if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
+                if(hit!=null)return new TextObservation(hit,frame);
+                long now=activeTime(),elapsed=AdaptiveWaitPolicy.timeoutElapsed(started,leadingUntil,now);
+                boolean scrollMiss=!matched&&searchableScrollMiss(s,frame,target,token);
+                if(scrollMiss&&now>=leadingUntil&&elapsed>=s.timeout){
+                    scrollToSearch(s,target,token,revision);
+                    started=activeTime();
+                    continue;
+                }
+                if(!frame.observed(s)&&!scrollMiss){
+                    awaitOverlayClear(s,token);
+                    long blocked=activeTime()-Math.max(scanStarted,leadingUntil);
+                    if(blocked>0)started=Math.max(started,leadingUntil)+blocked;
+                    continue;
+                }
+                if(!s.waitForever&&now>=leadingUntil&&elapsed>=s.timeout)return new TextObservation(null,frame);
+                long remaining=now<leadingUntil?leadingUntil-now:s.waitForever?100:s.timeout-elapsed;
+                sleep(Math.min(100,Math.max(1,remaining)),token);
+            }
+        }finally{measured.endConfigured(activeTime());}
+    }
+    private boolean searchableScrollMiss(Step step,ScanFrame frame,String target,long token)throws Exception{
+        if(!step.waitForever||!"SCROLL_RETRY".equals(step.failure)||frame.interrupted||target.isEmpty())return false;
+        boolean read=frame.text!=null||frame.accessible!=null&&!frame.accessible.isEmpty();
+        // 자체 위젯은 가린 픽셀을 계속 제외하되 외부 창이 가린 동안에는 스크롤하지 않습니다.
+        return read&&!onUi(()->controller.hasOtherOverlayIn(step),token);
+    }
+    private void scrollToSearch(Step step,String target,long token,long revision)throws Exception{
+        liveAction="다음 글자 없음 · 목록 아래로 스크롤";
+        try{gesture(50,ScrollMotion.START_Y,50,ScrollMotion.END_Y,ScrollMotion.DURATION_MS,token,target,revision);}
+        catch(GestureInterrupted interrupted){log("스크롤 중 입력 겹침 · 대상 화면 다시 확인");}
+        sleep(step.retryDelay,token);
+    }
+    private void awaitOverlayClear(Step scope,long token)throws Exception{
+        liveAction="화면 가림 해소 대기 · 위젯을 옮기거나 열린 창을 닫으면 계속";
+        do{sleep(150,token);}while(onUi(()->controller.hasOtherOverlayIn(scope),token));
+    }
+    private TextObservation waitTextLegacy(Step s,long token,String target,boolean fastEntry)throws Exception{
+        long elapsed=0,started=activeTime();
+        do{
+            ready(token);long before=SystemClock.elapsedRealtime(),revision=pauseRevision.get();
+            if(!target.isEmpty()||s.canWaitForever()&&(s.waitForever||s.immediate)){
+                String foreground=foregroundPackage(token);if(target.isEmpty()&&!foreground.isEmpty())target=foreground;
+                if(target.isEmpty()||!target.equals(foreground)){if(s.type.equals("TEXT_TAP"))throw new TargetChanged();liveAction="다음 글자 대기 · 대상 앱 확인 대기";sleep(100,token);continue;}
+                liveAction="다음 글자 대기 · 인식되면 바로 진행";
+            }
+            Hit h;
+            ScanFrame frame=new ScanFrame(target);try{h=find(s,token,frame);}catch(TargetChanged e){if(s.type.equals("TEXT_TAP"))throw e;continue;}
+            ready(token);
+            if(revision!=pauseRevision.get())throw new StaleCapture();
+            if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))continue;
+            if(h!=null)return new TextObservation(h,frame);
+            boolean scrollMiss=searchableScrollMiss(s,frame,target,token);
+            if(scrollMiss&&activeTime()-started>=s.timeout){
+                scrollToSearch(s,target,token,revision);
+                started=activeTime();
+                continue;
+            }
+            if(!frame.observed(s)&&!scrollMiss){awaitOverlayClear(s,token);continue;}
+            elapsed+=SystemClock.elapsedRealtime()-before;if(!s.waitForever&&elapsed>=s.timeout)return new TextObservation(null,frame);
+            long delay=s.waitForever?100:Math.min(s.immediate||fastEntry?100:600,s.timeout-elapsed);sleep(delay,token);elapsed+=delay;
+        }while(true);
+    }
+    private static final class ScanFrame {
+        final String targetPackage;final Step scope;final boolean continuous;Step[] regions;boolean interrupted;OverlaySnapshot overlay;OcrSearchIndex index;com.google.mlkit.vision.text.Text text;OcrWordGeometry geometry;OcrInput input;ArrayList<Hit> accessible;
+        ScanFrame(){this("");}ScanFrame(String targetPackage){this(targetPackage,null);}ScanFrame(String targetPackage,Step scope){this(targetPackage,scope,false);}ScanFrame(String targetPackage,Step scope,boolean continuous){this.targetPackage=targetPackage;this.scope=scope;this.continuous=continuous;}
+        boolean covers(Step s){return input==null||input.covers(s);}
+        boolean observed(Step s){return overlay==null||!overlay.intersects(OcrInput.region(s,overlay.width,overlay.height));}
+    }
+    private Hit find(Step s,long token)throws Exception{return find(s,token,new ScanFrame());}
+    private Hit find(Step s,long token,ScanFrame frame)throws Exception{
+        ready(token);requestedSource=s.source;actualSource="";recognitionNote="";Hit hit=null;
+        if(!s.source.equals("OCR")&&(!accessibleFallback||s.source.equals("ACCESS"))){
+            actualSource="ACCESS";
+            try{if(frame.accessible==null){int delays=0;long readStarted=activeTime();while(true){long remaining=frame.continuous||s.waitForever?3500:Math.max(1500,s.timeout)-(activeTime()-readStarted);if(remaining<=0)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 화면 정보 미관측");try{frame.accessible=readScreen(()->accessibilitySource.read(token),token,Math.min(3500,remaining));break;}catch(ScreenReadFailure failure){if(!failure.recoverable||!s.source.equals("ACCESS"))throw failure;frame.interrupted=true;recordError("SCREEN_READ_DELAY");recognitionPhase="화면 정보 응답 복구 대기 · 터치하지 않음 · 정지 가능";if(delays++==0)log(recognitionPhase);sleep(250,token);requireRecognitionTarget(frame.targetPackage,token);}}recognitionPhase="";}hit=accessibleHit(s,frame.accessible);if(frame.accessible.isEmpty())recognitionNote="읽을 수 있는 화면 글자 없음";}
+            catch(ScreenReadFailure e){
+                if(s.source.equals("ACCESS")||!e.recoverable)throw e;frame.interrupted=true;
+                accessibleFallback=true;ready(token);log("화면 정보 응답 지연 · 이 실행은 화면 OCR로 전환합니다");
+            }
+        }
+        if(hit!=null||s.source.equals("ACCESS"))return hit;
+        actualSource="OCR";recognitionNote="";
+        if(frame.text!=null&&frame.covers(s))return frameHit(s,frame);
+        frame.text=recognizeText(token,frame.targetPackage,frame,s);return frameHit(s,frame);
+    }
+    private static final class RecognitionRequest {
+        final Bitmap bitmap;final long revision;OcrWordGeometry geometry;
+        final ExecutionMetrics measured;final java.util.function.LongSupplier clock;
+        final CompletableFuture<com.google.mlkit.vision.text.Text> result=new CompletableFuture<>();
+        private final AtomicBoolean completed=new AtomicBoolean();
+        RecognitionRequest(Bitmap bitmap,long revision,ExecutionMetrics measured,java.util.function.LongSupplier clock){this.bitmap=bitmap;this.revision=revision;this.measured=measured;this.clock=clock;}
+        void complete(com.google.mlkit.vision.text.Text text,Exception error){
+            if(!completed.compareAndSet(false,true))return;
+            try{if(error==null&&text!=null)geometry=null; /* 포함 검색은 픽셀 자간 검사나 추가 OCR을 수행하지 않습니다. */}
+            catch(RuntimeException invalid){android.util.Log.w("PXE_OCR","원본 경계 분석 실패 · 기존 원문 판정 사용",invalid);}
+            finally{measured.endOcr(clock.getAsLong());if(!bitmap.isRecycled())bitmap.recycle();}
+            if(error==null)result.complete(text);else result.completeExceptionally(error);
+        }
+    }
+    private void requireRecognitionTarget(String targetPackage,long token)throws Exception{
+        if(!targetPackage.isEmpty()&&!targetPackage.equals(foregroundPackage(token)))throw new TargetChanged();
+    }
+    private com.google.mlkit.vision.text.Text awaitRecognition(RecognitionRequest request,String targetPackage,long token)throws Exception{
+        CompletableFuture<com.google.mlkit.vision.text.Text> waiting=request.result.thenApply(value->value);
+        long activeElapsed=0,last=SystemClock.elapsedRealtime(),nextTargetCheck=0;
+        while(true){
+            check(token);long now=SystemClock.elapsedRealtime();if(!paused)activeElapsed+=now-last;last=now;
+            // 실제 OCR은 유지한 채 대상 창이 바뀌면 결과를 버리고 바깥 대기로 돌아갑니다.
+            if(!paused&&now>=nextTargetCheck){requireRecognitionTarget(targetPackage,token);nextTargetCheck=SystemClock.elapsedRealtime()+250;}
+            try{return waiting.get(70,TimeUnit.MILLISECONDS);}
+            catch(TimeoutException e){if(activeElapsed>12000){IllegalStateException timeout=new IllegalStateException("한글 OCR 인식 응답 시간이 초과되었습니다");waiting.completeExceptionally(timeout);throw timeout;}}
+            catch(ExecutionException e){Throwable cause=e.getCause();throw new IllegalStateException(cause.getMessage(),cause);}
+        }
+    }
+    private static boolean internalOcrFailure(Throwable error){
+        for(Throwable cause=error;cause!=null;cause=cause.getCause())if(cause instanceof com.google.mlkit.common.MlKitException&&((com.google.mlkit.common.MlKitException)cause).getErrorCode()==com.google.mlkit.common.MlKitException.INTERNAL)return true;
+        return false;
+    }
+    private com.google.mlkit.vision.text.Text recognizeText(long token,String targetPackage,ScanFrame frame,Step rule)throws Exception{
+        long scanRevision=pauseRevision.get(),recognitionStarted=activeTime();int internalFailures=0;
+        try{
+            while(true){
+                ready(token);
+                if(internalFailures>0&&!frame.continuous&&!rule.waitForever&&(rule.timeout<=0||activeTime()-recognitionStarted>=rule.timeout))throw new IllegalStateException("설정한 대기 시간 안에 OCR 엔진이 복구되지 않았습니다");
+                // 중단 후 다시 실행해도 끝나지 않은 인식 뒤에 새 이미지를 쌓지 않습니다.
+                while(pendingRecognition.get()!=null){requireRecognitionTarget(targetPackage,token);recognitionPhase="OCR 인식 응답 복구 대기 · 계속 미응답이면 접근성을 껐다 켜세요 · 정지 가능";sleep(100,token);}
+                if(scanRevision!=pauseRevision.get())throw new StaleCapture();
+                requireRecognitionTarget(targetPackage,token);
+                if(onUi(()->controller.captureLayoutPending(),token))gestureFrames(token);
+                Bitmap captured=screenshot(token);frame.overlay=captureOverlay.get();OcrInput input=frame.regions==null?OcrInput.prepare(captured,frame.scope==null?rule:frame.scope):OcrInput.prepareRegions(captured,frame.regions);lastOcrInput=input;Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
+                try{
+                    ready(token);requireRecognitionTarget(targetPackage,token);pendingRecognition.set(request);recognitionPhase="한글 OCR 인식 중 · 정지 가능";
+                    request.measured.beginOcr(activeTime());com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text> task=recognizer.process(InputImage.fromBitmap(bitmap,0));
+                    task.addOnCompleteListener(Runnable::run,done->{
+                        try{request.complete(done.isSuccessful()?done.getResult():null,done.isSuccessful()?null:done.isCanceled()?new IllegalStateException("한글 OCR 인식이 취소되었습니다"):done.getException());}
+                        finally{pendingRecognition.compareAndSet(request,null);}
+                    });
+                }catch(Exception error){request.complete(null,error);pendingRecognition.compareAndSet(request,null);}
+                try{
+                    // 대기용 future만 만료시켜 원래 Task의 완료와 이미지 해제는 보존합니다.
+                    com.google.mlkit.vision.text.Text text=awaitRecognition(request,targetPackage,token);
+                    ready(token);if(request.revision!=pauseRevision.get())throw new StaleCapture();frame.geometry=request.geometry;frame.input=input;return text;
+                }catch(Exception error){
+                    if(internalOcrFailure(error)){
+                        internalFailures++;recordError("OCR_ENGINE_INTERNAL",android.util.Log.getStackTraceString(error));
+                        if(!frame.continuous&&!rule.waitForever&&(rule.timeout<=0||activeTime()-recognitionStarted>=rule.timeout))throw error;
+                        log("OCR 엔진 일시 오류 · 터치 없이 재인식 "+internalFailures+" · 정지 가능");
+                        ready(token);if(scanRevision!=pauseRevision.get())throw new StaleCapture();
+                        if(internalFailures%3==0){synchronized(this){check(token);if(scanRevision!=pauseRevision.get())throw new StaleCapture();TextRecognizer previous=recognizer;recognizer=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());previous.close();}}
+                        long retryWait=Math.min(2000,200L*internalFailures);if(!frame.continuous&&!rule.waitForever&&rule.timeout>0)retryWait=Math.min(retryWait,Math.max(0,rule.timeout-(activeTime()-recognitionStarted)));sleep(retryWait,token);continue;
+                    }
+                    if(error.getCause()!=null||!"한글 OCR 인식 응답 시간이 초과되었습니다".equals(error.getMessage()))throw error;
+                    recordError("OCR_RECOGNITION_TIMEOUT");log("OCR 인식 응답 지연 · 오래된 결과를 버리고 새 화면으로 복구 대기 · 정지 가능");
+                }
+            }
+        }finally{recognitionPhase="";}
+    }
+    /** 원본 픽셀에서 검증할 수 없는 줄은 기존 원문 요소 판정을 그대로 사용합니다. */
+    private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t){return ocrHit(s,t,null);}
+    private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t,OcrWordGeometry geometry){return ocrHit(s,t,geometry,null);}
+    private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t,OcrWordGeometry geometry,OcrInput input){
+            return indexedHit(s,new OcrSearchIndex(t),input,null);
+    }
+    private Hit frameHit(Step s,ScanFrame frame){if(frame.index==null)frame.index=new OcrSearchIndex(frame.text);return indexedHit(s,frame.index,frame.input,frame.overlay);}
+    private Hit indexedHit(Step s,OcrSearchIndex index,OcrInput input,OverlaySnapshot overlay){
+            ArrayList<Hit> candidates=index.find(s.text);
+            if(input!=null)candidates.removeIf(a->input.clippedWord(a.rect));
+            if(input!=null)for(int i=0;i<candidates.size();i++){Hit a=candidates.get(i);candidates.set(i,new Hit(input.screen(a.rect),a.text));}
+            candidates.removeIf(a->!inside(s,a.rect)||overlay!=null&&overlay.intersects(a.rect));
+            candidates.sort(Comparator.comparingInt((Hit a)->a.rect.top).thenComparingInt(a->a.rect.left));
+            return candidates.size()>=s.occurrence?candidates.get(s.occurrence-1):null;
+    }
+    /** 줄바꿈 검색도 일치한 기호의 범위만 합친다. 블록 전체의 중심으로 추정하지 않는다. */
+    private void appendSearchHits(TextRules.Prepared rule,String wanted,String content,java.util.List<com.google.mlkit.vision.text.Text.Element> elements,ArrayList<Hit> candidates){
+        java.util.List<int[]> ranges=rule.spans(content);if(ranges.isEmpty())return;
+        ArrayList<String> originals=new ArrayList<>();for(com.google.mlkit.vision.text.Text.Element element:elements)originals.add(element.getText());
+        int[] starts=TextRules.elementStarts(content,originals);
+        if(starts==null){for(com.google.mlkit.vision.text.Text.Element element:elements)if(rule.matches(element.getText()))appendUniqueHit(candidates,element.getBoundingBox(),wanted);return;}
+        for(int[] range:ranges){Rect box=null;
+            for(int i=0;i<elements.size();i++){
+                com.google.mlkit.vision.text.Text.Element element=elements.get(i);if(starts[i]>=range[1]||starts[i]+element.getText().length()<=range[0])continue;
+                int offset=starts[i];Rect piece=null;boolean mapped=!element.getSymbols().isEmpty();
+                for(com.google.mlkit.vision.text.Text.Symbol symbol:element.getSymbols()){
+                    int length=symbol.getText().length(),end=offset+length;
+                    if(!element.getText().startsWith(symbol.getText(),offset-starts[i])){mapped=false;break;}
+                    Rect bounds=symbol.getBoundingBox();if(offset<range[1]&&end>range[0]){if(bounds==null||bounds.isEmpty()){mapped=false;break;}if(piece==null)piece=new Rect(bounds);else piece.union(bounds);}offset=end;
+                }
+                if(offset!=starts[i]+element.getText().length())mapped=false;
+                if(!mapped)piece=element.getBoundingBox();
+                if(piece!=null&&!piece.isEmpty()){if(box==null)box=new Rect(piece);else box.union(piece);}
+            }
+            appendUniqueHit(candidates,box,wanted);
+        }
+    }
+    private void appendUniqueHit(ArrayList<Hit> candidates,Rect box,String wanted){if(box==null||box.isEmpty())return;for(Hit hit:candidates)if(hit.rect.equals(box))return;candidates.add(new Hit(new Rect(box),wanted));}
+    private boolean inside(Step s,Rect r){if(r.isEmpty())return false;double x=r.exactCenterX()*100.0/initialW,y=r.exactCenterY()*100.0/initialH;return x>=s.left&&x<=s.right&&y>=s.top&&y<=s.bottom;}
+    private Hit accessibleHit(Step s,ArrayList<Hit> snapshot){
+        TextRules.Prepared rule=TextRules.prepareSearch(s.text);
+        ArrayList<Hit> list=new ArrayList<>();
+        for(Hit h:snapshot)if(inside(s,h.rect)&&rule.matches(h.text)){
+            boolean duplicate=false;for(Hit other:list)if(other.rect.equals(h.rect)){duplicate=true;break;}if(!duplicate)list.add(h);
+        }
+        list.sort(Comparator.comparingInt((Hit a)->a.rect.top).thenComparingInt(a->a.rect.left));
+        return list.size()>=s.occurrence?list.get(s.occurrence-1):null;
+    }
+    private ArrayList<Hit> accessibleSnapshot(long token)throws Exception{
+        long until=SystemClock.elapsedRealtime()+2500;int[] visited={0};
+        AccessibilityNodeInfo root=getRootInActiveWindow();ArrayList<Hit> list=new ArrayList<>();
+        if(root==null)return list;
+        try{collect(root,list,0,visited,until,token);return list;}finally{root.recycle();}
+    }
+    private void collect(AccessibilityNodeInfo n,ArrayList<Hit> out,int depth,int[] visited,long until,long token)throws Exception{
+        if(token!=generation.get()||destroyed)throw new CancellationException();
+        if(depth>70||++visited[0]>2000||SystemClock.elapsedRealtime()>until)throw new ScreenQueryDelay("화면 항목이 너무 많거나 응답이 느립니다");
+        if(n.isVisibleToUser()){
+            CharSequence txt=n.getText();String value=txt==null?"":txt.toString();
+            Rect r=new Rect();n.getBoundsInScreen(r);
+            if(!value.isEmpty()&&!r.isEmpty()&&r.intersect(0,0,initialW,initialH))out.add(new Hit(r,value));
+        }
+        int children=n.getChildCount();for(int i=0;i<children;i++){
+            if(SystemClock.elapsedRealtime()>until||token!=generation.get())throw new ScreenQueryDelay("화면 정보 읽기를 마치지 못했습니다");
+            AccessibilityNodeInfo child=n.getChild(i);if(child!=null){try{collect(child,out,depth+1,visited,until,token);}finally{child.recycle();}}
+        }
+    }
+    private void prepareDetectionWidgets(Macro macro,WatchConfig watch,long token)throws Exception{
+        ArrayList<Step> scopes=new ArrayList<>();
+        if(watch!=null&&!"ACCESS".equals(watch.rule.source))
+            for(int i=0;i<watch.areaCount();i++)scopes.add(watch.areaConfig(i).rule);
+        for(Step step:macro.steps)if(step.enabled&&step.textAction()&&!"ACCESS".equals(step.source))scopes.add(step);
+        onUi(()->{controller.setDetectionRegions(scopes);return true;},token);
+        if(scopes.isEmpty())return;
+        gestureFrames(token);
+        settleDetectionWidgets(token);
+    }
+    private void settleDetectionWidgets(long token)throws Exception{
+        for(int i=0;i<4;i++){
+            if(!onUi(()->controller.placeDetectionWidgets(),token))break;
+            gestureFrames(token);
+        }
+        if(onUi(()->controller.ensureDetectionWidgetsClear(),token))gestureFrames(token);
+    }
+    private Bitmap screenshot(long token)throws Exception{
+        ExecutionMetrics measured=executionMetrics;measured.beginCapture(activeTime());
+        try{
+            for(int retry=0;;retry++){
+                ready(token);capturePhase=retry==0?"OCR 캡처 간격 대기":"OCR 복구 대기 · 재시도 "+retry;
+                boolean reportedBlocked=false;
+                while(captureRequests.size()>=2){
+                    capturePhase="OCR 복구 대기 · 캡처 2개 무응답 · 접근성을 껐다 켜세요 · 정지 가능";
+                    if(!reportedBlocked){recordError("OCR_CAPTURE_UNRESPONSIVE");log(capturePhase);reportedBlocked=true;}
+                    sleep(100,token);
+                }
+                try{capturePhase=captureRequests.size()==0?"OCR 화면 캡처 중":"OCR 예비 캡처 중 · 이전 1개 무응답 · 정지 가능";return captureOnce(token);}
+                catch(CaptureTimeout e){recordError("OCR_CAPTURE_TIMEOUT");log("OCR 캡처 응답 지연 · 터치 없이 복구 대기 · 정지 가능");}
+                catch(StaleCapture e){ready(token);throw e;}
+                catch(Exception e){
+                    CaptureFailure failure=null;for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof CaptureFailure){failure=(CaptureFailure)cause;break;}
+                    if(failure==null||!recoverableCapture(failure.error))throw e;
+                    recordError("OCR_CAPTURE_ERROR_"+failure.error);
+                    if(failure.error==ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)capturePacer.rejected(SystemClock.elapsedRealtime());
+                    capturePhase="캡처 간격 조정 · 터치 없이 복구 대기";log(capturePhase);sleep(1000,token);
+                }
+            }
+        }finally{capturePhase="";measured.endCapture(activeTime());}
+    }
+    private boolean recoverableCapture(int error){return error==ERROR_TAKE_SCREENSHOT_INTERNAL_ERROR||error==ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT||error==ERROR_TAKE_SCREENSHOT_INVALID_DISPLAY;}
+    private static final class CaptureTimeout extends IllegalStateException {CaptureTimeout(Throwable cause){super("OCR 화면 캡처 응답 시간이 초과되었습니다",cause);}}
+    private static final class TargetChanged extends IllegalStateException {TargetChanged(){super("대상 앱이 바뀌어 이전 화면 인식을 버립니다");}}
+    private static final class StaleCapture extends IllegalStateException {StaleCapture(){super("일시정지 이전 화면은 버리고 다시 확인합니다");}}
+    private static final class CaptureFailure extends IllegalStateException {
+        final int error;CaptureFailure(int error){super(captureError(error));this.error=error;}
+    }
+    private Bitmap captureOnce(long token)throws Exception{
+        try{
+            onUi(()->{controller.setCaptureMode(true);return true;},token);
+            // 덮개가 사라지는 시간과 이전 캡처의 간격 대기를 겹칩니다.
+            // 150ms의 화면 안정화와 응답 기준 최소 간격은 모두 유지합니다.
+            sleep(150,token);
+            long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
+            if(onUi(()->controller.detectionWidgetsOverlap(),token))settleDetectionWidgets(token);
+            OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
+            CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
+            ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
+                long requestId=captureRequests.begin();if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
+                try{screenshotSource.take(getMainExecutor(),new TakeScreenshotCallback(){
+                @Override public void onSuccess(ScreenshotResult r){
+                    capturePacer.responded(SystemClock.elapsedRealtime());captureRequests.complete(requestId);
+                    Bitmap copy=null;try{if(token!=generation.get()||f.isDone()){f.cancel(false);return;}if(paused||revision!=pauseRevision.get()){f.completeExceptionally(new StaleCapture());return;}Bitmap hardware=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());if(hardware==null)throw new IllegalStateException("화면 이미지가 비었습니다");copy=hardware.copy(Bitmap.Config.ARGB_8888,true);hardware.recycle();if(!f.complete(copy))copy.recycle();}catch(Exception e){if(copy!=null&&!copy.isRecycled())copy.recycle();f.completeExceptionally(e);}finally{r.getHardwareBuffer().close();}
+                }
+                @Override public void onFailure(int error){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);CaptureFailure failure=new CaptureFailure(error);if(!f.completeExceptionally(failure))recordError("OCR_CAPTURE_LATE_ERROR_"+error,captureDetail);}
+            });}catch(Exception e){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);throw e;}
+            }catch(Exception e){f.completeExceptionally(e);}}});
+            try{Bitmap image=await(f,token,8000,"OCR 화면 캡처 응답 시간이 초과되었습니다");try{OverlaySnapshot after=onUi(()->controller.captureMask(),token);if(!mask.same(after)){recordError("OCR_CAPTURE_OVERLAY_CHANGED","before="+mask.revision+"/"+mask.windowRevision+" "+mask.areas+", after="+after.revision+"/"+after.windowRevision+" "+after.areas+", beforeAt="+mask.observedAt+", afterAt="+after.observedAt+", event="+after.windowEvent);throw new StaleCapture();}mask.mask(image);captureOverlay.set(mask);return image;}catch(Exception invalid){image.recycle();throw invalid;}}catch(Exception e){f.thenAccept(b->{if(b!=null&&!b.isRecycled())b.recycle();});f.completeExceptionally(e);if("OCR 화면 캡처 응답 시간이 초과되었습니다".equals(e.getMessage()))throw new CaptureTimeout(e);for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw e;}
+        }finally{ui.post(()->{if(controller!=null)controller.setCaptureMode(false);});}
+    }
+    static String captureError(int error){
+        String reason;switch(error){case 2:reason="접근성 캡처 권한 없음 · PXE 접근성을 다시 켜세요";break;case 3:reason="캡처 간격이 너무 짧습니다";break;case 4:reason="캡처할 화면을 찾지 못했습니다";break;case 6:reason="보안 화면으로 보고되어 캡처가 거부되었습니다 · 화면 정보도 앱이 제공하는 글자만 읽을 수 있습니다";break;default:reason="화면 캡처 응답 오류 · 해당 블루스택 창과 PXE 접근성을 다시 시작하세요";}
+        return "OCR 화면 캡처 실패("+error+") · "+reason;
+    }
+    private void input(String text,long token)throws Exception{
+        boolean ok=onUi(()->{AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return false;AccessibilityNodeInfo focus=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);if(focus==null)focus=editable(root,0);boolean result=false;if(focus!=null){Bundle args=new Bundle();args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);result=focus.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args);focus.recycle();}root.recycle();return result;},token);
+        if(!ok)throw new IllegalStateException("입력 칸을 먼저 터치하세요. 이 앱의 입력 칸이 접근성 입력을 지원하지 않을 수도 있습니다");
+    }
+    private AccessibilityNodeInfo editable(AccessibilityNodeInfo n,int depth){if(depth>60)return null;if(n.isEditable()&&n.isVisibleToUser())return AccessibilityNodeInfo.obtain(n);for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){AccessibilityNodeInfo found=editable(c,depth+1);c.recycle();if(found!=null)return found;}}return null;}
+}
--- 42차/source/app/src/main/java/kr/yunseok/touchmacro/MainActivity.java
+++ 43차/source/app/src/main/java/kr/yunseok/touchmacro/MainActivity.java
@@ -1,394 +1,394 @@
-package kr.yunseok.touchmacro;
-import android.app.*;
-import android.content.*;
-import android.graphics.*;
-import android.os.*;
-import android.provider.Settings;
-import android.text.InputType;
-import android.view.*;
-import android.widget.*;
-import org.json.*;
-import java.io.*;
-import java.nio.charset.StandardCharsets;
-import java.util.*;
-public class MainActivity extends Activity {
-    private Macro macro;
-    private LinearLayout page, list;private TextView state,dockProgress,dockTiming,detailTiming,detailPerformance;
-    private LinearLayout executionDock;private Button pauseContinue;
-    private String exportText="",exportMime="application/json";
-    private int blue,ink,muted;private int tab=4;
-    private Ui.PageScroll pageScroll;private boolean pagePositionReady;private int renderedTab=-1;private final android.util.SparseIntArray pagePositions=new android.util.SparseIntArray();
-    private boolean testing=false,shownConnected=false;
-    private final Handler connectionUi=new Handler(Looper.getMainLooper());
-    private final Runnable watchConnection=new Runnable(){public void run(){if(!testing&&shownConnected!=(MacroService.get()!=null))render();if(!testing)updateDock();connectionUi.postDelayed(this,250);}};
-    @Override protected void onDestroy(){connectionUi.removeCallbacksAndMessages(null);if(page!=null)page.animate().cancel();super.onDestroy();}
-    @Override protected void onPause(){connectionUi.removeCallbacks(watchConnection);if(page!=null)page.animate().cancel();if(!testing&&MacroService.get()!=null)MacroService.get().controller().setVisible(true);super.onPause();}
-    // 현재 설치 버전을 표시해 차수별 고정 문구가 남지 않게 합니다.
-    private String installedVersionLabel(){
-        try{
-            android.content.pm.PackageInfo info=getPackageManager().getPackageInfo(getPackageName(),0);
-            return "PXE "+info.versionName+" · "+info.getLongVersionCode()+"차";
-        }catch(android.content.pm.PackageManager.NameNotFoundException unavailable){return "PXE";}
-    }
-    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
-    @Override protected void onSaveInstanceState(Bundle out){
-        if(pageScroll!=null&&pagePositionReady&&renderedTab>=0)pagePositions.put(renderedTab,pageScroll.getScrollY());out.putInt("pxe_tab",tab);
-        int[] keys=new int[pagePositions.size()],values=new int[keys.length];for(int i=0;i<keys.length;i++){keys[i]=pagePositions.keyAt(i);values[i]=pagePositions.valueAt(i);}out.putIntArray("pxe_scroll_tabs",keys);out.putIntArray("pxe_scroll_values",values);super.onSaveInstanceState(out);
-    }
-    @Override public void onCreate(Bundle b){setTheme(Ui.theme(this));super.onCreate(b);getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);blue=Ui.accentInk(this);ink=Ui.ink(this);muted=Ui.muted(this);macro=Store.load(this);setTaskDescription(new ActivityManager.TaskDescription("PXE",Ui.brandBitmap(this),Ui.bg(this)));if(b!=null){tab=b.getInt("pxe_tab",4);int[] keys=b.getIntArray("pxe_scroll_tabs"),values=b.getIntArray("pxe_scroll_values");if(keys!=null&&values!=null)for(int i=0;i<Math.min(keys.length,values.length);i++)pagePositions.put(keys[i],values[i]);}else if(getIntent().getBooleanExtra("watch",false))tab=4;else if(getIntent().getBooleanExtra("settings",false))tab=3;render();if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},201);}
-    @Override public void onResume(){super.onResume();if(macro==null)return;if(!testing&&MacroService.get()!=null&&MacroService.get().running){if(!MacroService.get().paused)MacroService.get().togglePause();MacroService.get().log("편집 화면 · 일시정지");}if(!testing)macro=Store.load(this);
-        String picked=getSharedPreferences("macros",0).getString("picked","");
-        if(!picked.isEmpty()){getSharedPreferences("macros",0).edit().remove("picked").apply();try{String[] xy=picked.split(",");Step s=new Step("TAP");s.x=Double.parseDouble(xy[0]);s.y=Double.parseDouble(xy[1]);macro.steps.add(s);save();testing=false;render();edit(s);}catch(Exception e){toast("좌표를 읽지 못했습니다");}}
-        else if(!testing)render();if(!testing&&SetupFlow.active(this)&&MacroService.get()!=null&&!MacroService.get().running)MacroService.get().controller().setVisible(false);connectionUi.removeCallbacks(watchConnection);connectionUi.postDelayed(watchConnection,800);
-    }
-    private void font(View v){Ui.font(v);}
-    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);if(i.getBooleanExtra("watch",false))tab=4;else if(i.getBooleanExtra("settings",false))tab=3;macro=Store.load(this);render();}
-    private void save(){Store.save(this,macro);}
-    private TextView text(LinearLayout parent,String value,int sp,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(sp);t.setTextColor(color);t.setPadding(0,0,0,0);LinearLayout.LayoutParams textSize=new LinearLayout.LayoutParams(-2,-2);if(parent.getOrientation()==LinearLayout.VERTICAL){textSize.width=-1;textSize.bottomMargin=dp(8);}parent.addView(t,textSize);return t;}
-    private Button button(LinearLayout box,String label,Runnable click){
-        Button b=Ui.button(this,label);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(4),0,dp(4));box.addView(b,p);b.setOnClickListener(v->click.run());return b;
-    }
-    private LinearLayout row(LinearLayout box){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.HORIZONTAL);box.addView(r,new LinearLayout.LayoutParams(-1,-2));return r;}
-    // 좁은 화면과 큰 글꼴에서는 긴 한글 버튼을 위아래로 배치합니다.
-    private boolean stackedActions(){return getResources().getConfiguration().screenWidthDp<400||getResources().getConfiguration().fontScale>1.15f;}
-    private LinearLayout.LayoutParams actionSize(LinearLayout row){boolean stacked=stackedActions();row.setOrientation(stacked?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(stacked?-1:0,-2,stacked?0:1);p.setMargins(stacked?0:dp(4),dp(4),stacked?0:dp(4),dp(4));return p;}
-    private void halfButton(LinearLayout r,String label,Runnable click){Button b=button(r,label,click);b.setLayoutParams(actionSize(r));}
-    private LinearLayout card(LinearLayout parent){
-        LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(16),dp(16),dp(16),dp(16));c.setBackground(Ui.outline(this,Ui.card(this),16));
-        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));parent.addView(c,p);return c;
-    }
-
-    private void content(View v){v.setOnApplyWindowInsetsListener((view,insets)->{if(Build.VERSION.SDK_INT>=35){android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());view.setPadding(view.getPaddingLeft(),bars.top,view.getPaddingRight(),bars.bottom);}return insets;});setContentView(v);v.post(()->{WindowInsetsController bars=getWindow().getInsetsController();if(bars!=null){int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;bars.setSystemBarsAppearance(Ui.dark(this)?0:mask,mask);}});}
-    private void render(){
-        if(pageScroll!=null&&pagePositionReady&&renderedTab>=0)pagePositions.put(renderedTab,pageScroll.getScrollY());boolean changedTab=renderedTab!=tab;renderedTab=tab;
-        testing=false;dockProgress=null;dockTiming=null;detailTiming=null;detailPerformance=null;executionDock=null;pauseContinue=null;blue=Ui.accentInk(this);ink=Ui.ink(this);muted=Ui.muted(this);
-        getWindow().setStatusBarColor(Ui.bg(this));getWindow().setNavigationBarColor(Ui.bg(this));
-        int lightBars=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;int barFlags=getWindow().getDecorView().getSystemUiVisibility();getWindow().getDecorView().setSystemUiVisibility(Ui.dark(this)?barFlags&~lightBars:barFlags|lightBars);
-        LinearLayout shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);shell.setFocusableInTouchMode(true);shell.setDescendantFocusability(ViewGroup.FOCUS_BEFORE_DESCENDANTS);shell.setBackgroundColor(Ui.bg(this));
-        LinearLayout header=form();header.setPadding(dp(getResources().getConfiguration().screenWidthDp<360?16:24),dp(8),dp(getResources().getConfiguration().screenWidthDp<360?16:24),dp(8));shell.addView(header);
-        LinearLayout brand=row(header);brand.setGravity(Gravity.CENTER_VERTICAL);ImageView mark=new ImageView(this);mark.setImageResource(R.drawable.ic_macro);mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LinearLayout.LayoutParams markSize=new LinearLayout.LayoutParams(dp(30),dp(30));markSize.setMargins(0,0,dp(10),0);brand.addView(mark,markSize);TextView logo=text(brand,"PXE",19,ink);logo.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
-        boolean connected=MacroService.get()!=null;shownConnected=connected;
-        state=text(brand,connected?"연결됨":"연결하기",12,connected?blue:muted);state.setGravity(Gravity.CENTER);state.setMinHeight(dp(48));state.setPadding(dp(12),0,dp(12),0);state.setBackground(Ui.ripple(this,Color.TRANSPARENT,12));state.setFocusable(true);state.setContentDescription(connected?"접근성 연결됨 · 눌러 연결 설정":"접근성 연결 필요 · 눌러 연결 설정");state.setOnClickListener(v->accessibility());
-        Button shortcut=Ui.button(this,"단축창");shortcut.setTextSize(12);shortcut.setPadding(dp(12),dp(8),dp(12),dp(8));LinearLayout.LayoutParams shortcutSize=new LinearLayout.LayoutParams(-2,-2);shortcutSize.setMargins(dp(8),0,0,0);brand.addView(shortcut,shortcutSize);if(getResources().getConfiguration().screenWidthDp/getResources().getConfiguration().fontScale<300){logo.setTextSize(17);state.setPadding(dp(4),0,dp(4),0);state.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));shortcut.setPadding(dp(4),dp(8),dp(4),dp(8));shortcutSize.width=0;shortcutSize.weight=1;shortcutSize.leftMargin=dp(4);shortcut.setLayoutParams(shortcutSize);}shortcut.setOnClickListener(v->{if(service()){save();MacroService.get().showControls();moveTaskToBack(true);}});
-        Ui.PageScroll scroll=new Ui.PageScroll(this);pageScroll=scroll;pagePositionReady=false;scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);page=form();page.setPadding(dp(getResources().getConfiguration().screenWidthDp<360?16:24),dp(12),dp(getResources().getConfiguration().screenWidthDp<360?16:24),dp(32));scroll.addView(page);shell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
-        if(tab==0){
-            text(page,"글자 찾기",24,ink);text(page,"원하는 글자를 찾아 바로 터치하세요.",13,muted);space(page,16);
-            EditText word=new EditText(this);word.setText(Ui.prefs(this).getString("word","확인"));word.setHint("찾을 글자 입력");word.setSingleLine(false);word.setMaxLines(3);word.setHorizontallyScrolling(false);word.setSelectAllOnFocus(true);word.setTextSize(20);word.setTextColor(ink);word.setHintTextColor(muted);word.setPadding(dp(16),dp(16),dp(16),dp(16));word.setBackground(Ui.rounded(Ui.card(this),dp(14)));word.setMinHeight(dp(64));word.setContentDescription("찾을 글자 입력");page.addView(word,new LinearLayout.LayoutParams(-1,-2));
-            word.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){Ui.prefs(MainActivity.this).edit().putString("word",s.toString()).apply();}public void afterTextChanged(android.text.Editable e){}});
-        targetWordShortcuts(page);
-            space(page,8);CheckBox back=check(page,"없으면 뒤로가서 다시 찾기",Ui.prefs(this).getBoolean("word_back",true));back.setTextSize(13);back.setTextColor(ink);back.setOnCheckedChangeListener((v,on)->Ui.prefs(this).edit().putBoolean("word_back",on).apply());
-            space(page,16);primary(page,"글자 찾기 시작",()->quickWord(false));
-            LinearLayout actions=row(page);quietHalf(actions,"미리보기",()->quickWord(true));quietHalf(actions,"인식 설정",this::recognitionSettings);
-            space(page,12);quiet(page,"매크로에 이 글자 추가",()->{Step s=FloatingController.wordStep(this);try{s.validate(macro.steps.size()+1);macro.steps.add(s);save();tab=1;render();edit(s);}catch(Exception e){toast(e.getMessage());}});
-            space(page,16);text(page,"실행하면 3초 뒤 시작합니다.\n다른 앱에서는 화면 위 단축창을 사용하세요.",12,muted);
-        }else if(tab==4){buildWatchPage();
-        }else if(tab==1){
-            LinearLayout heading=row(page);heading.setGravity(Gravity.CENTER_VERTICAL);heading.setBaselineAligned(false);((LinearLayout.LayoutParams)heading.getLayoutParams()).bottomMargin=dp(8);TextView name=text(heading,macro.name,23,ink);name.setMinLines(1);name.setMaxLines(2);name.setEllipsize(android.text.TextUtils.TruncateAt.END);name.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));quietHalfFixed(heading,"더보기",this::macroMenu);
-            text(page,macro.steps.size()+"개 동작 · "+(macro.rounds==0?"무한 반복":macro.rounds+"회 반복"),12,muted);space(page,16);
-            LinearLayout add=row(page);halfButton(add,"동작 추가",this::chooseStep);halfButton(add,"녹화",this::record);Button addAction=(Button)add.getChildAt(0);addAction.setBackground(Ui.ripple(this,Ui.accent(this),10));addAction.setTextColor(Ui.onAccent(this));
-            space(page,12);list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);page.addView(list);refreshList();
-            space(page,12);settingRow(page,"반복 · 시간 설정",(macro.rounds==0?"무한":macro.rounds+"회")+" 반복 · 지연 시간 설정",this::settings);space(page,16);primary(page,"매크로 시작",this::start);
-        }else if(tab==2){
-            text(page,"저장한 매크로",23,ink);space(page,12);
-            LinkedHashMap<String,Macro> all=Store.library(this);if(all.isEmpty())text(page,"저장한 매크로가 없습니다.",14,muted);
-            for(String name:all.keySet())button(page,name,()->{macro=new Macro(all.get(name).json());save();tab=1;render();});
-            quiet(page,"저장본 관리",this::library);
-        }else{
-            text(page,"설정",24,ink);text(page,"화면과 실행 환경을 설정하세요.",13,muted);space(page,16);
-            settingRow(page,"화면 모드",Ui.prefs(this).getInt("theme",0)==0?"기기 설정":Ui.dark(this)?"다크":"라이트",this::themeChoice);
-            settingRow(page,"화면 위 컨트롤","크기 · 투명도 · 번호 표시",this::controlSettings);
-            settingRow(page,"접근성",connected?"연결됨":"연결 필요",this::accessibility);
-            space(page,16);text(page,"기록과 도움말",13,muted);LinearLayout resources=new LinearLayout(this);resources.setOrientation(LinearLayout.VERTICAL);page.addView(resources);
-            settingsAction(resources,"실행 기록",this::logs);settingsAction(resources,"오류 기록",this::errorLogs);settingsAction(resources,"사용법",this::help);settingsAction(resources,"인식 테스트",this::testScreen);
-            space(page,12);text(page,installedVersionLabel(),11,muted);
-        }
-        addStatusDock(shell);addNavigation(shell);content(shell);Ui.font(shell);shell.requestFocus();final int savedY=pagePositions.get(tab,0);scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){public void onLayoutChange(View view,int l,int t,int r,int b,int ol,int ot,int or,int ob){if(b<=t)return;scroll.removeOnLayoutChangeListener(this);scroll.scrollTo(0,savedY);if(pageScroll==scroll)pagePositionReady=true;}});if(changedTab)Ui.enter(page);
-    }
-    // 실행 중에는 어느 탭에서도 정지·일시정지 상태와 조작을 바로 확인할 수 있습니다.
-    private void addStatusDock(LinearLayout shell){
-        executionDock=new LinearLayout(this);executionDock.setOrientation(LinearLayout.VERTICAL);executionDock.setPadding(dp(20),dp(8),dp(20),dp(8));executionDock.setBackgroundColor(Ui.soft(this));shell.addView(executionDock,new LinearLayout.LayoutParams(-1,-2));
-        dockProgress=text(executionDock,"",14,ink);((LinearLayout.LayoutParams)dockProgress.getLayoutParams()).bottomMargin=dp(4);dockProgress.setContentDescription("실행 상태");dockProgress.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
-        dockTiming=text(executionDock,"",12,muted);((LinearLayout.LayoutParams)dockTiming.getLayoutParams()).bottomMargin=0;
-        LinearLayout controls=row(executionDock);controls.setTag("실행 제어");controls.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);controls.setBaselineAligned(false);
-        pauseContinue=button(controls,"일시정지",()->{MacroService svc=MacroService.get();if(svc==null||!svc.running)return;svc.togglePause();updateDock();});pauseContinue.setContentDescription("실행 일시정지 또는 계속 실행");pauseContinue.setLayoutParams(controlSize());
-        Button stop=button(controls,"정지",()->{MacroService svc=MacroService.get();if(svc!=null)svc.stop();updateDock();});stop.setContentDescription("실행 정지");stop.setLayoutParams(controlSize());buttonIcon(stop,R.drawable.pxe_control_stop);
-        updateDock();
-    }
-    private LinearLayout.LayoutParams controlSize(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(dp(4),dp(4),dp(4),0);return p;}
-    private void buttonIcon(Button b,int resource){android.graphics.drawable.Drawable icon=androidx.appcompat.content.res.AppCompatResources.getDrawable(this,resource).mutate();icon.setTint(ink);icon.setBounds(0,0,dp(18),dp(18));b.setCompoundDrawablesRelative(icon,null,null,null);b.setCompoundDrawablePadding(dp(8));}
-    private void updateDock(){
-        MacroService svc=MacroService.get();if(detailTiming!=null)Ui.textIfChanged(detailTiming,svc==null?"접근성을 연결하면 실행 시간이 표시됩니다.":svc.timingText());if(detailPerformance!=null)Ui.textIfChanged(detailPerformance,svc==null?"실행하면 단계별 측정이 표시됩니다.":svc.performanceText());if(executionDock==null)return;
-        boolean running=svc!=null&&svc.running;executionDock.setVisibility(running?View.VISIBLE:View.GONE);if(!running)return;
-        Ui.textIfChanged(dockProgress,svc.paused?"일시정지 중 · 계속 실행":"실행 중");
-        Ui.textIfChanged(dockTiming,svc.progressText());
-        Ui.textIfChanged(pauseContinue,svc.paused?"계속 실행":"일시정지")
```
