# Source comparison

```diff
--- 43차/source/README.md
+++ 44차/source/README.md
@@ -1,5 +1,5 @@
-# PXE 43차 · 4.3.0 소스
+# PXE 44차 · 4.4.0 소스
 
-글자 동작에서 계속 기다리기와 목록 아래로 스크롤을 함께 선택하면 화면을 조금씩 내리며 같은 글자를 다시 찾습니다. 글자를 찾거나 사용자가 정지할 때까지 진행합니다. 읽기 오류, 외부 가림, 대상 앱 전환 중에는 스크롤을 보류합니다.
+목록의 첫 글자를 눌러 대상 앱 화면에 들어간 뒤, 계속 기다리기로 실행되는 글자 터치가 아직 보이지 않으면 기존의 짧은 스크롤로 다시 확인합니다. 별도로 선택한 뒤로가기·건너뛰기 등의 처리와 최초 목록 탐지는 기존 경로를 사용합니다.
 
 [빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 43차/source/app/build.gradle
+++ 44차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 43; versionName '4.3.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 44; versionName '4.4.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- 43차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ScrollWait43Test.java
+++ 44차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ScrollWait43Test.java
@@ -86,6 +86,54 @@
     @Test public void adaptiveWaitScrollsUntilItFindsTheTarget() throws Exception {verifySearch(true);}
     @Test public void legacyWaitScrollsUntilItFindsTheTarget() throws Exception {verifySearch(false);}
 
+    private void verifyWatchEntry(boolean adaptive) throws Exception {
+        AtomicInteger entries=new AtomicInteger(),captures=new AtomicInteger();
+        Button entry=new Button(h.a);
+        h.main(()->{
+            entry.setText("진입 글자 대기");entry.setAllCaps(false);
+            LinearLayout first=new LinearLayout(h.a);first.setOrientation(LinearLayout.VERTICAL);
+            first.setPadding(0,Math.round(h.screenY(560)),0,0);first.setBackgroundColor(0xffffffff);
+            first.addView(entry,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,64)));
+            entry.setOnClickListener(v->{entries.incrementAndGet();h.a.setContentView(list);});
+            h.a.setContentView(first);
+        });
+        Field screenField=MacroService.class.getDeclaredField("screenshotSource");screenField.setAccessible(true);
+        MacroService.ScreenshotSource screenshot=(MacroService.ScreenshotSource)screenField.get(h.svc);
+        screenField.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{
+            captures.incrementAndGet();screenshot.take(executor,callback);
+        });
+        try{
+            Step search=new Step("TEXT_TAP");
+            search.text="목록 연결 검사";search.source="OCR";search.waitForever=true;search.immediate=true;
+            search.timeout=350;search.retryDelay=300;search.retries=0;search.after=0;
+            assertEquals("STOP",search.failure);
+            Step hold=new Step("WAIT");hold.duration=60000;
+            Macro macro=new Macro();macro.name="44차 진입 후 검사";macro.adaptiveWait=adaptive;
+            macro.steps.add(search);macro.steps.add(hold);
+            WatchConfig watch=new WatchConfig();watch.rule.text="첫 진입 검사";watch.rule.source="OCR";watch.rule.immediate=true;
+            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;watch.tapFound=true;
+            watch.startMs=0;watch.entryMs=300;watch.intervalSeconds=60;watch.repetitions=1;watch.preventDuplicate=false;
+            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
+            h.waitFor(()->captures.get()>=2,12000,"첫 글자가 없는 목록에서 OCR 진행 확인");
+            SystemClock.sleep(850);
+            assertEquals(0,entries.get());assertEquals("진입 전에는 새 스크롤 없음",0,swipes.get());
+            h.main(()->entry.setText("첫 진입 검사"));
+            h.waitFor(()->entries.get()==1,10000,"목록 글자를 실제 터치");
+            h.waitFor(()->taps.get()==1,22000,"진입 뒤 별도 옵션 없이 스크롤 후 글자 터치");
+            assertTrue(swipes.get()>=2);
+            float expected=h.svc.size()[1]*(float)(ScrollMotion.START_Y-ScrollMotion.END_Y)/100f;
+            assertEquals(expected,shortest,2);assertEquals(expected,longest,2);
+            assertEquals(1,entries.get());assertEquals(1,taps.get());
+            android.util.Log.i("PXE_ENTRY44_QA","adaptive="+adaptive+" before=0 entries="+entries.get()+" swipes="+swipes.get()+" taps="+taps.get()+" distance="+longest);
+        }finally{
+            h.main(()->h.svc.stop());
+            screenField.set(h.svc,screenshot);
+        }
+    }
+
+    @Test public void onlyScrollsAfterWatchEntryWithAdaptiveWait() throws Exception {verifyWatchEntry(true);}
+    @Test public void onlyScrollsAfterWatchEntryWithLegacyWait() throws Exception {verifyWatchEntry(false);}
+
     @Test public void pauseAndStopSuspendTheMissingTextSearch() throws Exception {
         start(true,"ＺＸＱ찾을수없는검사");
         h.waitFor(()->swipes.get()>=2,16000,"대상이 없는 동안 반복 스크롤");
--- 43차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 44차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -327,9 +327,9 @@
         finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;paused=false;clearNotification();ui.post(()->{if(controller!=null)controller.update();});}}}
     }
     private void runSequence(Macro m,long token)throws Exception{
-        runSequence(m,token,"","");
-    }
-    private void runSequence(Macro m,long token,String entryTarget,String watchTarget)throws Exception{
+        runSequence(m,token,"","",false);
+    }
+    private void runSequence(Macro m,long token,String entryTarget,String watchTarget,boolean entered)throws Exception{
             for(int round=1;m.rounds==0||round<=m.rounds;round++){
                 ready(token);hudRound=round;hudTotal=m.rounds;
                 if(!watching)cycleStartedAt=SystemClock.elapsedRealtime();
@@ -338,7 +338,7 @@
                     log(round+"회 · "+(index+1)+"/"+m.steps.size()+" "+s.name());
                     Integer jump=null;for(int r=0;r<s.repeat;r++){
                         ready(token);liveAction="매크로 "+round+"/"+(m.rounds==0?"∞":m.rounds)+"회 · "+(index+1)+"번 "+s.name()+(s.repeat>1?" "+(r+1)+"/"+s.repeat:"");
-                        Step nextStep=nextEnabled(m,index);StepExecution execution=new StepExecution(m.adaptiveWait,AdaptiveWaitPolicy.eligible(m,s,nextStep)?nextStep:null,r==0&&pending!=null&&pending.next==s?pending:null);
+                        Step nextStep=nextEnabled(m,index);StepExecution execution=new StepExecution(m.adaptiveWait,AdaptiveWaitPolicy.eligible(m,s,nextStep)?nextStep:null,r==0&&pending!=null&&pending.next==s?pending:null,entered?watchTarget:"");
                         execution.entryTarget=entryTarget;
                         entryTarget="";
                         pending=null;
@@ -373,8 +373,8 @@
         TextTransition(Step next,String target,long token,long revision,boolean early,boolean same){this.next=next;this.target=target;this.token=token;this.revision=revision;this.early=early;gate=same?new AdaptiveWaitPolicy.Reappearance():null;}
     }
     private static final class StepExecution {
-        final boolean adaptive;final Step next;final TextTransition incoming;TextTransition outgoing;String entryTarget="";
-        StepExecution(boolean adaptive,Step next,TextTransition incoming){this.adaptive=adaptive;this.next=next;this.incoming=incoming;}
+        final boolean adaptive;final Step next;final TextTransition incoming;final String enteredTarget;TextTransition outgoing;String entryTarget="";
+        StepExecution(boolean adaptive,Step next,TextTransition incoming,String enteredTarget){this.adaptive=adaptive;this.next=next;this.incoming=incoming;this.enteredTarget=enteredTarget;}
     }
     public synchronized void startWatch(WatchConfig original){
         if(!connectionActive())throw new IllegalStateException("PXE 접근성을 다시 켜세요");
@@ -462,7 +462,7 @@
                                 WatchStore.blocked(this,areaConfigs[selected],true);
                                 gates[selected].reserve();
                             }
-                            configuredSleep(m.startDelay,token);runSequence(m,token,entryTarget,p.targetPackage);
+                            configuredSleep(m.startDelay,token);runSequence(m,token,entryTarget,p.targetPackage,p.tapFound);
                             lastAction="매크로 "+p.repetitions+"회 완료";liveAction="전체 반복 완료 → 뒤로가기 대기";sleep(p.beforeBackMs,token);
                             ready(token);deadline=overall;watchPhase="뒤로가기";log("매크로 완료 · 탐지 화면으로 뒤로가기");
                             for(int i=0;i<p.backCount;i++){global(GLOBAL_ACTION_BACK,token);lastAction="뒤로가기 "+(i+1)+"/"+p.backCount+"회 완료";watchPhase="뒤로가기 완료 · 목록 대기";sleep(p.returnMs,token);}
@@ -615,7 +615,7 @@
         if(remaining>0)configuredSleep(remaining,token);
     }
     private TextObservation waitText(Step s,long token,String target,StepExecution execution)throws Exception{
-        if(!execution.adaptive||!s.canWaitForever())return waitTextLegacy(s,token,target,!execution.entryTarget.isEmpty());
+        if(!execution.adaptive||!s.canWaitForever())return waitTextLegacy(s,token,target,execution);
         TextTransition incoming=execution.incoming;long started=activeTime();
         long leadingUntil=incoming==null?0:incoming.leadingUntil;ExecutionMetrics measured=executionMetrics;
         if(leadingUntil>activeTime())measured.beginConfigured(activeTime(),leadingUntil);
@@ -636,7 +636,7 @@
                 if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
                 if(hit!=null)return new TextObservation(hit,frame);
                 long now=activeTime(),elapsed=AdaptiveWaitPolicy.timeoutElapsed(started,leadingUntil,now);
-                boolean scrollMiss=!matched&&searchableScrollMiss(s,frame,target,token);
+                boolean scrollMiss=!matched&&searchableScrollMiss(s,frame,target,token,execution.enteredTarget);
                 if(scrollMiss&&now>=leadingUntil&&elapsed>=s.timeout){
                     scrollToSearch(s,target,token,revision);
                     started=activeTime();
@@ -654,8 +654,10 @@
             }
         }finally{measured.endConfigured(activeTime());}
     }
-    private boolean searchableScrollMiss(Step step,ScanFrame frame,String target,long token)throws Exception{
-        if(!step.waitForever||!"SCROLL_RETRY".equals(step.failure)||frame.interrupted||target.isEmpty())return false;
+    private boolean searchableScrollMiss(Step step,ScanFrame frame,String target,long token,String enteredTarget)throws Exception{
+        if(!step.waitForever||frame.interrupted||target.isEmpty())return false;
+        boolean afterEntry=target.equals(enteredTarget)&&"TEXT_TAP".equals(step.type)&&"STOP".equals(step.failure);
+        if(!afterEntry&&!"SCROLL_RETRY".equals(step.failure))return false;
         boolean read=frame.text!=null||frame.accessible!=null&&!frame.accessible.isEmpty();
         // 자체 위젯은 가린 픽셀을 계속 제외하되 외부 창이 가린 동안에는 스크롤하지 않습니다.
         return read&&!onUi(()->controller.hasOtherOverlayIn(step),token);
@@ -670,7 +672,8 @@
         liveAction="화면 가림 해소 대기 · 위젯을 옮기거나 열린 창을 닫으면 계속";
         do{sleep(150,token);}while(onUi(()->controller.hasOtherOverlayIn(scope),token));
     }
-    private TextObservation waitTextLegacy(Step s,long token,String target,boolean fastEntry)throws Exception{
+    private TextObservation waitTextLegacy(Step s,long token,String target,StepExecution execution)throws Exception{
+        boolean fastEntry=!execution.entryTarget.isEmpty();
         long elapsed=0,started=activeTime();
         do{
             ready(token);long before=SystemClock.elapsedRealtime(),revision=pauseRevision.get();
@@ -685,7 +688,7 @@
             if(revision!=pauseRevision.get())throw new StaleCapture();
             if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))continue;
             if(h!=null)return new TextObservation(h,frame);
-            boolean scrollMiss=searchableScrollMiss(s,frame,target,token);
+            boolean scrollMiss=searchableScrollMiss(s,frame,target,token,execution.enteredTarget);
             if(scrollMiss&&activeTime()-started>=s.timeout){
                 scrollToSearch(s,target,token,revision);
                 started=activeTime();
--- 43차/source/app/src/main/java/kr/yunseok/touchmacro/MainActivity.java
+++ 44차/source/app/src/main/java/kr/yunseok/touchmacro/MainActivity.java
@@ -310,7 +310,7 @@
             }else{
                 failure=spinner(advanced,"글자가 없으면",new String[]{"매크로 정지","다음 동작으로","뒤로가기 후 다시 찾기","같은 화면에서 다시 확인","목록 아래로 스크롤 후 다시 찾기"},selected(failureValues,s.failure));
                 fields.put("retries",field(advanced,"최대 재시도 횟수 · 0~100",Integer.toString(s.retries),true));fields.put("retryDelay",timeField(advanced,"재시도 전 화면 대기 · 초, 최소 0.3",s.retryDelay));
-                text(advanced,"계속 기다리기와 목록 아래로 스크롤을 함께 선택하면 글자를 찾거나 정지할 때까지 짧게 내려가며 다시 찾습니다. 최대 횟수는 유한 대기에 적용합니다.",11,muted);
+                text(advanced,"목록의 글자를 눌러 들어간 뒤에는 계속 기다리기 중 다음 글자가 안 보이면 짧게 내려가며 다시 찾습니다. 뒤로가기 등 별도로 선택한 동작은 그대로 적용합니다.",11,muted);
             }
         }
         if(s.type.equals("INPUT"))fields.put("text",field(f,"입력할 문자 · 여러 줄 가능",s.text,false));
@@ -377,7 +377,7 @@
       text(f,"글자 탭에서 문구를 입력하세요. ‘글자 찾기 시작’을 누르면 3초 뒤 인식해 터치합니다. ‘미리보기’는 초록 테두리로 위치만 표시합니다. 다른 앱에서 쓰려면 ‘다른 앱에서 사용’을 눌러 그 앱으로 이동해 ‘글자’를 누르세요.",14,ink);
       text(f,"곡선·멀티터치 녹화",18,blue);text(f,"매크로 탭의 ‘녹화’ 또는 컨트롤 더보기의 ‘녹화’를 누릅니다. 손가락으로 탭, 곡선 스와이프, 두 손가락 확대·축소를 그리세요. 손을 떼면 원래 앱에 같은 제스처를 재생한 뒤 다음 동작을 녹화합니다. ‘녹화 끝내기’로 저장합니다. 녹화 영역에서는 제스처가 손을 뗀 뒤 전달됩니다. 동시 경로는 최대 20개, 한 제스처는 최대 59초입니다.",14,ink);
       text(f,"다른 앱 위에서 편집",18,blue);text(f,"PXE 아이콘을 누르면 바로 접고 펼칩니다. 끌면 이동하고 길게 누르면 정지합니다. 더보기에서 탐지 시작과 영역 지정, 녹화와 동작 편집을 선택합니다. 번호 점을 끌면 터치 위치가 수정됩니다. 모양은 설정 탭에서 크기·불투명도·라이트/다크를 조절하세요.",14,ink);
-      text(f,"글자가 없을 때",18,blue);text(f,"글자 동작을 편집하면 정지, 건너뛰기, 뒤로가기 후 재검색, 같은 화면 재확인, 스크롤 재검색을 선택할 수 있습니다. 계속 기다리기와 목록 아래로 스크롤을 함께 켜면 글자를 찾거나 정지할 때까지 조금씩 내려가며 다시 찾습니다. 캡처·OCR 오류는 글자 없음으로 처리하지 않습니다.",14,ink);
+      text(f,"글자가 없을 때",18,blue);text(f,"글자 동작을 편집하면 정지, 건너뛰기, 뒤로가기 후 재검색, 같은 화면 재확인, 스크롤 재검색을 선택할 수 있습니다. 목록의 글자를 눌러 들어간 뒤 계속 기다리기 중 다음 글자가 안 보이면 조금씩 내려가며 다시 찾습니다. 검색 영역을 직접 지정할 수 있습니다.",14,ink);
       text(f,"실행과 데이터",18,blue);text(f,"실행 중에는 알림의 정지 버튼도 사용할 수 있습니다. 설정의 ‘화면 켜짐 유지’는 실행 동안만 적용됩니다. 잠금 화면·화면 회전·최대 실행 시간 도달 시 중단합니다. 이미 전달된 긴 제스처는 정지 후 잠깐 마무리될 수 있습니다. 이름별 저장과 JSON 파일로 백업하세요. 앱을 삭제하면 앱 안의 저장본은 사라집니다.",13,muted);
       text(f,"한글 OCR은 기기 안에서 동작합니다. 보안 화면은 캡처가 막힐 수 있고, 폰트·화질에 따라 오인식할 수 있으므로 인식 테스트와 미리보기로 확인하세요. 문자 입력은 접근성 입력을 지원하는 입력 칸에서 가능합니다.",13,muted);show(new AlertDialog.Builder(this).setView(wrap(f)).setPositiveButton("닫기",null),null);
     }
--- 43차/source/tools/project_paths.py
+++ 44차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""43차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""44차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '43차':
+if _source.parent.name == '44차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build43' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build44' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('43차 기준 소스 또는 실제 build43 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '43차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build43/source')))
-DELIVERY = PROJECT / '43차'
+    raise RuntimeError('44차 기준 소스 또는 실제 build44 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '44차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build44/source')))
+DELIVERY = PROJECT / '44차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
