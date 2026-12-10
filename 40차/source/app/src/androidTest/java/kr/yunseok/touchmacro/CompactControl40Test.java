package kr.yunseok.touchmacro;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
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
            Ui.prefs(h.a).edit().putBoolean("hud_expanded",true).commit();
        });
    }

    @After public void close(){
        h.end();
        h.main(()->Ui.prefs(h.a).edit().remove("hud_expanded").commit());
    }

    private View fieldView(RunHud hud,String name) throws Exception {
        Field f=RunHud.class.getDeclaredField(name);f.setAccessible(true);
        return (View)f.get(hud);
    }

    private RunHud startInNarrowSpace(double right,int style) throws Exception {
        AtomicInteger taps=new AtomicInteger();
        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
        Macro macro=new Macro();macro.startDelay=0;macro.rounds=3;
        Step text=new Step("TEXT_TAP");text.text="안내 대상";text.source="OCR";
        text.right=right;text.immediate=true;text.waitForever=true;text.after=0;
        macro.steps.add(text);
        Step wait=new Step("WAIT");wait.duration=60000;macro.steps.add(wait);
        h.main(()->h.svc.start(macro));
        h.waitFor(()->taps.get()==1,12000,"영역 클릭 후 작은 표시 확인");
        Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);
        RunHud hud=(RunHud)f.get(h.svc.controller());
        h.main(()->{
            assertFalse("화면 표시가 사라지면 안 됨",h.svc.controller().detectionNotificationOnly());
            assertEquals(style,h.svc.controller().detectionCompactStyle());
            assertEquals(View.VISIBLE,hud.gestureView().getVisibility());
            int[] s=h.svc.size();
            assertFalse("작은 제어창도 OCR 영역에 겹치지 않음",h.svc.controller().captureMask().intersects(OcrInput.region(text,s[0],s[1])));
        });
        assertEquals(1,taps.get());
        return hud;
    }

    private Rect bounds(View view){
        Rect[] r=new Rect[1];h.main(()->r[0]=h.bounds(view));return r[0];
    }

    @Test public void shortStripShowsCountAndSeparatePauseResumeStopActions() throws Exception {
        RunHud hud=startInNarrowSpace(59,1);
        Rect action=bounds(fieldView(hud,"compactAction")),stop=bounds(fieldView(hud,"compactStop"));
        h.screenshot("40_compact_controls.png");
        h.tap(action.centerX(),action.centerY());
        h.waitFor(()->h.svc.paused,2500,"작은 표시 일시정지");
        h.tap(action.centerX(),action.centerY());
        h.waitFor(()->!h.svc.paused,2500,"작은 표시 계속");
        h.tap(stop.centerX(),stop.centerY());
        h.waitFor(()->!h.svc.running,2500,"작은 표시 정지");
    }

    @Test public void tinyStripStillShowsCountAndUsesLongPressForStop() throws Exception {
        RunHud hud=startInNarrowSpace(73,2);
        Rect action=bounds(fieldView(hud,"compactAction"));
        h.screenshot("40_tiny_controls.png");
        h.tap(action.centerX(),action.centerY());
        h.waitFor(()->h.svc.paused,2500,"초소형 표시 일시정지");
        h.tap(action.centerX(),action.centerY());
        h.waitFor(()->!h.svc.paused,2500,"초소형 표시 계속");
        long down=SystemClock.uptimeMillis();
        h.touch(action.centerX(),action.centerY(),MotionEvent.ACTION_DOWN,down);
        SystemClock.sleep(android.view.ViewConfiguration.getLongPressTimeout()+200L);
        h.touch(action.centerX(),action.centerY(),MotionEvent.ACTION_UP,down);
        h.waitFor(()->!h.svc.running,2500,"초소형 표시 길게 눌러 정지");
    }
}
