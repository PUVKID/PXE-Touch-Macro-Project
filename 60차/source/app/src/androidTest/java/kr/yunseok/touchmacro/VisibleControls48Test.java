package kr.yunseok.touchmacro;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class VisibleControls48Test {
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
                Ui.prefs(h.a).edit().remove("hud_details_expanded").commit();
            });
            Macro macro=new Macro();macro.name="48차 화면 제어 실측";
            Step wait=new Step("WAIT");wait.duration=60000;wait.after=0;macro.steps.add(wait);
            WatchConfig watch=new WatchConfig();
            watch.rule.text="연결 검사";watch.rule.source="OCR";watch.rule.immediate=true;
            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;
            watch.startMs=0;watch.entryMs=300;watch.repetitions=3;watch.intervalSeconds=60;
            h.main(()->{Store.put(h.a,macro);WatchStore.save(h.a,watch);});
            h.svc.showControls();
            // The fixture stays in the PXE Activity; mirror its out-of-app visibility transition.
            h.main(()->h.svc.controller().setVisible(true));
            Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);
            RunHud[] ready=new RunHud[1];
            h.waitFor(()->{
                h.main(()->{
                    try{
                        RunHud hud=(RunHud)field.get(h.svc.controller());
                        if(hud!=null&&hud.gestureView()!=null&&hud.gestureView().getWidth()>0)ready[0]=hud;
                    }catch(IllegalAccessException e){throw new AssertionError(e);}
                });
                return ready[0]!=null;
            },4000,"재생하기 전에도 조작부 표시");
            RunHud hud=ready[0];
            View play=fieldView(hud,"play"),pause=fieldView(hud,"pause"),stop=fieldView(hud,"stop");
            View expand=fieldView(hud,"expand"),details=fieldView(hud,"detailScroll");
            assertHeader(play,pause,stop,expand);
            assertEquals(View.GONE,details.getVisibility());
            tap(play);
            h.waitFor(()->captures.get()>=2,12000,"재생 버튼으로 시작하고 글자가 없는 동안 반복 캡처");
            View view=hud.gestureView();
            Field panelField=FloatingController.class.getDeclaredField("panel");panelField.setAccessible(true);
            View logo=(View)panelField.get(h.svc.controller());
            View indicator=fieldView(hud,"indicator");
            Rect[] before=new Rect[1];
            AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
            h.main(()->{
                assertEquals("0/3",h.svc.compactCounter());
                assertTrue(h.svc.controller().detectionEdgeBadge());
                assertEquals(2,h.svc.controller().captureMask().areas.size());
                assertEquals(View.VISIBLE,view.getVisibility());
                assertTrue(logo.isShown());
                assertTrue(indicator.isShown());
                assertEquals("◉",((android.widget.TextView)indicator).getText().toString());
                before[0]=h.bounds(view);
                assertTrue(before[0].width()>0);
                float alpha=view.getAlpha();
                Choreographer.getInstance().postFrameCallback(new Choreographer.FrameCallback(){
                    public void doFrame(long timestamp){
                        if(!trace.get())return;
                        frames.incrementAndGet();
                        if(!logo.isShown()||!indicator.isShown()||view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||view.getAlpha()!=alpha
                            ||view.getTransitionAlpha()!=1f||!before[0].equals(h.bounds(view)))changes.incrementAndGet();
                        Choreographer.getInstance().postFrameCallback(this);
                    }
                });
            });
            assertHeader(play,pause,stop,expand);
            h.screenshot("48_full_screen_scan.png");
            SystemClock.sleep(2200);
            trace.set(false);
            assertTrue(frames.get()>=60);
            assertEquals("탐지 중 표시·좌표·불투명도 변동",0,changes.get());
            assertEquals(0,taps.get());
            tap(expand);
            h.waitFor(()->details.isShown(),2000,"화살표를 눌러 상세 펼치기");
            int priorCaptures=captures.get();
            h.waitFor(()->captures.get()>priorCaptures,6000,"펼친 상태에서도 OCR 진행");
            assertHeader(play,pause,stop,expand);
            h.screenshot("48_expanded_details.png");
            tap(expand);
            h.waitFor(()->!details.isShown(),2000,"화살표를 눌러 상세 접기");
            tap(pause);h.waitFor(()->h.svc.paused&&play.isEnabled(),2500,"일시정지");
            assertHeader(play,pause,stop,expand);
            tap(play);h.waitFor(()->!h.svc.paused&&pause.isEnabled(),2500,"재생으로 재개");
            h.main(()->h.entry.setText("연결 검사"));
            h.waitFor(()->taps.get()==1,10000,"글자가 나타나면 조작부를 유지하며 터치");
            tap(stop);h.waitFor(()->!h.svc.running&&play.isEnabled(),2500,"정지");
            assertSame(view,hud.gestureView());
            assertHeader(play,pause,stop,expand);
            android.util.Log.i("PXE_CONTROLS48_QA","frames="+frames.get()+" changes="+changes.get()+" captures="+captures.get()+" taps="+taps.get());
        } finally {
            trace.set(false);h.end();source.set(h.svc,original);
            h.main(()->Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("watch_config").commit());
        }
    }

    private View fieldView(RunHud hud,String name) throws Exception {
        Field field=RunHud.class.getDeclaredField(name);field.setAccessible(true);
        return (View)field.get(hud);
    }
    private void assertHeader(View... views){
        h.in.waitForIdleSync();
        h.main(()->{
            int width=views[0].getWidth();
            assertTrue(width>0);
            for(View view:views){
                assertTrue(view.getContentDescription()+" · "+h.svc.logText(),view.isShown());
                assertTrue(Math.abs(width-view.getWidth())<=1);
            }
        });
    }
    private void tap(View view){
        Rect[] bounds=new Rect[1];h.main(()->bounds[0]=h.bounds(view));
        int[] screen=h.svc.size();
        assertTrue(view.getContentDescription()+" "+bounds[0]+" / "+screen[0]+"×"+screen[1],
            bounds[0].width()>0&&bounds[0].centerX()>=0&&bounds[0].centerX()<screen[0]
            &&bounds[0].centerY()>=0&&bounds[0].centerY()<screen[1]);
        h.tap(bounds[0].centerX(),bounds[0].centerY());
    }

}
