package kr.yunseok.touchmacro;
import android.app.*;import android.view.*;import android.widget.*;import android.text.Layout;import android.content.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.*;import org.junit.runner.RunWith;import static org.junit.Assert.*;import java.lang.reflect.*;
@RunWith(AndroidJUnit4.class) public class DesignMatrix33Test {
 final GuidedFlowTest h=new GuidedFlowTest();String words;int theme;MainActivity a;
 @Before public void boot()throws Exception{h.boot();words=Ui.prefs(h.a).getString("target_words","[]");theme=Ui.prefs(h.a).getInt("theme",0);int mode=Integer.parseInt(InstrumentationRegistry.getArguments().getString("designTheme","1"));h.main(()->{SetupFlow.finished(h.a);Ui.prefs(h.a).edit().putInt("theme",mode).putString("target_words","[\"Adobe\",\"교육용번들\\n다음 목록\",\"12345\",\"긴 이름을 가진 자주 쓰는 글자\"]").commit();Macro m=new Macro();m.name="내 매크로";Step s=new Step("TEXT_TAP");s.text="다음";m.steps.add(s);m.steps.add(new Step("TAP"));m.steps.add(new Step("BACK"));Store.save(h.a,m);WatchConfig p=WatchStore.load(h.a);p.anyText=true;p.setTargetInput("Adobe\n교육용번들\n12345\n배 🍐\n긴 이름을 가진 교육용 검색어");p.repetitions=15;p.macroName=m.name;WatchStore.save(h.a,p);h.svc.controller().close();});a=(MainActivity)h.in.startActivitySync(new Intent(h.in.getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));h.a=a;h.in.waitForIdleSync();h.main(()->h.svc.controller().close());}
 @After public void end(){h.main(()->{closeDialog();Ui.prefs(a).edit().putInt("theme",theme).putString("target_words",words).commit();h.svc.controller().close();});h.end();}
 void call(String name){try{Method m=MainActivity.class.getDeclaredMethod(name);m.setAccessible(true);m.invoke(a);}catch(Exception e){throw new AssertionError(e);}}
 void tab(int t){try{Field f=MainActivity.class.getDeclaredField("tab");f.setAccessible(true);f.set(a,t);call("render");}catch(Exception e){throw new AssertionError(e);}}
 void closeDialog(){for(View r:android.view.inspector.WindowInspector.getGlobalWindowViews()){Button cancel=r.findViewById(android.R.id.button2),done=r.findViewById(android.R.id.button1);if(r.isShown()&&cancel!=null)cancel.performClick();else if(r.isShown()&&done!=null)done.performClick();}}
 void check(View v){if(v.getVisibility()!=View.VISIBLE)return;if(v instanceof TextView){TextView t=(TextView)v;Layout l=t.getLayout();if(l!=null&&t.length()>0&&t.getHeight()>0){int n=Math.min(l.getLineCount(),t.getMaxLines());if(n>0)assertTrue("글자 세로 잘림: "+t.getText(),l.getLineBottom(n-1)<=t.getHeight()-t.getCompoundPaddingTop()-t.getCompoundPaddingBottom()+1);}}if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)check(((ViewGroup)v).getChildAt(i));}
 String name(){android.content.res.Configuration c=a.getResources().getConfiguration();return "33_"+c.screenWidthDp+"x"+c.screenHeightDp+"_f"+c.fontScale+"_t"+Ui.prefs(a).getInt("theme",0);}
 void shot(String suffix)throws Exception{h.in.waitForIdleSync();h.main(()->{for(View r:android.view.inspector.WindowInspector.getGlobalWindowViews())if(r.isShown())check(r);});h.screenshot(name()+"_"+suffix+".png");}
 @Test public void allMainPagesDialogsAndOverlayFitCurrentViewport()throws Exception{
  for(int t:new int[]{4,1,0,3}){h.main(()->tab(t));shot("page"+t);}
  for(String method:new String[]{"themeChoice","controlSettings","accessibility","watchSettings","recognitionSettings","chooseStep"}){h.main(()->call(method));shot(method);h.main(this::closeDialog);h.in.waitForIdleSync();}
  h.main(()->{try{Field f=MainActivity.class.getDeclaredField("macro");f.setAccessible(true);Macro m=(Macro)f.get(a);Method edit=MainActivity.class.getDeclaredMethod("edit",Step.class);edit.setAccessible(true);edit.invoke(a,m.steps.get(0));}catch(Exception e){throw new AssertionError(e);}});shot("stepEdit");h.main(this::closeDialog);
  h.main(()->{FloatingController ctl=h.svc.controller();ctl.show();ctl.minimize();});shot("collapsed");
  h.main(()->{try{Field f=FloatingController.class.getDeclaredField("panel");f.setAccessible(true);ViewGroup panel=(ViewGroup)f.get(h.svc.controller());((ViewGroup)panel.getChildAt(0)).getChildAt(0).performClick();}catch(Exception e){throw new AssertionError(e);}});shot("expanded");
 }
}
