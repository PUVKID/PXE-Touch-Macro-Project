package kr.yunseok.touchmacro;

import android.graphics.Insets;
import android.graphics.Rect;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.lang.reflect.Field;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class HudViewport54Test {
    private final GuidedFlowTest h=new GuidedFlowTest();

    @Test public void nativeLayoutBudgetReservesBothControls() throws Exception {
        Field field=HudViewport.class.getDeclaredField("NATIVE_AVAILABLE");
        field.setAccessible(true);
        assertTrue(field.getBoolean(null));
        assertEquals(500,HudViewport.detailHeight(2280,260,126,true));
        assertEquals(126,HudViewport.detailHeight(630,260,126,true));
        assertEquals(20,HudViewport.detailHeight(280,260,126,true));
        assertEquals(0,HudViewport.detailHeight(220,260,126,true));
        assertEquals(2020,HudViewport.detailHeight(2280,260,126,false));
    }

    @Test public void pinnedEditorWorksAtBottomDuringRun() throws Exception {
        h.boot();
        h.fixture();
        try{
            Macro macro=new Macro();
            Step wait=new Step("WAIT");
            wait.duration=60000;
            macro.steps.add(wait);
            macro.startDelay=0;
            WatchConfig watch=new WatchConfig();
            watch.rule.text="테스트 검색어";
            h.main(()->{
                h.svc.controller().close();
                Ui.prefs(h.a).edit().putBoolean("hud_details_expanded",true)
                    .putInt("hud_x",Integer.MAX_VALUE).putInt("hud_y",Integer.MAX_VALUE)
                    .putString("target_words","[\"첫 단축키\",\"두 번째 단축키\"]").commit();
                WatchStore.save(h.a,watch);
                h.svc.controller().show();
                h.svc.controller().setVisible(true);
                h.svc.start(macro);
            });
            RunHud[] ready=new RunHud[1];
            h.waitFor(()->{
                h.main(()->{
                    h.svc.controller().setVisible(true);
                    try{
                        RunHud candidate=(RunHud)field(h.svc.controller(),"hud");
                        if(candidate!=null&&candidate.gestureView()!=null&&candidate.gestureView().getWidth()>0)
                            ready[0]=candidate;
                    }catch(Exception error){throw new AssertionError(error);}
                });
                return ready[0]!=null;
            },6000,"Overlay created and laid out");
            RunHud hud=ready[0];
            View target=(View)field(hud,"target"),details=(View)field(hud,"detailScroll");
            View footer=(View)field(hud,"footer"),expand=(View)field(hud,"expand");
            h.waitFor(()->h.svc.running&&target.isShown()&&target.getWidth()>0,6000,"Running footer");
            h.screenshot("54_widget_footer.png");
            Rect pinned=assertFullyVisible(target);
            assertFullyVisible(expand);
            assertTrue("Details are scrollable on the test displays",details.canScrollVertically(1));
            Rect scroll=assertFullyVisible(details);
            h.drag(scroll.centerX(),scroll.bottom-10,scroll.centerX(),scroll.top+10);
            h.in.waitForIdleSync();
            assertEquals(pinned,assertFullyVisible(target));
            assertTrue(details.getScrollY()>0);
            h.tap(pinned.centerX(),pinned.centerY());
            h.waitFor(()->h.svc.paused,4000,"Editor pauses the active macro");
            h.click("취소");
            h.waitFor(()->!h.svc.paused&&h.svc.running,4000,"Cancel resumes the running macro");
            Rect expandBounds=assertFullyVisible(expand);
            h.tap(expandBounds.centerX(),expandBounds.centerY());
            h.waitFor(()->!footer.isShown(),3000,"Collapse hides the footer");
            expandBounds=assertFullyVisible(expand);
            h.tap(expandBounds.centerX(),expandBounds.centerY());
            h.waitFor(footer::isShown,3000,"Expand restores the footer");
            assertFullyVisible(target);
            h.main(h.svc::stop);
            h.waitFor(()->!h.svc.running,3000,"Stop");
            h.screenshot("54_widget_idle.png");
            Rect stopped=assertFullyVisible(target);
            h.tap(stopped.centerX(),stopped.centerY());
            h.waitFor(()->h.find("적용")!=null,3000,"Editor opens from the idle widget");
            var input=h.find("테스트 검색어");
            assertNotNull(input);
            android.os.Bundle change=new android.os.Bundle();
            change.putCharSequence(android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,"변경 검사");
            assertTrue(input.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_TEXT,change));
            input.recycle();
            h.click("적용");
            h.waitFor(()->"변경 검사".equals(WatchStore.load(h.a).rule.text),5000,"The replacement is saved");
            h.waitFor(()->((TextView)target).getText().toString().contains("변경 검사"),3000,"Footer text refreshed");
        }finally{
            h.end();
            h.main(()->{
                h.svc.controller().close();
                Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("watch_config")
                    .remove("word").remove("target_words").remove("hud_x").remove("hud_y").commit();
            });
        }
    }

    private Rect assertFullyVisible(View view){
        Rect[] result=new Rect[1];
        h.main(()->{
            Rect actual=h.bounds(view),visible=new Rect();
            assertTrue("View has a visible area",view.getGlobalVisibleRect(visible));
            assertEquals("Visible width",actual.width(),visible.width());
            assertEquals("Visible height",actual.height(),visible.height());
            WindowManager wm=h.svc.getSystemService(WindowManager.class);
            Insets bars=wm.getMaximumWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
            int[] screen=h.svc.size();
            Rect safe=new Rect(bars.left,bars.top,screen[0]-bars.right,screen[1]-bars.bottom);
            assertTrue(actual+" in "+safe,safe.contains(actual));
            result[0]=actual;
        });
        return result[0];
    }

    private static Object field(Object owner,String name) throws Exception {
        Field field=owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
}
