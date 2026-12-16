package kr.yunseok.touchmacro;
import android.accessibilityservice.*;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.*;
public class MacroService extends AccessibilityService {
    private static volatile java.lang.ref.WeakReference<MacroService> current=new java.lang.ref.WeakReference<>(null);
    public static MacroService get(){return current.get();}
    private final Handler ui=new Handler(Looper.getMainLooper());
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final QueryLane screenReader=new QueryLane();
    private final QueryLane windowReader=new QueryLane();
    private final WindowPackages windowPackages=new WindowPackages();
    interface WindowSource {List<WindowPackages.Window> read();}
    private WindowSource windowSource=this::windowSnapshot;
    interface ScreenSource {ArrayList<Hit> read(long token)throws Exception;}
    private ScreenSource accessibilitySource=this::accessibleSnapshot;
    private volatile boolean accessibleFallback=false;
    private volatile long queryStartedAt=0;
    private final CapturePacer capturePacer=new CapturePacer(SystemClock.elapsedRealtime(),CapturePacer.minimumForSdk(Build.VERSION.SDK_INT));
    private final CaptureRequests captureRequests=new CaptureRequests();
    private final AtomicReference<RecognitionRequest> pendingRecognition=new AtomicReference<>();
    private volatile String capturePhase="";
    private volatile String windowPhase="";
    private final ThreadLocal<OverlaySnapshot> captureOverlay=new ThreadLocal<>();
    private volatile String recognitionPhase="";
    private volatile String recognitionStage="",requestedSource="",actualSource="",recognitionNote="";
    interface ScreenshotSource {void take(java.util.concurrent.Executor executor,TakeScreenshotCallback callback);}
    private ScreenshotSource screenshotSource=(executor,callback)->takeScreenshot(Display.DEFAULT_DISPLAY,executor,callback);
    private final AtomicLong generation=new AtomicLong();private final AtomicLong pauseRevision=new AtomicLong();private final AtomicLong windowRevision=new AtomicLong();private volatile String lastCaptureWindowEvent="";
    public volatile boolean running=false, paused=false, watching=false; public volatile int watchCompleted=0; public volatile String watchPhase=""; private volatile long watchNextRefresh=0;
    public volatile String status="준비";
    private WindowManager wm;private FloatingController controller;
    private volatile long startedAt=0,finishedAt=0,cycleStartedAt=0,lastCycleMs=0,delayUntil=0;
    private volatile String liveAction="준비";
    private volatile String lastAction="";
    private volatile int currentPriority=0;
    private volatile int hudRound=0,hudTotal=0,hudCompletedRounds=0;
    private volatile long hudCompletionSerial;
    private volatile Macro singleWordRun;
    private volatile String activeTargetWord="";
    private volatile long pauseStartedAt=0,pausedTotalMs=0;
    private volatile long lastRecognizedAt;
    private static final java.time.format.DateTimeFormatter HUD_CLOCK=java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss",Locale.KOREA);
    private volatile ExecutionMetrics executionMetrics=new ExecutionMetrics();
    private final ArrayDeque<String> logs=new ArrayDeque<>();
    private volatile TextRecognizer recognizer;private volatile OcrInput lastOcrInput;
    private int initialW,initialH;
    private volatile boolean destroyed=false,connected=false;private boolean logUpdateQueued=false;
    private ErrorJournal errorJournal;
    private void notification(){if(controller!=null)controller.show();}
    private void clearNotification(){}
    @Override protected synchronized void onServiceConnected(){if(controller!=null)controller.dispose();if(recognizer!=null)recognizer.close();connected=true;current=new java.lang.ref.WeakReference<>(this);errorJournal=new ErrorJournal(getFilesDir());wm=(WindowManager)getSystemService(WINDOW_SERVICE);controller=new FloatingController(this);recognizer=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());log("접근성 서비스 연결됨");}
    boolean connectionActive(){return connected&&!destroyed&&get()==this;}
    private void releaseConnection(String reason){
        connected=false;if(get()==this)current=new java.lang.ref.WeakReference<>(null);stop();if(controller!=null)controller.dispose();if(!reason.isEmpty())log(reason);
    }
    @Override public boolean onUnbind(Intent intent){releaseConnection("접근성 연결 해제됨");return super.onUnbind(intent);}
    void overlayTokenInvalid(WindowManager.BadTokenException error){
        recordError("ACCESSIBILITY_OVERLAY_TOKEN_INVALID",error.toString());releaseConnection("접근성 창 연결을 사용할 수 없어 정지 · PXE 접근성을 다시 켜세요");
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(event==null)return;
        int type=event.getEventType(),id=event.getWindowId();long time=event.getEventTime();
        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED){lastCaptureWindowEvent="type="+type+", changes="+event.getWindowChanges()+", content="+event.getContentChangeTypes()+", id="+id+", event="+time+", receive="+SystemClock.uptimeMillis()+", package="+event.getPackageName();}
        // 창 전환 뒤 대기열에 남은 글자 터치 허가를 메인 스레드에서 기다림 없이 폐기합니다.
        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)windowRevision.incrementAndGet();
        if(type==AccessibilityEvent.TYPE_WINDOWS_CHANGED){if((event.getWindowChanges()&AccessibilityEvent.WINDOWS_CHANGE_REMOVED)!=0)windowPackages.remove(id,time);return;}
        if(type==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED||type==AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED){CharSequence name=event.getPackageName();if(name!=null)windowPackages.observe(id,name.toString(),time);}
    }
    @Override public void onInterrupt(){
        // This callback stops accessibility feedback. Connection loss is handled by onUnbind/onDestroy.
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration cfg){super.onConfigurationChanged(cfg);if(running){stop();log("화면 방향 변경 · 정지");}if(controller!=null){controller.cancelRegion();if(controller.recording)controller.endRecording();controller.refresh();}}
    @Override public synchronized void onDestroy(){
        destroyed=true;releaseConnection("");if(recognizer!=null)recognizer.close();worker.shutdownNow();screenReader.close();windowReader.close();super.onDestroy();
    }
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private void font(View v){if(v instanceof TextView)((TextView)v).setTypeface(getResources().getFont(R.font.nanum_gothic_bold));if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)font(((ViewGroup)v).getChildAt(i));}
    public synchronized String logText(){return String.join("\n",logs);}
    public synchronized void log(String s){
        String line=new java.text.SimpleDateFormat("HH:mm:ss",Locale.KOREA).format(new java.util.Date())+"  "+s;
        logs.addLast(line);while(logs.size()>150)logs.removeFirst();status=s;
        if(!logUpdateQueued){logUpdateQueued=true;ui.postDelayed(()->{synchronized(MacroService.this){getSharedPreferences("macros",0).edit().putString("last_log",String.join("\n",logs)).apply();logUpdateQueued=false;}if(connectionActive()&&controller!=null)controller.update();},250);}
    }
    public FloatingController controller(){return controller;}
    private void recordError(String kind){recordError(kind,recognitionDetail());}
    private void recognitionStage(String stage){recognitionStage=stage;requestedSource="";actualSource="";recognitionNote="";}
    private String recognitionDetail(){return requestedSource.isEmpty()?"":"recognition_stage="+recognitionStage+", requested_source="+requestedSource+", actual_source="+actualSource;}
    private String recognitionSummary(){return actualSource.isEmpty()?"":recognitionStage+" · "+("ACCESS".equals(actualSource)?"화면 정보":"한글 OCR")+("AUTO".equals(requestedSource)?" (자동)":"")+(recognitionNote.isEmpty()?"":" · "+recognitionNote);}
    private String recognitionFailure(Exception error){String message=error.getMessage()==null?error.toString():error.getMessage();String summary=recognitionSummary();return message+(summary.isEmpty()?"":" · "+summary);}
    private void recordError(String kind,String detail){
        try{if(errorJournal!=null)errorJournal.append(kind,"실행="+running+", 일시정지="+paused+", 캡처대기="+captureRequests.size()+", 인식대기="+(pendingRecognition.get()!=null)+", 단계="+(watching?watchPhase:liveAction)+(detail.isEmpty()?"":"\n"+detail));}
        catch(java.io.IOException e){log("오류 기록 파일 저장 실패 · 저장 공간을 확인하세요");}
    }
    private String errorKind(Exception error){
        for(Throwable cause=error;cause!=null;cause=cause.getCause()){
            if(cause instanceof CaptureFailure)return "OCR_CAPTURE_ERROR_"+((CaptureFailure)cause).error;
            if(cause instanceof ScreenReadFailure)return ((ScreenReadFailure)cause).recoverable?"SCREEN_INFORMATION_TIMEOUT":"SCREEN_INFORMATION_ERROR";
        }
        String message=error.getMessage()==null?"":error.getMessage();
        if(message.contains("OCR 인식 응답"))return "OCR_RECOGNITION_TIMEOUT";
        if(message.contains("대상 앱 창 확인"))return "TARGET_WINDOW_TIMEOUT";
        return "RUN_STOP_"+error.getClass().getSimpleName();
    }
    public String activePackage(){return windowPackages.resolve(windowSource.read(),getPackageName());}
    private List<WindowPackages.Window> windowSnapshot(){
        List<AccessibilityWindowInfo> windows=getWindows();ArrayList<WindowPackages.Window> result=new ArrayList<>();
        try{for(AccessibilityWindowInfo window:windows)result.add(new WindowPackages.Window(window.getId(),window.getType(),window.isActive(),window.isFocused()));}
        finally{for(AccessibilityWindowInfo window:windows)window.recycle();}return result;
    }
    private int foregroundWindowId=-1;
    private String foregroundPackage(long token)throws Exception{
        try{
            while(true){
                ready(token);long revision=pauseRevision.get();
                // 취소할 수 없는 이전 조회가 끝나기 전에 새 조회를 쌓지 않습니다.
                while(windowReader.busy()){windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";sleep(70,token);}
                CompletableFuture<List<WindowPackages.Window>> result=windowReader.submit(windowSource::read);
                long started=activeTime();boolean reported=false;
                try{
                    while(true){
                        ready(token);if(revision!=pauseRevision.get())break;
                        try{
                            List<WindowPackages.Window> windows=result.get(70,TimeUnit.MILLISECONDS);
                            ready(token);if(revision!=pauseRevision.get())break;
                            WindowPackages.Resolution active=windowPackages.identify(windows,getPackageName());
                            foregroundWindowId=active.id();
                            return active.name();
                        }catch(TimeoutException waiting){
                            if(activeTime()-started>=1500){
                                windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";
                                if(!reported){recordError("TARGET_WINDOW_DELAY");reported=true;}
                            }
                        }catch(ExecutionException failed){
                            Throwable cause=failed.getCause();throw new IllegalStateException(cause.getMessage(),cause);
                        }
                    }
                }finally{result.cancel(false);}
            }
        }finally{windowPhase="";}
    }
    public boolean hasRunStats(){return startedAt>0;}
    private synchronized long activeTime(){long now=SystemClock.elapsedRealtime();return now-pausedTotalMs-(paused&&pauseStartedAt>0?Math.max(0,now-pauseStartedAt):0);}
    private synchronized boolean resetStats(long token){
        // 이전 실행의 제한 시간은 확인하지 않고, 정지한 큐 작업의 초기화부터 차단합니다.
        if(token!=generation.get()||!connectionActive()||!running)return false;
        startedAt=SystemClock.elapsedRealtime();finishedAt=0;cycleStartedAt=0;lastCycleMs=0;delayUntil=0;currentPriority=0;liveAction="시작 준비";lastAction="";
        if(!paused)pauseStartedAt=0;else if(pauseStartedAt==0)pauseStartedAt=startedAt;
        pausedTotalMs=0;captureOverlay.remove();lastRecognizedAt=0;executionMetrics=new ExecutionMetrics();recognitionStage("");return true;
    }
    private void finishStats(){executionMetrics.finish(activeTime());finishedAt=SystemClock.elapsedRealtime();delayUntil=0;}
    public String performanceText(){
        ExecutionMetrics metrics=executionMetrics;
        ExecutionMetrics.Snapshot measured=metrics.snapshot(activeTime());
        String total=String.format(Locale.KOREA,"전체 · OCR %d회 %.1f초 · 캡처 %.1f초\n설정 대기 %.1f초",
                measured.ocrCount,measured.ocrMs/1000.0,measured.captureMs/1000.0,measured.configuredMs/1000.0);
        ExecutionMetrics.Cycle last=metrics.lastCycle();
        long[] recent=metrics.recentDurations();
        if(last==null||recent.length==0)return total;
        double median=(recent[(recent.length-1)/2]+recent[recent.length/2])/2000.0;
        return String.format(Locale.KOREA,"최근 %d회 중앙값 %.1f초 · %.1f~%.1f초\n직전 %.1f초 · OCR %.1f초 · 캡처 %.1f초 · 설정 대기 %.1f초\n%s",
                recent.length,median,recent[0]/1000.0,recent[recent.length-1]/1000.0,last.activeMs/1000.0,
                last.ocrMs/1000.0,last.captureMs/1000.0,last.configuredMs/1000.0,total);
    }
    String hudLastRecognition(){
        long last=lastRecognizedAt;
        return last==0?"—":HUD_CLOCK.format(java.time.Instant.ofEpochMilli(last).atZone(java.time.ZoneId.systemDefault()));
    }
    private String remainingText(long ms){long seconds=Math.max(0,(ms+999)/1000);return seconds>=60?(seconds/60)+"분 "+(seconds%60)+"초":seconds+"초";}
    public String progressText(){
        String phase=watching&&!watchPhase.equals("매크로 실행")?watchPhase:liveAction;
        if(watching&&currentPriority>0)phase=currentPriority+"순위 · "+phase;
        if(running&&queryStartedAt>0)phase+=" · 화면 정보 읽는 중 "+String.format(Locale.KOREA,"%.1f초",(SystemClock.elapsedRealtime()-queryStartedAt)/1000.0);
        if(running&&!windowPhase.isEmpty())phase+=" · "+windowPhase;
        if(running&&!capturePhase.isEmpty())phase+=" · "+capturePhase+(delayUntil>SystemClock.elapsedRealtime()?" · "+remainingText(delayUntil-SystemClock.elapsedRealtime()):"");
        if(running&&!recognitionPhase.isEmpty())phase+=" · "+recognitionPhase;
        if(running&&!actualSource.isEmpty())phase+=" · "+recognitionSummary();
        if(!running)phase=status;if(paused)return "일시정지 · "+phase;
        boolean refreshWait=watching&&(watchPhase.equals("완료 후 쉬는 중")||watchPhase.equals("새로고침 대기")||watchPhase.equals("중복 차단 · 사라짐 대기"));
        if(refreshWait)phase+=" · 새로고침까지 "+remainingText(watchNextRefresh-SystemClock.elapsedRealtime());
        else if(running&&delayUntil>SystemClock.elapsedRealtime()&&(!watching||watchPhase.equals("매크로 실행")||watchPhase.startsWith("새로고침")||watchPhase.equals("시작 대기")||watchPhase.startsWith("뒤로가기 완료")))phase+=" · "+String.format(Locale.KOREA,"%.1f초 남음",(delayUntil-SystemClock.elapsedRealtime())/1000.0);
        return phase+(lastAction.isEmpty()?"":"\n직전: "+lastAction);
    }
    String hudPhase(){
        if(paused)return "일시정지";
        if(!running)return status;
        String phase=watching&&!"매크로 실행".equals(watchPhase)?watchPhase:liveAction;
        if(phase.startsWith("화면 가림 해소 대기"))return "가림 해소 대기";
        if(phase.startsWith("대상 앱 확인 대기"))return "대상 앱 확인";
        if(phase.startsWith("매크로 ")&&phase.contains(" · "))return phase.substring(phase.indexOf(" · ")+3);
        if(phase.startsWith("다음 글자 대기")||phase.startsWith("다음 글자 조건"))return "글자 기다리는 중";
        if(watching&&currentPriority>0&&!"매크로 실행".equals(watchPhase))return currentPriority+"순위 · "+phase;
        return phase;
    }
    String hudReader(){
        if(!running||paused)return "—";
        if(!windowPhase.isEmpty())return "대상 화면 확인";
        if(!capturePhase.isEmpty())return capturePhase.contains("복구")?"캡처 복구":"OCR 캡처";
        if(!recognitionPhase.isEmpty())return recognitionPhase.contains("복구")?"인식 복구":recognitionPhase.contains("화면 정보")?"화면 정보 대기":"글자 읽는 중";
        if(queryStartedAt>0||"ACCESS".equals(actualSource))return "화면 정보";
        if("OCR".equals(actualSource))return "한글 OCR";
        return "—";
    }
    String hudPrevious(){return lastAction.isEmpty()?"—":lastAction;}
    String hudNext(){
        if(!running||paused)return "—";
        long now=SystemClock.elapsedRealtime();
        if(watching&&("완료 후 쉬는 중".equals(watchPhase)||"새로고침 대기".equals(watchPhase)||watchPhase.startsWith("중복 차단")))
            return "새로고침 "+remainingText(watchNextRefresh-now);
        return delayUntil>now?remainingText(delayUntil-now):"—";
    }
    String hudCycle(){
        long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime();
        long elapsed=cycleStartedAt==0?0:Math.max(0,now-cycleStartedAt);
        return String.format(Locale.KOREA,"%.1f초 · 직전 %s",elapsed/1000.0,lastCycleMs==0?"—":String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0));
    }
    String hudTotal(){
        long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime();
        long elapsed=startedAt==0?0:Math.max(0,now-startedAt);
        return (elapsed/60000)+"분 "+(elapsed/1000%60)+"초 · "+watchCompleted+"바퀴";
    }
    public String timingText(){long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime(),total=startedAt==0?0:Math.max(0,now-startedAt),cycle=cycleStartedAt==0?0:Math.max(0,now-cycleStartedAt);return "이번 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",cycle/1000.0)+" · 직전 "+(lastCycleMs==0?"—":String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0))+"\n전체 경과 "+(total/60000)+"분 "+(total/1000%60)+"초 · 완료 "+watchCompleted+"바퀴";}
    // 설정 안내가 숨겼던 컨트롤도 실제 실행 중에는 정지 접근을 복원합니다.
    public void showControls(){ui.post(()->{if(connectionActive()&&controller!=null){controller.show();if(running)controller.setVisible(true);}});}
    public void hideControls(){ui.post(()->{if(controller!=null)controller.close();});}
    public void pickPoint(){ui.post(()->controller.beginPoint());}
    public int[] size(){android.util.DisplayMetrics m=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(m);return new int[]{m.widthPixels,m.heightPixels};}
    public synchronized void togglePause(){if(!running)return;paused=!paused;if(paused)pauseStartedAt=SystemClock.elapsedRealtime();else if(pauseStartedAt>0){long duration=SystemClock.elapsedRealtime()-pauseStartedAt;pausedTotalMs+=duration;if(watching)watchNextRefresh+=duration;pauseStartedAt=0;}pauseRevision.incrementAndGet();log(paused?"일시정지":"계속 실행");}
    public String clockText(){if(watching&&!watchPhase.equals("매크로 실행")){long seconds=Math.max(0,(watchNextRefresh-SystemClock.elapsedRealtime()+999)/1000);return "탐지 "+watchCompleted+"회 · "+watchPhase+" · 새로고침 "+seconds+"초";}if(!running)return Store.load(this).steps.size()+"개 동작 · "+(controller!=null&&controller.recording?"녹화 중":"준비");long elapsed=Math.max(0,SystemClock.elapsedRealtime()-startedAt)/1000;String time=String.format(Locale.KOREA,"%02d:%02d:%02d",elapsed/3600,elapsed/60%60,elapsed%60);return time;}
    public void replayRecorded(Step step,Runnable complete){
        try{GestureDescription g=description(GesturePaths.forStep(step),size()[0],size()[1],0);if(!dispatchGesture(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){complete.run();}@Override public void onCancelled(GestureDescription d){log("녹화 제스처 재생 취소");complete.run();}},ui)){log("녹화 제스처 재생 불가");complete.run();}}catch(Exception e){log("재생 실패 · "+e.getMessage());complete.run();}
    }
    private void resetGestureForRun(long token){ui.post(()->{if(token==generation.get()&&running&&connectionActive()&&controller!=null)controller.finishGesture();});}
    public synchronized void start(Macro original){
        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
        if(running)return;if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");original.validate();
        Macro m=new Macro(original.json());singleWordRun=null;activeTargetWord="";long token=generation.incrementAndGet();accessibleFallback=false;running=true;paused=false;resetGestureForRun(token);showControls();notification();
        worker.execute(()->run(m,token));
    }
    // 잘못된 새 설정은 현재 실행을 끊지 않고, 유효할 때만 이전 세대를 폐기합니다.
    public synchronized void restart(Macro original){
        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
        Macro next=new Macro(original.json());next.validate();
        if(running)stop();start(next);
    }
    public synchronized void restartWatch(WatchConfig original){
        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
        WatchConfig next=new WatchConfig(original.json());WatchStore.resolveTargets(this,next);
        if(running)stop();startWatch(next);
    }
    // 사용자 매크로 이름과 무관하게 단독 글자 화면의 시작 경로에서만 표시합니다.
    public synchronized void restartWord(Macro original){
        Macro next=new Macro(original.json());next.validate();
        if(next.steps.size()!=1||!java.util.Arrays.asList("TEXT_TAP","TEXT_CHECK").contains(next.steps.get(0).type))throw new IllegalArgumentException("단독 글자 동작을 확인하세요");
        restart(next);singleWordRun=new Macro(next.json());activeTargetWord=next.steps.get(0).text;
    }
    long hudCompletionSerial(){return hudCompletionSerial;}
    boolean hudProgressProblem(){
        String message=status;
        if(message.startsWith("탐지 중단")||message.startsWith("중단"))return true;
        return running&&(capturePhase.contains("복구")||recognitionPhase.contains("복구")
                ||capturePhase.startsWith("캡처 간격 조정")||!windowPhase.isEmpty());
    }
    int completedRounds(){return hudCompletedRounds;}
    int plannedRounds(){return hudTotal;}
    public String compactCounter(){return Math.max(0,hudRound)+"/"+(hudTotal==0?"∞":hudTotal);}
    String activeTargetWord(){return running?activeTargetWord:"";}
    // 새 글자와 실행 준비를 먼저 확인한 뒤 한 번의 저장과 새 실행으로 교체합니다.
    public synchronized void replaceTargetWord(String text){
        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
        WatchConfig next=WatchStore.load(this);next.selectSingleText(text);next.validate();
        Step single=FloatingController.wordStep(this);single.text=text;single.validate(1);
        boolean replaceWatch=running&&watching;Macro replacement=running&&singleWordRun!=null?new Macro(singleWordRun.json()):null;
        if(replaceWatch){if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");WatchStore.resolveTargets(this,next);}
        if(replacement!=null){replacement.steps.get(0).text=text;replacement.validate();}
        if(!Ui.prefs(this).edit().putString("word",text).putString("watch_config",next.json().toString()).commit())throw new IllegalStateException("찾을 글자를 저장하지 못했습니다");
        if(replaceWatch)restartWatch(next);else if(replacement!=null)restartWord(replacement);
        else if(controller!=null)controller.update();
    }
    long windowEpoch(){return windowRevision.get();}
    String windowEventDetail(){return lastCaptureWindowEvent;}
    long runRevision(){return generation.get();}
    public synchronized void stop(){generation.incrementAndGet();if(running)finishStats();running=false;paused=false;watching=false;watchPhase="";clearNotification();log("정지");}
    private void check(long token)throws Exception {
        if(token!=generation.get()||!connectionActive())throw new CancellationException();
        if(!((PowerManager)getSystemService(POWER_SERVICE)).isInteractive())throw new IllegalStateException("화면이 꺼져 실행을 중단했습니다");
        if(((KeyguardManager)getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked())throw new IllegalStateException("잠금 화면에서는 실행할 수 없습니다");
        int[] s=size();if(initialW>0&&(initialW!=s[0]||initialH!=s[1]))throw new IllegalStateException("화면 방향이 바뀌었습니다. 같은 방향에서 다시 실행하세요");
    }
    private void ready(long token)throws Exception{check(token);while(paused){Thread.sleep(70);check(token);}}
    private void sleep(long ms,long token)throws Exception{
        long remaining=ms;delayUntil=SystemClock.elapsedRealtime()+remaining;try{while(remaining>0){ready(token);delayUntil=SystemClock.elapsedRealtime()+remaining;long chunk=Math.min(70,remaining),before=SystemClock.elapsedRealtime();Thread.sleep(chunk);if(!paused)remaining-=Math.max(1,SystemClock.elapsedRealtime()-before);}ready(token);}finally{delayUntil=0;}
    }
    private void configuredSleep(long ms,long token)throws Exception{ExecutionMetrics measured=executionMetrics;measured.beginConfigured(activeTime(),0);try{sleep(ms,token);}finally{measured.endConfigured(activeTime());}}
    private <T> T await(CompletableFuture<T> f,long token,long max)throws Exception{
        return awaitResponse(f,token,max);
    }
    private <T> T await(CompletableFuture<T> f,long token,long max,String timeoutMessage)throws Exception{
        long activeElapsed=0,last=SystemClock.elapsedRealtime();
        while(true){check(token);long now=SystemClock.elapsedRealtime();if(!paused)activeElapsed+=now-last;last=now;try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException e){if(activeElapsed>max){ResponseTimeout timeout=new ResponseTimeout(timeoutMessage);f.completeExceptionally(timeout);throw timeout;}}catch(ExecutionException e){Throwable cause=e.getCause();throw new IllegalStateException(cause.getMessage(),cause);}}
    }
    private static final class ConfiguredTextWait extends IllegalStateException {ConfiguredTextWait(String message){super(message);}}
    private static final class ResponseTimeout extends IllegalStateException {ResponseTimeout(String message){super(message);}}
    private static final class ScreenQueryDelay extends IllegalStateException {ScreenQueryDelay(){super("화면 정보 응답 지연");}ScreenQueryDelay(String message){super(message);}}
    private <T> T awaitResponse(CompletableFuture<T> f,long token,long warning)throws Exception{
        long started=activeTime();boolean reported=false;try{while(true){ready(token);try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException waiting){if(!reported&&activeTime()-started>=warning){recordError("UI_RESPONSE_DELAY");log("화면 처리 응답 대기 · 중복 터치 없이 대기 · 정지 가능");reported=true;}}catch(ExecutionException failed){Throwable cause=failed.getCause();if(cause instanceof CancellationException)throw (CancellationException)cause;if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw new IllegalStateException(cause.getMessage(),cause);}}}finally{f.cancel(false);}
    }
    private <T> T onUi(Callable<T> action,long token)throws Exception{
        ready(token);CompletableFuture<T> f=new CompletableFuture<>();Runnable task=new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}f.complete(action.call());}catch(Exception e){f.completeExceptionally(e);}}};ui.post(task);return awaitResponse(f,token,5000);
    }
    private <T> T readScreen(Callable<T> action,long token,long budget)throws Exception{
        ready(token);queryStartedAt=SystemClock.elapsedRealtime();
        CompletableFuture<T> result=null;
        try{
            // 글자 교체 직후 이전 세대의 플랫폼 조회가 끝날 때까지 기다리고 새 조회를 쌓지 않습니다.
            long started=activeTime();
            while(screenReader.busy()){ready(token);if(activeTime()-started>=budget)throw new ScreenQueryDelay();sleep(70,token);}
            result=screenReader.submit(()->{check(token);return action.call();});
            return await(result,token,Math.max(1,budget-(activeTime()-started)),"화면 정보 조회 응답 지연");
        }
        catch(CancellationException e){throw e;}
        catch(Exception e){throw new ScreenReadFailure("화면 정보 읽기 실패 ("+e.getMessage()+")",e);}
        finally{if(result!=null)result.cancel(false);queryStartedAt=0;}
    }
    private static final class ScreenReadFailure extends IllegalStateException {final boolean recoverable;ScreenReadFailure(String message,Throwable cause){super(message,cause);boolean delayed=false;for(Throwable c=cause;c!=null;c=c.getCause())if(c instanceof ResponseTimeout||c instanceof ScreenQueryDelay)delayed=true;recoverable=delayed;}}
    @SuppressWarnings("deprecation") private void run(Macro m,long token){
        PowerManager.WakeLock lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(Ui.prefs(this).getBoolean("keep_screen",true)?PowerManager.SCREEN_DIM_WAKE_LOCK:PowerManager.PARTIAL_WAKE_LOCK,"PXE:run");
        try{
            if(!resetStats(token))return;hudCompletedRounds=0;hudRound=0;hudTotal=m.rounds;int[] sz=size();initialW=sz[0];initialH=sz[1];watchCompleted=0;
            lock.acquire();
            prepareDetectionWidgets(m,null,token);
            liveAction="시작 대기";log("시작까지 "+Times.label(m.startDelay));configuredSleep(m.startDelay,token);
            runSequence(m,token);
            if(token==generation.get()){hudCompletionSerial++;log("완료");}
        }catch(CancellationException ignored){}catch(Exception e){if(token==generation.get()){recordError(errorKind(e));log("중단 · "+recognitionFailure(e));}}
        finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;paused=false;clearNotification();ui.post(()->{if(controller!=null)controller.update();});}}}
    }
    private void runSequence(Macro m,long token)throws Exception{
        runSequence(m,m.rounds,token,"","");
    }
    private record SequenceResult(boolean complete,boolean endedWithBack) {}

    private SequenceResult runSequence(Macro m,int rounds,long token,String entryTarget,String watchTarget)throws Exception{
        boolean actionsCompleted=true,endedWithBack=false;
        try{
            for(int round=1;rounds==0||round<=rounds;round++){
                ready(token);hudRound=round;hudTotal=rounds;
                if(!watching){cycleStartedAt=SystemClock.elapsedRealtime();executionMetrics.beginCycle(activeTime());}
                TextTransition pending=null;int index=round==1?m.startAt-1:0;while(index<m.steps.size()){
                    ready(token);Step s=m.steps.get(index);if(!s.enabled){index++;continue;}
                    log(round+"회 · "+(index+1)+"/"+m.steps.size()+" "+s.name());
                    Integer jump=null;for(int r=0;r<s.repeat;r++){
                        ready(token);liveAction="매크로 "+round+"/"+(rounds==0?"∞":rounds)+"회 · "+(index+1)+"번 "+s.name()+(s.repeat>1?" "+(r+1)+"/"+s.repeat:"");
                        Step nextStep=nextEnabled(m,index);StepExecution execution=new StepExecution(m.adaptiveWait,nextStep==null,AdaptiveWaitPolicy.eligible(m,s,nextStep)?nextStep:null,r==0&&pending!=null&&pending.next==s?pending:null);
                        if(visualWitness!=null&&visualWitness.step!=s)clearVisualWitness();
                        execution.entryTarget=entryTarget;
                        entryTarget="";
                        pending=null;
                        recognitionStage(s.textAction()?"실행 동작 "+(index+1):"");ExecutionMetrics measured=executionMetrics;measured.beginStep(activeTime());boolean interrupted=false;
                        try{jump=executeStep(s,token,execution);endedWithBack="BACK".equals(s.type);}
                        catch(GestureInterrupted cancelled){
                            interrupted=true;actionsCompleted=false;clearVisualWitness();sleep(150,token);
                            if(!watchTarget.isEmpty())requireRecognitionTarget(watchTarget,token);
                        }
                        finally{measured.endStep(activeTime());}
                        recognitionStage("");
                        lastAction=(index+1)+"번 "+s.name()+(interrupted?" · 입력 겹침으로 건너뜀":" 완료")+(s.repeat>1?" ("+(r+1)+"/"+s.repeat+")":"");
                        log(lastAction);
                        String next=jump!=null?(jump+1)+"번으로 이동":r+1<s.repeat?"같은 동작 반복":index+1<m.steps.size()?(index+2)+"번 "+m.steps.get(index+1).name():rounds==0||round<rounds?"다음 전체 반복":watching?"뒤로가기 준비":"매크로 완료";
                        liveAction="완료 → "+next;pending=execution.outgoing;
                        if(s.canWaitForever()&&s.immediate)ready(token);
                        else if(pending!=null&&pending.early){pending.leadingUntil=activeTime()+s.after;ready(token);}
                        else configuredSleep(s.after==0&&s.afterJitter==0?0:jitter(s.after,s.afterJitter,600000),token);
                        if(jump!=null)break;
                    }
                    index=jump==null?index+1:jump;
                }
                hudCompletedRounds=round;
                if(!watching){executionMetrics.endCycle(activeTime());lastCycleMs=SystemClock.elapsedRealtime()-cycleStartedAt;cycleStartedAt=0;watchCompleted++;}
                if(rounds==0||round<rounds){liveAction="다음 반복 대기 · "+round+"회 완료";configuredSleep(m.gap,token);}
            }
        }finally{clearOcrMemo();clearVisualWitness();}
        return new SequenceResult(actionsCompleted,endedWithBack);
    }
    private Step nextEnabled(Macro macro,int index){for(int i=index+1;i<macro.steps.size();i++)if(macro.steps.get(i).enabled)return macro.steps.get(i);return null;}
    private static final class TextTransition {
        final Step next;final String target;final long token;final boolean early;final AdaptiveWaitPolicy.Reappearance gate;
        long revision,leadingUntil;
        TextTransition(Step next,String target,long token,long revision,boolean early,boolean same){this.next=next;this.target=target;this.token=token;this.revision=revision;this.early=early;gate=same?new AdaptiveWaitPolicy.Reappearance():null;}
    }
    private static final class StepExecution {
        final boolean adaptive,last;final Step next;final TextTransition incoming;TextTransition outgoing;String entryTarget="";
        StepExecution(boolean adaptive,boolean last,Step next,TextTransition incoming){this.adaptive=adaptive;this.last=last;this.next=next;this.incoming=incoming;}
    }
    public synchronized void startWatch(WatchConfig original){
        if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
        if(running)throw new IllegalStateException("먼저 실행을 정지하세요");
        if(controller!=null&&controller.recording)throw new IllegalStateException("녹화를 먼저 끝내세요");
        WatchConfig p=new WatchConfig(original.json());WatchStore.Route[] routes=WatchStore.resolveTargets(this,p);
        singleWordRun=null;activeTargetWord=p.rule.text;long token=generation.incrementAndGet();accessibleFallback=false;watching=true;running=true;paused=false;watchCompleted=0;watchPhase="시작 대기";
        resetGestureForRun(token);showControls();ui.post(()->{if(controller!=null)controller.minimize();});
        worker.execute(()->runWatch(p,routes,token));
    }
    @SuppressWarnings("deprecation") private void runWatch(WatchConfig p,WatchStore.Route[] routes,long token){
        PowerManager.WakeLock lock=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(Ui.prefs(this).getBoolean("keep_screen",true)?PowerManager.SCREEN_DIM_WAKE_LOCK:PowerManager.PARTIAL_WAKE_LOCK,"PXE:watch");
        try(ProductPhotos photos=p.usesPhotos()?new ProductPhotos(this):null){
            if(photos!=null&&photos.entries.isEmpty())throw new IllegalStateException("상품 사진을 먼저 추가하세요");
            boolean itemState=p.wishlistProducts;
            boolean wordLocks=p.preventDuplicate&&!itemState;
            boolean searchWords=p.photoMode!=WatchConfig.PHOTO_ONLY;
            boolean combined=p.photoMode==WatchConfig.TEXT_OR_PHOTO;
            if(!resetStats(token))return;hudCompletedRounds=0;hudRound=0;hudTotal=p.repetitions;int[] sz=size();initialW=sz[0];initialH=sz[1];
            lock.acquire();
            Macro firstMacro=routes[0].macro();
            WatchStore.Route photoRoute=photos==null?null:
                searchWords&&p.anyText?new WatchStore.Route(WatchStore.resolve(this,p),p.repetitions):routes[0];
            boolean multiple=false;
            for(WatchStore.Route route:routes)if(route.macro()!=firstMacro){multiple=true;break;}
            if(photoRoute!=null&&photoRoute.macro()!=firstMacro)multiple=true;
            prepareDetectionWidgets(multiple?null:firstMacro,p,token);
            boolean usesMacroLayout=false;
            log("탐지 시작까지 "+Times.label(p.startMs)+" · 원하는 앱으로 이동하세요");sleep(p.startMs,token);
            watchNextRefresh=SystemClock.elapsedRealtime()+p.intervalSeconds*1000L;
            log("글자 탐지 중 · "+p.targetSummary());boolean armed=true;
            java.util.List<String> words=p.effectiveTexts();int wordsPerArea=words.size();
            WatchGate[] gates=new WatchGate[p.areaCount()*wordsPerArea];WatchConfig[] areaConfigs=new WatchConfig[gates.length];
            int[] firstOccurrences=itemState?new int[gates.length]:null;
            Step[] scopes=new Step[p.areaCount()];
            int[][] photoOccurrences=photos==null?null:new int[scopes.length][photos.entries.size()];
            for(int area=0;area<scopes.length;area++){
                Step areaRule=p.areaConfig(area).rule;
                for(int word=0;word<wordsPerArea;word++){
                    int index=area*wordsPerArea+word;
                    WatchConfig rule=p.detectionRule(areaRule,words.get(word));
                    areaConfigs[index]=rule;
                    gates[index]=new WatchGate(wordLocks&&WatchStore.blocked(this,rule));
                    if(firstOccurrences!=null)firstOccurrences[index]=rule.rule.occurrence;
                }
                scopes[area]=areaConfigs[area*wordsPerArea].rule;
            }
            long observedRevision=pauseRevision.get();
            int regionRetry=0,incompleteSweeps=0;
            boolean compactRetries=OcrInput.hasCompactScope(scopes,initialW,initialH);
            boolean[] savedAreas=new boolean[scopes.length];
            int knownSavedAreas=0;
            boolean skippedListCard=false,rewoundList=false,batchWorked=false;
            java.util.LinkedHashSet<Long> completedCards=new java.util.LinkedHashSet<>();
            while(true){
                ready(token);
                if(usesMacroLayout){
                    prepareDetectionWidgets(null,p,token);
                    usesMacroLayout=false;
                }
                if(observedRevision!=pauseRevision.get()){
                    for(WatchGate gate:gates)gate.interruptAbsence();
                    rewindList(areaConfigs,firstOccurrences);
                    resetPhotoPositions(photoOccurrences);
                    skippedListCard=false;rewoundList=false;regionRetry=0;incompleteSweeps=0;
                    Arrays.fill(savedAreas,false);knownSavedAreas=0;
                    observedRevision=pauseRevision.get();
                }
                String foreground=foregroundPackage(token);
                if(p.targetPackage.isEmpty()&&!foreground.isEmpty())p.targetPackage=foreground;
                if(foreground.isEmpty()||!p.targetPackage.equals(foreground)){for(WatchGate gate:gates)gate.interruptAbsence();watchPhase=foreground.isEmpty()?"대상 앱 확인 대기 · 대상 앱을 한 번 터치하세요":"대상 앱 대기";sleep(500,token);continue;}
                if(SystemClock.elapsedRealtime()>=watchNextRefresh&&!(armed&&(skippedListCard||rewoundList||batchWorked))){
                    long refreshAt=SystemClock.elapsedRealtime();watchPhase="새로고침";log("탐지 · "+(p.direction.equals("PULL_DOWN")?"아래로 당겨 새로고침":"목록 아래로 스크롤"));
                    try{gesture(50,p.swipeStartY(),50,p.swipeEndY(),ScrollMotion.DURATION_MS,token);}
                    catch(GestureInterrupted cancelled){
                        watchPhase="입력 겹침 · 목록 다시 확인";
                        watchNextRefresh=SystemClock.elapsedRealtime()+p.intervalSeconds*1000L;
                        // An interrupted refresh does not release a run that was waiting for a refresh.
                        sleep(150,token);continue;
                    }
                    lastAction="목록 새로고침 완료";watchPhase="새로고침 완료 · 화면 대기";sleep(p.settleMs,token);
                    rewindList(areaConfigs,firstOccurrences);
                    resetPhotoPositions(photoOccurrences);
                    skippedListCard=false;rewoundList=false;regionRetry=0;incompleteSweeps=0;
                    batchWorked=false;
                    Arrays.fill(savedAreas,false);knownSavedAreas=0;
                    watchNextRefresh=refreshAt+p.intervalSeconds*1000L;armed=true;
                }
                if(armed){
                    try(ScanFrame frame=new ScanFrame(p.targetPackage,OcrInput.union(scopes),true)){
                    watchPhase="글자 찾는 중";frame.regions=scopes;frame.retainCardCapture=p.wishlistProducts;
                    frame.regionRetry=regionRetry;frame.compactRetries=compactRetries;
                    long scanRevision=pauseRevision.get();Hit hit=null;int selected=-1;boolean anyBlocked=false,completeSweep=true;
                    for(int area=0;searchWords&&area<gates.length;area++){
                        if(itemState&&areaConfigs[area].rule.occurrence>100)continue;
                        watchPhase=(area/wordsPerArea+1)+"순위 확인";recognitionStage("목록 탐지 "+(area/wordsPerArea+1)+"순위");Hit candidate=find(areaConfigs[area].rule,token,frame);ready(token);
                        lastAction=(area/wordsPerArea+1)+"순위 · "+(candidate==null?"글자 없음":"글자 발견");
                        if(scanRevision!=pauseRevision.get())break;
                        if(frame.interrupted){for(WatchGate interrupted:gates)interrupted.interruptAbsence();frame.interrupted=false;completeSweep=false;}WatchGate gate=gates[area];if(candidate==null&&!frame.observed(areaConfigs[area].rule)){completeSweep=false;gate.interruptAbsence();anyBlocked|=gate.blocked();lastAction="화면 가림 대기";continue;}boolean wasBlocked=gate.blocked();
                        boolean allowed=!wordLocks||gate.observe(candidate!=null,SystemClock.elapsedRealtime(),p.rearmMs);
                        if(wordLocks&&wasBlocked&&!gate.blocked()){WatchStore.blocked(this,areaConfigs[area],false);log((area/wordsPerArea+1)+"순위 글자 사라짐 확인 · 다시 나타나면 실행");}
                        anyBlocked|=gate.blocked();if(allowed&&candidate!=null){hit=candidate;selected=area;break;}
                    }
                    ready(token);if(scanRevision!=pauseRevision.get()){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
                    if(!p.targetPackage.equals(foregroundPackage(token))){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
                    PhotoSelection lead=findPhoto(photos,photoOccurrences,scopes,0,
                        hit==null?scopes.length:selected/wordsPerArea,frame,p.targetPackage,token,scanRevision);
                    if(lead!=null){selected=lead.priority*wordsPerArea;hit=lead.hit;}
                    watchPhase=anyBlocked?"중복 차단 · 사라짐 대기":"글자 찾는 중";
                    if(hit==null&&frame.text!=null&&!frame.interrupted&&(compactRetries||scopes.length>1)){
                        int passes=compactRetries?OcrInput.SMALL_TEXT_RETRIES+3:3;
                        regionRetry=itemState&&knownSavedAreas==scopes.length?0:(regionRetry+1)%passes;
                    }
                    if(hit!=null||completeSweep)incompleteSweeps=0;
                    else if(++incompleteSweeps>=3&&SystemClock.elapsedRealtime()>=watchNextRefresh){
                        // Allow the configured refresh to recover a persistently obscured list.
                        skippedListCard=false;rewoundList=false;
                        if(batchWorked&&p.waitForRefresh)watchNextRefresh=SystemClock.elapsedRealtime()+p.cooldownMs;
                        batchWorked=false;
                    }
                    if(hit==null&&itemState&&completeSweep&&regionRetry==0&&(skippedListCard||rewoundList||batchWorked)){
                        rewindList(areaConfigs,firstOccurrences);
                        resetPhotoPositions(photoOccurrences);
                        Arrays.fill(savedAreas,false);knownSavedAreas=0;
                        skippedListCard=false;
                        if(rewoundList){
                            armed=false;
                            if(batchWorked&&p.waitForRefresh)watchNextRefresh=SystemClock.elapsedRealtime()+p.cooldownMs;
                            batchWorked=false;
                            watchPhase="목록 확인 완료 · 새로고침 대기";
                            log("1순위부터 다시 확인 완료 · 새로고침 대기");
                        }else{
                            rewoundList=true;
                            log("지정 순위 확인 완료 · 1순위부터 다시 확인");
                        }
                    }
                    if(hit!=null){
                        regionRetry=0;
                        try(ScanFrame confirmation=new ScanFrame(p.targetPackage,null,true)){
                        ScanFrame evidence=frame;
                        ready(token);
                        if(p.tapFound&&!hit.isPhoto()&&!areaConfigs[selected].rule.immediate){
                            confirmation.retainCardCapture=p.wishlistProducts;
                            confirmation.regions=scopes;
                            confirmation.regionRetry=frame.regionRetry;
                            confirmation.compactRetries=compactRetries;
                            hit=null;
                            int lastArea=itemState?gates.length-1:selected;
                            for(int area=0;area<=lastArea;area++){
                                if(gates[area].blocked()||itemState&&areaConfigs[area].rule.occurrence>100)continue;
                                Hit candidate=find(areaConfigs[area].rule,token,confirmation);
                                if(candidate==null)continue;
                                hit=candidate;selected=area;
                                break;
                            }
                            evidence=confirmation;
                            PhotoSelection checked=findPhoto(photos,photoOccurrences,scopes,0,
                                hit==null?scopes.length:selected/wordsPerArea,evidence,p.targetPackage,token,scanRevision);
                            if(checked!=null){selected=checked.priority*wordsPerArea;hit=checked.hit;}
                        }
                        ready(token);if(scanRevision!=pauseRevision.get())continue;
                        if(!p.targetPackage.equals(foregroundPackage(token))){for(WatchGate gate:gates)gate.interruptAbsence();continue;}
                        ListCard eligibleCard=null;
                        while(itemState&&hit!=null){
                            int priority=selected/wordsPerArea+1;
                            ListCard candidate=rememberListCard(hit,p.targetPackage,token,scanRevision,evidence);
                            if(candidate!=null&&!candidate.before.saved()
                                    &&(candidate.key==0||!completedCards.contains(candidate.key))){
                                eligibleCard=candidate;
                                break;
                            }
                            watchPhase=candidate==null?"찜 상태 확인 보류":"이미 찜한 상품";
                            log(priority+"순위에서 발견 · "+watchPhase);
                            if(candidate!=null){
                                if(!savedAreas[priority-1]){
                                    savedAreas[priority-1]=true;
                                    knownSavedAreas++;
                                }
                                candidate.close();
                            }
                            int priorPriority=selected/wordsPerArea;
                            if(hit.isPhoto())photoOccurrences[priorPriority][hit.photoIndex]++;
                            else areaConfigs[selected].rule.occurrence=Math.min(101,areaConfigs[selected].rule.occurrence+1);
                            skippedListCard=true;
                            hit=null;
                            if(!evidence.hasCurrentCardPixels(windowEpoch()))break;
                            // The list did not receive input. Advance its remaining ranks in this same frame.
                            for(int area=selected;searchWords&&area<gates.length;area++){
                                if(areaConfigs[area].rule.occurrence>100)continue;
                                hit=find(areaConfigs[area].rule,token,evidence);
                                if(hit!=null){selected=area;break;}
                            }
                            PhotoSelection following=findPhoto(photos,photoOccurrences,scopes,priorPriority,
                                hit==null?scopes.length:selected/wordsPerArea,evidence,p.targetPackage,token,scanRevision);
                            if(following!=null){selected=following.priority*wordsPerArea;hit=following.hit;}
                        }
                        if(hit!=null){
                            WatchStore.Route route=hit.isPhoto()?photoRoute:routes[selected%wordsPerArea];
                            Macro m=route.macro();
                            int rounds=route.rounds();
                            for(WatchGate gate:gates)gate.interruptAbsence();
                            lastRecognizedAt=System.currentTimeMillis();hudCompletedRounds=0;hudRound=0;hudTotal=rounds;currentPriority=selected/wordsPerArea+1;cycleStartedAt=SystemClock.elapsedRealtime();executionMetrics.beginCycle(activeTime());watchPhase="매크로 실행";liveAction=hit.isPhoto()?"사진 터치 · 들어가기":"글자 터치 · 들어가기";log((selected/wordsPerArea+1)+"순위에서 발견 · "+(hit.isPhoto()?hit.text:areaConfigs[selected].rule.text)+" → "+m.name+" "+rounds+"회");
                            try(ListCard card=eligibleCard){
                                frame.close();confirmation.close();
                                String entryTarget="";
                                if(p.tapFound){
                                    Step first=nextEnabled(m,m.startAt-2);
                                    boolean fastEntry=!itemState&&first!=null&&first.type.equals("TEXT_TAP")
                                        &&(first.waitForever||first.timeout>0)
                                        &&!(OcrInput.region(first,initialW,initialH).contains(hit.rect.centerX(),hit.rect.centerY())
                                            &&TextRules.prepareSearch(first.text).matches(hit.text));
                                    double x=hit.rect.exactCenterX()*100.0/initialW,y=hit.rect.exactCenterY()*100.0/initialH;
                                    gesture(x,y,x,y,100,token,p.targetPackage,scanRevision,evidence.hitStamp);
                                    if(wordLocks){WatchStore.blocked(this,areaConfigs[selected],true);gates[selected].reserve();}
                                    if(fastEntry){
                                        entryTarget=p.targetPackage;
                                        liveAction="진입 후 첫 글자 대기";
                                    }else{
                                        liveAction="들어간 화면 대기";
                                        sleep(p.entryMs,token);
                                    }
                                }else if(wordLocks){
                                    WatchStore.blocked(this,areaConfigs[selected],true);
                                    gates[selected].reserve();
                                }
                                if(multiple){
                                    usesMacroLayout=true;
                                    prepareDetectionWidgets(m,p,token);
                                }
                                configuredSleep(m.startDelay,token);
                                SequenceResult sequence=runSequence(m,rounds,token,entryTarget,p.targetPackage);
                                boolean ranAllActions=sequence.complete();
                                lastAction="매크로 "+rounds+"회 완료";liveAction="전체 반복 완료 → 뒤로가기 대기";sleep(p.beforeBackMs,token);
                                ready(token);watchPhase="뒤로가기";log("매크로 완료 · 탐지 화면으로 뒤로가기");
                                boolean returnedByMacro=card!=null&&sequence.endedWithBack();
                                if(!returnedByMacro){
                                    for(int i=0;i<p.backCount;i++){
                                        if(card!=null&&!p.targetPackage.equals(foregroundPackage(token))){
                                            log("대상 앱이 바뀌어 뒤로가기 생략");
                                            break;
                                        }
                                        global(GLOBAL_ACTION_BACK,token);
                                        lastAction="뒤로가기 "+(i+1)+"/"+p.backCount+"회 완료";
                                        watchPhase="뒤로가기 완료 · 목록 대기";
                                        sleep(p.returnMs,token);
                                    }
                                }
                                if(card!=null){
                                    if(ranAllActions&&pauseRevision.get()==scanRevision){
                                        boolean marked=markListCard(card,p.targetPackage,token,scanRevision);
                                        if((marked||combined)&&card.key!=0){
                                            completedCards.add(card.key);
                                            if(completedCards.size()>512)completedCards.remove(completedCards.iterator().next());
                                        }
                                    }else log("목록 복귀 · 입력이 취소되어 찜 생략");
                                    rewindList(areaConfigs,firstOccurrences);
                                    resetPhotoPositions(photoOccurrences);
                                    Arrays.fill(savedAreas,false);knownSavedAreas=0;
                                    skippedListCard=false;rewoundList=false;
                                }
                                executionMetrics.endCycle(activeTime());lastCycleMs=SystemClock.elapsedRealtime()-cycleStartedAt;cycleStartedAt=0;currentPriority=0;
                                if(combined)batchWorked=true;
                                boolean waitRefresh=!combined&&(p.waitForRefresh||wordLocks);
                                watchCompleted++;hudCompletionSerial++;armed=!waitRefresh;
                                if(waitRefresh)watchNextRefresh=SystemClock.elapsedRealtime()+p.cooldownMs;
                                watchPhase=waitRefresh?"완료 후 쉬는 중":"글자 찾는 중";log("탐지 "+watchCompleted+"회 완료 · 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0)+" · "+(waitRefresh?"다음 새로고침 대기":"바로 다시 탐지"));
                            }
                        }
                        }
                    }
                    }catch(StaleCapture|TargetChanged|GestureInterrupted e){cycleStartedAt=0;currentPriority=0;watchPhase="글자 찾는 중";liveAction="대상 화면 다시 확인";for(WatchGate gate:gates)gate.interruptAbsence();if(e instanceof GestureInterrupted)sleep(150,token);continue;}
                }
                long remaining=Math.max(1,watchNextRefresh-SystemClock.elapsedRealtime());
                sleep(Math.min(armed?100:2000,remaining),token);
            }
        }catch(CancellationException ignored){}catch(Exception e){if(token==generation.get()){recordError(errorKind(e));log("탐지 중단 · "+recognitionFailure(e));}}
        finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;watching=false;paused=false;watchPhase="";ui.post(()->{if(controller!=null)controller.update();});}}}
    }
    private static void rewindList(WatchConfig[] configurations,int[] firstOccurrences){
        if(firstOccurrences==null)return;
        for(int i=0;i<firstOccurrences.length;i++)configurations[i].rule.occurrence=firstOccurrences[i];
    }
    private static void resetPhotoPositions(int[][] positions){
        if(positions!=null)for(int[] row:positions)Arrays.fill(row,0);
    }

    private record PhotoSelection(int priority,Hit hit){}
    private PhotoSelection findPhoto(ProductPhotos photos,int[][] positions,Step[] scopes,int first,int end,
            ScanFrame frame,String app,long token,long revision)throws Exception{
        if(photos==null||first>=end||photos.entries.isEmpty())return null;
        requireRecognitionTarget(app,token);
        long epoch=windowEpoch();
        if(!ensureCardPixels(frame,token,epoch))return null;
        verifyCardCapture(app,token,revision,epoch);
        Bitmap image=frame.cardCapture;
        if(image.getWidth()!=initialW||image.getHeight()!=initialH||frame.cardMask==null)return null;
        for(int area=first;area<end;area++){
            Rect priority=OcrInput.region(scopes[area],initialW,initialH);
            for(int index=0;index<photos.entries.size();index++){
                ready(token);
                if(positions[area][index]>=24)continue;
                watchPhase=(area+1)+"순위 · 상품 사진 확인";
                Rect match=OcrNative.productPhoto(image,photos.entries.get(index).pixels(),priority,positions[area][index]+1);
                if(match==null)continue;
                Rect sampled=new Rect(match.left+match.width()/12,match.top+match.height()/12,
                    match.right-match.width()/12+1,match.bottom-match.height()/12+1);
                if(frame.cardMask.intersects(sampled))continue;
                verifyCardCapture(app,token,revision,epoch);
                if(!frame.hasCurrentCardPixels(epoch))return null;
                frame.hitStamp=new ScreenStamp(foregroundWindowId,epoch);
                return new PhotoSelection(area,new Hit(match,"상품 사진 "+(index+1),index));
            }
        }
        return null;
    }

    private boolean ensureCardPixels(ScanFrame evidence,long token,long epoch)throws Exception{
        if(evidence.hasCurrentCardPixels(epoch)&&onUi(()->evidence.cardMask.same(controller.captureMask()),token))return true;
        evidence.close();
        Bitmap capture=cardScreenshot(token,2500);
        if(capture==null)return false;
        evidence.setCardPixels(capture,captureOverlay.get(),SystemClock.elapsedRealtime());
        return true;
    }

    private record CardHeart(boolean saved,int x,int y,long epoch) {}

    private record ListCard(Rect identity,int scale,Bitmap pixels,CardHeart before,long key,boolean photo)
            implements AutoCloseable {
        @Override public void close(){if(pixels!=null)pixels.recycle();}
    }

    private ListCard rememberListCard(Hit hit,String app,long token,long revision,ScanFrame evidence)throws Exception{
        watchPhase="목록 카드 찜 확인";
        requireRecognitionTarget(app,token);
        long epoch=windowEpoch();
        if(evidence.hitStamp==null||evidence.hitStamp.epoch!=epoch)return null;
        boolean borrowed=evidence.hasCurrentCardPixels(epoch)&&evidence.ocrStamp==evidence.hitStamp;
        if(!ensureCardPixels(evidence,token,epoch))return null;
        Bitmap screen=evidence.cardCapture;
        if(screen==null)return null;
        verifyCardCapture(app,token,revision,epoch);
        int width=screen.getWidth(),height=screen.getHeight();
        if(width>height||width!=initialW||height!=initialH)return null;
        int column=Math.min(2,Math.max(0,hit.rect.centerX()*3/width));
        int cell=width/3,right=width*(column+1)/3;
        int cardWidth=hit.isPhoto()?hit.rect.width():cell;
        int titleY=hit.isPhoto()?hit.rect.bottom+cardWidth*85/1000:hit.rect.centerY();
        int x=hit.isPhoto()?hit.rect.right-cardWidth*165/1000:width*(270+324*column)/1000;
        int y=hit.isPhoto()?hit.rect.top+cardWidth*120/1000:titleY-width*409/1000;
        int scale=Math.max(8,hit.isPhoto()?Math.min(width*42/1000,cardWidth*145/1000):width*42/1000);
        int halfWidth=hit.isPhoto()?Math.max(scale,cardWidth*28/100):width*82/1000;
        int halfHeight=hit.isPhoto()?Math.max(scale,cardWidth/3):width*97/1000;
        Rect icon=heartBox(x,y,halfWidth,halfHeight,width,height,scale);
        int identityLeft=hit.isPhoto()?hit.rect.left+hit.rect.width()/6:right-cell+width*55/1000;
        int identityRight=hit.isPhoto()?hit.rect.right-hit.rect.width()/6:right-width*55/1000;
        int above=hit.isPhoto()?cardWidth*93/100:width*27/100;
        int below=hit.isPhoto()?cardWidth*224/1000:width*65/1000;
        Rect identity=new Rect(identityLeft,titleY-above,identityRight,Math.min(height,titleY+below));
        if(icon==null||identity.top<0||identity.height()<scale*2)return null;
        OverlaySnapshot overlay=evidence.cardMask;
        if(overlay==null)return null;
        CardHeart state=decodeCardHeart(OcrNative.listCardHeart(screen,icon,scale),epoch);
        if((state==null||heartCovered(overlay,state,scale))&&hit.isPhoto()){
            HeartEvidence fallback=photoHeart(screen,overlay,x,y,scale,epoch);
            if(fallback!=null){state=fallback.heart;scale=fallback.scale;}
        }
        if(state==null||heartCovered(overlay,state,scale))return null;
        if(state.saved())return new ListCard(identity,scale,null,state,0,hit.isPhoto());
        if(overlay.intersects(identity))return null;
        Bitmap patch=Bitmap.createBitmap(screen,identity.left,identity.top,identity.width(),identity.height());
        Rect located=OcrNative.listCardLocation(patch,screen);
        if(located==null||Math.abs(identity.left-located.left)>2||Math.abs(identity.top-located.top)>2){
            patch.recycle();
            return null;
        }
        if(borrowed)log("목록 카드 확인 · 글자 탐지 화면 사용");
        return new ListCard(identity,scale,patch,state,OcrNative.cardIdentityKey(patch),hit.isPhoto());
    }

    private static Rect heartBox(int x,int y,int halfWidth,int halfHeight,int width,int height,int scale){
        halfWidth=Math.min(halfWidth,Math.min(x,width-x));
        halfHeight=Math.min(halfHeight,Math.min(y,height-y));
        if(halfWidth<scale||halfHeight<scale)return null;
        return new Rect(x-halfWidth,y-halfHeight,x+halfWidth,y+halfHeight);
    }

    private static boolean heartCovered(OverlaySnapshot overlay,CardHeart heart,int scale){
        int radius=scale*3/4+2;
        return overlay.intersects(new Rect(heart.x-radius,heart.y-radius,heart.x+radius+1,heart.y+radius+1));
    }

    private record HeartEvidence(CardHeart heart,int scale){}
    private HeartEvidence photoHeart(Bitmap screen,OverlaySnapshot overlay,int x,int y,int estimate,long epoch){
        HeartEvidence best=null;
        int leastDistance=Integer.MAX_VALUE;
        for(int scale:new int[]{estimate,Math.max(8,estimate*4/5),estimate*5/4}){
            for(int dy:new int[]{0,-estimate/2,estimate/2,-estimate,estimate}){
                Rect box=heartBox(x,y+dy,scale*2,scale*2,screen.getWidth(),screen.getHeight(),scale);
                if(box==null)continue;
                CardHeart state=decodeCardHeart(OcrNative.listCardHeart(screen,box,scale),epoch);
                if(state==null||heartCovered(overlay,state,scale)||Math.abs(state.x-x)>estimate
                        ||Math.abs(state.y-y)>estimate*3/2)continue;
                if(state.saved())return new HeartEvidence(state,scale);
                if(best!=null&&(Math.abs(best.heart.x-state.x)>estimate/2
                        ||Math.abs(best.heart.y-state.y)>estimate/2))return null;
                int distance=Math.abs(state.x-x)+Math.abs(state.y-y);
                if(distance<leastDistance){
                    best=new HeartEvidence(state,scale);
                    leastDistance=distance;
                }
            }
        }
        return best;
    }

    private void verifyCardCapture(String app,long token,long revision,long epoch)throws Exception{
        requireRecognitionTarget(app,token);
        if(epoch!=windowEpoch()||revision!=pauseRevision.get())throw new StaleCapture();
    }

    private CardHeart decodeCardHeart(long packed,long epoch){
        return packed==0?null:new CardHeart((packed>>>32)==2,(int)(packed>>>16&65535),(int)(packed&65535),epoch);
    }

    private CardHeart safeListHeart(ListCard card,String app,long token,long revision)throws Exception{
        try{
            ready(token);
            requireRecognitionTarget(app,token);
            long epoch=windowEpoch();
            Bitmap screen=cardScreenshot(token,2500);
            if(screen==null)return null;
            try{
                verifyCardCapture(app,token,revision,epoch);
                OverlaySnapshot overlay=captureOverlay.get();
                if(overlay==null||screen.getWidth()!=initialW||screen.getHeight()!=initialH)return null;
                Rect located=OcrNative.listCardLocation(card.pixels,screen);
                if(located==null||overlay.intersects(located))return null;
                int dx=located.left-card.identity.left,dy=located.top-card.identity.top;
                int x=card.before.x+dx,y=card.before.y+dy;
                Rect icon=heartBox(x,y,card.scale*3/2,card.scale*2,initialW,initialH,card.scale);
                if(icon==null)return null;
                CardHeart state=decodeCardHeart(OcrNative.listCardHeart(screen,icon,card.scale),epoch);
                if(state==null&&card.photo){
                    HeartEvidence fallback=photoHeart(screen,overlay,x,y,card.scale,epoch);
                    if(fallback!=null)state=fallback.heart;
                }
                if(state==null||heartCovered(overlay,state,card.scale)||Math.abs(state.x-card.before.x-dx)>card.scale/4
                              ||Math.abs(state.y-card.before.y-dy)>card.scale/4)return null;
                return state;
            }finally{screen.recycle();}
        }catch(StaleCapture|TargetChanged|CaptureTimeout|CaptureFailure retry){return null;}
    }

    private boolean markListCard(ListCard card,String app,long token,long revision)throws Exception{
        watchPhase="목록 카드 찜 선택";
        boolean sent=false;
        try{
            CardHeart current=null;
            long until=activeTime()+6500;
            while(pauseRevision.get()==revision&&activeTime()<until){
                CardHeart observed=safeListHeart(card,app,token,revision);
                if(observed==null){sleep(160,token);continue;}
                if(observed.saved()){log("목록 복귀 · 이미 찜한 카드");return true;}
                // Rust accepts an outline as empty only if the interior has no red trace.
                current=observed;break;
            }
            if(current==null){log("목록에서 빈 하트를 다시 확인하지 못해 찜 생략");return false;}
            double x=current.x*100.0/initialW,y=current.y*100.0/initialH;
            gesture(x,y,x,y,100,token,app,revision,current.epoch);
            sent=true;
            CardHeart updated=safeListHeart(card,app,token,revision);
            if(updated==null||!updated.saved())updated=safeListHeart(card,app,token,revision);
            log(updated!=null&&updated.saved()?"목록에서 빨간 하트 확인":"목록 하트 한 번 터치 · 재입력 생략");
        }catch(TargetChanged|StaleCapture|GestureInterrupted|CaptureTimeout|CaptureFailure moved){
            log("목록 하트 입력을 확인하지 못해 재입력 생략");
        }
        return sent;
    }

    private Integer executeStep(Step s,long token,StepExecution execution)throws Exception{
        switch(s.type){
            case "TAP":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
            case "DOUBLE":gesture(s.x,s.y,s.x,s.y,60,token);sleep(100,token);gesture(s.x,s.y,s.x,s.y,60,token);break;
            case "LONG":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
            case "SWIPE":gesture(s.x,s.y,s.x2,s.y2,Math.min(59000,s.duration),token);break;
            case "CURVE":case "PINCH_IN":case "PINCH_OUT":case "MULTI_TAP":case "GESTURE":multiGesture(GesturePaths.forStep(s),s.durationJitter,token);break;
            case "NOTIFICATIONS":global(GLOBAL_ACTION_NOTIFICATIONS,token);break;
            case "WAIT":configuredSleep(jitter(s.duration,s.durationJitter,600000),token);break;
            case "BACK":global(GLOBAL_ACTION_BACK,token);break;
            case "HOME":global(GLOBAL_ACTION_HOME,token);break;
            case "RECENTS":global(GLOBAL_ACTION_RECENTS,token);break;
            case "INPUT":input(s.text,token);break;
            case "APP":onUi(()->{Intent i=getPackageManager().getLaunchIntentForPackage(s.packageName);if(i==null)throw new IllegalStateException("앱을 찾을 수 없습니다: "+s.packageName);i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);return true;},token);break;
            case "GOTO":return s.target-1;
            case "STOP":stop();throw new CancellationException();
            case "TEXT_TAP":case "TEXT_WAIT":case "TEXT_BRANCH":case "TEXT_CHECK":
                TextTransition incoming=execution.incoming;String touchTarget=incoming==null?execution.entryTarget:incoming.target;long targetWaitElapsed=0;
                for(int attempt=0;;){
                    VisualWitness firstVisual=null;
                    try{
                    // 첫 탐지와 재확인, 실제 터치가 같은 앱에 속하도록 이 동작의 대상을 보존합니다.
                    if(s.type.equals("TEXT_TAP")||execution.adaptive&&s.canWaitForever()){
                        long beforeTarget=execution.adaptive?activeTime():SystemClock.elapsedRealtime();String foreground=foregroundPackage(token);
                        if(touchTarget.isEmpty()&&!foreground.isEmpty())touchTarget=foreground;
                        if(touchTarget.isEmpty()||!touchTarget.equals(foreground)){
                            liveAction="다음 글자 대기 · 대상 앱 확인 대기";if(incoming!=null&&incoming.leadingUntil>0){invalidateTransition(incoming,token);beforeTarget=activeTime();}sleep(100,token);targetWaitElapsed+=(execution.adaptive?activeTime():SystemClock.elapsedRealtime())-beforeTarget;
                            if(!s.waitForever&&targetWaitElapsed>=s.timeout)throw new IllegalStateException("대상 앱 확인 시간이 초과되어 글자 터치를 정지합니다");
                            continue;
                        }
                        targetWaitElapsed=0;
                    }
                    long scanRevision=pauseRevision.get();
                    boolean supportsRepeat=watching&&hudTotal>1&&s.waitForever&&"TEXT_TAP".equals(s.type)
                            &&"OCR".equals(s.source)&&s.offsetX==0&&s.offsetY==0;
                    CaptureProof prior=supportsRepeat&&s.occurrence==1&&execution.last
                        ? repeatProof(s,touchTarget,scanRevision) : null;
                    TextObservation observation=waitText(s,token,touchTarget,execution,prior);
                    Hit hit=observation.hit;ScanFrame confirmed=observation.frame;
                    boolean doubleChecked=false,visualConfirmed=false,nodeConfirmed=false;
                    if(hit!=null&&s.type.equals("TEXT_TAP")&&!s.immediate&&execution.entryTarget.isEmpty()
                            &&confirmed.verifiedHit==null
                            &&!(supportsRepeat&&((visualConfirmed=sameVerifiedVisual(s,hit,confirmed,touchTarget,scanRevision))
                                ||(nodeConfirmed=confirmOcrButton(hit,touchTarget,scanRevision,token))))){
                        doubleChecked=true;
                        if(supportsRepeat)firstVisual=visualWitnessFor(s,hit,observation.frame,touchTarget,scanRevision);
                        do{
                            ready(token);
                            confirmed=new ScanFrame(touchTarget);
                            if(supportsRepeat&&s.occurrence==1&&execution.last&&hit!=null)
                                confirmed.proof=new CaptureProof(observation.frame,hit,scanRevision,foregroundWindowId);
                            hit=find(s,token,confirmed);
                            if(hit!=null||searchAreaReady(s,confirmed,token))break;
                            awaitOverlayClear(s,token);
                        }while(scanRevision==pauseRevision.get());
                    }
                    ready(token);if(scanRevision!=pauseRevision.get())continue;
                    // 계속 기다리기에서는 재확인 때 사라진 글자도 같은 대상 앱에서 새로 탐색합니다.
                    if(hit==null&&s.type.equals("TEXT_TAP")&&s.waitForever){clearVisualWitness();liveAction="다음 글자 대기 · 재확인 글자 없음";sleep(100,token);continue;}
                    if(hit!=null){
                        ready(token);lastRecognizedAt=System.currentTimeMillis();final Hit foundHit=hit;log("인식 성공 · “"+hit.text+"”");if(s.type.equals("TEXT_CHECK"))onUi(()->{controller.showHit(foundHit.rect,s.text);return true;},token);
                        if(s.type.equals("TEXT_TAP")){
                            TextTransition outgoing=prepareTransition(s,execution.next,hit,confirmed,touchTarget,token,scanRevision);
                            gesture(Math.max(0,Math.min(100,hit.rect.exactCenterX()*100.0/initialW+s.offsetX)),Math.max(0,Math.min(100,hit.rect.exactCenterY()*100.0/initialH+s.offsetY)),hit.rect.exactCenterX()*100.0/initialW,hit.rect.exactCenterY()*100.0/initialH,s.offsetX==0&&s.offsetY==0?72:100,token,touchTarget,scanRevision,confirmed.hitStamp);
                            if(scanRevision==pauseRevision.get()){
                                execution.outgoing=outgoing;
                                if(supportsRepeat&&(doubleChecked||nodeConfirmed||visualConfirmed)){
                                    ScanFrame evidence=confirmed.verifiedHit==null?confirmed:observation.frame;
                                    if(doubleChecked){
                                        clearVisualWitness();
                                        visualWitness=firstVisual!=null&&sameTextAnchor(firstVisual.hit,hit.rect)
                                            &&firstVisual.window==foregroundWindowId?firstVisual
                                            :visualWitnessFor(s,hit,evidence,touchTarget,scanRevision);
                                    }
                                    if(execution.last&&s.occurrence==1&&evidence.memoPixels!=null
                                            &&evidence.memoPixels==previousOcrPixels&&evidence.overlay!=null)
                                        rankWitness=new RankWitness(s,touchTarget,
                                            new CaptureProof(evidence,hit,scanRevision,foregroundWindowId),
                                            SystemClock.elapsedRealtime());
                                }else if(prior!=null&&confirmed.verifiedHit!=null&&confirmed.proof==prior){
                                    rankWitness=new RankWitness(s,touchTarget,prior,SystemClock.elapsedRealtime());
                                }
                            }
                        }
                        if(s.type.equals("TEXT_BRANCH"))return s.found==0?null:s.found-1;
                        return null;
                    }

                    if(s.type.equals("TEXT_BRANCH"))return s.missing==0?null:s.missing-1;
                    if(attempt<s.retries&&Arrays.asList("BACK_RETRY","RETRY","SCROLL_RETRY").contains(s.failure)){if("BACK_RETRY".equals(s.failure)){log("글자 없음 · 뒤로가기 "+(attempt+1)+"/"+s.retries);global(GLOBAL_ACTION_BACK,token);}else if("SCROLL_RETRY".equals(s.failure)){log("글자 없음 · 스크롤 "+(attempt+1)+"/"+s.retries);gesture(50,ScrollMotion.START_Y,50,ScrollMotion.END_Y,ScrollMotion.DURATION_MS,token);}else log("글자 없음 · 재확인 "+(attempt+1)+"/"+s.retries);sleep(s.retryDelay,token);attempt++;continue;}
                    if("SKIP".equals(s.failure)){log("글자 없음 · 다음 동작");return null;}
                    recordError("TEXT_NOT_FOUND","source="+s.source+", match="+s.match+", 영역="+s.left+","+s.top+","+s.right+","+s.bottom+", waitForever="+s.waitForever+", immediate="+s.immediate+", timeout_ms="+s.timeout+", "+recognitionDetail());
                    throw new IllegalStateException("글자를 찾지 못했습니다: "+s.text);
                    }catch(StaleCapture|TargetChanged e){clearVisualWitness();invalidateTransition(incoming,token);ready(token);}
                    finally{if(firstVisual!=null&&firstVisual!=visualWitness)firstVisual.pixels.recycle();}
                }
        }return null;
    }
    private record VisualWitness(Step step,Rect hit,Rect screenPatch,Bitmap pixels,String target,
                                 int window,long pause,long savedAt){}
    private record RankWitness(Step step,String target,CaptureProof proof,long savedAt){}
    private VisualWitness visualWitness;
    private RankWitness rankWitness;

    private CaptureProof repeatProof(Step step,String target,long revision){
        RankWitness saved=rankWitness;
        if(saved==null||saved.step!=step||!saved.target.equals(target)
                ||saved.proof.revision!=revision||saved.proof.windowId!=foregroundWindowId
                ||saved.proof.pixels!=previousOcrPixels
                ||SystemClock.elapsedRealtime()-saved.savedAt>2500)return null;
        return saved.proof;
    }

    private void clearVisualWitness(){
        if(visualWitness!=null)visualWitness.pixels.recycle();
        visualWitness=null;
    }

    private static boolean sameTextAnchor(Rect verified,Rect observed){
        // OCR occasionally includes more margin around the same label.
        int tolerance=Math.max(3,Math.min(14,verified.height()/3));
        return verified.contains(observed.centerX(),observed.centerY())
            &&observed.contains(verified.centerX(),verified.centerY())
            &&Math.abs(verified.centerX()-observed.centerX())<=tolerance
            &&Math.abs(verified.centerY()-observed.centerY())<=tolerance;
    }

    private boolean sameVerifiedVisual(Step step,Hit hit,ScanFrame current,String target,long pause){
        VisualWitness saved=visualWitness;
        if(saved==null||saved.step!=step||saved.pause!=pause||!saved.target.equals(target)
                ||saved.window!=foregroundWindowId||current.input==null||current.memoPixels==null
                ||current.overlay==null||current.interrupted
                ||SystemClock.elapsedRealtime()-saved.savedAt>2500
                ||!sameTextAnchor(saved.hit,hit.rect)
                ||current.overlay.intersects(saved.screenPatch))return false;
        Rect coordinates=current.input.pixelRegion(saved.screenPatch);
        if(coordinates==null||!OcrNative.sameVerifiedGlyphs(saved.pixels,current.memoPixels,coordinates))return false;
        // Extend the successful observation of the same pixels without replacing the verified patch.
        visualWitness=new VisualWitness(saved.step,saved.hit,saved.screenPatch,saved.pixels,
                target,saved.window,pause,SystemClock.elapsedRealtime());
        return true;
    }

    private VisualWitness visualWitnessFor(Step step,Hit hit,ScanFrame frame,String target,long pause){
        if(foregroundWindowId<0||frame.input==null||frame.memoPixels==null||frame.overlay==null||frame.interrupted)return null;
        Rect screenPatch=new Rect(hit.rect);
        screenPatch.inset(-8,-8);
        if(frame.overlay.intersects(screenPatch))return null;
        Rect pixels=frame.input.pixelRegion(screenPatch);
        if(pixels==null||pixels.isEmpty()||pixels.width()>512||pixels.height()>256
                ||pixels.width()*pixels.height()>=frame.memoPixels.getWidth()*frame.memoPixels.getHeight())return null;
        try{
            Bitmap patch=Bitmap.createBitmap(frame.memoPixels,pixels.left,pixels.top,pixels.width(),pixels.height());
            return new VisualWitness(step,new Rect(hit.rect),screenPatch,patch,target,
                    foregroundWindowId,pause,SystemClock.elapsedRealtime());
        }catch(IllegalArgumentException|OutOfMemoryError unavailable){
            // Normal OCR confirmation remains available.
            return null;
        }
    }

    private boolean confirmOcrButton(Hit hit,String target,long revision,long token)throws Exception{
        if(target.isEmpty()||screenReader.busy())return false;
        long before=windowEpoch();
        try{
            boolean matched=readScreen(()->matchingClickableNode(hit,target),token,160);
            return matched&&revision==pauseRevision.get()&&before==windowEpoch();
        }catch(ScreenReadFailure unavailable){
            return false;
        }
    }

    private boolean matchingClickableNode(Hit hit,String target){
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null)return false;
        try{
            if(!android.text.TextUtils.equals(root.getPackageName(),target))return false;
            List<AccessibilityNodeInfo> matches=root.findAccessibilityNodeInfosByText(hit.text);
            if(matches==null)return false;
            int count=0;
            Rect bounds=new Rect();
            try{
                for(AccessibilityNodeInfo node:matches){
                    if(node.getWindowId()!=root.getWindowId()||!node.refresh()
                            ||!node.isVisibleToUser()||!node.isClickable()||!node.isEnabled()
                            ||!android.text.TextUtils.equals(node.getPackageName(),target)
                            ||!android.text.TextUtils.equals(node.getText(),hit.text))continue;
                    node.getBoundsInScreen(bounds);
                    if(bounds.contains(hit.rect))count++;
                }
            }finally{for(AccessibilityNodeInfo node:matches)node.recycle();}
            return count==1;
        }finally{root.recycle();}
    }

    private void global(int action,long token)throws Exception{if(!onUi(()->performGlobalAction(action),token))throw new IllegalStateException("시스템 동작을 실행하지 못했습니다");}
    private long jitter(long value,int range,long max){if(range==0)return Math.max(1,value);return Math.max(1,Math.min(max,value+java.util.concurrent.ThreadLocalRandom.current().nextLong(-range,(long)range+1)));}
    private GestureDescription description(org.json.JSONArray strokes,int width,int height,int jitter)throws Exception{
        GesturePaths.validate(strokes);long base=0;for(int i=0;i<strokes.length();i++){org.json.JSONObject o=strokes.getJSONObject(i);base=Math.max(base,o.getInt("start")+o.getInt("duration"));}
        double scale=jitter==0?1:jitter(base,jitter,59000)/(double)base;GestureDescription.Builder builder=new GestureDescription.Builder();
        for(int i=0;i<strokes.length();i++){org.json.JSONObject o=strokes.getJSONObject(i);org.json.JSONArray points=o.getJSONArray("points");Path p=new Path();for(int k=0;k<points.length();k++){org.json.JSONArray a=points.getJSONArray(k);float x=(float)Math.min(width-1,a.getDouble(0)*width/100),y=(float)Math.min(height-1,a.getDouble(1)*height/100);if(k==0)p.moveTo(x,y);else p.lineTo(x,y);}long start=(long)(o.getInt("start")*scale),duration=Math.max(1,(long)(o.getInt("duration")*scale));builder.addStroke(new GestureDescription.StrokeDescription(p,start,duration));}
        return builder.build();
    }
    private void gesture(double x,double y,double x2,double y2,long duration,long token)throws Exception{
        gesture(x,y,x2,y2,duration,token,"",0);
    }
    private void gesture(double x,double y,double x2,double y2,long duration,long token,String target,long revision)throws Exception{
        gesture(x,y,x2,y2,duration,token,target,revision,-1);
    }
    private void gesture(double x,double y,double x2,double y2,long duration,long token,String target,long revision,long observedWindow)throws Exception{
        gesture(x,y,x2,y2,duration,token,target,revision,observedWindow<0?null:new ScreenStamp(-1,observedWindow));
    }
    private void gesture(double x,double y,double x2,double y2,long duration,long token,String target,long revision,ScreenStamp observed)throws Exception{
        org.json.JSONArray points=new org.json.JSONArray();points.put(GesturePaths.point(x,y));if(x!=x2||y!=y2)points.put(GesturePaths.point(x2,y2));org.json.JSONArray strokes=new org.json.JSONArray();strokes.put(GesturePaths.stroke(points,0,(int)duration));multiGesture(strokes,0,token,target,revision,observed);
    }
    private void multiGesture(org.json.JSONArray strokes,int variation,long token)throws Exception{
        multiGesture(strokes,variation,token,"",0,null);
    }
    private void gestureFrames(long token)throws Exception{
        CompletableFuture<Boolean> applied=onUi(()->{CompletableFuture<Boolean> frame=new CompletableFuture<>();android.view.Choreographer.getInstance().postFrameCallback(t->android.view.Choreographer.getInstance().postFrameCallback(next->frame.complete(true)));return frame;},token);await(applied,token,2000);
    }
    private void settleGestureWindow(long token)throws Exception{
        CompletableFuture<Boolean> committed=onUi(()->controller.gestureWindowsApplied(),token);await(committed,token,2000);gestureFrames(token);
    }
    interface GestureSource {
        boolean send(GestureDescription gesture,GestureResultCallback callback,Handler handler);
    }
    private GestureSource gestureSource=this::dispatchGesture;
    private static final class GestureInterrupted extends IllegalStateException {}
    private void multiGesture(org.json.JSONArray strokes,int variation,long token,String target,long revision,ScreenStamp observed)throws Exception{
        boolean hidden=onUi(()->controller.prepareGesture(strokes,initialW,initialH),token);
        try{if(hidden)settleGestureWindow(token);else if(target.isEmpty())sleep(20,token);ready(token);GestureDescription g=description(strokes,initialW,initialH,variation);CompletableFuture<Boolean> result=new CompletableFuture<>();
            final long permitWindow=windowRevision.get();
            if(observed!=null&&observed.epoch!=permitWindow)throw new TargetChanged();
            if(!target.isEmpty()){
                if(revision!=pauseRevision.get())throw new StaleCapture();
                requireRecognitionTarget(target,token);
                if(revision!=pauseRevision.get())throw new StaleCapture();
                if(permitWindow!=windowRevision.get()||observed!=null&&observed.windowId>=0
                        &&observed.windowId!=foregroundWindowId)throw new TargetChanged();
            }
            // 창 조회는 위 worker에서 끝내고, 실제 전달 직전에는 세대 숫자만 대조합니다.
            Runnable dispatch=new Runnable(){@Override public void run(){try{if(result.isDone())return;check(token);if(!target.isEmpty()){if(paused||revision!=pauseRevision.get())throw new StaleCapture();if(permitWindow!=windowRevision.get())throw new TargetChanged();}if(paused){ui.postDelayed(this,70);return;}if(!gestureSource.send(g,new GestureResultCallback(){@Override public void onCompleted(GestureDescription d){result.complete(true);}@Override public void onCancelled(GestureDescription d){result.complete(false);}},ui))result.completeExceptionally(new IllegalStateException("Android가 터치 요청을 거부했습니다"));}catch(Exception e){result.completeExceptionally(e);}}};ui.post(dispatch);
            try{if(!await(result,token,65000))throw new GestureInterrupted();if(hidden)settleGestureWindow(token);else gestureFrames(token);}
            catch(Exception error){for(Throwable cause=error;cause!=null;cause=cause.getCause()){if(cause instanceof TargetChanged)throw (TargetChanged)cause;if(cause instanceof StaleCapture)throw (StaleCapture)cause;}throw error;}
        }finally{if(hidden)ui.post(()->{if(controller!=null&&(!running||token==generation.get()))controller.finishGesture();});}
    }
    static final class Hit {
        final Rect rect;final String text;final int photoIndex;
        Hit(Rect r,String t){this(r,t,-1);}
        Hit(Rect r,String t,int photoIndex){rect=new Rect(r);text=t;this.photoIndex=photoIndex;}
        boolean isPhoto(){return photoIndex>=0;}
    }
    private static final class TextObservation {
        final Hit hit;final ScanFrame frame;
        TextObservation(Hit hit,ScanFrame frame){this.hit=hit;this.frame=frame;}
    }
    private TextTransition prepareTransition(Step current,Step next,Hit hit,ScanFrame frame,String target,long token,long revision){
        if(next==null||frame==null||target.isEmpty()||revision!=pauseRevision.get()||token!=generation.get())return null;
        Hit nextHit=null;boolean known=false;
        if("OCR".equals(next.source)&&frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}
        else if("ACCESS".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);known=true;}
        else if("AUTO".equals(next.source)&&frame.accessible!=null){nextHit=accessibleHit(next,frame.accessible);if(nextHit!=null)known=true;else if(frame.text!=null&&frame.covers(next)){nextHit=frameHit(next,frame);known=frame.observed(next)&&(frame.input==null||frame.input.fullScreen());}}
        // 이미 있던 다른 조건과 아직 평가하지 않은 인식 방식을 새 화면의 증거로 쓰지 않습니다.
        boolean same=nextHit!=null&&"TEXT_TAP".equals(next.type)&&nextHit.rect.equals(hit.rect);
        boolean early=known&&nextHit==null&&current.afterJitter==0&&!current.immediate&&current.after>0;
        return same||early?new TextTransition(next,target,token,revision,early,same):null;
    }
    private void invalidateTransition(TextTransition transition,long token)throws Exception{
        if(transition==null)return;long remaining=Math.max(0,transition.leadingUntil-activeTime());transition.leadingUntil=0;
        if(transition.gate!=null)transition.gate.interrupt();transition.revision=pauseRevision.get();
        if(remaining>0)configuredSleep(remaining,token);
    }
    private TextObservation waitText(Step s,long token,String target,StepExecution execution,CaptureProof prior)throws Exception{
        if(!execution.adaptive||!s.canWaitForever())return waitTextLegacy(s,token,target,!execution.entryTarget.isEmpty(),prior);
        TextTransition incoming=execution.incoming;long started=activeTime();
        long leadingUntil=incoming==null?0:incoming.leadingUntil;ExecutionMetrics measured=executionMetrics;
        if(leadingUntil>activeTime())measured.beginConfigured(activeTime(),leadingUntil);
        try{
            while(true){
                ready(token);long revision=pauseRevision.get();
                if(incoming!=null&&incoming.revision!=revision){measured.endConfigured(activeTime());invalidateTransition(incoming,token);leadingUntil=0;started=activeTime();}
                if(s.canWaitForever()||!target.isEmpty()){
                    String foreground=foregroundPackage(token);if(target.isEmpty()&&!foreground.isEmpty())target=foreground;
                    if(target.isEmpty()||!target.equals(foreground))throw new TargetChanged();
                    liveAction=leadingUntil>activeTime()?"다음 글자 조건 대기 · 준비되면 진행":"다음 글자 대기 · 인식되면 바로 진행";
                }
                long scanStarted=activeTime();
                ScanFrame frame=new ScanFrame(target);frame.proof=prior;
                Hit hit=find(s,token,frame);ready(token);
                if(revision!=pauseRevision.get())throw new StaleCapture();
                if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))throw new TargetChanged();
                if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
                if(hit!=null)return new TextObservation(hit,frame);
                if(!searchAreaReady(s,frame,token)){
                    awaitOverlayClear(s,token);
                    long blocked=activeTime()-Math.max(scanStarted,leadingUntil);
                    if(blocked>0)started=Math.max(started,leadingUntil)+blocked;
                    continue;
                }
                long now=activeTime(),elapsed=AdaptiveWaitPolicy.timeoutElapsed(started,leadingUntil,now);
                if(!s.waitForever&&now>=leadingUntil&&elapsed>=s.timeout)return new TextObservation(null,frame);
                long remaining=now<leadingUntil?leadingUntil-now:s.waitForever?100:s.timeout-elapsed;
                sleep(Math.min(100,Math.max(1,remaining)),token);
            }
        }finally{measured.endConfigured(activeTime());}
    }
    private boolean searchAreaReady(Step step,ScanFrame frame,long token)throws Exception{
        if(frame.observed(step))return true;
        // 명시적 스크롤 재검색은 컨트롤을 제외한 관측 영역을 이동하며 확인합니다.
        return !step.waitForever&&"SCROLL_RETRY".equals(step.failure)&&frame.text!=null
            &&!frame.interrupted&&!onUi(()->controller.hasOtherOverlayIn(step),token);
    }
    private void awaitOverlayClear(Step scope,long token)throws Exception{
        liveAction="화면 가림 해소 대기 · 위젯을 옮기거나 열린 창을 닫으면 계속";
        do{sleep(150,token);}while(onUi(()->controller.hasOtherOverlayIn(scope),token));
    }
    private TextObservation waitTextLegacy(Step s,long token,String target,boolean fastEntry,CaptureProof prior)throws Exception{
        long elapsed=0;
        do{
            ready(token);long before=SystemClock.elapsedRealtime(),revision=pauseRevision.get();
            if(!target.isEmpty()||s.canWaitForever()&&(s.waitForever||s.immediate)){
                String foreground=foregroundPackage(token);if(target.isEmpty()&&!foreground.isEmpty())target=foreground;
                if(target.isEmpty()||!target.equals(foreground)){if(s.type.equals("TEXT_TAP"))throw new TargetChanged();liveAction="다음 글자 대기 · 대상 앱 확인 대기";sleep(100,token);continue;}
                liveAction="다음 글자 대기 · 인식되면 바로 진행";
            }
            Hit h;
            ScanFrame frame=new ScanFrame(target);frame.proof=prior;
            try{h=find(s,token,frame);}catch(TargetChanged e){if(s.type.equals("TEXT_TAP"))throw e;continue;}
            ready(token);
            if(revision!=pauseRevision.get())throw new StaleCapture();
            if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))continue;
            if(h!=null)return new TextObservation(h,frame);
            if(!searchAreaReady(s,frame,token)){awaitOverlayClear(s,token);continue;}
            elapsed+=SystemClock.elapsedRealtime()-before;if(!s.waitForever&&elapsed>=s.timeout)return new TextObservation(null,frame);
            long delay=s.waitForever?100:Math.min(s.immediate||fastEntry?100:600,s.timeout-elapsed);sleep(delay,token);elapsed+=delay;
        }while(true);
    }
    private record CaptureProof(OcrInput input,Bitmap pixels,OverlaySnapshot overlay,boolean interrupted,
                                Hit hit,long revision,int windowId) {
        CaptureProof(ScanFrame source,Hit hit,long revision,int windowId){
            this(source.input,source.memoPixels,source.overlay,source.interrupted,hit,revision,windowId);
        }
    }
    private record ScreenStamp(int windowId,long epoch){}

    private static final class ScanFrame implements AutoCloseable {
        final String targetPackage;final Step scope;final boolean continuous;Step[] regions;boolean interrupted;CaptureProof proof;Hit verifiedHit;OverlaySnapshot overlay;OcrSearchIndex index;com.google.mlkit.vision.text.Text text;OcrWordGeometry geometry;OcrInput input;Bitmap memoPixels;ArrayList<Hit> accessible;
        ScanFrame(){this("");}ScanFrame(String targetPackage){this(targetPackage,null);}ScanFrame(String targetPackage,Step scope){this(targetPackage,scope,false);}ScanFrame(String targetPackage,Step scope,boolean continuous){this.targetPackage=targetPackage;this.scope=scope;this.continuous=continuous;}
        boolean retainCardCapture;Bitmap cardCapture;OverlaySnapshot cardMask;long cardCapturedAt;
        int regionRetry;
        boolean compactRetries;
        ScreenStamp accessStamp,ocrStamp,hitStamp;
        @Override public void close(){
            if(cardCapture!=null)cardCapture.recycle();
            cardCapture=null;
            cardMask=null;
        }
        void setCardPixels(Bitmap pixels,OverlaySnapshot mask,long time){
            cardCapture=pixels;
            cardMask=mask;
            cardCapturedAt=time;
        }
        boolean hasCurrentCardPixels(long epoch){
            return cardCapture!=null&&!interrupted&&cardMask!=null&&cardMask.windowRevision==epoch
                &&SystemClock.elapsedRealtime()-cardCapturedAt<=1500;
        }
        boolean covers(Step s){return input==null||input.covers(s);}
        boolean observed(Step s){return overlay==null||!overlay.intersects(OcrInput.region(s,overlay.width,overlay.height));}
    }
    private Hit find(Step s,long token)throws Exception{return find(s,token,new ScanFrame());}
    private Hit find(Step s,long token,ScanFrame frame)throws Exception{
        ready(token);frame.hitStamp=null;requestedSource=s.source;actualSource="";recognitionNote="";Hit hit=null;
        if(!s.source.equals("OCR")&&(!accessibleFallback||s.source.equals("ACCESS"))){
            actualSource="ACCESS";
            try{if(frame.accessible==null){int delays=0;long readStarted=activeTime();while(true){long remaining=frame.continuous||s.waitForever?3500:Math.max(1500,s.timeout)-(activeTime()-readStarted);if(remaining<=0)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 화면 정보 미관측");try{
                ScreenStamp stamp=new ScreenStamp(foregroundWindowId,windowEpoch());
                frame.accessible=readScreen(()->accessibilitySource.read(token),token,Math.min(3500,remaining));
                if(stamp.epoch!=windowEpoch())throw new StaleCapture();
                frame.accessStamp=stamp;break;
            }catch(ScreenReadFailure failure){if(!failure.recoverable||!s.source.equals("ACCESS"))throw failure;frame.interrupted=true;recordError("SCREEN_READ_DELAY");recognitionPhase="화면 정보 응답 복구 대기 · 터치하지 않음 · 정지 가능";if(delays++==0)log(recognitionPhase);sleep(250,token);requireRecognitionTarget(frame.targetPackage,token);}}recognitionPhase="";}hit=accessibleHit(s,frame.accessible);if(frame.accessible.isEmpty())recognitionNote="읽을 수 있는 화면 글자 없음";}
            catch(ScreenReadFailure e){
                if(s.source.equals("ACCESS")||!e.recoverable)throw e;frame.interrupted=true;
                accessibleFallback=true;ready(token);log("화면 정보 응답 지연 · 이 실행은 화면 OCR로 전환합니다");
            }
        }
        if(hit!=null||s.source.equals("ACCESS")){if(hit!=null)frame.hitStamp=frame.accessStamp;return hit;}
        actualSource="OCR";recognitionNote="";
        if(frame.text==null||!frame.covers(s)){
            frame.index=null;
            frame.text=recognizeText(token,frame.targetPackage,frame,s);
        }
        hit=frame.verifiedHit==null?frameHit(s,frame):frame.verifiedHit;
        if(hit!=null)frame.hitStamp=frame.ocrStamp;
        return hit;
    }
    // Accessed on the macro worker and released when its sequence ends.
    private Bitmap previousOcrPixels;
    private Step previousOcrRule;
    private String previousOcrTarget;
    private long previousOcrPause=-1;
    private com.google.mlkit.vision.text.Text previousOcrText;

    private void clearOcrMemo(){
        rankWitness=null;
        if(previousOcrPixels!=null)previousOcrPixels.recycle();
        previousOcrPixels=null;
        previousOcrRule=null;
        previousOcrTarget=null;
        previousOcrText=null;
    }

    private static final class RecognitionRequest {
        final Bitmap bitmap;final long revision;final boolean retainPixels;
        final ExecutionMetrics measured;final java.util.function.LongSupplier clock;
        final CompletableFuture<com.google.mlkit.vision.text.Text> result=new CompletableFuture<>();
        private final AtomicBoolean completed=new AtomicBoolean();
        private Bitmap retained;
        private boolean released;
        RecognitionRequest(Bitmap bitmap,long revision,boolean retainPixels,ExecutionMetrics measured,java.util.function.LongSupplier clock){
            this.bitmap=bitmap;this.revision=revision;this.retainPixels=retainPixels;this.measured=measured;this.clock=clock;
        }
        void complete(com.google.mlkit.vision.text.Text text,Exception error){
            if(!completed.compareAndSet(false,true))return;
            measured.endOcr(clock.getAsLong());
            synchronized(this){
                if(error==null&&text!=null&&retainPixels&&!released)retained=bitmap;
                else bitmap.recycle();
            }
            if(error==null)result.complete(text);else result.completeExceptionally(error);
        }
        synchronized Bitmap takePixels(){
            Bitmap pixels=retained;
            retained=null;
            return pixels;
        }
        synchronized void release(){
            released=true;
            if(retained!=null){retained.recycle();retained=null;}
        }
    }
    private void requireRecognitionTarget(String targetPackage,long token)throws Exception{
        if(!targetPackage.isEmpty()&&!targetPackage.equals(foregroundPackage(token)))throw new TargetChanged();
    }
    private com.google.mlkit.vision.text.Text awaitRecognition(RecognitionRequest request,String targetPackage,long token)throws Exception{
        CompletableFuture<com.google.mlkit.vision.text.Text> waiting=request.result.thenApply(value->value);
        long activeElapsed=0,last=SystemClock.elapsedRealtime(),nextTargetCheck=last+250;
        while(true){
            check(token);long now=SystemClock.elapsedRealtime();if(!paused)activeElapsed+=now-last;last=now;
            // 실제 OCR은 유지한 채 대상 창이 바뀌면 결과를 버리고 바깥 대기로 돌아갑니다.
            if(!paused&&now>=nextTargetCheck){requireRecognitionTarget(targetPackage,token);nextTargetCheck=SystemClock.elapsedRealtime()+250;}
            try{return waiting.get(70,TimeUnit.MILLISECONDS);}
            catch(TimeoutException e){if(activeElapsed>12000){IllegalStateException timeout=new IllegalStateException("한글 OCR 인식 응답 시간이 초과되었습니다");waiting.completeExceptionally(timeout);throw timeout;}}
            catch(ExecutionException e){Throwable cause=e.getCause();throw new IllegalStateException(cause.getMessage(),cause);}
        }
    }
    private static boolean internalOcrFailure(Throwable error){
        for(Throwable cause=error;cause!=null;cause=cause.getCause())if(cause instanceof com.google.mlkit.common.MlKitException&&((com.google.mlkit.common.MlKitException)cause).getErrorCode()==com.google.mlkit.common.MlKitException.INTERNAL)return true;
        return false;
    }
    private boolean sameFreshText(ScanFrame frame,OcrInput input,Bitmap bitmap,Step rule,long revision){
        CaptureProof proof=frame.proof;
        if(proof==null||revision!=proof.revision||foregroundWindowId!=proof.windowId||frame.overlay==null)
            return false;
        if(proof.interrupted||proof.input==null||proof.pixels==null
                ||proof.pixels.isRecycled()||proof.overlay==null
                ||proof.overlay.windowRevision!=frame.overlay.windowRevision)return false;
        if(rankWitness!=null&&rankWitness.proof==proof&&!proof.overlay.same(frame.overlay))return false;
        Rect screen=new Rect(proof.hit.rect);
        screen.inset(-8,-8);
        if(screen.width()>512||screen.height()>256||proof.overlay.intersects(screen)
                ||frame.overlay.intersects(screen))return false;
        if(!proof.input.source.equals(input.source)||proof.input.inverted!=input.inverted
                ||proof.input.inputWidth!=input.inputWidth||proof.input.inputHeight!=input.inputHeight
                ||proof.input.screenWidth!=input.screenWidth||proof.input.screenHeight!=input.screenHeight)return false;
        Rect current=input.pixelRegion(screen);
        if(current==null||current.isEmpty())return false;
        // Earlier rows and the left part of this row may supply a higher ranked hit.
        Rect scope=OcrInput.region(rule,input.screenWidth,input.screenHeight);
        Rect hit=proof.hit.rect;
        Rect above=rankedPixels(input,new Rect(scope.left,scope.top,scope.right,hit.top));
        Rect before=rankedPixels(input,new Rect(scope.left,hit.top,hit.left,hit.bottom));
        return above!=null&&before!=null&&OcrNative.sameRankedGlyph(proof.pixels,bitmap,current,above,before);
    }

    private Rect rankedPixels(OcrInput input,Rect region){
        return region.intersect(input.source)?input.pixelRegion(region):new Rect();
    }

    private com.google.mlkit.vision.text.Text recognizeText(long token,String targetPackage,ScanFrame frame,Step rule)throws Exception{
        long scanRevision=pauseRevision.get(),recognitionStarted=activeTime();int internalFailures=0;
        try{
            while(true){
                ready(token);
                if(internalFailures>0&&!frame.continuous&&!rule.waitForever&&(rule.timeout<=0||activeTime()-recognitionStarted>=rule.timeout))throw new IllegalStateException("설정한 대기 시간 안에 OCR 엔진이 복구되지 않았습니다");
                // 중단 후 다시 실행해도 끝나지 않은 인식 뒤에 새 이미지를 쌓지 않습니다.
                while(pendingRecognition.get()!=null){requireRecognitionTarget(targetPackage,token);recognitionPhase="OCR 인식 응답 복구 대기 · 계속 미응답이면 접근성을 껐다 켜세요 · 정지 가능";sleep(100,token);}
                if(scanRevision!=pauseRevision.get())throw new StaleCapture();
                requireRecognitionTarget(targetPackage,token);
                if(onUi(()->controller.captureLayoutPending(),token))gestureFrames(token);
                int captureWindow=foregroundWindowId;
                Bitmap captured=screenshot(token);
                frame.overlay=captureOverlay.get();
                frame.ocrStamp=frame.overlay==null?null:new ScreenStamp(captureWindow,frame.overlay.windowRevision);
                if(frame.retainCardCapture){
                    frame.close();
                    if(captured.getByteCount()<=16_000_000){
                        Bitmap copy=null;
                        try{
                            copy=captured.copy(Bitmap.Config.ARGB_8888,false);
                            if(copy!=null){
                                Bitmap normalized=OcrNative.cardColors(copy);
                                frame.setCardPixels(normalized,frame.overlay,SystemClock.elapsedRealtime());
                            }
                        }catch(OutOfMemoryError memory){
                            // A separate card capture remains available after recognition.
                        }finally{
                            if(copy!=null&&copy!=frame.cardCapture)copy.recycle();
                        }
                    }
                }
                OcrInput input;
                if(frame.regions==null){
                    input=OcrInput.prepare(captured,frame.scope==null?rule:frame.scope);
                }else if(frame.compactRetries&&frame.regionRetry>0&&frame.regionRetry<=OcrInput.SMALL_TEXT_RETRIES){
                    input=OcrInput.prepareSmallTextRetry(captured,frame.regions,frame.regionRetry);
                }else if(frame.regionRetry==(frame.compactRetries?OcrInput.SMALL_TEXT_RETRIES+2:2)){
                    input=OcrInput.prepare(captured,OcrInput.union(frame.regions));
                }else if(frame.regionRetry==(frame.compactRetries?OcrInput.SMALL_TEXT_RETRIES+1:1)){
                    Step[] reverse=frame.regions.clone();
                    for(int l=0,r=reverse.length-1;l<r;l++,r--){
                        Step old=reverse[l];reverse[l]=reverse[r];reverse[r]=old;
                    }
                    input=OcrInput.prepareRegions(captured,reverse);
                }else{
                    input=OcrInput.prepareRegions(captured,frame.regions);
                }
                lastOcrInput=input;
                Bitmap bitmap=input.bitmap;
                boolean memoAllowed=frame.regions==null&&rule.waitForever&&"TEXT_TAP".equals(rule.type)&&!targetPackage.isEmpty();
                long window=frame.overlay==null?-1:frame.overlay.windowRevision;
                if(memoAllowed&&sameFreshText(frame,input,bitmap,rule,scanRevision)){
                    try{
                        ready(token);requireRecognitionTarget(targetPackage,token);
                        if(scanRevision!=pauseRevision.get()||window!=windowEpoch()
                                ||foregroundWindowId!=frame.proof.windowId)throw new StaleCapture();
                        frame.input=input;
                        frame.verifiedHit=frame.proof.hit;
                        return null;
                    }finally{bitmap.recycle();}
                }
                if(memoAllowed&&previousOcrPixels!=null&&previousOcrRule==rule
                        &&targetPackage.equals(previousOcrTarget)&&window>=0
                        &&scanRevision==previousOcrPause&&OcrNative.samePixels(previousOcrPixels,bitmap)){
                    try{
                        ready(token);requireRecognitionTarget(targetPackage,token);
                        if(scanRevision!=pauseRevision.get()||window!=windowEpoch())throw new StaleCapture();
                        frame.input=input;frame.memoPixels=previousOcrPixels;
                        return previousOcrText;
                    }finally{bitmap.recycle();}
                }
                if(memoAllowed)clearOcrMemo();
                boolean retain=memoAllowed&&bitmap.getByteCount()<=16_000_000;
                RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,retain,executionMetrics,this::activeTime);
                try{
                    ready(token);requireRecognitionTarget(targetPackage,token);pendingRecognition.set(request);recognitionPhase="한글 OCR 인식 중 · 정지 가능";
                    request.measured.beginOcr(activeTime());com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text> task=recognizer.process(InputImage.fromBitmap(bitmap,0));
                    task.addOnCompleteListener(Runnable::run,done->{
                        try{request.complete(done.isSuccessful()?done.getResult():null,done.isSuccessful()?null:done.isCanceled()?new IllegalStateException("한글 OCR 인식이 취소되었습니다"):done.getException());}
                        finally{pendingRecognition.compareAndSet(request,null);}
                    });
                }catch(Exception error){request.complete(null,error);pendingRecognition.compareAndSet(request,null);}
                try{
                    // 대기용 future만 만료시켜 원래 Task의 완료와 이미지 해제는 보존합니다.
                    com.google.mlkit.vision.text.Text text=awaitRecognition(request,targetPackage,token);
                    ready(token);
                    if(request.revision!=pauseRevision.get()||window>=0&&window!=windowEpoch())throw new StaleCapture();
                    Bitmap memo=request.takePixels();
                    if(memo!=null){
                        previousOcrPixels=memo;
                        frame.memoPixels=memo;
                        previousOcrRule=rule;
                        previousOcrTarget=targetPackage;
                        previousOcrPause=scanRevision;
                        previousOcrText=text;
                    }
                    frame.input=input;return text;
                }catch(Exception error){
                    if(internalOcrFailure(error)){
                        internalFailures++;recordError("OCR_ENGINE_INTERNAL",android.util.Log.getStackTraceString(error));
                        if(!frame.continuous&&!rule.waitForever&&(rule.timeout<=0||activeTime()-recognitionStarted>=rule.timeout))throw error;
                        log("OCR 엔진 일시 오류 · 터치 없이 재인식 "+internalFailures+" · 정지 가능");
                        ready(token);if(scanRevision!=pauseRevision.get())throw new StaleCapture();
                        if(internalFailures%3==0){synchronized(this){check(token);if(scanRevision!=pauseRevision.get())throw new StaleCapture();TextRecognizer previous=recognizer;recognizer=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());previous.close();}}
                        long retryWait=Math.min(2000,200L*internalFailures);if(!frame.continuous&&!rule.waitForever&&rule.timeout>0)retryWait=Math.min(retryWait,Math.max(0,rule.timeout-(activeTime()-recognitionStarted)));sleep(retryWait,token);continue;
                    }
                    if(error.getCause()!=null||!"한글 OCR 인식 응답 시간이 초과되었습니다".equals(error.getMessage()))throw error;
                    recordError("OCR_RECOGNITION_TIMEOUT");log("OCR 인식 응답 지연 · 오래된 결과를 버리고 새 화면으로 복구 대기 · 정지 가능");
                }finally{request.release();}
            }
        }finally{recognitionPhase="";}
    }
    /** 원본 픽셀에서 검증할 수 없는 줄은 기존 원문 요소 판정을 그대로 사용합니다. */
    private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t){return ocrHit(s,t,null);}
    private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t,OcrWordGeometry geometry){return ocrHit(s,t,geometry,null);}
    private Hit ocrHit(Step s,com.google.mlkit.vision.text.Text t,OcrWordGeometry geometry,OcrInput input){
            return indexedHit(s,new OcrSearchIndex(t),input,null);
    }
    private Hit frameHit(Step s,ScanFrame frame){if(frame.index==null)frame.index=new OcrSearchIndex(frame.text,frame.input);return indexedHit(s,frame.index,frame.input,frame.overlay);}
    private Hit indexedHit(Step s,OcrSearchIndex index,OcrInput input,OverlaySnapshot overlay){
            ArrayList<Hit> candidates=index.find(s.text);
            if(input!=null)candidates.removeIf(a->!input.accepts(s,a.rect)||input.clippedWord(a.rect));
            if(input!=null)for(int i=0;i<candidates.size();i++){Hit a=candidates.get(i);candidates.set(i,new Hit(input.screen(a.rect),a.text));}
            candidates.removeIf(a->!inside(s,a.rect)||overlay!=null&&overlay.intersects(a.rect));
            candidates.sort(Comparator.comparingInt((Hit a)->a.rect.top).thenComparingInt(a->a.rect.left));
            return candidates.size()>=s.occurrence?candidates.get(s.occurrence-1):null;
    }
    /** 줄바꿈 검색도 일치한 기호의 범위만 합친다. 블록 전체의 중심으로 추정하지 않는다. */
    private void appendSearchHits(TextRules.Prepared rule,String wanted,String content,java.util.List<com.google.mlkit.vision.text.Text.Element> elements,ArrayList<Hit> candidates){
        java.util.List<int[]> ranges=rule.spans(content);if(ranges.isEmpty())return;
        ArrayList<String> originals=new ArrayList<>();for(com.google.mlkit.vision.text.Text.Element element:elements)originals.add(element.getText());
        int[] starts=TextRules.elementStarts(content,originals);
        if(starts==null){for(com.google.mlkit.vision.text.Text.Element element:elements)if(rule.matches(element.getText()))appendUniqueHit(candidates,element.getBoundingBox(),wanted);return;}
        for(int[] range:ranges){Rect box=null;
            for(int i=0;i<elements.size();i++){
                com.google.mlkit.vision.text.Text.Element element=elements.get(i);if(starts[i]>=range[1]||starts[i]+element.getText().length()<=range[0])continue;
                int offset=starts[i];Rect piece=null;boolean mapped=!element.getSymbols().isEmpty();
                for(com.google.mlkit.vision.text.Text.Symbol symbol:element.getSymbols()){
                    int length=symbol.getText().length(),end=offset+length;
                    if(!element.getText().startsWith(symbol.getText(),offset-starts[i])){mapped=false;break;}
                    Rect bounds=symbol.getBoundingBox();if(offset<range[1]&&end>range[0]){if(bounds==null||bounds.isEmpty()){mapped=false;break;}if(piece==null)piece=new Rect(bounds);else piece.union(bounds);}offset=end;
                }
                if(offset!=starts[i]+element.getText().length())mapped=false;
                if(!mapped)piece=element.getBoundingBox();
                if(piece!=null&&!piece.isEmpty()){if(box==null)box=new Rect(piece);else box.union(piece);}
            }
            appendUniqueHit(candidates,box,wanted);
        }
    }
    private void appendUniqueHit(ArrayList<Hit> candidates,Rect box,String wanted){if(box==null||box.isEmpty())return;for(Hit hit:candidates)if(hit.rect.equals(box))return;candidates.add(new Hit(new Rect(box),wanted));}
    private boolean inside(Step s,Rect r){if(r.isEmpty())return false;double x=r.exactCenterX()*100.0/initialW,y=r.exactCenterY()*100.0/initialH;return x>=s.left&&x<=s.right&&y>=s.top&&y<=s.bottom;}
    private Hit accessibleHit(Step s,ArrayList<Hit> snapshot){
        TextRules.Prepared rule=TextRules.prepareSearch(s.text);
        ArrayList<Hit> list=new ArrayList<>();
        for(Hit h:snapshot)if(inside(s,h.rect)&&rule.matches(h.text)){
            boolean duplicate=false;for(Hit other:list)if(other.rect.equals(h.rect)){duplicate=true;break;}if(!duplicate)list.add(h);
        }
        list.sort(Comparator.comparingInt((Hit a)->a.rect.top).thenComparingInt(a->a.rect.left));
        return list.size()>=s.occurrence?list.get(s.occurrence-1):null;
    }
    private ArrayList<Hit> accessibleSnapshot(long token)throws Exception{
        long until=SystemClock.elapsedRealtime()+2500;int[] visited={0};
        AccessibilityNodeInfo root=getRootInActiveWindow();ArrayList<Hit> list=new ArrayList<>();
        if(root==null)return list;
        try{collect(root,list,0,visited,until,token);return list;}finally{root.recycle();}
    }
    private void collect(AccessibilityNodeInfo n,ArrayList<Hit> out,int depth,int[] visited,long until,long token)throws Exception{
        if(token!=generation.get()||destroyed)throw new CancellationException();
        if(depth>70||++visited[0]>2000||SystemClock.elapsedRealtime()>until)throw new ScreenQueryDelay("화면 항목이 너무 많거나 응답이 느립니다");
        if(n.isVisibleToUser()){
            CharSequence txt=n.getText();String value=txt==null?"":txt.toString();
            Rect r=new Rect();n.getBoundsInScreen(r);
            if(!value.isEmpty()&&!r.isEmpty()&&r.intersect(0,0,initialW,initialH))out.add(new Hit(r,value));
        }
        int children=n.getChildCount();for(int i=0;i<children;i++){
            if(SystemClock.elapsedRealtime()>until||token!=generation.get())throw new ScreenQueryDelay("화면 정보 읽기를 마치지 못했습니다");
            AccessibilityNodeInfo child=n.getChild(i);if(child!=null){try{collect(child,out,depth+1,visited,until,token);}finally{child.recycle();}}
        }
    }
    private void prepareDetectionWidgets(Macro macro,WatchConfig watch,long token)throws Exception{
        ArrayList<Step> scopes=new ArrayList<>();
        if(watch!=null&&!"ACCESS".equals(watch.rule.source))
            for(int i=0;i<watch.areaCount();i++)scopes.add(watch.areaConfig(i).rule);
        if(macro!=null)for(Step step:macro.steps)if(step.enabled&&step.textAction()&&!"ACCESS".equals(step.source))scopes.add(step);
        onUi(()->{controller.setDetectionRegions(scopes);return true;},token);
        if(scopes.isEmpty())return;
        gestureFrames(token);
        settleDetectionWidgets(token);
    }
    private void settleDetectionWidgets(long token)throws Exception{
        for(int i=0;i<4;i++){
            if(!onUi(()->controller.placeDetectionWidgets(),token))break;
            gestureFrames(token);
        }
        if(onUi(()->controller.ensureDetectionWidgetsClear(),token))gestureFrames(token);
    }
    private Bitmap screenshot(long token)throws Exception{
        ExecutionMetrics measured=executionMetrics;measured.beginCapture(activeTime());
        try{
            for(int retry=0;;retry++){
                ready(token);capturePhase=retry==0?"OCR 캡처 간격 대기":"OCR 복구 대기 · 재시도 "+retry;
                boolean reportedBlocked=false;
                while(captureRequests.size()>=2){
                    capturePhase="OCR 복구 대기 · 캡처 2개 무응답 · 접근성을 껐다 켜세요 · 정지 가능";
                    if(!reportedBlocked){recordError("OCR_CAPTURE_UNRESPONSIVE");log(capturePhase);reportedBlocked=true;}
                    sleep(100,token);
                }
                try{capturePhase=captureRequests.size()==0?"OCR 화면 캡처 중":"OCR 예비 캡처 중 · 이전 1개 무응답 · 정지 가능";return captureOnce(token);}
                catch(CaptureTimeout e){recordError("OCR_CAPTURE_TIMEOUT");log("OCR 캡처 응답 지연 · 터치 없이 복구 대기 · 정지 가능");}
                catch(StaleCapture e){ready(token);throw e;}
                catch(Exception e){
                    CaptureFailure failure=null;for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof CaptureFailure){failure=(CaptureFailure)cause;break;}
                    if(failure==null||!recoverableCapture(failure.error))throw e;
                    recordError("OCR_CAPTURE_ERROR_"+failure.error);
                    if(failure.error==ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)capturePacer.rejected(SystemClock.elapsedRealtime());
                    capturePhase="캡처 간격 조정 · 터치 없이 복구 대기";log(capturePhase);sleep(1000,token);
                }
            }
        }finally{capturePhase="";measured.endCapture(activeTime());}
    }
    private Bitmap cardScreenshot(long token,long maxPacerWait)throws Exception{
        if(captureRequests.size()>=2||capturePacer.remaining(SystemClock.elapsedRealtime())>maxPacerWait)return null;
        ExecutionMetrics measured=executionMetrics;
        measured.beginCapture(activeTime());
        try{
            Bitmap image=captureOnce(token,1500);
            Bitmap normalized=null;
            try{normalized=OcrNative.cardColors(image);return normalized;}
            finally{if(normalized!=image)image.recycle();}
        }
        catch(CaptureTimeout timeout){return null;}
        catch(Exception error){
            for(Throwable cause=error;cause!=null;cause=cause.getCause()){
                if(cause instanceof CaptureFailure failure){
                    if(failure.error==ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT)
                        capturePacer.rejected(SystemClock.elapsedRealtime());
                    return null;
                }
            }
            throw error;
        }finally{measured.endCapture(activeTime());}
    }

    private boolean recoverableCapture(int error){return error==ERROR_TAKE_SCREENSHOT_INTERNAL_ERROR||error==ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT||error==ERROR_TAKE_SCREENSHOT_INVALID_DISPLAY;}
    private static final class CaptureTimeout extends IllegalStateException {CaptureTimeout(Throwable cause){super("OCR 화면 캡처 응답 시간이 초과되었습니다",cause);}}
    private static final class TargetChanged extends IllegalStateException {TargetChanged(){super("대상 앱이 바뀌어 이전 화면 인식을 버립니다");}}
    private static final class StaleCapture extends IllegalStateException {StaleCapture(){super("일시정지 이전 화면은 버리고 다시 확인합니다");}}
    private static final class CaptureFailure extends IllegalStateException {
        final int error;CaptureFailure(int error){super(captureError(error));this.error=error;}
    }
    private Bitmap captureOnce(long token)throws Exception{return captureOnce(token,8000);}

    private Bitmap captureOnce(long token,long responseMs)throws Exception{
        try{
            OverlaySnapshot previous=captureOverlay.get();
            captureOverlay.remove();
            // A new or moved overlay needs the existing compositor settling time.
            boolean settle=onUi(()->controller.prepareCaptureMode()
                    ||previous==null||!previous.same(controller.captureMask()),token);
            if(settle)sleep(150,token);
            long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
            if(onUi(()->controller.detectionWidgetsOverlap(),token))settleDetectionWidgets(token);
            OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
            CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
            try{
            onUi(()->{
                if(revision!=pauseRevision.get())throw new StaleCapture();
                long requestId=captureRequests.begin();
                if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
                long requestedAt=SystemClock.elapsedRealtime();
                try{screenshotSource.take(getMainExecutor(),new TakeScreenshotCallback(){
                @Override public void onSuccess(ScreenshotResult r){
                    capturePacer.responded(requestedAt,SystemClock.elapsedRealtime());captureRequests.complete(requestId);
                    Bitmap copy=null;try{if(token!=generation.get()||f.isDone()){f.cancel(false);return;}if(paused||revision!=pauseRevision.get()){f.completeExceptionally(new StaleCapture());return;}Bitmap hardware=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());if(hardware==null)throw new IllegalStateException("화면 이미지가 비었습니다");copy=hardware.copy(Bitmap.Config.ARGB_8888,true);hardware.recycle();if(!f.complete(copy))copy.recycle();}catch(Exception e){if(copy!=null&&!copy.isRecycled())copy.recycle();f.completeExceptionally(e);}finally{r.getHardwareBuffer().close();}
                }
                @Override public void onFailure(int error){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);CaptureFailure failure=new CaptureFailure(error);if(!f.completeExceptionally(failure))recordError("OCR_CAPTURE_LATE_ERROR_"+error,captureDetail);}
                });}catch(Exception e){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);f.completeExceptionally(e);}
                return true;
            },token);
            Bitmap image=await(f,token,responseMs,"OCR 화면 캡처 응답 시간이 초과되었습니다");try{OverlaySnapshot after=onUi(()->controller.captureMask(),token);if(!mask.same(after)){recordError("OCR_CAPTURE_OVERLAY_CHANGED","before="+mask.revision+"/"+mask.windowRevision+" "+mask.areas+", after="+after.revision+"/"+after.windowRevision+" "+after.areas+", beforeAt="+mask.observedAt+", afterAt="+after.observedAt+", event="+after.windowEvent);throw new StaleCapture();}mask.mask(image);captureOverlay.set(mask);return image;}catch(Exception invalid){image.recycle();throw invalid;}}catch(Exception e){f.thenAccept(b->{if(b!=null&&!b.isRecycled())b.recycle();});f.completeExceptionally(e);if("OCR 화면 캡처 응답 시간이 초과되었습니다".equals(e.getMessage()))throw new CaptureTimeout(e);for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw e;}
        }finally{ui.post(()->{if(controller!=null)controller.setCaptureMode(false);});}
    }
    static String captureError(int error){
        String reason;switch(error){case 2:reason="접근성 캡처 권한 없음 · PXE 접근성을 다시 켜세요";break;case 3:reason="캡처 간격이 너무 짧습니다";break;case 4:reason="캡처할 화면을 찾지 못했습니다";break;case 6:reason="보안 화면으로 보고되어 캡처가 거부되었습니다 · 화면 정보도 앱이 제공하는 글자만 읽을 수 있습니다";break;default:reason="화면 캡처 응답 오류 · 해당 블루스택 창과 PXE 접근성을 다시 시작하세요";}
        return "OCR 화면 캡처 실패("+error+") · "+reason;
    }
    private void input(String text,long token)throws Exception{
        boolean ok=onUi(()->{AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return false;AccessibilityNodeInfo focus=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);if(focus==null)focus=editable(root,0);boolean result=false;if(focus!=null){Bundle args=new Bundle();args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);result=focus.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args);focus.recycle();}root.recycle();return result;},token);
        if(!ok)throw new IllegalStateException("입력 칸을 먼저 터치하세요. 이 앱의 입력 칸이 접근성 입력을 지원하지 않을 수도 있습니다");
    }
    private AccessibilityNodeInfo editable(AccessibilityNodeInfo n,int depth){if(depth>60)return null;if(n.isEditable()&&n.isVisibleToUser())return AccessibilityNodeInfo.obtain(n);for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null){AccessibilityNodeInfo found=editable(c,depth+1);c.recycle();if(found!=null)return found;}}return null;}
}
