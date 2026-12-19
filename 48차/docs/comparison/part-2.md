# Source comparison

```diff
();for(int i=0;i<points.length();i+=2)reduced.put(points.optJSONArray(i));reduced.put(points.optJSONArray(points.length()-1));points=reduced;}points.put(GesturePaths.point(Math.max(0,Math.min(100,x*100.0/s[0])),Math.max(0,Math.min(100,y*100.0/s[1]))));}}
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
+  if(!visible)setVisible(false);rebuildMarkers();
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
+ public void setVisible(boolean on){visible=on;if(panel!=null){int flags=on&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(flags!=params.flags){params.flags=flags;if(panel.isAttachedToWindow())wm.updateViewLayout(panel,params);}int visibility=on?View.VISIBLE:View.GONE;if(panel.getVisibility()!=visibility)panel.setVisibility(visibility);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);}for(View m:markers)m.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(highlight!=null)highlight.setVisibility(on&&!captureMode?View.VISIBLE:View.GONE);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.visible(on);}}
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
+  if(hud!=null){
+   Rect before=captureBounds(hud.gestureView());
+   if(before!=null){
+    int[] size=owner.size();
+    Rect screen=new Rect(0,dp(20),size[0],size[1]-dp(20));
+    ArrayList<Rect> occupied=new ArrayList<>(detectionRegions);
+    Rect panelBox=captureBounds(panel);
+    if(panelBox!=null)occupied.add(panelBox);
+    Rect corner=DetectionPlacement.leastCoveredCorner(before.width(),before.height(),screen,occupied);
+    if(corner!=null)hud.moveForDetection(corner.left-before.left,corner.top-before.top);
+   }
+  }
+  updateDetectionNotification();
+  return true;
+ }
+ private void updateDetectionNotification(){
+  if(!detectionEdgeBadge||!owner.running)return;
+  String next=owner.compactCounter()+" · "+owner.hudPhase()+" · "+(owner.paused?"일시정지":"실행 중");
+  if(!next.equals(notificationState)){
+   notificationState=next;KeepAliveService.update(owner,next);
+  }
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
+ public void update(){if(!usable())return;if(!owner.running)endDetectionLayout();if(panel!=null){if(builtRunning!=owner.running)refresh();if(!usable())return;Ui.textIfChanged(status,caption());updatePlay();if(detectionEdgeBadge)updateDetectionNotification();else KeepAliveService.update(owner,owner.status);}updateHud();rebuildMarkers();if(captureMode)setVisible(visible);}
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
--- 47차/source/app/src/main/java/kr/yunseok/touchmacro/KeepAliveService.java
+++ 48차/source/app/src/main/java/kr/yunseok/touchmacro/KeepAliveService.java
@@ -11,7 +11,9 @@
   PendingIntent stop=PendingIntent.getBroadcast(c,21,new Intent(c,StopReceiver.class).setAction("STOP"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   PendingIntent close=PendingIntent.getBroadcast(c,22,new Intent(c,StopReceiver.class).setAction("CLOSE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   PendingIntent pause=PendingIntent.getBroadcast(c,23,new Intent(c,StopReceiver.class).setAction("PAUSE_TOGGLE"),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
-  return new Notification.Builder(c,"nex_control").setSmallIcon(R.drawable.ic_stat_nex).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"일시정지 / 계속",pause).build()).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
+  MacroService macro=MacroService.get();
+  int icon=macro!=null&&macro.running?(macro.paused?R.drawable.pxe_control_pause:R.drawable.pxe_control_play):R.drawable.ic_stat_nex;
+  return new Notification.Builder(c,"nex_control").setSmallIcon(icon).setLargeIcon(Ui.brandBitmap(c)).setContentTitle("PXE · 화면 위 컨트롤").setContentText(status).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"일시정지 / 계속",pause).build()).addAction(new Notification.Action.Builder(null,"정지",stop).build()).addAction(new Notification.Action.Builder(null,"컨트롤 닫기",close).build()).build();
  }
  public static void show(Context c){if(requested)return;requested=true;try{c.startForegroundService(new Intent(c,KeepAliveService.class));}catch(RuntimeException e){requested=false;throw e;}}
  public static void update(Context c,String s){((NotificationManager)c.getSystemService(NOTIFICATION_SERVICE)).notify(ID,note(c,s));}
--- 47차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
+++ 48차/source/app/src/main/java/kr/yunseok/touchmacro/MacroService.java
@@ -34,7 +34,6 @@
     private volatile String capturePhase="";
     private volatile String windowPhase="";
     private final ThreadLocal<OverlaySnapshot> captureOverlay=new ThreadLocal<>();
-    private final ThreadLocal<Long> windowWaitLimit=ThreadLocal.withInitial(()->0L);
     private volatile String recognitionPhase="";
     private volatile String recognitionStage="",requestedSource="",actualSource="",recognitionNote="";
     interface ScreenshotSource {void take(java.util.concurrent.Executor executor,TakeScreenshotCallback callback);}
@@ -119,12 +118,11 @@
         finally{for(AccessibilityWindowInfo window:windows)window.recycle();}return result;
     }
     private String foregroundPackage(long token)throws Exception{
-        long windowStarted=activeTime();
         try{
             while(true){
                 ready(token);long revision=pauseRevision.get();
                 // 취소할 수 없는 이전 조회가 끝나기 전에 새 조회를 쌓지 않습니다.
-                while(windowReader.busy()){checkWindowDeadline(windowStarted);windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";sleep(70,token);}
+                while(windowReader.busy()){windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";sleep(70,token);}
                 CompletableFuture<List<WindowPackages.Window>> result=windowReader.submit(windowSource::read);
                 long started=activeTime();boolean reported=false;
                 try{
@@ -135,7 +133,6 @@
                             ready(token);if(revision!=pauseRevision.get())break;
                             return windowPackages.resolve(windows,getPackageName());
                         }catch(TimeoutException waiting){
-                            checkWindowDeadline(windowStarted);
                             if(activeTime()-started>=1500){
                                 windowPhase="대상 앱 창 응답 대기 · 터치하지 않음";
                                 if(!reported){recordError("TARGET_WINDOW_DELAY");reported=true;}
@@ -149,10 +146,6 @@
         }finally{windowPhase="";}
     }
     public boolean hasRunStats(){return startedAt>0;}
-    private void checkWindowDeadline(long started){
-        long limit=windowWaitLimit.get();
-        if(limit>0&&activeTime()-started>=limit)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 대상 앱 확인 불가");
-    }
     private synchronized long activeTime(){long now=SystemClock.elapsedRealtime();return now-pausedTotalMs-(paused&&pauseStartedAt>0?Math.max(0,now-pauseStartedAt):0);}
     private synchronized boolean resetStats(long token){
         // 이전 실행의 제한 시간은 확인하지 않고, 정지한 큐 작업의 초기화부터 차단합니다.
@@ -294,7 +287,7 @@
     private static final class ResponseTimeout extends IllegalStateException {ResponseTimeout(String message){super(message);}}
     private static final class ScreenQueryDelay extends IllegalStateException {ScreenQueryDelay(){super("화면 정보 응답 지연");}ScreenQueryDelay(String message){super(message);}}
     private <T> T awaitResponse(CompletableFuture<T> f,long token,long warning)throws Exception{
-        long started=activeTime();boolean reported=false;try{while(true){ready(token);long limit=windowWaitLimit.get();if(limit>0&&activeTime()-started>=limit)throw new ConfiguredTextWait("설정한 글자 대기 시간이 끝났습니다 · 화면 처리 확인 불가");try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException waiting){if(!reported&&activeTime()-started>=warning){recordError("UI_RESPONSE_DELAY");log("화면 처리 응답 대기 · 중복 터치 없이 대기 · 정지 가능");reported=true;}}catch(ExecutionException failed){Throwable cause=failed.getCause();if(cause instanceof CancellationException)throw (CancellationException)cause;throw new IllegalStateException(cause.getMessage(),cause);}}}finally{f.cancel(false);}
+        long started=activeTime();boolean reported=false;try{while(true){ready(token);try{return f.get(70,TimeUnit.MILLISECONDS);}catch(TimeoutException waiting){if(!reported&&activeTime()-started>=warning){recordError("UI_RESPONSE_DELAY");log("화면 처리 응답 대기 · 중복 터치 없이 대기 · 정지 가능");reported=true;}}catch(ExecutionException failed){Throwable cause=failed.getCause();if(cause instanceof CancellationException)throw (CancellationException)cause;if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw new IllegalStateException(cause.getMessage(),cause);}}}finally{f.cancel(false);}
     }
     private <T> T onUi(Callable<T> action,long token)throws Exception{
         ready(token);CompletableFuture<T> f=new CompletableFuture<>();Runnable task=new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}f.complete(action.call());}catch(Exception e){f.completeExceptionally(e);}}};ui.post(task);return awaitResponse(f,token,5000);
@@ -343,7 +336,7 @@
                         entryTarget="";
                         pending=null;
                         recognitionStage(s.textAction()?"실행 동작 "+(index+1):"");ExecutionMetrics measured=executionMetrics;measured.beginStep(activeTime());boolean interrupted=false;
-                        try{jump=execute(s,token,execution);}
+                        try{jump=executeStep(s,token,execution);}
                         catch(GestureInterrupted cancelled){
                             interrupted=true;sleep(150,token);
                             if(!watchTarget.isEmpty())requireRecognitionTarget(watchTarget,token);
@@ -479,12 +472,6 @@
         }catch(CancellationException ignored){}catch(Exception e){if(token==generation.get()){recordError(errorKind(e));log("탐지 중단 · "+recognitionFailure(e));}}
         finally{if(lock.isHeld())lock.release();synchronized(this){if(token==generation.get()){finishStats();running=false;watching=false;paused=false;watchPhase="";ui.post(()->{if(controller!=null)controller.update();});}}}
     }
-    private Integer execute(Step s,long token,StepExecution execution)throws Exception{
-        long previous=windowWaitLimit.get();
-        boolean text=Arrays.asList("TEXT_TAP","TEXT_WAIT","TEXT_BRANCH","TEXT_CHECK").contains(s.type);
-        if(text&&!s.waitForever)windowWaitLimit.set(Math.max(1500L,s.timeout));
-        try{return executeStep(s,token,execution);}finally{windowWaitLimit.set(previous);}
-    }
     private Integer executeStep(Step s,long token,StepExecution execution)throws Exception{
         switch(s.type){
             case "TAP":gesture(s.x,s.y,s.x,s.y,jitter(s.duration,s.durationJitter,59000),token);break;
@@ -521,7 +508,7 @@
                     if(hit!=null&&s.type.equals("TEXT_TAP")&&!s.immediate&&execution.entryTarget.isEmpty()){
                         do{
                             ready(token);confirmed=new ScanFrame(touchTarget);hit=find(s,token,confirmed);
-                            if(hit!=null||confirmed.observed(s))break;
+                            if(hit!=null||searchAreaReady(s,confirmed,token))break;
                             awaitOverlayClear(s,token);
                         }while(scanRevision==pauseRevision.get());
                     }
@@ -634,7 +621,7 @@
                 if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))throw new TargetChanged();
                 if(incoming!=null&&incoming.gate!=null){if(frame.interrupted)incoming.gate.interrupt();if(hit==null&&!frame.observed(s))incoming.gate.interrupt();else if(!incoming.gate.observe(hit!=null))hit=null;}
                 if(hit!=null)return new TextObservation(hit,frame);
-                if(!frame.observed(s)){
+                if(!searchAreaReady(s,frame,token)){
                     awaitOverlayClear(s,token);
                     long blocked=activeTime()-Math.max(scanStarted,leadingUntil);
                     if(blocked>0)started=Math.max(started,leadingUntil)+blocked;
@@ -646,6 +633,12 @@
                 sleep(Math.min(100,Math.max(1,remaining)),token);
             }
         }finally{measured.endConfigured(activeTime());}
+    }
+    private boolean searchAreaReady(Step step,ScanFrame frame,long token)throws Exception{
+        if(frame.observed(step))return true;
+        // 명시적 스크롤 재검색은 컨트롤을 제외한 관측 영역을 이동하며 확인합니다.
+        return !step.waitForever&&"SCROLL_RETRY".equals(step.failure)&&frame.text!=null
+            &&!frame.interrupted&&!onUi(()->controller.hasOtherOverlayIn(step),token);
     }
     private void awaitOverlayClear(Step scope,long token)throws Exception{
         liveAction="화면 가림 해소 대기 · 위젯을 옮기거나 열린 창을 닫으면 계속";
@@ -666,7 +659,7 @@
             if(revision!=pauseRevision.get())throw new StaleCapture();
             if(!target.isEmpty()&&!target.equals(foregroundPackage(token)))continue;
             if(h!=null)return new TextObservation(h,frame);
-            if(!frame.observed(s)){awaitOverlayClear(s,token);continue;}
+            if(!searchAreaReady(s,frame,token)){awaitOverlayClear(s,token);continue;}
             elapsed+=SystemClock.elapsedRealtime()-before;if(!s.waitForever&&elapsed>=s.timeout)return new TextObservation(null,frame);
             long delay=s.waitForever?100:Math.min(s.immediate||fastEntry?100:600,s.timeout-elapsed);sleep(delay,token);elapsed+=delay;
         }while(true);
@@ -890,17 +883,21 @@
             if(onUi(()->controller.detectionWidgetsOverlap(),token))settleDetectionWidgets(token);
             OverlaySnapshot mask=onUi(()->controller.captureMask(),token);
             CompletableFuture<Bitmap> f=new CompletableFuture<>();long revision=pauseRevision.get();String captureDetail=recognitionDetail();
-            ui.post(new Runnable(){public void run(){try{if(f.isDone())return;check(token);if(paused){ui.postDelayed(this,70);return;}
-                long requestId=captureRequests.begin();if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
+            try{
+            onUi(()->{
+                if(revision!=pauseRevision.get())throw new StaleCapture();
+                long requestId=captureRequests.begin();
+                if(requestId==0)throw new IllegalStateException("이전 OCR 캡처 2개가 아직 진행 중입니다");
                 try{screenshotSource.take(getMainExecutor(),new TakeScreenshotCallback(){
                 @Override public void onSuccess(ScreenshotResult r){
                     capturePacer.responded(SystemClock.elapsedRealtime());captureRequests.complete(requestId);
                     Bitmap copy=null;try{if(token!=generation.get()||f.isDone()){f.cancel(false);return;}if(paused||revision!=pauseRevision.get()){f.completeExceptionally(new StaleCapture());return;}Bitmap hardware=Bitmap.wrapHardwareBuffer(r.getHardwareBuffer(),r.getColorSpace());if(hardware==null)throw new IllegalStateException("화면 이미지가 비었습니다");copy=hardware.copy(Bitmap.Config.ARGB_8888,true);hardware.recycle();if(!f.complete(copy))copy.recycle();}catch(Exception e){if(copy!=null&&!copy.isRecycled())copy.recycle();f.completeExceptionally(e);}finally{r.getHardwareBuffer().close();}
                 }
                 @Override public void onFailure(int error){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);CaptureFailure failure=new CaptureFailure(error);if(!f.completeExceptionally(failure))recordError("OCR_CAPTURE_LATE_ERROR_"+error,captureDetail);}
-            });}catch(Exception e){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);throw e;}
-            }catch(Exception e){f.completeExceptionally(e);}}});
-            try{Bitmap image=await(f,token,8000,"OCR 화면 캡처 응답 시간이 초과되었습니다");try{OverlaySnapshot after=onUi(()->controller.captureMask(),token);if(!mask.same(after)){recordError("OCR_CAPTURE_OVERLAY_CHANGED","before="+mask.revision+"/"+mask.windowRevision+" "+mask.areas+", after="+after.revision+"/"+after.windowRevision+" "+after.areas+", beforeAt="+mask.observedAt+", afterAt="+after.observedAt+", event="+after.windowEvent);throw new StaleCapture();}mask.mask(image);captureOverlay.set(mask);return image;}catch(Exception invalid){image.recycle();throw invalid;}}catch(Exception e){f.thenAccept(b->{if(b!=null&&!b.isRecycled())b.recycle();});f.completeExceptionally(e);if("OCR 화면 캡처 응답 시간이 초과되었습니다".equals(e.getMessage()))throw new CaptureTimeout(e);for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw e;}
+                });}catch(Exception e){capturePacer.failed(SystemClock.elapsedRealtime());captureRequests.complete(requestId);f.completeExceptionally(e);}
+                return true;
+            },token);
+            Bitmap image=await(f,token,8000,"OCR 화면 캡처 응답 시간이 초과되었습니다");try{OverlaySnapshot after=onUi(()->controller.captureMask(),token);if(!mask.same(after)){recordError("OCR_CAPTURE_OVERLAY_CHANGED","before="+mask.revision+"/"+mask.windowRevision+" "+mask.areas+", after="+after.revision+"/"+after.windowRevision+" "+after.areas+", beforeAt="+mask.observedAt+", afterAt="+after.observedAt+", event="+after.windowEvent);throw new StaleCapture();}mask.mask(image);captureOverlay.set(mask);return image;}catch(Exception invalid){image.recycle();throw invalid;}}catch(Exception e){f.thenAccept(b->{if(b!=null&&!b.isRecycled())b.recycle();});f.completeExceptionally(e);if("OCR 화면 캡처 응답 시간이 초과되었습니다".equals(e.getMessage()))throw new CaptureTimeout(e);for(Throwable cause=e;cause!=null;cause=cause.getCause())if(cause instanceof StaleCapture)throw (StaleCapture)cause;throw e;}
         }finally{ui.post(()->{if(controller!=null)controller.setCaptureMode(false);});}
     }
     static String captureError(int error){
--- 47차/source/tools/project_paths.py
+++ 48차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""47차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""48차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '47차':
+if _source.parent.name == '48차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build39patch' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build48' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('47차 기준 소스 또는 실제 build39patch 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '47차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build47/source')))
-DELIVERY = PROJECT / '47차'
+    raise RuntimeError('48차 기준 소스 또는 실제 build48 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '48차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build48/source')))
+DELIVERY = PROJECT / '48차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
