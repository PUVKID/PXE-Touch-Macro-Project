# Source comparison

```diff
--- 37차/source/README.md
+++ 38차/source/README.md
@@ -1,5 +1,7 @@
-# PXE 37차 · 3.7.0 소스
+# PXE 38차 · 3.8.0 소스
 
-캡처에 가린 영역은 글자 부재로 판정하지 않습니다. PXE 위젯 아래는 캡처 순간에 읽고, 설정창 등으로 계속 가려지면 실행을 유지하며 새 화면을 기다립니다. Android가 실행 중 제스처를 취소하면 해당 동작을 재전송하지 않고 다음 단계로 진행합니다.
+캡처와 자동 터치 동안 진행창은 같은 위치·불투명도를 유지합니다. 실제 보이는 픽셀만 OCR에 사용합니다. 픽셀이 위젯 뒤에 있고 앱이 화면 정보로 글자를 제공하지 않으면 가림 해제 뒤 이어집니다.
 
-[빌드 방법](빌드방법.txt)을 참조하세요. Android SDK 35, Java 17, Gradle 8.13을 사용합니다. 서명키는 별도 빌드 환경에서 공급합니다.
+확장 진행창은 단계·인식·직전 동작과 시간 정보를 고정 행에 표시합니다. 자세한 실행 기록은 앱에 남습니다.
+
+[빌드 방법](빌드방법.txt) · Android SDK 35 · Java 17 · Gradle 8.13
--- 37차/source/app/build.gradle
+++ 38차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 37; versionName '3.7.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 38; versionName '3.8.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- 37차/source/app/src/androidTest/java/kr/yunseok/touchmacro/InterruptRecovery37Test.java
+++ 38차/source/app/src/androidTest/java/kr/yunseok/touchmacro/InterruptRecovery37Test.java
@@ -92,6 +92,9 @@
 
     @Test public void visibleMissingTextStillObeysConfiguredLimit() throws Exception {
         Macro macro=textMacro(false,"없는검증문자열");
+        // Constrain this fixture to unobscured pixels. Full-screen OCR includes the stationary HUD.
+        Step step=macro.steps.get(0);
+        step.left=20;step.top=25;step.right=80;step.bottom=42;
         h.main(()->h.svc.start(macro));
         h.waitFor(()->!h.svc.running,9000,"실제 부재는 원래 대기 제한 적용");
         assertEquals(0,taps.get());
--- 37차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
+++ 38차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
@@ -5,8 +5,8 @@
  @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());});screen=MacroService.class.getDeclaredField("screenshotSource");screen.setAccessible(true);original=(MacroService.ScreenshotSource)screen.get(h.svc);engine=MacroService.class.getDeclaredField("recognizer");engine.setAccessible(true);originalEngine=(com.google.mlkit.vision.text.TextRecognizer)engine.get(h.svc);engine.set(h.svc,Proxy.newProxyInstance(com.google.mlkit.vision.text.TextRecognizer.class.getClassLoader(),new Class<?>[]{com.google.mlkit.vision.text.TextRecognizer.class},(proxy,method,args)->{Object result=method.invoke(originalEngine,args);if(method.getName().equals("process")){recognitions.incrementAndGet();((com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>)result).addOnSuccessListener(Runnable::run,text->latestText=text.getText());}return result;}));screen.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});}
  @After public void close()throws Exception{if(h.a!=null){h.screenshot("34_overlay_"+caseName.getMethodName()+".png");org.json.JSONObject data=new org.json.JSONObject().put("captures",captures.get()).put("recognitions",recognitions.get()).put("ocr",latestText).put("entry_text",h.entry.getText().toString()).put("entry_attached",h.entry.isAttachedToWindow()).put("entry_shown",h.entry.isShown()).put("log",h.svc==null?"":h.svc.logText());Field input=MacroService.class.getDeclaredField("lastOcrInput");input.setAccessible(true);OcrInput last=(OcrInput)input.get(h.svc);if(last!=null)data.put("input_source",last.source.toString()).put("input_width",last.inputWidth).put("input_height",last.inputHeight).put("scale_x",last.scaleX);try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_overlay_"+caseName.getMethodName()+".json"))){out.write(data.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}h.end();if(engine!=null&&h.svc!=null)engine.set(h.svc,originalEngine);if(screen!=null&&h.svc!=null)screen.set(h.svc,original);if(profile!=null)WatchStore.blocked(h.a,profile,false);}
  void start(boolean blocked,boolean narrow)throws Exception{Macro m=new Macro();m.name="가림 검사";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);profile=new WatchConfig();profile.rule.text="ZXQ991실험";profile.rule.match="CONTAINS";profile.rule.source="OCR";profile.rule.immediate=true;profile.targetPackage=h.a.getPackageName();profile.macroName=m.name;profile.startMs=0;profile.entryMs=300;profile.returnMs=300;profile.settleMs=300;profile.intervalSeconds=60;profile.repetitions=1;profile.rearmMs=1000;profile.preventDuplicate=blocked;if(narrow){profile.rule.left=18;profile.rule.top=25;profile.rule.right=85;profile.rule.bottom=42;}h.main(()->{Store.put(h.a,m);WatchStore.blocked(h.a,profile,blocked);h.svc.startWatch(profile);});h.waitFor(()->captures.get()>=1,12000,"캡처 시작");Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{try{RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);Method expand=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);expand.setAccessible(true);expand.invoke(hud,true);}catch(Exception e){throw new RuntimeException(e);}});}
- @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false,true);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001||view.getTransitionAlpha()!=1f)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
- @Test public void realAbsenceBehindWidgetUnlocksAndReappearanceTaps()throws Exception{start(true,false);h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"위젯을 켠 상태에서 실제 부재 확인");h.main(()->h.entry.setText("ZXQ991실험"));h.waitFor(()->taps.get()==1,12000,"진짜 재등장 · OCR="+latestText);assertEquals(1,taps.get());}
+ @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false,false);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001||view.getTransitionAlpha()!=1f)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
+ @Test public void maskedAbsenceKeepsLockUntilUserMovesOrHidesHud()throws Exception{start(true,false);h.waitFor(()->captures.get()>=3,12000,"가림 관측");assertTrue(WatchStore.blocked(h.a,profile));h.main(()->h.svc.controller().setVisible(false));h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"가림 없는 실제 부재 확인");h.main(()->h.entry.setText("ZXQ991실험"));h.waitFor(()->taps.get()==1,12000,"진짜 재등장 · OCR="+latestText);assertEquals(1,taps.get());}
 
- @Test public void finiteBranchUsesActualExposedAbsence()throws Exception{Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.waitForever=false;m.steps.add(branch);Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"미관측 유한 분기 종료");assertEquals("실제로 가림을 해소한 화면에서 없음 분기 실행",1,taps.get());}
+ @Test public void finiteBranchWaitsForActualUncoveredAbsence()throws Exception{Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.waitForever=false;m.steps.add(branch);Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);h.main(()->h.svc.start(m));h.waitFor(()->h.svc.progressText().contains("가림 해소 대기"),12000,"가린 화면에서 분기 보류");assertEquals(0,taps.get());h.main(()->h.svc.controller().setVisible(false));h.waitFor(()->!h.svc.running,12000,"가림 해소 뒤 유한 분기");assertEquals("실제로 가림을 해소한 화면에서 없음 분기 실행",1,taps.get());}
 }
--- 37차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
+++ 38차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Widget36Test.java
@@ -50,14 +50,14 @@
         TextView indicator = (TextView) f.get(hud);
         assertEquals("0/3", h.svc.compactCounter());
         h.waitFor(() -> "▶".contentEquals(indicator.getText()), 2500, "실행 표시");
-        h.screenshot("36_widget_running.png");
+        h.screenshot("38_widget_running.png");
         h.main(() -> h.svc.togglePause());
         h.waitFor(() -> "Ⅱ".contentEquals(indicator.getText()), 2500, "일시정지 표시");
         h.main(() -> h.svc.stop());
         h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
     }
 
-    @Test public void realOcrTapsTextOriginallyCoveredByExpandedHud() throws Exception {
+    @Test public void coveredOcrWaitsWithVisibleHudThenUsesFreshFrameAfterDrag() throws Exception {
         AtomicInteger taps = new AtomicInteger();
         Button[] button = new Button[1];
         h.main(() -> {
@@ -82,16 +82,63 @@
         Step text = new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";
         text.waitForever=true;text.immediate=true;text.after=0;macro.steps.add(text);
         h.main(() -> h.svc.start(macro));
-        h.waitFor(() -> !h.svc.running, 15000, "위젯에 가린 글자 실제 OCR·터치 완료");
-        assertEquals(1,taps.get());
-        h.waitFor(() -> hud.gestureView().getTransitionAlpha()==1f,2000,"캡처 뒤 위젯 복원");
+        h.waitFor(() -> h.svc.progressText().contains("가림 해소 대기"),12000,"실제 OCR 뒤 가림 대기");
+        Rect[] start=new Rect[1];
+        h.main(()->start[0]=h.bounds(hud.gestureView()));
+        float alpha=hud.gestureView().getAlpha();
+        AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
+        java.util.concurrent.atomic.AtomicBoolean active=new java.util.concurrent.atomic.AtomicBoolean(true);
+        h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){
+            public void doFrame(long timestamp){
+                if(!active.get())return;
+                View v=hud.gestureView();
+                frames.incrementAndGet();
+                if(v.getVisibility()!=View.VISIBLE||v.getTransitionAlpha()!=1f||v.getAlpha()!=alpha||!start[0].equals(h.bounds(v)))changes.incrementAndGet();
+                android.view.Choreographer.getInstance().postFrameCallback(this);
+            }
+        }));
+        SystemClock.sleep(2000);
+        active.set(false);
+        assertTrue(frames.get()>=30);
+        assertEquals("캡처 동안 가시성·불투명도·좌표 유지",0,changes.get());
+        assertEquals(0,taps.get());
+        assertTrue(h.svc.running);
+        Rect b=start[0];
+        h.drag(b.centerX(),b.top+Ui.dp(h.a,18),b.centerX(),b.top+Math.round(h.screenY(610)));
+        h.waitFor(() -> !h.svc.running,15000,"위젯 이동 후 실제 글자 터치");
+        assertEquals(h.svc.logText(),1,taps.get());
+        android.util.Log.i("PXE_HUD38_QA","frames="+frames.get()+" changes="+changes.get()+" taps="+taps.get());
     }
 
-    @Test public void exposureRestoresAutomaticallyIfCaptureDoesNotReturn() throws Exception {
-        h.main(() -> {
-            assertTrue(h.svc.controller().exposeCaptureScopes(new Step[]{new Step()}));
-            assertEquals(0f,hud.gestureView().getTransitionAlpha(),0f);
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
         });
-        h.waitFor(() -> hud.gestureView().getTransitionAlpha()==1f,2000,"응답 없는 캡처 뒤 위젯 복원");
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
     }
 }
--- 37차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 38차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -26,7 +26,7 @@
   if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
   owner.restartWatch(WatchStore.load(owner));
  }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(owner.progressText(),owner.timingText(),visible);}}
+ private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible);}}
  public void showSetupCoach(String kind){
   if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
   show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
@@ -93,44 +93,16 @@
   return java.util.concurrent.CompletableFuture.allOf(frames.toArray(new java.util.concurrent.CompletableFuture<?>[0])).thenApply(v->true);
  }
  public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
- public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();else restoreCaptureWidgets();setVisible(visible);}
+ public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
  private long overlayRevision=0;
- private final ArrayList<View> transparentCaptureWidgets=new ArrayList<>(2);
- private final Runnable restoreCaptureWidgets=this::restoreCaptureWidgets;
  private Rect captureBounds(View view){
   if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()
       ||view.getAlpha()<=0||view.getTransitionAlpha()<=0||view.getWidth()==0||view.getHeight()==0)return null;
   int[] at=new int[2];view.getLocationOnScreen(at);int pad=dp(8);
   return new Rect(at[0]-pad,at[1]-pad,at[0]+view.getWidth()+pad,at[1]+view.getHeight()+pad);
  }
- /** Only our two utility widgets may become transparent, and only during a capture lease. */
- boolean exposeCaptureScopes(Step[] scopes){
-  restoreCaptureWidgets();
-  int[] size=owner.size();Rect[] areas=new Rect[scopes.length];
-  for(int i=0;i<areas.length;i++)areas[i]=OcrInput.region(scopes[i],size[0],size[1]);
-  for(View widget:new View[]{panel,hud==null?null:hud.gestureView()}){
-   Rect bounds=captureBounds(widget);if(bounds==null)continue;
-   for(Rect area:areas)if(Rect.intersects(area,bounds)){
-    transparentCaptureWidgets.add(widget);
-    widget.setTransitionAlpha(0f);
-    overlayChanged();
-    break;
-   }
-  }
-  if(transparentCaptureWidgets.isEmpty())return false;
-  h.postDelayed(restoreCaptureWidgets,700);
-  return true;
- }
- private void restoreCaptureWidgets(){
-  h.removeCallbacks(restoreCaptureWidgets);
-  for(View widget:transparentCaptureWidgets)widget.setTransitionAlpha(1f);
-  if(!transparentCaptureWidgets.isEmpty()){transparentCaptureWidgets.clear();overlayChanged();}
- }
- boolean captureWidgetsExposed(){return !transparentCaptureWidgets.isEmpty();}
-
  void overlayChanged(){overlayRevision++;}
  boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
- boolean avoidCaptureScopes(Step[] scopes){if(hud==null)return false;int[] size=owner.size();Rect[] boxes=new Rect[scopes.length];for(int i=0;i<scopes.length;i++)boxes[i]=OcrInput.region(scopes[i],size[0],size[1]);return hud.avoid(boxes);}
  boolean hasOtherOverlayIn(Step scope){
   int[] size=owner.size();
   Rect area=OcrInput.region(scope,size[0],size[1]);
@@ -157,7 +129,7 @@
  }
  public boolean shown(){return panel!=null;}
  private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
- public void close(){restoreCaptureWidgets();gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
+ public void close(){gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
  // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
  void dispose(){disposed=true;close();}
  private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
--- 37차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 38차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -178,6 +178,44 @@
         else if(running&&delayUntil>SystemClock.elapsedRealtime()&&(!watching||watchPhase.equals("매크로 실행")||watchPhase.startsWith("새로고침")||watchPhase.equals("시작 대기")||watchPhase.startsWith("뒤로가기 완료")))phase+=" · "+String.format(Locale.KOREA,"%.1f초 남음",(delayUntil-SystemClock.elapsedRealtime())/1000.0);
         return phase+(lastAction.isEmpty()?"":"\n직전: "+lastAction);
     }
+    String hudPhase(){
+        if(paused)return "일시정지";
+        if(!running)return status;
+        String phase=watching&&!"매크로 실행".equals(watchPhase)?watchPhase:liveAction;
+        if(phase.startsWith("화면 가림 해소 대기"))return "가림 해소 대기";
+        if(phase.startsWith("대상 앱 확인 대기"))return "대상 앱 확인";
+        if(phase.startsWith("매크로 ")&&phase.contains(" · "))return phase.substring(phase.indexOf(" · ")+3);
+        if(phase.startsWith("다음 글자 대기")||phase.startsWith("다음 글자 조건"))return "글자 기다리는 중";
+        if(watching&&currentPriority>0&&!"매크로 실행".equals(watchPhase))return currentPriority+"순위 · "+phase;
+        return phase;
+    }
+    String hudReader(){
+        if(!running||paused)return "—";
+        if(!windowPhase.isEmpty())return "대상 화면 확인";
+        if(!capturePhase.isEmpty())return capturePhase.contains("복구")?"캡처 복구":"OCR 캡처";
+        if(!recognitionPhase.isEmpty())return recognitionPhase.contains("복구")?"인식 복구":recognitionPhase.contains("화면 정보")?"화면 정보 대기":"글자 읽는 중";
+        if(queryStartedAt>0||"ACCESS".equals(actualSource))return "화면 정보";
+        if("OCR".equals(actualSource))return "한글 OCR";
+        return "—";
+    }
+    String hudPrevious(){return lastAction.isEmpty()?"—":lastAction;}
+    String hudNext(){
+        if(!running||paused)return "—";
+        long now=SystemClock.elapsedRealtime();
+        if(watching&&("완료 후 쉬는 중".equals(watchPhase)||"새로고침 대기".equals(watchPhase)||watchPhase.startsWith("중복 차단")))
+            return "새로고침 "+remainingText(watchNextRefresh-now);
+        return delayUntil>now?remainingText(delayUntil-now):"—";
+    }
+    String hudCycle(){
+        long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime();
+        long elapsed=cycleStartedAt==0?0:Math.max(0,now-cycleStartedAt);
+        return String.format(Locale.KOREA,"%.1f초 · 직전 %s",elapsed/1000.0,lastCycleMs==0?"—":String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0));
+    }
+    String hudTotal(){
+        long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime();
+        long elapsed=startedAt==0?0:Math.max(0,now-startedAt);
+        return (elapsed/60000)+"분 "+(elapsed/1000%60)+"초 · "+watchCompleted+"바퀴";
+    }
     public String timingText(){long now=finishedAt>0?finishedAt:SystemClock.elapsedRealtime(),total=startedAt==0?0:Math.max(0,now-startedAt),cycle=cycleStartedAt==0?0:Math.max(0,now-cycleStartedAt);return "이번 한 바퀴 "+String.format(Locale.KOREA,"%.1f초",cycle/1000.0)+" · 직전 "+(lastCycleMs==0?"—":String.format(Locale.KOREA,"%.1f초",lastCycleMs/1000.0))+"\n전체 경과 "+(total/60000)+"분 "+(total/1000%60)+"초 · 완료 "+watchCompleted+"바퀴";}
     // 설정 안내가 숨겼던 컨트롤도 실제 실행 중에는 정지 접근을 복원합니다.
     public void showControls(){ui.post(()->{if(connectionActive()&&controller!=null){controller.show();if(running)controller.setVisible(true);}});}
@@ -608,7 +646,7 @@
         }finally{measured.endConfigured(activeTime());}
     }
     private void awaitOverlayClear(Step scope,long token)throws Exception{
-        liveAction="화면 가림 해소 대기 · 열려 있는 창을 닫으면 계속";
+        liveAction="화면 가림 해소 대기 · 위젯을 옮기거나 열린 창을 닫으면 계속";
         do{sleep(150,token);}while(onUi(()->controller.hasOtherOverlayIn(scope),token));
     }
     private TextObservation waitTextLegacy(Step s,long token,String target,boolean fastEntry)throws Exception{
@@ -697,9 +735,7 @@
                 if(scanRevision!=pauseRevision.get())throw new StaleCapture();
                 requireRecognitionTarget(targetPackage,token);
                 if(onUi(()->controller.captureLayoutPending(),token))gestureFrames(token);
-                Step[] scopes=frame.regions==null?new Step[]{frame.scope==null?rule:frame.scope}:frame.regions;
-                if(onUi(()->controller.avoidCaptureScopes(scopes),token))gestureFrames(token);
-                Bitmap captured=screenshot(token,scopes);frame.overlay=captureOverlay.get();OcrInput input=frame.regions==null?OcrInput.prepare(captured,frame.scope==null?rule:frame.scope):OcrInput.prepareRegions(captured,frame.regions);lastOcrInput=input;Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
+                Bitmap captured=screenshot(token);frame.overlay=captureOverlay.get();OcrInput input=frame.regions==null?OcrInput.prepare(captured,frame.scope==null?rule:frame.scope):OcrInput.prepareRegions(captured,frame.regions);lastOcrInput=input;Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
                 try{
                     ready(token);requireRecognitionTarget(targetPackage,token);pendingRecognition.set(request);recognitionPhase="한글 OCR 인식 중 · 정지 가능";
                     request.measured.beginOcr(activeTime());com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text> task=recognizer.process(InputImage.fromBitmap(bitmap,0));
@@ -794,7 +830,7 @@
             AccessibilityNodeInfo child=n.getChild(i);if(child!=null){try{collect(child,out,depth+1,visited,until,token);}finally{child.recycle();}}
         }
     }
-    private Bitmap screenshot(long token,Step[] scopes)throws Exception{
+    private Bitmap screenshot(long token)throws Exception{
         ExecutionMetrics measured=executionMetrics;measured.beginCapture(activeTime());
         try{
             for(int retry=0;;retry++){
@@ -805,7 +841,7 @@
                     if(!reportedBlocked){recordError("OCR_CAPTURE_UNRESPONSIVE");log(capturePhase);reportedBlocked=true;}
                     sleep(100,token);
                 }
-                try{capturePhase=captureRequests.size()==0?"OCR 화면 캡처 중":"OCR 예비 캡처 중 · 이전 1개 무응답 · 정지 가능";return captureOnce(token,scopes);}
+                try{capturePhase=captureRequests.size()==0?"OCR 화면 캡처 중":"OCR 예비 캡처 중 · 이전 1개 무응답 · 정지 가능";return captureOnce(token);}
                 catch(CaptureTimeout e){recordError("OCR_CAPTURE_TIMEOUT");log("OCR 캡처 응답 지연 · 터치 없이 복구 대기 · 정지 가능");}
                 catch(StaleCapture e){ready(token);throw e;}
                 catch(Exception e){
@@ -825,19 +861,14 @@
     private static final class CaptureFailure extends IllegalStateException {
         final int error;CaptureFailure(int error){super(captureError(error));this.error=error;}
     }
-    private Bitmap captureOnce(long token,Step[] scopes)throws Exception{
+    private Bitmap captureOnce(long token)throws Exception{
         try{
             onUi(()->{controller.setCaptureMode(true);return true;},token);
             // 덮개가 사라지는 시간과 이전 캡처의 간격 대기를 겹칩니다.
             // 150ms의 화면 안정화와 응답 기준 최소 간격은 모두 유지합니다.
             sleep(150,token);
             long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
-            boolean exposed=onUi(()->controller.exposeCaptureScopes(scopes),token);
-            if(exposed)gestureFrames(token);
-            OverlaySnapshot mask=onUi(()->{
-                if(exposed&&!controller.captureWidgetsExposed())throw new StaleCapture();
-                return controller.captureMask();
-            },token);
+            OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
             CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
             ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
                 long requestId=captureRequests.begin();if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
--- 37차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 38차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -1,7 +1,7 @@
 package kr.yunseok.touchmacro;
 import android.content.*;
 import android.graphics.PixelFormat;
-import android.graphics.Rect;
+import android.text.TextUtils;
 import android.view.*;
 import android.widget.*;
 
@@ -11,7 +11,7 @@
     private final WindowManager wm;
     private LinearLayout view,details,shortcuts;
     private ScrollView detailScroll;
-    private TextView indicator,counter,progress,times;
+    private TextView indicator,counter,phase,reader,previous,next,cycle,total;
     private ImageButton expand;
     private Button target;
     private WindowManager.LayoutParams params;
@@ -37,17 +37,40 @@
         detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
         detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
         details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
-        LinearLayout state=new LinearLayout(c);state.setGravity(Gravity.CENTER_VERTICAL);details.addView(state);
-        ImageView symbol=new ImageView(c);symbol.setImageResource(R.drawable.pxe_sun);symbol.setColorFilter(Ui.accent(c));symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);state.addView(symbol,new LinearLayout.LayoutParams(dp(20),dp(20)));
-        TextView title=new TextView(c);title.setText("현재 실행");title.setTextSize(13);title.setTextColor(Ui.ink(c));title.setPadding(dp(8),0,0,0);state.addView(title);
-        progress=new TextView(c);progress.setMinLines(3);progress.setTextSize(13);progress.setTextColor(Ui.ink(c));LinearLayout.LayoutParams progressSize=new LinearLayout.LayoutParams(-1,-2);progressSize.setMargins(0,dp(8),0,dp(8));details.addView(progress,progressSize);
-        times=new TextView(c);times.setMinLines(2);times.setTextSize(11);times.setTextColor(Ui.muted(c));LinearLayout.LayoutParams timingSize=new LinearLayout.LayoutParams(-1,-2);timingSize.bottomMargin=dp(8);details.addView(times,timingSize);
-        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
+        phase=detailRow(c,"현재");
+        reader=detailRow(c,"인식");
+        previous=detailRow(c,"직전");
+        next=detailRow(c,"대기");
+        cycle=detailRow(c,"한 바퀴");
+        total=detailRow(c,"전체");
+        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);target.setMaxLines(1);target.setEllipsize(TextUtils.TruncateAt.END);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
         shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
         Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
         params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
         try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
         view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
+    }
+    private TextView detailRow(Context context,String caption){
+        LinearLayout row=new LinearLayout(context);
+        row.setGravity(Gravity.CENTER_VERTICAL);
+        row.setBaselineAligned(true);
+        row.setPadding(0,dp(2),0,dp(2));
+        float fontScale=context.getResources().getConfiguration().fontScale;
+        details.addView(row,new LinearLayout.LayoutParams(-1,dp(23*Math.max(1f,fontScale))));
+        TextView label=new TextView(context);
+        label.setText(caption);
+        label.setTextSize(12);
+        label.setTextColor(Ui.muted(context));
+        label.setLines(1);
+        row.addView(label,new LinearLayout.LayoutParams(dp(48*Math.min(1.6f,fontScale)),-2));
+
+        TextView value=new TextView(context);
+        value.setTextSize(13);
+        value.setTextColor(Ui.ink(context));
+        value.setLines(1);
+        value.setEllipsize(TextUtils.TruncateAt.END);
+        row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
+        return value;
     }
     private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
     private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
@@ -84,21 +107,25 @@
         if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
         return label;
     }
-    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);counter.setTextColor(owner.paused?Ui.muted(owner):Ui.ink(owner));android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
-    public void update(String line,String timing,boolean visible){
-        if(view!=null&&darkTheme!=Ui.dark(owner))close();if(view==null)build(visible);if(view==null)return;fitScreen();refreshState();Ui.textIfChanged(progress,line);Ui.textIfChanged(times,timing);float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}visible(visible);
+    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);int color=owner.paused?Ui.muted(owner):Ui.ink(owner);if(counter.getCurrentTextColor()!=color)counter.setTextColor(color);android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
+    public void update(boolean visible){
+        if(view!=null&&darkTheme!=Ui.dark(owner))close();
+        if(view==null)build(visible);
+        if(view==null)return;
+        fitScreen();
+        refreshState();
+        if(expanded){
+            Ui.textIfChanged(phase,owner.hudPhase());
+            Ui.textIfChanged(reader,owner.hudReader());
+            Ui.textIfChanged(previous,owner.hudPrevious());
+            Ui.textIfChanged(next,owner.hudNext());
+            Ui.textIfChanged(cycle,owner.hudCycle());
+            Ui.textIfChanged(total,owner.hudTotal());
+        }
+        visible(visible);
     }
     void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
     View gestureView(){return view;}
     public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
-    /** 자리를 비울 수 있을 때만 한 번 옮기며, 사용자가 저장한 끌기 위치는 바꾸지 않습니다. */
-    boolean avoid(Rect[] avoid){
-        if(view==null||params==null||view.getVisibility()!=View.VISIBLE||view.getWidth()==0||view.getHeight()==0)return false;
-        int padding=dp(10),w=view.getWidth(),h=view.getHeight();Rect current=new Rect(params.x-padding,params.y-padding,params.x+w+padding,params.y+h+padding);boolean overlap=false;for(Rect r:avoid)overlap|=Rect.intersects(current,r);if(!overlap)return false;
-        int[] size=owner.size();java.util.TreeSet<Integer> xs=new java.util.TreeSet<>(),ys=new java.util.TreeSet<>();xs.add(padding);xs.add(size[0]-w-padding);ys.add(dp(20)+padding);ys.add(size[1]-h-dp(20)-padding);
-        for(Rect r:avoid){xs.add(r.left-w-padding);xs.add(r.right+padding);ys.add(r.top-h-padding);ys.add(r.bottom+padding);}int bestX=params.x,bestY=params.y;long best=Long.MAX_VALUE;
-        for(int x:xs)for(int y:ys){Rect candidate=new Rect(x-padding,y-padding,x+w+padding,y+h+padding);if(candidate.left<0||candidate.top<dp(20)||candidate.right>size[0]||candidate.bottom>size[1]-dp(20))continue;boolean free=true;for(Rect r:avoid)if(Rect.intersects(candidate,r)){free=false;break;}if(!free)continue;long distance=(long)(x-params.x)*(x-params.x)+(long)(y-params.y)*(y-params.y);if(distance<best){best=distance;bestX=x;bestY=y;}}
-        if(best==Long.MAX_VALUE)return false;params.x=bestX;params.y=bestY;owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);return true;
-    }
     public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
 }
--- 37차/source/app/src/main/java/kr/yunseok/touchmacro/TargetWords.java
+++ 38차/source/app/src/main/java/kr/yunseok/touchmacro/TargetWords.java
@@ -1,65 +1,65 @@
-package kr.yunseok.touchmacro;
-
-import android.app.AlertDialog;
-import android.content.Context;
-import android.view.View;
-import android.view.WindowManager;
-import android.widget.*;
-import org.json.JSONArray;
-import java.util.ArrayList;
-import java.util.List;
-
-/** 앱과 진행 위젯이 같은 즐겨찾기와 첫 탐지 글자를 사용합니다. */
-public final class TargetWords {
-    private TargetWords() {}
-    public static List<String> items(Context c) {
-        ArrayList<String> out=new ArrayList<>();
-        try{JSONArray a=new JSONArray(Ui.prefs(c).getString("target_words","[]"));for(int i=0;i<a.length();i++){String word=a.getString(i).trim();if(!word.isEmpty()&&!out.contains(word))out.add(word);}}
-        catch(org.json.JSONException error){throw new IllegalStateException("저장한 글자 목록을 읽지 못했습니다",error);}
-        return out;
-    }
-    private static void save(Context c,List<String> values){if(!Ui.prefs(c).edit().putString("target_words",new JSONArray(values).toString()).commit())throw new IllegalStateException("자주 쓰는 글자를 저장하지 못했습니다");}
-    private static String checked(String word){String value=word==null?"":word.trim();if(value.isEmpty())throw new IllegalArgumentException("찾을 글자를 입력하세요");if(value.length()>200)throw new IllegalArgumentException("글자는 200자 이내로 입력하세요");return value;}
-    public static void add(Context c,String word){String value=checked(word);List<String> values=items(c);if(!values.contains(value)){if(values.size()>=30)throw new IllegalArgumentException("자주 쓰는 글자는 최대 30개입니다");values.add(value);save(c,values);}}
-    public static void remove(Context c,String word){List<String> values=items(c);if(values.remove(word))save(c,values);}
-    public static String current(Context c){MacroService service=MacroService.get();String active=service==null?"":service.activeTargetWord();return !active.isEmpty()?active:Ui.prefs(c).contains("watch_config")?WatchStore.load(c).rule.text:Ui.prefs(c).getString("word","확인");}
-    public static void select(Context c,String word){
-        String value=checked(word);MacroService service=MacroService.get();
-        if(service!=null){service.replaceTargetWord(value);return;}
-        WatchConfig next=WatchStore.load(c);next.selectSingleText(value);next.validate();
-        Step single=FloatingController.wordStep(c);single.text=value;single.validate(1);
-        if(!Ui.prefs(c).edit().putString("word",value).putString("watch_config",next.json().toString()).commit())throw new IllegalStateException("찾을 글자를 저장하지 못했습니다");
-    }
-    private static void toast(Context c,Exception error){Toast.makeText(c,error.getMessage(),Toast.LENGTH_LONG).show();}
-    private static void overlay(Context c,AlertDialog dialog){Context base=c;while(base instanceof android.content.ContextWrapper&&!(base instanceof android.app.Activity)&&!(base instanceof android.app.Service))base=((android.content.ContextWrapper)base).getBaseContext();if(!(base instanceof android.app.Activity)&&dialog.getWindow()!=null)dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);}
-    public static void showEditor(Context source,Runnable changed){
-        Context c=Ui.themed(source);MacroService service=MacroService.get();if(service!=null&&service.controller().recording){Toast.makeText(c,"녹화를 먼저 끝내세요",Toast.LENGTH_SHORT).show();return;}
-        long generation=service==null?0:service.runRevision();boolean resume=service!=null&&service.running&&!service.paused;boolean[] applied={false};if(resume)service.togglePause();
-        LinearLayout body=new LinearLayout(c);body.setOrientation(LinearLayout.VERTICAL);int pad=Ui.dp(c,20);body.setPadding(pad,Ui.dp(c,8),pad,Ui.dp(c,4));
-        EditText input=new EditText(c);input.setHint("인식할 글자");input.setContentDescription("변경할 글자 입력");input.setText(current(c));input.setSelectAllOnFocus(true);input.setMaxLines(3);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);body.addView(input,new LinearLayout.LayoutParams(-1,-2));
-        CheckBox keep=new CheckBox(c);keep.setText("자주 쓰는 글자로 등록");body.addView(keep);
-        TextView note=new TextView(c);note.setText("실행 중이면 새 글자로 처음부터 다시 시작합니다.");note.setTextColor(Ui.muted(c));note.setTextSize(12);body.addView(note);
-        AlertDialog dialog=new AlertDialog.Builder(c).setTitle(WatchStore.load(c).anyText?"글자 하나로 바꾸기":"인식할 글자 변경").setView(body).setPositiveButton("적용",null).setNegativeButton("취소",null).create();overlay(c,dialog);
-        dialog.setOnDismissListener(d->{if(!applied[0]&&resume&&service.runRevision()==generation&&service.running&&service.paused)service.togglePause();});
-        dialog.setOnShowListener(d->{Ui.styleDialog(dialog);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{String word=checked(input.getText().toString());if(keep.isChecked()&&!items(c).contains(word)&&items(c).size()>=30)throw new IllegalArgumentException("자주 쓰는 글자는 최대 30개입니다");select(c,word);if(keep.isChecked())add(c,word);applied[0]=true;if(resume&&service.runRevision()==generation&&service.running&&service.paused)service.togglePause();dialog.dismiss();changed.run();}catch(Exception error){toast(c,error);}});});dialog.show();
-    }
-    public static void fillShortcuts(Context c,LinearLayout host,Runnable changed){
-        host.removeAllViews();host.setOrientation(LinearLayout.VERTICAL);
-        LinearLayout heading=new LinearLayout(c);heading.setGravity(android.view.Gravity.CENTER_VERTICAL);host.addView(heading,new LinearLayout.LayoutParams(-1,-2));
-        TextView label=new TextView(c);label.setText("자주 쓰는 글자");label.setTextSize(12);label.setTextColor(Ui.muted(c));heading.addView(label,new LinearLayout.LayoutParams(0,-2,1));
-        Button manage=Ui.button(c,"등록 · 관리");manage.setTextSize(12);manage.setTextColor(Ui.accentInk(c));manage.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,12));heading.addView(manage,new LinearLayout.LayoutParams(-2,-2));manage.setOnClickListener(v->manage(c,changed));
-        HorizontalScrollView scroll=new HorizontalScrollView(c);scroll.setHorizontalScrollBarEnabled(false);host.addView(scroll,new LinearLayout.LayoutParams(-1,-2));LinearLayout row=new Ui.EqualRows(c,true);scroll.addView(row);
-        List<String> words=items(c);String selected=current(c);
-        if(words.isEmpty()){TextView empty=new TextView(c);empty.setText("글자를 등록하면 여기에 표시됩니다");empty.setTextSize(12);empty.setTextColor(Ui.muted(c));empty.setPadding(0,0,0,Ui.dp(c,8));row.addView(empty);}
-        for(String word:words){Button chip=Ui.button(c,word);chip.setMaxWidth(Ui.dp(c,180));chip.setMaxLines(2);chip.setEllipsize(android.text.TextUtils.TruncateAt.END);chip.setMinHeight(Ui.dp(c,52));chip.setTextSize(13);chip.setContentDescription("글자 단축키 · "+word);chip.setSelected(word.equals(selected));chip.setTextColor(word.equals(selected)?Ui.accentInk(c):Ui.ink(c));chip.setBackground(Ui.ripple(c,word.equals(selected)?Ui.soft(c):Ui.card(c),24));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(0,0,Ui.dp(c,6),0);row.addView(chip,p);chip.setOnClickListener(v->{try{select(c,word);changed.run();}catch(Exception error){toast(c,error);}});}
-        Ui.font(host);
-    }
-    private static void manage(Context c,Runnable changed){
-        List<String> words=items(c);String[] choices=new String[words.size()+1];choices[0]="새 글자 등록";for(int i=0;i<words.size();i++)choices[i+1]="삭제 · "+words.get(i);
-        AlertDialog dialog=new AlertDialog.Builder(Ui.themed(c)).setTitle("자주 쓰는 글자 관리").setItems(choices,(d,index)->{if(index==0){register(c,changed);return;}try{remove(c,words.get(index-1));changed.run();}catch(Exception error){toast(c,error);}}).setNegativeButton("닫기",null).create();overlay(c,dialog);dialog.setOnShowListener(d->Ui.styleDialog(dialog));dialog.show();
-    }
-    private static void register(Context c,Runnable changed){
-        LinearLayout body=new LinearLayout(c);body.setPadding(Ui.dp(c,20),Ui.dp(c,8),Ui.dp(c,20),0);EditText input=new EditText(c);input.setHint("등록할 글자");input.setContentDescription("등록할 글자 입력");input.setMaxLines(3);body.addView(input,new LinearLayout.LayoutParams(-1,-2));
-        AlertDialog dialog=new AlertDialog.Builder(Ui.themed(c)).setTitle("글자 등록").setView(body).setPositiveButton("등록",null).setNegativeButton("취소",null).create();overlay(c,dialog);dialog.setOnShowListener(d->{Ui.styleDialog(dialog);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{add(c,input.getText().toString());dialog.dismiss();changed.run();}catch(Exception error){toast(c,error);}});});dialog.show();
-    }
-}
+package kr.yunseok.touchmacro;
+
+import android.app.AlertDialog;
+import android.content.Context;
+import android.view.View;
+import android.view.WindowManager;
+import android.widget.*;
+import org.json.JSONArray;
+import java.util.ArrayList;
+import java.util.List;
+
+/** 앱과 진행 위젯이 같은 즐겨찾기와 첫 탐지 글자를 사용합니다. */
+public final class TargetWords {
+    private TargetWords() {}
+    public static List<String> items(Context c) {
+        ArrayList<String> out=new ArrayList<>();
+        try{JSONArray a=new JSONArray(Ui.prefs(c).getString("target_words","[]"));for(int i=0;i<a.length();i++){String word=a.getString(i).trim();if(!word.isEmpty()&&!out.contains(word))out.add(word);}}
+        catch(org.json.JSONException error){throw new IllegalStateException("저장한 글자 목록을 읽지 못했습니다",error);}
+        return out;
+    }
+    private static void save(Context c,List<String> values){if(!Ui.prefs(c).edit().putString("target_words",new JSONArray(values).toString()).commit())throw new IllegalStateException("자주 쓰는 글자를 저장하지 못했습니다");}
+    private static String checked(String word){String value=word==null?"":word.trim();if(value.isEmpty())throw new IllegalArgumentException("찾을 글자를 입력하세요");if(value.length()>200)throw new IllegalArgumentException("글자는 200자 이내로 입력하세요");return value;}
+    public static void add(Context c,String word){String value=checked(word);List<String> values=items(c);if(!values.contains(value)){if(values.size()>=30)throw new IllegalArgumentException("자주 쓰는 글자는 최대 30개입니다");values.add(value);save(c,values);}}
+    public static void remove(Context c,String word){List<String> values=items(c);if(values.remove(word))save(c,values);}
+    public static String current(Context c){MacroService service=MacroService.get();String active=service==null?"":service.activeTargetWord();return !active.isEmpty()?active:Ui.prefs(c).contains("watch_config")?WatchStore.load(c).rule.text:Ui.prefs(c).getString("word","확인");}
+    public static void select(Context c,String word){
+        String value=checked(word);MacroService service=MacroService.get();
+        if(service!=null){service.replaceTargetWord(value);return;}
+        WatchConfig next=WatchStore.load(c);next.selectSingleText(value);next.validate();
+        Step single=FloatingController.wordStep(c);single.text=value;single.validate(1);
+        if(!Ui.prefs(c).edit().putString("word",value).putString("watch_config",next.json().toString()).commit())throw new IllegalStateException("찾을 글자를 저장하지 못했습니다");
+    }
+    private static void toast(Context c,Exception error){Toast.makeText(c,error.getMessage(),Toast.LENGTH_LONG).show();}
+    private static void overlay(Context c,AlertDialog dialog){Context base=c;while(base instanceof android.content.ContextWrapper&&!(base instanceof android.app.Activity)&&!(base instanceof android.app.Service))base=((android.content.ContextWrapper)base).getBaseContext();if(!(base instanceof android.app.Activity)&&dialog.getWindow()!=null)dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);}
+    public static void showEditor(Context source,Runnable changed){
+        Context c=Ui.themed(source);MacroService service=MacroService.get();if(service!=null&&service.controller().recording){Toast.makeText(c,"녹화를 먼저 끝내세요",Toast.LENGTH_SHORT).show();return;}
+        long generation=service==null?0:service.runRevision();boolean resume=service!=null&&service.running&&!service.paused;boolean[] applied={false};if(resume)service.togglePause();
+        LinearLayout body=new LinearLayout(c);body.setOrientation(LinearLayout.VERTICAL);int pad=Ui.dp(c,20);body.setPadding(pad,Ui.dp(c,8),pad,Ui.dp(c,4));
+        EditText input=new EditText(c);input.setHint("인식할 글자");input.setContentDescription("변경할 글자 입력");input.setText(current(c));input.setSelectAllOnFocus(true);input.setMaxLines(3);input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);body.addView(input,new LinearLayout.LayoutParams(-1,-2));
+        CheckBox keep=new CheckBox(c);keep.setText("자주 쓰는 글자로 등록");body.addView(keep);
+        TextView note=new TextView(c);note.setText("실행 중이면 새 글자로 처음부터 다시 시작합니다.");note.setTextColor(Ui.muted(c));note.setTextSize(12);body.addView(note);
+        AlertDialog dialog=new AlertDialog.Builder(c).setTitle(WatchStore.load(c).anyText?"글자 하나로 바꾸기":"인식할 글자 변경").setView(body).setPositiveButton("적용",null).setNegativeButton("취소",null).create();overlay(c,dialog);
+        dialog.setOnDismissListener(d->{if(!applied[0]&&resume&&service.runRevision()==generation&&service.running&&service.paused)service.togglePause();});
+        dialog.setOnShowListener(d->{Ui.styleDialog(dialog);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{String word=checked(input.getText().toString());if(keep.isChecked()&&!items(c).contains(word)&&items(c).size()>=30)throw new IllegalArgumentException("자주 쓰는 글자는 최대 30개입니다");select(c,word);if(keep.isChecked())add(c,word);applied[0]=true;if(resume&&service.runRevision()==generation&&service.running&&service.paused)service.togglePause();dialog.dismiss();changed.run();}catch(Exception error){toast(c,error);}});});dialog.show();
+    }
+    public static void fillShortcuts(Context c,LinearLayout host,Runnable changed){
+        host.removeAllViews();host.setOrientation(LinearLayout.VERTICAL);
+        LinearLayout heading=new LinearLayout(c);heading.setGravity(android.view.Gravity.CENTER_VERTICAL);host.addView(heading,new LinearLayout.LayoutParams(-1,-2));
+        TextView label=new TextView(c);label.setText("자주 쓰는 글자");label.setTextSize(12);label.setTextColor(Ui.muted(c));heading.addView(label,new LinearLayout.LayoutParams(0,-2,1));
+        Button manage=Ui.button(c,"등록 · 관리");manage.setTextSize(12);manage.setTextColor(Ui.accentInk(c));manage.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,12));heading.addView(manage,new LinearLayout.LayoutParams(-2,-2));manage.setOnClickListener(v->manage(c,changed));
+        HorizontalScrollView scroll=new HorizontalScrollView(c);scroll.setHorizontalScrollBarEnabled(false);host.addView(scroll,new LinearLayout.LayoutParams(-1,-2));LinearLayout row=new Ui.EqualRows(c,true);scroll.addView(row);
+        List<String> words=items(c);String selected=current(c);
+        if(words.isEmpty()){TextView empty=new TextView(c);empty.setText("등록한 글자 없음");empty.setTextSize(12);empty.setTextColor(Ui.muted(c));empty.setPadding(0,0,0,Ui.dp(c,8));row.addView(empty);}
+        for(String word:words){Button chip=Ui.button(c,word);chip.setMaxWidth(Ui.dp(c,180));chip.setMaxLines(2);chip.setEllipsize(android.text.TextUtils.TruncateAt.END);chip.setMinHeight(Ui.dp(c,52));chip.setTextSize(13);chip.setContentDescription("글자 단축키 · "+word);chip.setSelected(word.equals(selected));chip.setTextColor(word.equals(selected)?Ui.accentInk(c):Ui.ink(c));chip.setBackground(Ui.ripple(c,word.equals(selected)?Ui.soft(c):Ui.card(c),24));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2);p.setMargins(0,0,Ui.dp(c,6),0);row.addView(chip,p);chip.setOnClickListener(v->{try{select(c,word);changed.run();}catch(Exception error){toast(c,error);}});}
+        Ui.font(host);
+    }
+    private static void manage(Context c,Runnable changed){
+        List<String> words=items(c);String[] choices=new String[words.size()+1];choices[0]="새 글자 등록";for(int i=0;i<words.size();i++)choices[i+1]="삭제 · "+words.get(i);
+        AlertDialog dialog=new AlertDialog.Builder(Ui.themed(c)).setTitle("자주 쓰는 글자 관리").setItems(choices,(d,index)->{if(index==0){register(c,changed);return;}try{remove(c,words.get(index-1));changed.run();}catch(Exception error){toast(c,error);}}).setNegativeButton("닫기",null).create();overlay(c,dialog);dialog.setOnShowListener(d->Ui.styleDialog(dialog));dialog.show();
+    }
+    private static void register(Context c,Runnable changed){
+        LinearLayout body=new LinearLayout(c);body.setPadding(Ui.dp(c,20),Ui.dp(c,8),Ui.dp(c,20),0);EditText input=new EditText(c);input.setHint("등록할 글자");input.setContentDescription("등록할 글자 입력");input.setMaxLines(3);body.addView(input,new LinearLayout.LayoutParams(-1,-2));
+        AlertDialog dialog=new AlertDialog.Builder(Ui.themed(c)).setTitle("글자 등록").setView(body).setPositiveButton("등록",null).setNegativeButton("취소",null).create();overlay(c,dialog);dialog.setOnShowListener(d->{Ui.styleDialog(dialog);dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{add(c,input.getText().toString());dialog.dismiss();changed.run();}catch(Exception error){toast(c,error);}});});dialog.show();
+    }
+}
--- 37차/source/tools/project_paths.py
+++ 38차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""37차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""38차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '37차':
+if _source.parent.name == '38차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build37' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build38' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('37차 기준 소스 또는 실제 build37 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '37차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build37/source')))
-DELIVERY = PROJECT / '37차'
+    raise RuntimeError('38차 기준 소스 또는 실제 build38 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '38차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build38/source')))
+DELIVERY = PROJECT / '38차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
