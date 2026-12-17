package kr.yunseok.touchmacro;
import android.view.*;import android.widget.*;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.*;import org.junit.runner.RunWith;import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class) public class AnyText33UiTest {
 final Design32Test d=new Design32Test();
 @Before public void boot()throws Exception{d.boot();}
 @After public void end(){d.end();}
 View dialog(){for(View r:android.view.inspector.WindowInspector.getGlobalWindowViews())if(r.isShown()&&r.findViewById(android.R.id.button1)!=null)return r;throw new AssertionError("설정 창 없음");}
 @Test public void multipleWordsCanBeSavedFromActualSettingsAndShownAsCompactSummary(){d.h.main(()->{d.invoke("watchSettings");});d.h.in.waitForIdleSync();d.h.main(()->{View root=dialog();CheckBox toggle=(CheckBox)d.text(root,"여러 글자 중 하나 찾기");assertNotNull(toggle);toggle.setChecked(true);EditText input=d.first(root,EditText.class);assertTrue("키보드 줄바꿈 입력 허용",(input.getInputType()&android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE)!=0);input.setText("Adobe\n교육용번들\n12345\n🍐");((Button)root.findViewById(android.R.id.button1)).performClick();WatchConfig p=WatchStore.load(d.h.a);assertTrue(p.anyText);assertEquals(4,p.targetTexts.size());assertEquals("🍐",p.targetTexts.get(3));d.tab(4);assertNotNull(d.text(d.h.a.getWindow().getDecorView(),p.targetSummary()));});}
}
