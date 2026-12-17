package kr.yunseok.touchmacro;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class Widget36Test {
    private final GuidedFlowTest h = new GuidedFlowTest();
    private RunHud hud;

    @Before public void boot() throws Exception {
        h.boot();
        h.fixture();
        h.main(() -> {
            h.svc.controller().close();
            Ui.prefs(h.a).edit().putBoolean("hud_expanded", true)
                .putInt("hud_x", Math.round(h.screenX(170))).putInt("hud_y", Math.round(h.screenY(900))).commit();
            Macro macro = new Macro();
            macro.rounds = 3;
            macro.startDelay = 30000;
            macro.steps.add(new Step("WAIT"));
            h.svc.start(macro);
        });
        Field field = FloatingController.class.getDeclaredField("hud");
        field.setAccessible(true);
        h.waitFor(() -> {
            try { hud = (RunHud) field.get(h.svc.controller()); return hud != null; }
            catch (IllegalAccessException e) { throw new AssertionError(e); }
        }, 4000, "반복 위젯 생성");
        h.waitFor(() -> hud.gestureView().getWidth() > 0, 3000, "위젯 배치");
    }

    @After public void close() {
        h.end();
        h.main(() -> Ui.prefs(h.a).edit().remove("hud_expanded").remove("hud_x").remove("hud_y").commit());
    }

    @Test public void statusSymbolUpdatesBesideLiveCounter() throws Exception {
        Field f = RunHud.class.getDeclaredField("indicator"); f.setAccessible(true);
        TextView indicator = (TextView) f.get(hud);
        assertEquals("0/3", h.svc.compactCounter());
        h.waitFor(() -> "▶".contentEquals(indicator.getText()), 2500, "실행 표시");
        h.screenshot("38_widget_running.png");
        h.main(() -> h.svc.togglePause());
        h.waitFor(() -> "Ⅱ".contentEquals(indicator.getText()), 2500, "일시정지 표시");
        h.main(() -> h.svc.stop());
        h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
    }

    @Test public void coveredOcrWaitsWithVisibleHudThenUsesFreshFrameAfterDrag() throws Exception {
        AtomicInteger taps = new AtomicInteger();
        Button[] button = new Button[1];
        h.main(() -> {
            h.svc.stop();
            FrameLayout fixture = new FrameLayout(h.a); fixture.setBackgroundColor(0xfffafafa);
            h.a.setContentView(fixture);
            Rect overlay = h.bounds(hud.gestureView());
            int[] origin = new int[2]; fixture.getLocationOnScreen(origin);
            FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(
                Math.round(h.screenX(300)), Math.round(h.screenY(110)));
            layout.leftMargin = overlay.left + Math.round(h.screenX(45))-origin[0];
            layout.topMargin = overlay.top + Math.round(h.screenY(115))-origin[1];
            button[0] = new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
            button[0].setOnClickListener(v -> taps.incrementAndGet());fixture.addView(button[0],layout);
        });
        h.in.waitForIdleSync();
        h.main(() -> {
            Rect overlay=h.bounds(hud.gestureView()), target=h.bounds(button[0]);
            assertTrue(overlay+" physically covers "+target,overlay.contains(target.centerX(),target.centerY()));
        });
        Macro macro = new Macro();macro.startDelay=0;
        Step text = new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";
        text.waitForever=true;text.immediate=true;text.after=0;macro.steps.add(text);
        h.main(() -> h.svc.start(macro));
        h.waitFor(() -> h.svc.progressText().contains("가림 해소 대기"),12000,"실제 OCR 뒤 가림 대기");
        Rect[] start=new Rect[1];
        h.main(()->start[0]=h.bounds(hud.gestureView()));
        float alpha=hud.gestureView().getAlpha();
        AtomicInteger frames=new AtomicInteger(),changes=new AtomicInteger();
        java.util.concurrent.atomic.AtomicBoolean active=new java.util.concurrent.atomic.AtomicBoolean(true);
        h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){
            public void doFrame(long timestamp){
                if(!active.get())return;
                View v=hud.gestureView();
                frames.incrementAndGet();
                if(v.getVisibility()!=View.VISIBLE||v.getTransitionAlpha()!=1f||v.getAlpha()!=alpha||!start[0].equals(h.bounds(v)))changes.incrementAndGet();
                android.view.Choreographer.getInstance().postFrameCallback(this);
            }
        }));
        SystemClock.sleep(2000);
        active.set(false);
        assertTrue(frames.get()>=30);
        assertEquals("캡처 동안 가시성·불투명도·좌표 유지",0,changes.get());
        assertEquals(0,taps.get());
        assertTrue(h.svc.running);
        Rect b=start[0];
        h.drag(b.centerX(),b.top+Ui.dp(h.a,18),b.centerX(),b.top+Math.round(h.screenY(610)));
        h.waitFor(() -> !h.svc.running,15000,"위젯 이동 후 실제 글자 터치");
        assertEquals(h.svc.logText(),1,taps.get());
        android.util.Log.i("PXE_HUD38_QA","frames="+frames.get()+" changes="+changes.get()+" taps="+taps.get());
    }

    @Test public void detailRowsKeepColumnAndHeightWithLongMessage() throws Exception {
        TextView[] values=new TextView[6];
        String[] fields={"phase","reader","previous","next","cycle","total"};
        for(int i=0;i<fields.length;i++){
            Field f=RunHud.class.getDeclaredField(fields[i]);f.setAccessible(true);values[i]=(TextView)f.get(hud);
        }
        Rect[] before=new Rect[6];
        h.main(()->{
            h.svc.stop();h.svc.log("짧은 상태");
            hud.update(true);
        });
        h.in.waitForIdleSync();
        h.main(()->{
            for(int i=0;i<values.length;i++){
                before[i]=h.bounds(values[i]);
                assertEquals("고정 값 시작 위치",before[0].left,before[i].left);
                assertTrue(before[i].width()>0);
            }
            h.svc.log("중단 · 화면 처리 취소 원인과 다음 조치에 대한 매우 긴 검사 문구가 한 줄에 표시됩니다.");
            hud.update(true);
        });
        h.in.waitForIdleSync();
        h.main(()->{
            for(int i=0;i<values.length;i++){
                assertEquals("값 영역 높이와 위치",before[i],h.bounds(values[i]));
                assertEquals(1,values[i].getLineCount());
            }
            assertTrue(values[0].getLayout().getEllipsisCount(0)>0);
        });
        h.screenshot("38_widget_long_text.png");
    }
}
