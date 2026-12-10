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
        h.screenshot("36_widget_running.png");
        h.main(() -> h.svc.togglePause());
        h.waitFor(() -> "Ⅱ".contentEquals(indicator.getText()), 2500, "일시정지 표시");
        h.main(() -> h.svc.stop());
        h.waitFor(() -> "■".contentEquals(indicator.getText()), 2500, "정지 표시");
    }

    @Test public void realOcrTapsTextOriginallyCoveredByExpandedHud() throws Exception {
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
        h.waitFor(() -> !h.svc.running, 15000, "위젯에 가린 글자 실제 OCR·터치 완료");
        assertEquals(1,taps.get());
        h.waitFor(() -> hud.gestureView().getTransitionAlpha()==1f,2000,"캡처 뒤 위젯 복원");
    }

    @Test public void exposureRestoresAutomaticallyIfCaptureDoesNotReturn() throws Exception {
        h.main(() -> {
            assertTrue(h.svc.controller().exposeCaptureScopes(new Step[]{new Step()}));
            assertEquals(0f,hud.gestureView().getTransitionAlpha(),0f);
        });
        h.waitFor(() -> hud.gestureView().getTransitionAlpha()==1f,2000,"응답 없는 캡처 뒤 위젯 복원");
    }
}
