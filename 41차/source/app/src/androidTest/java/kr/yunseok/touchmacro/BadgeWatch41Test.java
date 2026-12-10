package kr.yunseok.touchmacro;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class BadgeWatch41Test {
    private final GuidedFlowTest h=new GuidedFlowTest();

    @Test public void fullScreenWatchKeepsVisibleControlsDuringRealCaptures() throws Exception {
        h.boot();h.fixture();
        AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();
        Field source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);
        MacroService.ScreenshotSource original=(MacroService.ScreenshotSource)source.get(h.svc);
        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{
            captures.incrementAndGet();original.take(executor,callback);
        });
        AtomicBoolean trace=new AtomicBoolean(true);
        try {
            h.main(()->{
                h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());
                h.svc.controller().close();
                Ui.prefs(h.a).edit().putBoolean("hud_expanded",true).commit();
            });
            Macro macro=new Macro();macro.name="41차 화면 배지 실측";
            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
            WatchConfig watch=new WatchConfig();
            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
            h.waitFor(()->captures.get()>=2,12000,"아직 글자가 없는 상태로 반복 캡처");
            Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);
            RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);
            View view=hud.gestureView();
            Rect[] before=new Rect[1];
            AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
            h.main(()->{
                assertEquals("0/3",h.svc.compactCounter());
                assertTrue(h.svc.controller().detectionEdgeBadge());
                assertEquals(View.VISIBLE,view.getVisibility());
                before[0]=h.bounds(view);
                assertTrue(before[0].width()>0);
                float alpha=view.getAlpha();
                Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback(){
                    public void doFrame(long timestamp){
                        if(!trace.get())return;
                        frames.incrementAndGet();
                        if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||view.getAlpha()!=alpha
                            ||view.getTransitionAlpha()!=1f||!before[0].equals(h.bounds(view)))changes.incrementAndGet();
                        Choreographer.getInstance().postFrameCallback(this);
                    }
                });
            });
            h.screenshot("41_full_screen_scan.png");
            SystemClock.sleep(2200);
            trace.set(false);
            assertTrue(frames.get()>=60);
            assertEquals("탐지 중 표시·좌표·불투명도 변동",0,changes.get());
            assertEquals(0,taps.get());
            h.main(()->h.entry.setText("연결 검사"));
            h.waitFor(()->taps.get()==1,10000,"글자가 나타나면 배지를 유지하면서 실제 터치");
            Field action=RunHud.class.getDeclaredField("compactAction");action.setAccessible(true);
            View button=(View)action.get(hud);Rect[] target=new Rect[1];h.main(()->target[0]=h.bounds(button));
            int x=target[0].centerX(),y=target[0].centerY();
            h.tap(x,y);h.waitFor(()->h.svc.paused,2000,"배지 일시정지");
            h.tap(x,y);h.waitFor(()->!h.svc.paused,2000,"배지 계속");
            long down=SystemClock.uptimeMillis();
            h.touch(x,y,MotionEvent.ACTION_DOWN,down);SystemClock.sleep(ViewConfiguration.getLongPressTimeout()+200L);
            h.touch(x,y,MotionEvent.ACTION_UP,down);h.waitFor(()->!h.svc.running,2000,"배지 길게 눌러 정지");
            android.util.Log.i("PXE_EDGE41_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
        } finally {
            trace.set(false);h.end();source.set(h.svc,original);
            h.main(()->Ui.prefs(h.a).edit().remove("hud_expanded").commit());
        }
    }
}
