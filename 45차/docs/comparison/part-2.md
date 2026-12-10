# Source comparison

```diff
Text value=field(f,"찾을 글자",Ui.prefs(owner).getString("word","확인"));CheckBox back=new CheckBox(ctx());back.setText("글자 없으면 뒤로가기 후 최대 3회 재검색");back.setChecked(Ui.prefs(owner).getBoolean("word_back",true));f.addView(back);Spinner mode=Ui.spinner(ctx(),new String[]{"인식하고 터치","인식 위치 미리보기","현재 동작 목록에 추가"},0);mode.setContentDescription("글자 인식 후 동작");f.addView(mode,new LinearLayout.LayoutParams(-1,-2));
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
-  clearMarkers();if(panel==null||recording||collapsed||owner.running||!Ui.prefs(owner).getBoolean("markers",true))return;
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
+ private WindowManager.LayoutParams params,captureParams;private final ArrayList<View> markers=new ArrayList<>();private boolean captureMode=false,builtRunning=false,detectionEdgeBadge=false;
+ private final ArrayList<Rect> detectionRegions=new ArrayList<>();
+ private String notificationState="";
+ public boolean recording=false;private boolean once=false;private int replace=-1;private long session=0;private boolean collapsed=true, visible=true,disposed=false,gesturePassThrough=false,hudGesturePassThrough=false;private long lastReplayEnd=0;private int lastRecorded=-1;
+ public FloatingController(MacroService s){owner=s;wm=(WindowManager)s.getSystemService(Context.WINDOW_SERVICE);}
+ private Context ctx(){return Ui.themed(owner);}private int dp(float v){return Ui.dp(owner,v);}private int scaled(float v){return dp(v*Ui.prefs(owner).getInt("scale",100)/100f);}
+ private WindowManager.LayoutParams layout(int w,int height,boolean touch){
+  WindowManager.LayoutParams p=new WindowManager.LayoutParams(w,height,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|(touch?0:WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.START;return p;
+ }
+ private boolean usable(){return !disposed&&owner.connectionActive();}
+ public void show(){if(!usable()||panel!=null)return;KeepAliveService.show(owner);build();if(panel!=null)h.post(ticker);}
+ public void refresh(){if(!usable()||panel==null)return;removePanel();build();}
+ private final Runnable ticker=new Runnable(){@Override public void run(){if(!usable()||panel==null)return;if(builtRunning!=owner.running)refresh();if(!usable()||panel==null)return;Ui.textIfChanged(status,caption());updatePlay();updateHud();updateDetectionNotification();h.postDelayed(this,250);}};
+ private void updatePlay(){if(play!=null){if(recording){Ui.textIfChanged(play,"완료");}else Ui.controlIcon(play,!owner.running||owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);String description=recording?"녹화 완료":!owner.running?"글자 탐지 시작":owner.paused?"계속 실행":"일시정지";if(!android.text.TextUtils.equals(play.getContentDescription(),description))play.setContentDescription(description);}}
+ private void startDetection(){
+  if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
+  owner.restartWatch(WatchStore.load(owner));
+ }
+ void playDetection(){
+  if(recording)return;
+  if(owner.running){if(owner.paused)owner.togglePause();return;}
+  try{startDetection();}catch(Exception e){toast(e.getMessage());}
+ }
+ private void updateHud(){
+  if(panel==null)return;
+  if(hud==null&&(owner.running||owner.hasRunStats()||Ui.prefs(owner).contains("watch_config")))hud=new RunHud(owner);
+  if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(visible);}
+ }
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
+  if(!visible||detectionEdgeBadge)setVisible(visible);rebuildMarkers();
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
+ @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){int[] s=owner.size();int nextX=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));int nextY=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(!canMoveDuringDetection(panel,nextX-params.x,nextY-params.y))return true;overlayChanged();params.x=nextX;params.y=nextY;if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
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
+ public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}panel.setVisibility(on&&!detectionEdgeBadge?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
+ public void setCaptureMode(boolean on){captureMode=on;if(on)updateHud();setVisible(visible);}
+ private long overlayRevision=0;
+ private Rect captureBounds(View view){
+  if(view==null||view.getVisibility()!=View.VISIBLE||!view.isAttachedToWindow()
+      ||view.getAlpha()<=0||view.getTransitionAlpha()<=0||view.getWidth()==0||view.getHeight()==0)return null;
+  int[] at=new int[2];view.getLocationOnScreen(at);int pad=dp(8);
+  return new Rect(at[0]-pad,at[1]-pad,at[0]+view.getWidth()+pad,at[1]+view.getHeight()+pad);
+ }
+ void overlayChanged(){overlayRevision++;}
+ boolean captureLayoutPending(){updateHud();View v=hud==null?null:hud.gestureView();return v!=null&&(v.getWidth()==0||v.getHeight()==0||v.isLayoutRequested());}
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
+ void setDetectionRegions(java.util.List<Step> scopes){
+  endDetectionLayout();
+  if(scopes.isEmpty())return;
+  int[] size=owner.size();
+  for(Step scope:scopes)detectionRegions.add(OcrInput.region(scope,size[0],size[1]));
+  updateHud();
+ }
+
+ boolean placeDetectionWidgets(){
+  if(detectionRegions.isEmpty()||!visible||detectionEdgeBadge)return false;
+  View hudView=hud==null?null:hud.gestureView();
+  Rect panelBox=captureBounds(panel),hudBox=captureBounds(hudView);
+  if(!intersectsDetection(panelBox)&&!intersectsDetection(hudBox))return false;
+  int[] size=owner.size();
+  Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
+  Rect panelTarget=panelBox==null?null:DetectionPlacement.nearest(panelBox,screen,detectionRegions);
+  ArrayList<Rect> occupied=new ArrayList<>(detectionRegions);
+  if(panelTarget!=null)occupied.add(panelTarget);
+  Rect hudTarget=hudBox==null?null:DetectionPlacement.nearest(hudBox,screen,occupied);
+  if(panelBox!=null&&panelTarget==null||hudBox!=null&&hudTarget==null)return pinDetectionBadge();
+  if(panelTarget!=null&&!panelTarget.equals(panelBox)){
+   params.x+=panelTarget.left-panelBox.left;params.y+=panelTarget.top-panelBox.top;
+   overlayChanged();wm.updateViewLayout(panel,params);
+  }
+  if(hudTarget!=null&&!hudTarget.equals(hudBox))hud.moveForDetection(hudTarget.left-hudBox.left,hudTarget.top-hudBox.top);
+  return true;
+ }
+ boolean detectionWidgetsOverlap(){
+  if(detectionRegions.isEmpty()||detectionEdgeBadge)return false;
+  View hudView=hud==null?null:hud.gestureView();
+  return intersectsDetection(captureBounds(panel))||intersectsDetection(captureBounds(hudView));
+ }
+ boolean ensureDetectionWidgetsClear(){
+  return detectionWidgetsOverlap()&&pinDetectionBadge();
+ }
+ private boolean intersectsDetection(Rect bounds){return bounds!=null&&DetectionPlacement.intersects(bounds,detectionRegions);}
+ boolean canMoveDuringDetection(View widget,int dx,int dy){
+  if(detectionRegions.isEmpty()||detectionEdgeBadge)return true;
+  Rect affected=captureBounds(widget);
+  if(affected==null)return true;
+  affected.offset(dx,dy);
+  return !intersectsDetection(affected);
+ }
+ boolean detectionEdgeBadge(){return detectionEdgeBadge;}
+ private boolean pinDetectionBadge(){
+  if(detectionEdgeBadge)return false;
+  detectionEdgeBadge=true;
+  notificationState="";
+  overlayChanged();
+  if(hud!=null){
+   Rect before=captureBounds(hud.gestureView());
+   if(before!=null){
+    int[] size=owner.size();
+    Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
+    Rect target=DetectionPlacement.nearest(before,screen,detectionRegions);
+    if(target==null)target=DetectionPlacement.leastCoveredCorner(before.width(),before.height(),screen,detectionRegions);
+    if(target!=null)hud.moveForDetection(target.left-before.left,target.top-before.top);
+   }
+  }
+  setVisible(visible);
+  updateDetectionNotification();
+  return true;
+ }
+ private void updateDetectionNotification(){
+  if(!detectionEdgeBadge||!owner.running)return;
+  String next=owner.compactCounter()+" · "+owner.hudPhase();
+  if(next.equals(notificationState))return;
+  notificationState=next;
+  KeepAliveService.update(owner,next);
+ }
+ private void endDetectionLayout(){
+  if(detectionRegions.isEmpty()&&!detectionEdgeBadge)return;
+  detectionRegions.clear();detectionEdgeBadge=false;notificationState="";
+  if(hud!=null)hud.restoreDetectionPosition();
+  if(panel!=null){
+   int[] size=owner.size();
+   params.x=Math.max(0,Math.min(size[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));
+   params.y=Math.max(dp(30),Math.min(size[1]-scaled(60),Ui.prefs(owner).getInt("panel_y",dp(95))));
+   if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);
+  }
+  overlayChanged();setVisible(visible);
+ }
+ private boolean isAccessibilityOverlay(View v){
+  return v.getLayoutParams() instanceof WindowManager.LayoutParams
+      &&((WindowManager.LayoutParams)v.getLayoutParams()).type==WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY;
+ }
+ OverlaySnapshot captureMask(){
+  int[] size=owner.size();
+  ArrayList<Rect> boxes=new ArrayList<>();
+  for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews()){
+   if(!isAccessibilityOverlay(v))continue;
+   Rect bounds=captureBounds(v);if(bounds!=null)boxes.add(bounds);
+  }
+  return new OverlaySnapshot(size[0],size[1],boxes,overlayRevision,owner.windowEpoch(),owner.windowEventDetail());
+ }
+ public boolean shown(){return panel!=null;}
+ private void removePanel(){if(panel!=null){overlayChanged();try{wm.removeViewImmediate(panel);}catch(Exception ignored){}panel=null;status=null;play=null;}clearMarkers();}
+ public void close(){detectionRegions.clear();detectionEdgeBadge=false;notificationState="";gesturePassThrough=false;hudGesturePassThrough=false;if(coach!=null){coach.close();coach=null;}if(hud!=null){hud.close();hud=null;}if(regionPicker!=null){regionPicker.close();regionPicker=null;}endRecordingInternal();removePanel();if(highlight!=null){try{wm.removeView(highlight);}catch(Exception ignored){}highlight=null;}h.removeCallbacksAndMessages(null);KeepAliveService.close(owner);}
+ // 일반 닫기와 달리 연결이 끝난 컨트롤은 다시 표시하지 않습니다.
+ void dispose(){disposed=true;close();}
+ private String caption(){return owner.getString(R.string.nex_control_status,recording?"● 녹화":"PXE",owner.status,owner.clockText());}
+ public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(!detectionEdgeBadge)KeepAliveService.update(owner,owner.status);else updateDetectionNotification();}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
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
+  clearMarkers();if(panel==null||recording||collapsed||owner.running||!Ui.prefs(owner).getBoolean("markers",true))return;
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
--- 41차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 45차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -1,185 +1,181 @@
-package kr.yunseok.touchmacro;
-import android.content.*;
-import android.graphics.PixelFormat;
-import android.text.TextUtils;
-import android.view.*;
-import android.widget.*;
-
-/** 반복 수만 보이는 이동식 위젯이며, 화살표를 눌렀을 때만 상세를 펼칩니다. */
-public final class RunHud {
-    private final MacroService owner;
-    private final WindowManager wm;
-    private LinearLayout view,details,shortcuts;
-    private ScrollView detailScroll;
-    private TextView indicator,counter,phase,reader,previous,next,cycle,total;
-    private ImageButton expand, compactAction, compactStop;
-    private Button target;
-    private WindowManager.LayoutParams params;
-    private boolean expanded,gesturePassThrough;
-    private int detectionStyle;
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
-        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
-        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
-        header.addView(indicator,new LinearLayout.LayoutParams(dp(22),-1));drag(indicator);
-        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
-        expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(36),-1));expand.setOnClickListener(v->setExpanded(!expanded));
-        compactAction=icon(c,R.drawable.pxe_control_pause,"일시정지");
-        compactAction.setPadding(dp(11),dp(11),dp(11),dp(11));
-        compactAction.setOnClickListener(v->{if(owner.running)owner.togglePause();});
-        compactAction.setOnLongClickListener(v->{owner.stop();return true;});
-        header.addView(compactAction,new LinearLayout.LayoutParams(dp(40),-1));
-        compactStop=icon(c,R.drawable.pxe_control_stop,"정지");
-        compactStop.setPadding(dp(11),dp(11),dp(11),dp(11));
-        compactStop.setOnClickListener(v->owner.stop());
-        header.addView(compactStop,new LinearLayout.LayoutParams(dp(40),-1));
-        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
-        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
-        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
-        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
-        phase=detailRow(c,"현재");
-        reader=detailRow(c,"인식");
-        previous=detailRow(c,"직전");
-        next=detailRow(c,"대기");
-        cycle=detailRow(c,"한 바퀴");
-        total=detailRow(c,"전체");
-        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);target.setMaxLines(1);target.setEllipsize(TextUtils.TruncateAt.END);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
-        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
-        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
-        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
-        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
-        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
-    }
-    private TextView detailRow(Context context,String caption){
-        LinearLayout row=new LinearLayout(context);
-        row.setGravity(Gravity.CENTER_VERTICAL);
-        row.setBaselineAligned(true);
-        row.setPadding(0,dp(2),0,dp(2));
-        float fontScale=context.getResources().getConfiguration().fontScale;
-        details.addView(row,new LinearLayout.LayoutParams(-1,dp(23*Math.max(1f,fontScale))));
-        TextView label=new TextView(context);
-        label.setText(caption);
-        label.setTextSize(12);
-        label.setTextColor(Ui.muted(context));
-        label.setLines(1);
-        row.addView(label,new LinearLayout.LayoutParams(dp(48*Math.min(1.6f,fontScale)),-2));
-
-        TextView value=new TextView(context);
-        value.setTextSize(13);
-        value.setTextColor(Ui.ink(context));
-        value.setLines(1);
-        value.setEllipsize(TextUtils.TruncateAt.END);
-        row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
-        return value;
-    }
-    private int width(){
-        int preferred=detectionStyle==2?88:detectionStyle==1?144:expanded?280:104;
-        return Math.min(dp(preferred),owner.size()[0]-dp(16));
-    }
-    void setDetectionStyle(int style){
-        if(detectionStyle==style)return;
-        detectionStyle=style;
-        if(view==null)return;
-        owner.controller().overlayChanged();
-        applyExpanded();
-        params.width=width();clamp();
-        if(view.isAttachedToWindow())wm.updateViewLayout(view,params);
-    }
-    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
-    private void applyExpanded(){
-        boolean compact=detectionStyle>0;
-        detailScroll.setVisibility(expanded&&!compact?View.VISIBLE:View.GONE);
-        expand.setVisibility(compact?View.GONE:View.VISIBLE);
-        compactAction.setVisibility(compact?View.VISIBLE:View.GONE);
-        compactStop.setVisibility(detectionStyle==1?View.VISIBLE:View.GONE);
-        indicator.setVisibility(detectionStyle==2?View.GONE:View.VISIBLE);
-        expand.setRotation(expanded?270:90);
-        expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");
-    }
-    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
-    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
-    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
-    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
-    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
-        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
-            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
-            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){int beforeX=params.x,beforeY=params.y;params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();
-                if(!owner.controller().canMoveDuringDetection(view,params.x-beforeX,params.y-beforeY)){params.x=beforeX;params.y=beforeY;return true;}
-                owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
-            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
-            case MotionEvent.ACTION_CANCEL:return true;
-            default:return false;
-        }}
-    });}
-    void moveForDetection(int dx,int dy){
-        if(view==null||!view.isAttachedToWindow())return;
-        params.x+=dx;params.y+=dy;
-        owner.controller().overlayChanged();
-        wm.updateViewLayout(view,params);
-    }
-    void restoreDetectionPosition(){
-        if(view==null||!view.isAttachedToWindow())return;
-        params.x=Ui.prefs(owner).getInt("hud_x",dp(12));
-        params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));
-        clamp();
-        wm.updateViewLayout(view,params);
-    }
-    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});}
-    private String updateIndicator(){
-        String status=owner.status;
-        String label,symbol;
-        int color;
-        if(owner.paused){label="일시정지";symbol="Ⅱ";color=Ui.accent(owner);}
-        else if(owner.running){
-            boolean searching=owner.watching&&!"매크로 실행".equals(owner.watchPhase);
-            label=searching?"탐지 또는 대기 중":"실행 중";
-            symbol=searching?"◉":"▶";color=Ui.accent(owner);
-        }else if(status.startsWith("탐지 중단")||status.startsWith("중단")){
-            label="오류로 중단";symbol="!";color=Ui.ink(owner);
-        }else if("완료".equals(status)){label="완료";symbol="✓";color=Ui.ink(owner);}
-        else{label="정지";symbol="■";color=Ui.muted(owner);}
-        Ui.textIfChanged(indicator,symbol);
-        if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
-        return label;
-    }
-    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);int color=owner.paused?Ui.muted(owner):Ui.ink(owner);if(counter.getCurrentTextColor()!=color)counter.setTextColor(color);android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
-    public void update(boolean visible){
-        if(view!=null&&darkTheme!=Ui.dark(owner))close();
-        if(view==null)build(visible);
-        if(view==null)return;
-        fitScreen();
-        refreshState();
-        if(detectionStyle>0){
-            String label=owner.paused?"계속 실행":"일시정지";
-            if(detectionStyle==2)label+=" · 길게 눌러 정지";
-            if(!TextUtils.equals(compactAction.getContentDescription(),label)){
-                compactAction.setContentDescription(label);
-                compactAction.setImageResource(owner.paused?R.drawable.pxe_control_play:R.drawable.pxe_control_pause);
-            }
-        }
-        if(expanded&&detectionStyle==0){
-            Ui.textIfChanged(phase,owner.hudPhase());
-            Ui.textIfChanged(reader,owner.hudReader());
-            Ui.textIfChanged(previous,owner.hudPrevious());
-            Ui.textIfChanged(next,owner.hudNext());
-            Ui.textIfChanged(cycle,owner.hudCycle());
-            Ui.textIfChanged(total,owner.hudTotal());
-        }
-        visible(visible);
-    }
-    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
-    View gestureView(){return view;}
-    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
-    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
-}
+package kr.yunseok.touchmacro;
+import android.content.*;
+import android.graphics.PixelFormat;
+import android.text.TextUtils;
+import android.view.*;
+import android.widget.*;
+
+/** 이동식 조작부. 상세 내용은 화살표로 열고 닫습니다. */
+public final class RunHud {
+    private final MacroService owner;
+    private final WindowManager wm;
+    private LinearLayout view,details,shortcuts;
+    private ScrollView detailScroll;
+    private TextView indicator,counter,phase,reader,previous,next,cycle,total;
+    private ImageButton expand, play, pause, stop;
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
+        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_details_expanded",false);
+        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
+        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
+        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
+        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
+        header.addView(indicator,new LinearLayout.LayoutParams(dp(16),-1));dra
```
