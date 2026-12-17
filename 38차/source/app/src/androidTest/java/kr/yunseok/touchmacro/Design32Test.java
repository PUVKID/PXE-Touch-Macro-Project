package kr.yunseok.touchmacro;

import android.app.*;import android.view.*;import android.widget.*;import android.graphics.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.lang.reflect.*;import java.util.*;
import org.junit.*;import org.junit.runner.RunWith;import static org.junit.Assert.*;

/** 사용자에게 보이는 측정값·복귀 위치를 실제 Android 레이아웃에서 확인한다. */
@RunWith(AndroidJUnit4.class) public class Design32Test {
 final GuidedFlowTest h=new GuidedFlowTest();String savedWords;int savedTheme;
 @Before public void boot()throws Exception{h.boot();savedWords=Ui.prefs(h.a).getString("target_words","[]");savedTheme=Ui.prefs(h.a).getInt("theme",0);h.main(()->{SetupFlow.finished(h.a);h.svc.controller().close();});}
 @After public void end(){h.main(()->{for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){Button cancel=root.findViewById(android.R.id.button2);Button done=root.findViewById(android.R.id.button1);if(root.isShown()&&cancel!=null)cancel.performClick();else if(root.isShown()&&done!=null)done.performClick();}Ui.prefs(h.a).edit().putString("target_words",savedWords).putInt("theme",savedTheme).commit();});h.end();}
 void invoke(String name){try{Method m=MainActivity.class.getDeclaredMethod(name);m.setAccessible(true);m.invoke(h.a);}catch(Exception e){throw new AssertionError(e);}}
 void tab(int n){try{Field f=MainActivity.class.getDeclaredField("tab");f.setAccessible(true);f.set(h.a,n);invoke("render");}catch(Exception e){throw new AssertionError(e);}}
 TextView text(View v,String s){if(v instanceof TextView&&s.contentEquals(((TextView)v).getText()))return (TextView)v;if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){TextView t=text(((ViewGroup)v).getChildAt(i),s);if(t!=null)return t;}return null;}
 <T> T first(View v,Class<T> cls){if(cls.isInstance(v))return cls.cast(v);if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++){T found=first(((ViewGroup)v).getChildAt(i),cls);if(found!=null)return found;}return null;}
 void measure(View v,int width){v.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));v.layout(0,0,width,v.getMeasuredHeight());}
 @Test public void mixedLineShortcutsShareTopBottomAndTextFits(){h.main(()->{
  Ui.prefs(h.a).edit().putString("target_words","[\"짧게\",\"교육용번들\\nAdobe 15\",\"English 123\"]").commit();LinearLayout host=new LinearLayout(h.a);TargetWords.fillShortcuts(h.a,host,()->{});measure(host,Ui.dp(h.a,300));
  HorizontalScrollView scroll=first(host,HorizontalScrollView.class);ViewGroup row=(ViewGroup)scroll.getChildAt(0);assertEquals(3,row.getChildCount());View a=row.getChildAt(0),b=row.getChildAt(1);
  assertEquals("한 줄과 두 줄 단축키 위 정렬",a.getTop(),b.getTop());assertEquals("한 줄과 두 줄 단축키 아래 정렬",a.getBottom(),b.getBottom());
  for(int i=0;i<row.getChildCount();i++){TextView t=(TextView)row.getChildAt(i);assertTrue(t.getLayout().getLineBottom(t.getLayout().getLineCount()-1)<=t.getHeight()-t.getCompoundPaddingTop()-t.getCompoundPaddingBottom()+1);}
 });}
 @Test public void watchRowsAreAlignedWithoutDividerChildrenOrRemovedHint(){h.main(()->tab(4));h.in.waitForIdleSync();h.main(()->{
  View root=h.a.getWindow().getDecorView();assertNull(text(root,"목록 탐지"));assertNotNull(text(root,"찾을 글자"));assertNull(text(root,"완료 후 10분 대기 · 새로고침 10초"));assertNull(text(root,"글자나 설정을 바꾼 뒤 다시 시작할 수 있습니다."));TextView a=text(root,"글자 · 매크로 설정"),b=text(root,"탐지 영역"),c=text(root,"실행 매크로");assertNotNull(a);assertNotNull(b);assertNotNull(c);
  View ra=(View)a.getParent().getParent(),rb=(View)b.getParent().getParent(),rc=(View)c.getParent().getParent();assertEquals(ra.getLeft(),rb.getLeft());assertEquals(ra.getRight(),rc.getRight());assertEquals(ra.getHeight(),rb.getHeight());assertEquals(rb.getHeight(),rc.getHeight());
  ViewGroup group=(ViewGroup)ra.getParent();for(int i=0;i<group.getChildCount();i++)assertTrue("설정 박스 밑 별도 구분선 없음",group.getChildAt(i).getClass()!=View.class);
 });}
 @Test public void rerenderAndResumeKeepCurrentScrollPosition(){
  h.main(()->{Macro m=new Macro();for(int i=0;i<18;i++)m.steps.add(new Step("TAP"));try{Field f=MainActivity.class.getDeclaredField("macro");f.setAccessible(true);f.set(h.a,m);}catch(Exception e){throw new AssertionError(e);}tab(1);});h.in.waitForIdleSync();
  final int[] before={0};h.main(()->{ScrollView s=first(h.a.getWindow().getDecorView(),ScrollView.class);s.scrollTo(0,Ui.dp(h.a,230));before[0]=s.getScrollY();assertTrue(before[0]>0);invoke("render");});h.in.waitForIdleSync();
  h.main(()->assertEquals("同 탭 재구성 위치 보존",before[0],first(h.a.getWindow().getDecorView(),ScrollView.class).getScrollY()));
 }
 @Test public void controlAndAccessibilityDialogsDoNotMoveSettingsPage(){
  h.main(()->tab(3));h.in.waitForIdleSync();final int[] y={0};h.main(()->{ScrollView s=first(h.a.getWindow().getDecorView(),ScrollView.class);s.scrollTo(0,Ui.dp(h.a,24));y[0]=s.getScrollY();invoke("controlSettings");});h.in.waitForIdleSync();
  h.main(()->{for(View r:android.view.inspector.WindowInspector.getGlobalWindowViews()){Button b=r.findViewById(android.R.id.button1);if(r.isShown()&&b!=null)b.performClick();}});h.in.waitForIdleSync();h.main(()->{assertEquals(y[0],first(h.a.getWindow().getDecorView(),ScrollView.class).getScrollY());invoke("accessibility");});h.in.waitForIdleSync();
  h.main(()->{for(View r:android.view.inspector.WindowInspector.getGlobalWindowViews()){Button b=r.findViewById(android.R.id.button2);if(r.isShown()&&b!=null)b.performClick();}});h.in.waitForIdleSync();h.main(()->assertEquals(y[0],first(h.a.getWindow().getDecorView(),ScrollView.class).getScrollY()));
 }
 @Test public void primaryPaletteHasReadableNavyTextOnYellowAndBothThemes(){h.main(()->{for(int theme:new int[]{1,2}){Ui.prefs(h.a).edit().putInt("theme",theme).commit();assertTrue("강조 버튼 글자 대비",contrast(Ui.onAccent(h.a),Ui.accent(h.a))>=4.5);assertTrue("본문 대비",contrast(Ui.ink(h.a),Ui.bg(h.a))>=7);}});}
 @Test public void runningControllerFoldsEveryButtonIntoLogo(){h.main(()->{try{
  FloatingController ctl=h.svc.controller();h.svc.running=true;ctl.show();ctl.minimize();Field f=FloatingController.class.getDeclaredField("panel");f.setAccessible(true);ViewGroup panel=(ViewGroup)f.get(ctl);ViewGroup row=(ViewGroup)panel.getChildAt(0);assertEquals("실행 중에도 접으면 로고 하나만",1,row.getChildCount());row.getChildAt(0).performClick();panel=(ViewGroup)f.get(ctl);row=(ViewGroup)panel.getChildAt(0);assertEquals("다시 누르면 전체 컨트롤",4,row.getChildCount());row.getChildAt(0).performClick();panel=(ViewGroup)f.get(ctl);assertEquals(1,((ViewGroup)panel.getChildAt(0)).getChildCount());h.svc.running=false;ctl.close();
 }catch(Exception e){h.svc.running=false;throw new AssertionError(e);}});}
 @Test public void tallWatchRowsStayInsideTheirParent(){h.main(()->tab(4));h.in.waitForIdleSync();h.main(()->{TextView caption=text(h.a.getWindow().getDecorView(),"실행 매크로");ViewGroup row=(ViewGroup)caption.getParent().getParent();ViewGroup group=(ViewGroup)row.getParent();TextView detail=(TextView)((ViewGroup)caption.getParent()).getChildAt(1);detail.setText("아주 긴 이름을 가진 매크로를 여러 줄로 보여 주어도 세 개의 상자가 같은 높이로 화면 안에 배치되어야 합니다");measure(group,Ui.dp(h.a,250));int height=group.getChildAt(0).getHeight();int bottom=0;for(int i=0;i<group.getChildCount();i++){View child=group.getChildAt(i);assertEquals(height,child.getHeight());assertTrue("이전 행과 겹치지 않음",child.getTop()>=bottom);assertTrue("상자 아래가 부모 밖으로 나가지 않음",child.getBottom()<=group.getHeight());bottom=child.getBottom();}});}
 @Test public void recreationKeepsSettingsTabAndScroll()throws Exception{
  h.main(()->{Macro macro=new Macro();macro.name="화면 복원 검증";for(int i=0;i<18;i++)macro.steps.add(new Step("TAP"));Store.save(h.a,macro);try{Field f=MainActivity.class.getDeclaredField("macro");f.setAccessible(true);f.set(h.a,macro);}catch(Exception e){throw new AssertionError(e);}tab(1);});h.in.waitForIdleSync();final int[] y={0};final MainActivity previous=h.a;
  h.main(()->{ScrollView scroll=first(h.a.getWindow().getDecorView(),ScrollView.class);scroll.scrollTo(0,Ui.dp(h.a,36));y[0]=scroll.getScrollY();assertTrue(y[0]>0);h.a.recreate();});
  h.waitFor(()->{h.main(()->{for(android.app.Activity candidate:androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED))if(candidate instanceof MainActivity&&candidate!=previous)h.a=(MainActivity)candidate;});return h.a!=previous;},6000,"새 Activity 복원");h.in.waitForIdleSync();h.main(()->{try{Field f=MainActivity.class.getDeclaredField("tab");f.setAccessible(true);assertEquals(1,f.getInt(h.a));assertEquals("첫 onResume에서도 스크롤 보존",y[0],first(h.a.getWindow().getDecorView(),ScrollView.class).getScrollY());}catch(Exception e){throw new AssertionError(e);}});
 }
 double lum(int c){double sum=0;int[] a={Color.red(c),Color.green(c),Color.blue(c)};double[] w={.2126,.7152,.0722};for(int i=0;i<3;i++){double n=a[i]/255.;sum+=w[i]*(n<=.04045?n/12.92:Math.pow((n+.055)/1.055,2.4));}return sum;}
 double contrast(int a,int b){double x=lum(a),y=lum(b);return(Math.max(x,y)+.05)/(Math.min(x,y)+.05);}
}
