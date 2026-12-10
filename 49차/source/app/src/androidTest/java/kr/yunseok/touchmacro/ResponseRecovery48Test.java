package kr.yunseok.touchmacro;

import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ResponseRecovery48Test {
    private final GuidedFlowTest h=new GuidedFlowTest();
    private final AtomicInteger taps=new AtomicInteger();
    @Before public void boot() throws Exception {
        h.boot();h.fixture();
        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
    }
    @After public void finish(){h.end();}
    private void start(Step step){
        Macro macro=new Macro();macro.startDelay=0;macro.steps.add(step);
        h.main(()->h.svc.start(macro));
    }
    private Step selectedTarget(String source){
        Step step=new Step("TEXT_TAP");step.text="안내 대상";step.source=source;step.immediate=true;
        step.timeout=1200;step.after=0;
        step.left=20;step.right=80;step.top=25;step.bottom=43;
        return step;
    }

    @Test public void windowQueryDelayDoesNotEndFiniteTextAction() throws Exception {
        Field field=MacroService.class.getDeclaredField("windowSource");field.setAccessible(true);
        MacroService.WindowSource original=(MacroService.WindowSource)field.get(h.svc);
        CountDownLatch release=new CountDownLatch(1);
        AtomicInteger calls=new AtomicInteger();
        field.set(h.svc,(MacroService.WindowSource)()->{
            if(Looper.myLooper()!=Looper.getMainLooper()&&calls.incrementAndGet()==1){
                try{release.await();}catch(InterruptedException e){Thread.currentThread().interrupt();return java.util.Collections.emptyList();}
            }
            return original.read();
        });
        try{
            start(selectedTarget("ACCESS"));
            h.waitFor(()->calls.get()==1,4000,"대상 창 조회 대기");
            SystemClock.sleep(2400);
            assertTrue(h.svc.running);assertEquals(0,taps.get());assertEquals(1,calls.get());
            release.countDown();
            h.waitFor(()->taps.get()==1&&!h.svc.running,8000,"대상 창 응답 뒤 실제 터치");
            assertEquals(1,taps.get());
        }finally{release.countDown();field.set(h.svc,original);}
    }

    @Test public void delayedScreenshotRecoversWithoutRepeatingTap() throws Exception {
        Field field=MacroService.class.getDeclaredField("screenshotSource");field.setAccessible(true);
        MacroService.ScreenshotSource original=(MacroService.ScreenshotSource)field.get(h.svc);
        AtomicInteger captures=new AtomicInteger();
        AtomicReference<TakeScreenshotCallback> delayed=new AtomicReference<>();
        AtomicReference<Executor> executor=new AtomicReference<>();
        field.set(h.svc,(MacroService.ScreenshotSource)(thread,callback)->{
            if(captures.incrementAndGet()==1){delayed.set(callback);executor.set(thread);}
            else original.take(thread,callback);
        });
        try{
            start(selectedTarget("OCR"));
            h.waitFor(()->delayed.get()!=null,5000,"첫 캡처 보류");
            SystemClock.sleep(2700);
            assertTrue(h.svc.running);assertEquals(0,taps.get());
            h.waitFor(()->taps.get()==1&&!h.svc.running,19000,"새 캡처 복구 후 한 번 터치");
            assertTrue(captures.get()>=2);
            h.main(()->original.take(executor.get(),delayed.get()));
            SystemClock.sleep(650);
            assertEquals(1,taps.get());
        }finally{field.set(h.svc,original);}
    }

    @Test public void fullScreenScrollRetryStillWorksWithVisibleControls() throws Exception {
        long[] down={0},elapsed={0};float[] first={0},travel={0};
        h.main(()->((View)h.entry.getParent()).setOnTouchListener((v,event)->{
            if(event.getActionMasked()==MotionEvent.ACTION_DOWN){down[0]=event.getEventTime();first[0]=event.getRawY();}
            if(event.getActionMasked()==MotionEvent.ACTION_UP){elapsed[0]=event.getEventTime()-down[0];travel[0]=first[0]-event.getRawY();v.performClick();}
            return true;
        }));
        Step step=new Step("TEXT_TAP");step.text="ZXQ화면에없는검사";step.source="OCR";step.timeout=450;
        step.failure="SCROLL_RETRY";step.retries=1;step.retryDelay=300;
        start(step);
        h.waitFor(()->elapsed[0]>0&&!h.svc.running,15000,"기존 전체 화면 스크롤");
        assertTrue(elapsed[0]>=700&&elapsed[0]<3000);
        assertEquals(h.svc.size()[1]*.225,travel[0],30);
        assertEquals(0,taps.get());
    }
}
