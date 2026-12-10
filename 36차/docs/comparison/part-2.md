# Source comparison

```diff
s)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
+ public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();else restoreCaptureWidgets();setVisible(visible);}
+ private long overlayRevision=0;
+ private final ArrayList<View> transparentCaptureWidgets=new ArrayList<>(2);
+ private final Runnable restoreCaptureWidgets=this::restoreCaptureWidgets;
+ private Rect captureBounds(View view){
+  if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()
+      ||view.getAlpha()<=0||view.getTransitionAlpha()<=0||view.getWidth()==0||view.getHeight()==0)return null;
+  int[] at=new int[2];view.getLocationOnScreen(at);int pad=dp(8);
+  return new Rect(at[0]-pad,at[1]-pad,at[0]+view.getWidth()+pad,at[1]+view.getHeight()+pad);
+ }
+ /** Only our two utility widgets may become transparent, and only during a capture lease. */
+ boolean exposeCaptureScopes(Step[] scopes){
+  restoreCaptureWidgets();
+  int[] size=owner.size();Rect[] areas=new Rect[scopes.length];
+  for(int i=0;i<areas.length;i++)areas[i]=OcrInput.region(scopes[i],size[0],size[1]);
+  for(View widget:new View[]{panel,hud==null?null:hud.gestureView()}){
+   Rect bounds=captureBounds(widget);if(bounds==null)continue;
+   for(Rect area:areas)if(Rect.intersects(area,bounds)){
+    transparentCaptureWidgets.add(widget);
+    widget.setTransitionAlpha(0f);
+    overlayChanged();
+    break;
+   }
+  }
+  if(transparentCaptureWidgets.isEmpty())return false;
+  h.postDelayed(restoreCaptureWidgets,700);
+  return true;
+ }
+ private void restoreCaptureWidgets(){
+  h.removeCallbacks(restoreCaptureWidgets);
+  for(View widget:transparentCaptureWidgets)widget.setTransitionAlpha(1f);
+  if(!transparentCaptureWidgets.isEmpty()){transparentCaptureWidgets.clear();overlayChanged();}
+ }
+ boolean captureWidgetsExposed(){return !transparentCaptureWidgets.isEmpty();}
+
+ void overlayChanged(){overlayRevision++;}
+ boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
+ boolean avoidCaptureScopes(Step[] scopes){if(hud==null)return false;int[] size=owner.size();Rect[] boxes=new Rect[scopes.length];for(int i=0;i<scopes.length;i++)boxes[i]=OcrInput.region(scopes[i],size[0],size[1]);return hud.avoid(boxes);}
+ OverlaySnapshot captureMask(){
+  int[] size=owner.size();
+  ArrayList<Rect> boxes=new ArrayList<>();
+  for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){
+   if(!(v.getLayoutParams() instanceof WindowManager.LayoutParams)
+       ||((WindowManager.LayoutParams)v.getLayoutParams()).type!=WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)continue;
+   Rect bounds=captureBounds(v);if(bounds!=null)boxes.add(bounds);
+  }
+  return new OverlaySnapshot(size[0],size[1],boxes,overlayRevision,owner.windowEpoch(),owner.windowEventDetail());
+ }
+ public boolean shown(){return panel!=null;}
+ private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
+ public void close(){restoreCaptureWidgets();gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
+ // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
+ void dispose(){disposed=true;close();}
+ private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
+ public void update(){if(!usable())return;if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();KeepAliveService.update(owner,owner.status);}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
+ private void openApp(){owner.startActivity(new Intent(owner,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_SINGLE_TOP));}
+ private void toast(String message){Toast.makeText(owner,message==null?"설정을 확인하세요":message,Toast.LENGTH_LONG).show();}
+ private AlertDialog dialog(String title,View body,String positive,Runnable action){
+  AlertDialog d=new AlertDialog.Builder(ctx()).setTitle(title).setView(body).setPositiveButton(positive,null).setNegativeButton("취소",null).create();d.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.setOnShowListener(v->{Ui.styleDialog(d);d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{try{action.run();d.dismiss();}catch(Exception e){toast(e.getMessage());}});});d.show();return d;
+ }
+ private void choices(String title,String[] values,java.util.function.IntConsumer choose){AlertDialog d=new AlertDialog.Builder(ctx()).setTitle(title).setItems(values,(a,w)->choose.accept(w)).setNegativeButton("닫기",null).create();d.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.setOnShowListener(v->Ui.styleDialog(d));d.show();}
+ private LinearLayout form(){LinearLayout f=new LinearLayout(ctx());f.setOrientation(LinearLayout.VERTICAL);f.setPadding(dp(18),dp(8),dp(18),dp(12));return f;}
+ private EditText field(LinearLayout f,String hint,String value){EditText e=new EditText(ctx());e.setHint(hint);e.setText(value);e.setTextSize(15);e.setMaxLines(3);e.setTextColor(Ui.ink(owner));e.setHintTextColor(Ui.muted(owner));f.addView(e,new LinearLayout.LayoutParams(-1,-2));return e;}
+ private void readyEdit(){if(owner.running||recording)throw new IllegalStateException("먼저 실행·녹화를 정지하세요");}
+ public void wordDialog(){
+  if(recording){toast("녹화를 먼저 끝내세요");return;}
+  final long editedRun=owner.runRevision();final boolean resumeOnCancel=owner.running&&!owner.paused;final boolean[] applied={false};if(resumeOnCancel)owner.togglePause();
+  LinearLayout f=form();EditText value=field(f,"찾을 글자",Ui.prefs(owner).getString("word","확인"));CheckBox back=new CheckBox(ctx());back.setText("글자 없으면 뒤로가기 후 최대 3회 재검색");back.setChecked(Ui.prefs(owner).getBoolean("word_back",true));f.addView(back);Spinner mode=Ui.spinner(ctx(),new String[]{"인식하고 터치","인식 위치 미리보기","현재 동작 목록에 추가"},0);mode.setContentDescription("글자 인식 후 동작");f.addView(mode,new LinearLayout.LayoutParams(-1,-2));
+  AlertDialog wordEditor=dialog("PXE · 글자 인식",f,"시작",()->{applyWordDialog(value.getText().toString(),back.isChecked(),mode.getSelectedItemPosition());applied[0]=true;});
+  wordEditor.setOnDismissListener(d->{if(!applied[0]&&resumeOnCancel&&owner.runRevision()==editedRun&&owner.running&&owner.paused)owner.togglePause();});
+ }
+ // 시작 거절 시 저장된 글자를 바꾸지 않고, 성공한 입력은 두 표시 경로에 함께 저장합니다.
+ void applyWordDialog(String input,boolean back,int mode){
+  String text=input.trim();if(text.isEmpty())throw new IllegalArgumentException("찾을 글자를 입력하세요");
+  WatchConfig watch=WatchStore.load(owner);watch.rule.text=text;watch.validate();
+  Step step=wordStep(owner);step.text=text;step.failure=back?"BACK_RETRY":"STOP";
+  if(mode==2){readyEdit();Macro macro=Store.load(owner);step.validate(macro.steps.size()+1);macro.steps.add(step);macro.validate();Store.save(owner,macro);refresh();owner.log("글자 동작 추가됨");}
+  else{if(mode==1){step.type="TEXT_CHECK";step.failure="STOP";}Macro macro=new Macro();macro.name="PXE 글자 모드";macro.startDelay=600;macro.maxMinutes=3;macro.steps.add(step);macro.validate();owner.restartWord(macro);}
+  if(!Ui.prefs(owner).edit().putString("word",text).putString("watch_config",watch.json().toString()).putBoolean("word_back",back).commit())throw new IllegalStateException("찾을 글자를 저장하지 못했습니다");
+ }
+ public static Step wordStep(Context c){Step s=new Step("TEXT_TAP");s.text=Ui.prefs(c).getString("word","확인");s.source=Ui.prefs(c).getString("word_source","AUTO");s.match="CONTAINS";s.ignoreSpaces=true;s.ignoreCase=true;s.failure=Ui.prefs(c).getBoolean("word_back",true)?"BACK_RETRY":"STOP";s.timeout=Ui.prefs(c).getInt("word_timeout",2000);s.retries=3;s.retryDelay=1000;return s;}
+ private void actionMenu(){try{readyEdit();choices("동작 추가",new String[]{"화면에서 터치 위치 선택","곡선·멀티터치 한 동작 녹화","글자 찾아 터치","뒤로가기","대기 1초","홈","최근 앱"},i->{try{if(i==0){beginPoint();return;}if(i==1){beginRecording(true,-1);return;}if(i==2){wordDialog();return;}Step s=new Step(i==3?"BACK":i==4?"WAIT":i==5?"HOME":"RECENTS");if(i==4)s.duration=1000;Macro m=Store.load(owner);m.steps.add(s);Store.save(owner,m);refresh();owner.log("동작 추가");}catch(Exception e){toast(e.getMessage());}});}catch(Exception e){toast(e.getMessage());}}
+ private void sequenceDialog(){try{readyEdit();Macro m=Store.load(owner);String[] names=new String[m.steps.size()];for(int i=0;i<names.length;i++)names[i]=(i+1)+" · "+m.steps.get(i).name()+"\n"+m.steps.get(i).detail();choices("현재 동작 · 눌러 편집",names,i->choices((i+1)+"번 동작",new String[]{"여기서부터 실행","위로 이동","아래로 이동","복제","사용/사용 안 함","삭제","이 위치를 다시 녹화"},w->{try{Macro now=Store.load(owner);if(i>=now.steps.size())return;if(w==0){now.startAt=i+1;owner.start(now);return;}if(w==1&&i>0)Collections.swap(now.steps,i,i-1);if(w==2&&i<now.steps.size()-1)Collections.swap(now.steps,i,i+1);if(w==3)now.steps.add(i+1,new Step(now.steps.get(i).json()));if(w==4)now.steps.get(i).enabled=!now.steps.get(i).enabled;if(w==5)now.steps.remove(i);if(w==6){beginRecording(true,i);return;}now.startAt=1;Store.save(owner,now);refresh();}catch(Exception e){toast(e.getMessage());}}));}catch(Exception e){toast(e.getMessage());}}
+ private void saveDialog(){LinearLayout f=form();Macro m=Store.load(owner);EditText name=field(f,"저장 이름",m.name);dialog("현재 매크로 저장",f,"저장",()->{String n=name.getText().toString().trim();if(n.isEmpty())throw new IllegalArgumentException("이름을 입력하세요");m.name=n;Store.put(owner,m);owner.log("저장 완료");});}
+ public void beginPoint(){try{readyEdit();beginRecording(true,-2);}catch(Exception e){toast(e.getMessage());}}
+ public void beginRecording(boolean single,int replaceIndex){
+  if(owner.running){toast("먼저 정지하세요");return;}if(recording)return;recording=true;once=single;replace=replaceIndex;session++;lastReplayEnd=0;lastRecorded=-1;clearMarkers();collapsed=false;
+  if(panel==null)KeepAliveService.show(owner);removePanel();CaptureView view=new CaptureView(ctx());capture=view;WindowManager.LayoutParams p=layout(-1,-1,true);p.flags|=WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;captureParams=p;wm.addView(capture,p);build();owner.log(replace==-2?"원하는 위치를 한 번 누르세요":"녹화 중 · 손을 떼면 원래 앱에 재생");
+ }
+ public void endRecording(){boolean guided=guidedRecording;guidedRecording=false;endRecordingInternal();refresh();owner.log("녹화 완료 · 현재 매크로에 저장됨");if(guided){try{SetupFlow.finishDraft(owner);openWizard();}catch(Exception e){toast("녹화할 동작이 없습니다. 다시 녹화하세요");showSetupCoach("RECORD");}}}
+ private void endRecordingInternal(){session++;recording=false;if(capture!=null){try{wm.removeView(capture);}catch(Exception ignored){}capture=null;}}
+ private void captured(Step s){
+  long ticket=session;Macro m=Store.load(owner);if(m.steps.size()>=500){toast("동작은 최대 500개입니다");endRecording();return;}
+  if(replace>=0&&replace<m.steps.size()){m.steps.set(replace,s);lastRecorded=replace;}else{m.steps.add(s);lastRecorded=m.steps.size()-1;}Store.save(owner,m);if(guidedRecording)SetupFlow.captureDraft(owner,m);owner.log("녹화 동작 "+m.steps.size()+"개");
+  if(replace==-2){endRecording();return;}
+  if(capture!=null){captureParams.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(capture,captureParams);capture.setVisibility(View.GONE);}if(panel!=null){params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(panel,params);panel.setVisibility(View.GONE);}
+  h.postDelayed(()->{if(session!=ticket||!recording)return;owner.replayRecorded(s,()->{if(session!=ticket||!recording)return;lastReplayEnd=SystemClock.uptimeMillis();if(once){endRecording();return;}if(capture!=null){captureParams.flags&=~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(capture,captureParams);capture.setVisibility(View.VISIBLE);}if(panel!=null){params.flags&=~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;wm.updateViewLayout(panel,params);panel.setVisibility(View.VISIBLE);}});},180);
+ }
+ private final class CaptureView extends View {
+  final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final Path drawing=new Path();final LinkedHashMap<Integer,Track> active=new LinkedHashMap<>();final ArrayList<Track> ended=new ArrayList<>();long begin=0;boolean failed=false;
+  CaptureView(Context c){super(c);}
+  final class Track {JSONArray points=new JSONArray();int start;int duration;void add(float x,float y){int[] s=owner.size();if(points.length()>=512){JSONArray reduced=new JSONArray();for(int i=0;i<points.length();i+=2)reduced.put(points.optJSONArray(i));reduced.put(points.optJSONArray(points.length()-1));points=reduced;}points.put(GesturePaths.point(Math.max(0,Math.min(100,x*100.0/s[0])),Math.max(0,Math.min(100,y*100.0/s[1]))));}}
+  @Override public boolean performClick(){return super.performClick();}
+  @Override public boolean onTouchEvent(MotionEvent e){
+   int action=e.getActionMasked(),index=e.getActionIndex();long now=e.getEventTime();
+   if(action==MotionEvent.ACTION_DOWN){if(lastReplayEnd>0&&lastRecorded>=0&&!once){Macro m=Store.load(owner);if(lastRecorded<m.steps.size()){m.steps.get(lastRecorded).after=(int)Math.max(0,Math.min(600000,now-lastReplayEnd));Store.save(owner,m);}}active.clear();ended.clear();failed=false;begin=now;}
+   if(now-begin>=59000){failed=true;toast("한 제스처는 최대 59초입니다");}
+   float ox=e.getRawX()-e.getX(),oy=e.getRawY()-e.getY();
+   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){Track t=new Track();t.start=(int)(now-begin);t.add(e.getX(index)+ox,e.getY(index)+oy);active.put(e.getPointerId(index),t);}
+   for(int i=0;i<e.getPointerCount();i++){Track t=active.get(e.getPointerId(i));if(t!=null){for(int j=0;j<e.getHistorySize();j++)t.add(e.getHistoricalX(i,j)+ox,e.getHistoricalY(i,j)+oy);t.add(e.getX(i)+ox,e.getY(i)+oy);}}
+   if(action==MotionEvent.ACTION_POINTER_UP||action==MotionEvent.ACTION_UP){Track t=active.remove(e.getPointerId(index));if(t!=null){t.duration=Math.max(1,(int)(now-begin)-t.start);ended.add(t);}}
+   if(action==MotionEvent.ACTION_CANCEL){active.clear();ended.clear();failed=true;}
+   if(action==MotionEvent.ACTION_UP){performClick();if(!failed){try{Step s;if(replace==-2){s=new Step("TAP");JSONArray p=ended.get(0).points.getJSONArray(0);s.x=p.getDouble(0);s.y=p.getDouble(1);}else{s=new Step("GESTURE");for(Track t:ended)s.strokes.put(GesturePaths.stroke(t.points,t.start,t.duration));GesturePaths.validate(s.strokes);}s.after=350;captured(s);}catch(Exception ex){toast(ex.getMessage());}}active.clear();ended.clear();}
+   invalidate();return true;
+  }
+  private void drawTrack(Canvas c,Track t){drawing.reset();float w=getWidth(),height=getHeight();for(int i=0;i<t.points.length();i++){JSONArray a=t.points.optJSONArray(i);float x=(float)a.optDouble(0)*w/100,y=(float)a.optDouble(1)*height/100;if(i==0)drawing.moveTo(x,y);else drawing.lineTo(x,y);}c.drawPath(drawing,paint);}
+  @Override protected void onDraw(Canvas c){super.onDraw(c);paint.setColor(Ui.accent(owner));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(3));for(Track t:ended)drawTrack(c,t);for(Track t:active.values())drawTrack(c,t);}
+ }
+ public void rebuildMarkers(){
+  clearMarkers();if(panel==null||recording||collapsed||owner.watching||!Ui.prefs(owner).getBoolean("markers",true))return;
+  Macro m=Store.load(owner);int[] sz=owner.size();
+  for(int i=0;i<Math.min(40,m.steps.size());i++){final int index=i;Step s=m.steps.get(i);if(!s.enabled||!Arrays.asList("TAP","DOUBLE","LONG","SWIPE","CURVE","PINCH_IN","PINCH_OUT","GESTURE").contains(s.type))continue;
+   if(s.type.equals("GESTURE")&&s.strokes.length()>0){JSONArray p0=s.strokes.optJSONObject(0).optJSONArray("points").optJSONArray(0);s.x=p0.optDouble(0);s.y=p0.optDouble(1);}
+   Button marker=Ui.button(ctx(),String.valueOf(i+1));marker.setTextSize(12);marker.setTextColor(Ui.onAccent(owner));marker.setContentDescription((i+1)+"번 터치 위치 · 끌어서 이동");marker.setBackground(Ui.rounded((Ui.accent(owner)&0x00FFFFFF)|0xDF000000,dp(24)));WindowManager.LayoutParams p=layout(dp(48),dp(48),!owner.running);p.x=(int)(s.x*sz[0]/100)-dp(24);p.y=(int)(s.y*sz[1]/100)-dp(24);
+   marker.setOnClickListener(v->sequenceDialog());dragMarker(marker,p,index);wm.addView(marker,p);if(!visible)marker.setVisibility(View.GONE);markers.add(marker);
+  }
+ }
+ @android.annotation.SuppressLint("ClickableViewAccessibility") private void dragMarker(View v,WindowManager.LayoutParams p,int index){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(owner.running)return false;if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=p.x;oy=p.y;moved=false;return true;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(4);int[] z=owner.size();p.x=Math.max(-dp(24),Math.min(z[0]-dp(24),ox+(int)(e.getRawX()-sx)));p.y=Math.max(-dp(24),Math.min(z[1]-dp(24),oy+(int)(e.getRawY()-sy)));wm.updateViewLayout(view,p);return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP){if(moved){Macro m=Store.load(owner);if(index<m.steps.size()){Step s=m.steps.get(index);int[] z=owner.size();double nx=(p.x+dp(24))*100.0/z[0],ny=(p.y+dp(24))*100.0/z[1];if(s.type.equals("GESTURE")){JSONArray first=s.strokes.optJSONObject(0).optJSONArray("points").optJSONArray(0);double dx=nx-first.optDouble(0),dy=ny-first.optDouble(1);for(int j=0;j<s.strokes.length();j++){JSONArray points=s.strokes.optJSONObject(j).optJSONArray("points");for(int k=0;k<points.length();k++){JSONArray point=points.optJSONArray(k);try{point.put(0,Math.max(0,Math.min(100,point.optDouble(0)+dx)));point.put(1,Math.max(0,Math.min(100,point.optDouble(1)+dy)));}catch(Exception ignored){}}}}s.x=nx;s.y=ny;Store.save(owner,m);}}else view.performClick();return true;}return true;}});}
+ private void clearMarkers(){for(View v:markers)try{wm.removeView(v);}catch(Exception ignored){}markers.clear();}
+ public void showHit(Rect rect,String label){
+  if(highlight!=null)try{wm.removeView(highlight);}catch(Exception ignored){}
+  final Rect target=new Rect(rect);final RectF targetF=new RectF(target);View v=new View(ctx()){Paint p=new Paint(3);final int[] origin=new int[2];@Override protected void onDraw(Canvas c){getLocationOnScreen(origin);c.save();c.translate(-origin[0],-origin[1]);p.setColor(Ui.accent(owner));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));c.drawRoundRect(targetF,dp(7),dp(7),p);p.setStyle(Paint.Style.FILL);p.setTypeface(getResources().getFont(R.font.nanum_gothic_bold));p.setTextSize(dp(13));c.drawText(label,Math.max(dp(4),target.left),Math.max(dp(20),target.top-dp(5)),p);c.restore();}};
+  highlight=v;wm.addView(v,layout(-1,-1,false));h.postDelayed(()->{if(highlight==v){try{wm.removeView(v);}catch(Exception ignored){}highlight=null;}},2500);
+ }
+}
--- 35차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 36차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -656,8 +656,9 @@
                 if(scanRevision!=pauseRevision.get())throw new StaleCapture();
                 requireRecognitionTarget(targetPackage,token);
                 if(onUi(()->controller.captureLayoutPending(),token))gestureFrames(token);
-                if(onUi(()->controller.avoidCaptureScopes(frame.regions==null?new Step[]{frame.scope==null?rule:frame.scope}:frame.regions),token))gestureFrames(token);
-                Bitmap captured=screenshot(token);frame.overlay=captureOverlay.get();OcrInput input=frame.regions==null?OcrInput.prepare(captured,frame.scope==null?rule:frame.scope):OcrInput.prepareRegions(captured,frame.regions);lastOcrInput=input;Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
+                Step[] scopes=frame.regions==null?new Step[]{frame.scope==null?rule:frame.scope}:frame.regions;
+                if(onUi(()->controller.avoidCaptureScopes(scopes),token))gestureFrames(token);
+                Bitmap captured=screenshot(token,scopes);frame.overlay=captureOverlay.get();OcrInput input=frame.regions==null?OcrInput.prepare(captured,frame.scope==null?rule:frame.scope):OcrInput.prepareRegions(captured,frame.regions);lastOcrInput=input;Bitmap bitmap=input.bitmap;RecognitionRequest request=new RecognitionRequest(bitmap,scanRevision,executionMetrics,this::activeTime);
                 try{
                     ready(token);requireRecognitionTarget(targetPackage,token);pendingRecognition.set(request);recognitionPhase="한글 OCR 인식 중 · 정지 가능";
                     request.measured.beginOcr(activeTime());com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text> task=recognizer.process(InputImage.fromBitmap(bitmap,0));
@@ -752,7 +753,7 @@
             AccessibilityNodeInfo child=n.getChild(i);if(child!=null){try{collect(child,out,depth+1,visited,until,token);}finally{child.recycle();}}
         }
     }
-    private Bitmap screenshot(long token)throws Exception{
+    private Bitmap screenshot(long token,Step[] scopes)throws Exception{
         ExecutionMetrics measured=executionMetrics;measured.beginCapture(activeTime());
         try{
             for(int retry=0;;retry++){
@@ -763,7 +764,7 @@
                     if(!reportedBlocked){recordError("OCR_CAPTURE_UNRESPONSIVE");log(capturePhase);reportedBlocked=true;}
                     sleep(100,token);
                 }
-                try{capturePhase=captureRequests.size()==0?"OCR 화면 캡처 중":"OCR 예비 캡처 중 · 이전 1개 무응답 · 정지 가능";return captureOnce(token);}
+                try{capturePhase=captureRequests.size()==0?"OCR 화면 캡처 중":"OCR 예비 캡처 중 · 이전 1개 무응답 · 정지 가능";return captureOnce(token,scopes);}
                 catch(CaptureTimeout e){recordError("OCR_CAPTURE_TIMEOUT");log("OCR 캡처 응답 지연 · 터치 없이 복구 대기 · 정지 가능");}
                 catch(StaleCapture e){ready(token);throw e;}
                 catch(Exception e){
@@ -783,14 +784,19 @@
     private static final class CaptureFailure extends IllegalStateException {
         final int error;CaptureFailure(int error){super(captureError(error));this.error=error;}
     }
-    private Bitmap captureOnce(long token)throws Exception{
+    private Bitmap captureOnce(long token,Step[] scopes)throws Exception{
         try{
             onUi(()->{controller.setCaptureMode(true);return true;},token);
             // 덮개가 사라지는 시간과 이전 캡처의 간격 대기를 겹칩니다.
             // 150ms의 화면 안정화와 응답 기준 최소 간격은 모두 유지합니다.
             sleep(150,token);
             long wait;while((wait=capturePacer.remaining(SystemClock.elapsedRealtime()))>0)sleep(wait,token);
-            OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
+            boolean exposed=onUi(()->controller.exposeCaptureScopes(scopes),token);
+            if(exposed)gestureFrames(token);
+            OverlaySnapshot mask=onUi(()->{
+                if(exposed&&!controller.captureWidgetsExposed())throw new StaleCapture();
+                return controller.captureMask();
+            },token);
             CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
             ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
                 long requestId=captureRequests.begin();if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
--- 35차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 36차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -1,84 +1,104 @@
-package kr.yunseok.touchmacro;
-import android.content.*;
-import android.graphics.PixelFormat;
-import android.graphics.Rect;
-import android.view.*;
-import android.widget.*;
-
-/** 반복 수만 보이는 이동식 위젯이며, 화살표를 눌렀을 때만 상세를 펼칩니다. */
-public final class RunHud {
-    private final MacroService owner;
-    private final WindowManager wm;
-    private LinearLayout view,details,shortcuts;
-    private ScrollView detailScroll;
-    private TextView counter,progress,times;
-    private ImageButton expand;
-    private Button target;
-    private WindowManager.LayoutParams params;
-    private boolean expanded,gesturePassThrough;
-    private boolean darkTheme;
-    private String shortcutState="",watchState="",wordState="",activeState="";
-    private int screenWidth,screenHeight;
-    public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
-    private int dp(float value){return Ui.dp(owner,value);}
-    private ImageButton icon(Context c,int drawable,String description){
-        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setColorFilter(Ui.ink(c));b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,10));b.setContentDescription(description);return b;
-    }
-    private void build(boolean visible){
-        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_expanded",false);
-        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
-        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
-        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(dp(8),0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
-        expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(40),-1));expand.setOnClickListener(v->setExpanded(!expanded));
-        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
-        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
-        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
-        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
-        LinearLayout state=new LinearLayout(c);state.setGravity(Gravity.CENTER_VERTICAL);details.addView(state);
-        ImageView symbol=new ImageView(c);symbol.setImageResource(R.drawable.pxe_sun);symbol.setColorFilter(Ui.accent(c));symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);state.addView(symbol,new LinearLayout.LayoutParams(dp(20),dp(20)));
-        TextView title=new TextView(c);title.setText("현재 실행");title.setTextSize(13);title.setTextColor(Ui.ink(c));title.setPadding(dp(8),0,0,0);state.addView(title);
-        progress=new TextView(c);progress.setMinLines(3);progress.setTextSize(13);progress.setTextColor(Ui.ink(c));LinearLayout.LayoutParams progressSize=new LinearLayout.LayoutParams(-1,-2);progressSize.setMargins(0,dp(8),0,dp(8));details.addView(progress,progressSize);
-        times=new TextView(c);times.setMinLines(2);times.setTextSize(11);times.setTextColor(Ui.muted(c));LinearLayout.LayoutParams timingSize=new LinearLayout.LayoutParams(-1,-2);timingSize.bottomMargin=dp(8);details.addView(times,timingSize);
-        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
-        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
-        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
-        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
-        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
-        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
-    }
-    private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
-    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
-    private void applyExpanded(){detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);expand.setRotation(expanded?270:90);expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");}
-    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
-    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
-    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
-    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
-        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
-            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
-            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){owner.controller().overlayChanged();params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
-            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
-            case MotionEvent.ACTION_CANCEL:return true;
-            default:return false;
-        }}
-    });}
-    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description="매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);counter.setTextColor(owner.paused?Ui.muted(owner):Ui.ink(owner));android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
-    public void update(String line,String timing,boolean visible){
-        if(view!=null&&darkTheme!=Ui.dark(owner))close();if(view==null)build(visible);if(view==null)return;fitScreen();refreshState();Ui.textIfChanged(progress,line);Ui.textIfChanged(times,timing);float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}visible(visible);
-    }
-    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
-    View gestureView(){return view;}
-    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
-    /** 자리를 비울 수 있을 때만 한 번 옮기며, 사용자가 저장한 끌기 위치는 바꾸지 않습니다. */
-    boolean avoid(Rect[] avoid){
-        if(view==null||params==null||view.getVisibility()!=View.VISIBLE||view.getWidth()==0||view.getHeight()==0)return false;
-        int padding=dp(10),w=view.getWidth(),h=view.getHeight();Rect current=new Rect(params.x-padding,params.y-padding,params.x+w+padding,params.y+h+padding);boolean overlap=false;for(Rect r:avoid)overlap|=Rect.intersects(current,r);if(!overlap)return false;
-        int[] size=owner.size();java.util.TreeSet<Integer> xs=new java.util.TreeSet<>(),ys=new java.util.TreeSet<>();xs.add(padding);xs.add(size[0]-w-padding);ys.add(dp(20)+padding);ys.add(size[1]-h-dp(20)-padding);
-        for(Rect r:avoid){xs.add(r.left-w-padding);xs.add(r.right+padding);ys.add(r.top-h-padding);ys.add(r.bottom+padding);}int bestX=params.x,bestY=params.y;long best=Long.MAX_VALUE;
-        for(int x:xs)for(int y:ys){Rect candidate=new Rect(x-padding,y-padding,x+w+padding,y+h+padding);if(candidate.left<0||candidate.top<dp(20)||candidate.right>size[0]||candidate.bottom>size[1]-dp(20))continue;boolean free=true;for(Rect r:avoid)if(Rect.intersects(candidate,r)){free=false;break;}if(!free)continue;long distance=(long)(x-params.x)*(x-params.x)+(long)(y-params.y)*(y-params.y);if(distance<best){best=distance;bestX=x;bestY=y;}}
-        if(best==Long.MAX_VALUE)return false;params.x=bestX;params.y=bestY;owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);return true;
-    }
-    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
-}
+package kr.yunseok.touchmacro;
+import android.content.*;
+import android.graphics.PixelFormat;
+import android.graphics.Rect;
+import android.view.*;
+import android.widget.*;
+
+/** 반복 수만 보이는 이동식 위젯이며, 화살표를 눌렀을 때만 상세를 펼칩니다. */
+public final class RunHud {
+    private final MacroService owner;
+    private final WindowManager wm;
+    private LinearLayout view,details,shortcuts;
+    private ScrollView detailScroll;
+    private TextView indicator,counter,progress,times;
+    private ImageButton expand;
+    private Button target;
+    private WindowManager.LayoutParams params;
+    private boolean expanded,gesturePassThrough;
+    private boolean darkTheme;
+    private String shortcutState="",watchState="",wordState="",activeState="";
+    private int screenWidth,screenHeight;
+    public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
+    private int dp(float value){return Ui.dp(owner,value);}
+    private ImageButton icon(Context c,int drawable,String description){
+        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setColorFilter(Ui.ink(c));b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,10));b.setContentDescription(description);return b;
+    }
+    private void build(boolean visible){
+        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_expanded",false);
+        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
+        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
+        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
+        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
+        header.addView(indicator,new LinearLayout.LayoutParams(dp(22),-1));drag(indicator);
+        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
+        expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(36),-1));expand.setOnClickListener(v->setExpanded(!expanded));
+        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
+        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
+        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
+        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
+        LinearLayout state=new LinearLayout(c);state.setGravity(Gravity.CENTER_VERTICAL);details.addView(state);
+        ImageView symbol=new ImageView(c);symbol.setImageResource(R.drawable.pxe_sun);symbol.setColorFilter(Ui.accent(c));symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);state.addView(symbol,new LinearLayout.LayoutParams(dp(20),dp(20)));
+        TextView title=new TextView(c);title.setText("현재 실행");title.setTextSize(13);title.setTextColor(Ui.ink(c));title.setPadding(dp(8),0,0,0);state.addView(title);
+        progress=new TextView(c);progress.setMinLines(3);progress.setTextSize(13);progress.setTextColor(Ui.ink(c));LinearLayout.LayoutParams progressSize=new LinearLayout.LayoutParams(-1,-2);progressSize.setMargins(0,dp(8),0,dp(8));details.addView(progress,progressSize);
+        times=new TextView(c);times.setMinLines(2);times.setTextSize(11);times.setTextColor(Ui.muted(c));LinearLayout.LayoutParams timingSize=new LinearLayout.LayoutParams(-1,-2);timingSize.bottomMargin=dp(8);details.addView(times,timingSize);
+        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
+        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
+        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
+        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
+        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
+        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
+    }
+    private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
+    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
+    private void applyExpanded(){detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);expand.setRotation(expanded?270:90);expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");}
+    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
+    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
+    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
+    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
+        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
+            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
+            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){owner.controller().overlayChanged();params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
+            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
+            case MotionEvent.ACTION_CANCEL:return true;
+            default:return false;
+        }}
+    });}
+    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private String updateIndicator(){
+        String status=owner.status;
+        String label,symbol;
+        int color;
+        if(owner.paused){label="일시정지";symbol="Ⅱ";color=Ui.accent(owner);}
+        else if(owner.running){
+            boolean searching=owner.watching&&!"매크로 실행".equals(owner.watchPhase);
+            label=searching?"탐지 또는 대기 중":"실행 중";
+            symbol=searching?"◉":"▶";color=Ui.accent(owner);
+        }else if(status.startsWith("탐지 중단")||status.startsWith("중단")){
+            label="오류로 중단";symbol="!";color=Ui.ink(owner);
+        }else if("완료".equals(status)){label="완료";symbol="✓";color=Ui.ink(owner);}
+        else{label="정지";symbol="■";color=Ui.muted(owner);}
+        Ui.textIfChanged(indicator,symbol);
+        if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
+        return label;
+    }
+    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);counter.setTextColor(owner.paused?Ui.muted(owner):Ui.ink(owner));android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
+    public void update(String line,String timing,boolean visible){
+        if(view!=null&&darkTheme!=Ui.dark(owner))close();if(view==null)build(visible);if(view==null)return;fitScreen();refreshState();Ui.textIfChanged(progress,line);Ui.textIfChanged(times,timing);float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}visible(visible);
+    }
+    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
+    View gestureView(){return view;}
+    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
+    /** 자리를 비울 수 있을 때만 한 번 옮기며, 사용자가 저장한 끌기 위치는 바꾸지 않습니다. */
+    boolean avoid(Rect[] avoid){
+        if(view==null||params==null||view.getVisibility()!=View.VISIBLE||view.getWidth()==0||view.getHeight()==0)return false;
+        int padding=dp(10),w=view.getWidth(),h=view.getHeight();Rect current=new Rect(params.x-padding,params.y-padding,params.x+w+padding,params.y+h+padding);boolean overlap=false;for(Rect r:avoid)overlap|=Rect.intersects(current,r);if(!overlap)return false;
+        int[] size=owner.size();java.util.TreeSet<Integer> xs=new java.util.TreeSet<>(),ys=new java.util.TreeSet<>();xs.add(padding);xs.add(size[0]-w-padding);ys.add(dp(20)+padding);ys.add(size[1]-h-dp(20)-padding);
+        for(Rect r:avoid){xs.add(r.left-w-padding);xs.add(r.right+padding);ys.add(r.top-h-padding);ys.add(r.bottom+padding);}int bestX=params.x,bestY=params.y;long best=Long.MAX_VALUE;
+        for(int x:xs)for(int y:ys){Rect candidate=new Rect(x-padding,y-padding,x+w+padding,y+h+padding);if(candidate.left<0||candidate.top<dp(20)||candidate.right>size[0]||candidate.bottom>size[1]-dp(20))continue;boolean free=true;for(Rect r:avoid)if(Rect.intersects(candidate,r)){free=false;break;}if(!free)continue;long distance=(long)(x-params.x)*(x-params.x)+(long)(y-params.y)*(y-params.y);if(distance<best){best=distance;bestX=x;bestY=y;}}
+        if(best==Long.MAX_VALUE)return false;params.x=bestX;params.y=bestY;owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);return true;
+    }
+    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
+}
--- 35차/source/tools/project_paths.py
+++ 36차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""35차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""36차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '35차':
+if _source.parent.name == '36차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build35' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build36' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('35차 기준 소스 또는 실제 build35 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '35차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build35/source')))
-DELIVERY = PROJECT / '35차'
+    raise RuntimeError('36차 기준 소스 또는 실제 build36 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '36차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build36/source')))
+DELIVERY = PROJECT / '36차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
