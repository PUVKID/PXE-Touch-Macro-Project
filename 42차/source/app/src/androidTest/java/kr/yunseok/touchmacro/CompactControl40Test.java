package kr.yunseok.touchmacro;

import android.graphics.Rect;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class CompactControl40Test {
    private final GuidedFlowTest h=new GuidedFlowTest();

    @Before public void boot() throws Exception {
        h.boot();h.fixture();
        h.main(()->{
            h.svc.controller().close();
            Ui.prefs(h.a).edit().remove("hud_details_expanded").commit();
        });
    }

    @After public void close(){
        h.end();
        h.main(()->Ui.prefs(h.a).edit().remove("hud_details_expanded").commit());
    }

    private View fieldView(RunHud hud,String name) throws Exception {
        Field f=RunHud.class.getDeclaredField(name);f.setAccessible(true);
        return (View)f.get(hud);
    }

    private RunHud startInNarrowSpace(boolean fullScreen) throws Exception {
        AtomicInteger taps=new AtomicInteger();
        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
        Macro macro=new Macro();macro.startDelay=0;macro.rounds=3;
        Step text=new Step("TEXT_TAP");text.text="안내 대상";text.source="OCR";
        if(!fullScreen){text.left=20;text.right=80;text.top=25;text.bottom=43;}
        text.immediate=true;text.waitForever=true;text.after=0;
        macro.steps.add(text);
        Step wait=new Step("WAIT");wait.duration=60000;macro.steps.add(wait);
        h.main(()->h.svc.start(macro));
        h.waitFor(()->taps.get()==1,12000,"영역 클릭 후 작은 표시 확인");
        Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);
        RunHud hud=(RunHud)f.get(h.svc.controller());
        h.main(()->{
            assertEquals(fullScreen,h.svc.controller().detectionEdgeBadge());
            assertEquals(View.VISIBLE,hud.gestureView().getVisibility());
            int[] s=h.svc.size();
            assertEquals(fullScreen,h.svc.controller().captureMask().intersects(OcrInput.region(text,s[0],s[1])));
        });
        assertEquals(1,taps.get());
        return hud;
    }

    private Rect bounds(View view){
        Rect[] r=new Rect[1];h.main(()->r[0]=h.bounds(view));return r[0];
    }

    private void exerciseControls(boolean fullScreen) throws Exception {
        RunHud hud=startInNarrowSpace(fullScreen);
        Rect pause=bounds(fieldView(hud,"pause")),play=bounds(fieldView(hud,"play")),stop=bounds(fieldView(hud,"stop"));
        h.tap(pause.centerX(),pause.centerY());
        h.waitFor(()->h.svc.paused&&fieldEnabled(hud,"play"),2500,"일시정지");
        h.tap(play.centerX(),play.centerY());
        h.waitFor(()->!h.svc.paused,2500,"계속");
        h.tap(stop.centerX(),stop.centerY());
        h.waitFor(()->!h.svc.running,2500,"정지");
    }
    private boolean fieldEnabled(RunHud hud,String name){
        try{return fieldView(hud,name).isEnabled();}
        catch(Exception e){throw new AssertionError(e);}
    }
    @Test public void controlsStayVisibleOutsideSelectedRegion() throws Exception {exerciseControls(false);}
    @Test public void controlsStayVisibleInFullScreen() throws Exception {exerciseControls(true);}
}
