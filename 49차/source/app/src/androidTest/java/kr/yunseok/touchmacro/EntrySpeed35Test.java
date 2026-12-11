package kr.yunseok.touchmacro;

import android.app.AlertDialog;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class EntrySpeed35Test {
    private final GuidedFlowTest h = new GuidedFlowTest();

    @Before public void boot() throws Exception {
        h.boot();
        h.fixture();
    }

    @After public void close() {
        h.end();
    }

    @Test public void delayedEntryTextStartsFifteenRealOcrTapsWithoutFixedEntryWait() throws Exception {
        runFifteen(false);
    }

    @Test public void expandedWidgetStaysVisibleForFifteenTaps() throws Exception {
        runFifteen(true);
    }

    private void runFifteen(boolean expanded) throws Exception {
        final int configuredEntryMs = 5000;
        final long revealDelayMs = 900;
        int[] size = h.svc.size();
        Rect[] entryBounds = new Rect[1];
        long[] entryAt = new long[1], revealedAt = new long[1], tapTimes = new long[15];
        AtomicInteger entries = new AtomicInteger(), taps = new AtomicInteger(), backs = new AtomicInteger();
        h.main(() -> {
            h.entry.setText("Adobe");
            entryBounds[0] = h.bounds(h.entry);
            LinearLayout body = new LinearLayout(h.a);
            body.setPadding(40, 100, 40, 100);
            Button action = new Button(h.a);
            action.setText("실행 확인");
            action.setVisibility(View.INVISIBLE);
            action.setOnClickListener(v -> {
                int n = taps.get();
                if (n < tapTimes.length) tapTimes[n] = SystemClock.elapsedRealtime();
                taps.incrementAndGet();
            });
            body.addView(action, new LinearLayout.LayoutParams(-1, Ui.dp(h.a, 80)));
            h.detail = new AlertDialog.Builder(h.a).setTitle("검사 작업 화면").setView(body).create();
            h.detail.setOnDismissListener(d -> backs.incrementAndGet());
            h.entry.setOnClickListener(v -> {
                entryAt[0] = SystemClock.elapsedRealtime();
                entries.incrementAndGet();
                h.detail.show();
                action.postDelayed(() -> {
                    revealedAt[0] = SystemClock.elapsedRealtime();
                    action.setVisibility(View.VISIBLE);
                }, revealDelayMs);
            });
        });

        Macro macro = new Macro();
        macro.name = "35차 15회 속도 측정";
        Step step = new Step("TEXT_TAP");
        step.text = "실행 확인";
        step.source = "OCR";
        step.waitForever = true;
        step.after = 0;
        macro.steps.add(step);
        WatchConfig watch = new WatchConfig();
        watch.rule.text = "Adobe";
        watch.rule.source = "OCR";
        watch.rule.immediate = true;
        Rect area = entryBounds[0];
        watch.rule.left = (area.left - 2) * 100.0 / size[0];
        watch.rule.top = (area.top - 2) * 100.0 / size[1];
        watch.rule.right = (area.right + 2) * 100.0 / size[0];
        watch.rule.bottom = (area.bottom + 2) * 100.0 / size[1];
        watch.targetPackage = h.a.getPackageName();
        watch.macroName = macro.name;
        watch.startMs = 0;
        watch.entryMs = configuredEntryMs;
        watch.repetitions = 15;
        watch.repeatGapMs = 0;
        watch.returnMs = 300;
        watch.intervalSeconds = 60;
        watch.cooldownMs = 600000;

        ExpandedWidgetTrace trace = expanded ? new ExpandedWidgetTrace(h) : null;
        if (trace != null) trace.open(watch);
        try {
        long launchAt = SystemClock.elapsedRealtime();
        h.main(() -> {
            Store.put(h.a, macro);
            h.svc.startWatch(watch);
        });
        if (trace != null) {
            h.waitFor(() -> entries.get() == 1 && revealedAt[0] != 0, 10000, "목록 진입과 첫 글자 표시");
            h.screenshot("expanded49_first.png");
            h.waitFor(() -> taps.get() > 0, 6000, "펼친 상태 첫 터치");
        }
        h.waitFor(() -> h.svc.watchCompleted == 1, 120000, "진입, 실제 OCR 터치 15회, 뒤로가기");
        assertEquals(1, entries.get());
        assertEquals(15, taps.get());
        assertEquals(1, backs.get());
        assertTrue("글자가 나타나기 전에는 터치하지 않음", revealedAt[0] >= entryAt[0] + revealDelayMs && tapTimes[0] >= revealedAt[0]);
        assertTrue("설정한 5초 진입 대기를 거치면 안 됨: " + (tapTimes[0] - entryAt[0]), tapTimes[0] - entryAt[0] < configuredEntryMs);
        assertTrue("켜져 있던 접근성 서비스 유지", h.svc.running);
        if(trace!=null) trace.verify();
        android.util.Log.i("PXE_ENTRY35_QA", "taps=" + taps.get() + " entries=" + entries.get()
            + " backs=" + backs.get() + " revealMs=" + (revealedAt[0] - entryAt[0])
            + " firstTapAfterRevealMs=" + (tapTimes[0] - revealedAt[0])
            + " entryToFirstMs=" + (tapTimes[0] - entryAt[0])
            + " entryTo15Ms=" + (tapTimes[14] - entryAt[0])
            + " launchTo15Ms=" + (tapTimes[14] - launchAt));
        } finally { if(trace!=null)trace.close(); }
    }
}
