package kr.yunseok.touchmacro;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class InterruptRecovery37Test {
    private final GuidedFlowTest h=new GuidedFlowTest();
    private final AtomicInteger taps=new AtomicInteger();
    private TextView coveringWindow;
    private WindowManager wm;
    private Field gestureField;
    private MacroService.GestureSource original;

    @Before public void boot() throws Exception {
        h.boot();h.fixture();
        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
    }

    @After public void close() throws Exception {
        h.end();
        h.main(this::uncover);
        if(gestureField!=null)gestureField.set(h.svc,original);
    }

    private void cover() {
        Rect target=h.bounds(h.entry);
        wm=(WindowManager)h.svc.getSystemService(Context.WINDOW_SERVICE);
        coveringWindow=new TextView(h.svc);
        coveringWindow.setBackgroundColor(Color.WHITE);
        WindowManager.LayoutParams params=new WindowManager.LayoutParams(
            target.width(),target.height(),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                |WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.OPAQUE);
        params.gravity=Gravity.TOP|Gravity.LEFT;params.x=target.left;params.y=target.top;
        wm.addView(coveringWindow,params);
    }

    private void uncover(){
        if(coveringWindow!=null){wm.removeViewImmediate(coveringWindow);coveringWindow=null;}
    }

    private Step tap(){
        Step step=new Step("TAP");Rect[] bounds=new Rect[1];
        h.main(()->bounds[0]=h.bounds(h.entry));
        int[] size=h.svc.size();
        step.x=bounds[0].exactCenterX()*100.0/size[0];step.y=bounds[0].exactCenterY()*100.0/size[1];
        step.after=0;
        return step;
    }

    private Macro textMacro(boolean adaptive,String word){
        Macro macro=new Macro();macro.startDelay=0;macro.adaptiveWait=adaptive;
        Step step=new Step("TEXT_TAP");step.text=word;step.source="OCR";step.timeout=700;
        step.waitForever=false;step.immediate=true;step.after=0;
        macro.steps.add(step);return macro;
    }

    private void checkCoverRecovery(boolean adaptive) throws Exception {
        Macro macro=textMacro(adaptive,"안내 대상");
        h.main(this::cover);h.in.waitForIdleSync();
        h.main(()->h.svc.start(macro));
        h.waitFor(()->h.svc.progressText().contains("화면 가림 해소 대기"),9000,"가림을 부재로 취급하지 않음");
        SystemClock.sleep(1200);
        assertTrue(h.svc.logText(),h.svc.running);
        assertEquals(0,taps.get());
        h.main(this::uncover);
        h.waitFor(()->!h.svc.running,10000,"가림 해소 뒤 새 화면에서 실행");
        assertEquals(h.svc.logText(),1,taps.get());
    }

    @Test public void finiteLegacyStepWaitsBeyondTimeoutWhileCovered() throws Exception {
        checkCoverRecovery(false);
    }

    @Test public void finiteAdaptiveStepWaitsBeyondTimeoutWhileCovered() throws Exception {
        checkCoverRecovery(true);
    }

    @Test public void visibleMissingTextStillObeysConfiguredLimit() throws Exception {
        Macro macro=textMacro(false,"없는검증문자열");
        // Constrain this fixture to unobscured pixels. Full-screen OCR includes the stationary HUD.
        Step step=macro.steps.get(0);
        step.left=20;step.top=25;step.right=80;step.bottom=42;
        h.main(()->h.svc.start(macro));
        h.waitFor(()->!h.svc.running,9000,"실제 부재는 원래 대기 제한 적용");
        assertEquals(0,taps.get());
        assertTrue(h.svc.logText(),h.svc.logText().contains("글자를 찾지 못했습니다"));
    }

    @Test public void cancelledGestureSkipsOnlyThatActionAndNextTapStillWorks() throws Exception {
        gestureField=MacroService.class.getDeclaredField("gestureSource");gestureField.setAccessible(true);
        original=(MacroService.GestureSource)gestureField.get(h.svc);
        AtomicInteger dispatched=new AtomicInteger();
        h.main(()->{
            try{gestureField.set(h.svc,(MacroService.GestureSource)(gesture,callback,handler)->{
                if(dispatched.incrementAndGet()==1){handler.post(()->callback.onCancelled(gesture));return true;}
                return original.send(gesture,callback,handler);
            });}catch(IllegalAccessException e){throw new AssertionError(e);}
        });
        Macro macro=new Macro();macro.startDelay=0;macro.steps.add(tap());macro.steps.add(tap());
        h.main(()->h.svc.start(macro));
        h.waitFor(()->!h.svc.running,8000,"취소 이후 다음 실제 동작까지 완료");
        assertEquals(2,dispatched.get());
        assertEquals(1,taps.get());
        assertTrue(h.svc.logText(),h.svc.logText().contains("입력 겹침으로 건너뜀"));
        assertTrue(h.svc.logText(),h.svc.logText().contains("2번 좌표 터치 완료"));
    }

    @Test public void realManualTapDuringMacroWaitDoesNotStopIt() throws Exception {
        Macro macro=new Macro();macro.startDelay=0;
        Step wait=new Step("WAIT");wait.duration=2200;wait.after=0;
        macro.steps.add(wait);macro.steps.add(tap());
        Rect[] bounds={null};
        h.main(()->{bounds[0]=h.bounds(h.entry);h.svc.start(macro);});
        h.waitFor(()->h.svc.logText().contains("1/2 대기"),2500,"대기 실행 확인");
        h.tap(bounds[0].exactCenterX(),bounds[0].exactCenterY());
        assertEquals("실제 수동 터치",1,taps.get());
        assertTrue(h.svc.running);
        h.waitFor(()->!h.svc.running,7000,"수동 터치 뒤 자동 터치");
        assertEquals("수동 1회와 자동 1회",2,taps.get());
    }

    @Test public void systemFeedbackInterruptDoesNotStopMacro() throws Exception {
        Macro macro=new Macro();macro.startDelay=0;Step wait=new Step("WAIT");wait.duration=1200;wait.after=0;
        macro.steps.add(wait);macro.steps.add(tap());
        h.main(()->h.svc.start(macro));
        h.main(()->h.svc.onInterrupt());
        assertTrue(h.svc.running);
        h.waitFor(()->!h.svc.running,8000,"피드백 중단 뒤 매크로 완료");
        assertEquals(1,taps.get());
    }
}
