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
            Ui.prefs(h.a).edit().putBoolean("hud_details_expanded", true)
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
        h.main(() -> Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("hud_x").remove("hud_y").commit());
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

    @Test public void narrowProtectedAreaRelocatesHudOnceThenTapsRealText() throws Exception {
        AtomicInteger taps=new AtomicInteger();
        Button[] button=new Button[1];
        Rect[] originallyCovered=new Rect[1];
        h.main(()->{
            h.svc.stop();
            FrameLayout fixture=new FrameLayout(h.a);fixture.setBackgroundColor(0xfffafafa);
            h.a.setContentView(fixture);
            Rect overlay=h.bounds(hud.gestureView());
            int[] origin=new int[2];fixture.getLocationOnScreen(origin);
            FrameLayout.LayoutParams layout=new FrameLayout.LayoutParams(
                Math.round(h.screenX(300)),Math.round(h.screenY(110)));
            layout.leftMargin=overlay.left+Math.round(h.screenX(45))-origin[0];
            layout.topMargin=overlay.top+Math.round(h.screenY(115))-origin[1];
            button[0]=new Button(h.a);button[0].setText("연결 검사");button[0].setTextSize(22);
            button[0].setOnClickListener(v->taps.incrementAndGet());fixture.addView(button[0],layout);
        });
        h.in.waitForIdleSync();
        h.main(()->{
            originallyCovered[0]=h.bounds(button[0]);
            assertTrue(h.bounds(hud.gestureView()).contains(originallyCovered[0].centerX(),originallyCovered[0].centerY()));
        });
        Macro macro=new Macro();macro.startDelay=0;
        Step text=new Step("TEXT_TAP");text.source="OCR";text.text="연결 검사";text.waitForever=true;text.immediate=true;text.after=0;
        int[] size=h.svc.size();Rect desired=originallyCovered[0];
        text.left=desired.left*100.0/size[0];text.right=desired.right*100.0/size[0];
        text.top=desired.top*100.0/size[1];text.bottom=desired.bottom*100.0/size[1];
        macro.steps.add(text);
        Step wait=new Step("WAIT");wait.duration=4000;macro.steps.add(wait);
        h.main(()->h.svc.start(macro));
        h.waitFor(()->taps.get()==1,15000,"가리지 않는 위치 배치 후 실제 OCR");
        Rect[] placed=new Rect[1];
        h.main(()->{
            assertFalse(h.svc.controller().detectionEdgeBadge());
            placed[0]=h.bounds(hud.gestureView());
            assertFalse(Rect.intersects(desired,placed[0]));
            assertFalse(h.svc.controller().captureMask().intersects(desired));
        });
        SystemClock.sleep(400);
        h.main(()->assertEquals(placed[0],h.bounds(hud.gestureView())));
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
