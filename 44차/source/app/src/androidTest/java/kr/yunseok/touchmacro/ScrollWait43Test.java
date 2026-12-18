package kr.yunseok.touchmacro;

import android.graphics.PathMeasure;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ScrollWait43Test {
    private final GuidedFlowTest h=new GuidedFlowTest();
    private final AtomicInteger swipes=new AtomicInteger(),taps=new AtomicInteger();
    private volatile float shortest=Float.MAX_VALUE,longest;
    private Field gestureField;
    private MacroService.GestureSource original;
    private ScrollView list;

    @Before public void boot() throws Exception {
        h.boot();h.fixture();
        gestureField=MacroService.class.getDeclaredField("gestureSource");gestureField.setAccessible(true);
        original=(MacroService.GestureSource)gestureField.get(h.svc);
        gestureField.set(h.svc,(MacroService.GestureSource)(gesture,callback,handler)->{
            PathMeasure measure=new PathMeasure(gesture.getStroke(0).getPath(),false);
            float[] first=new float[2],last=new float[2];
            if(measure.getLength()>20){
                measure.getPosTan(0,first,null);measure.getPosTan(measure.getLength(),last,null);
                float distance=first[1]-last[1];
                shortest=Math.min(shortest,distance);longest=Math.max(longest,distance);
                swipes.incrementAndGet();
            }
            return original.send(gesture,callback,handler);
        });
        h.main(()->{
            h.svc.controller().close();
            Ui.prefs(h.a).edit().remove("hud_details_expanded").commit();
            list=new ScrollView(h.a);
            LinearLayout content=new LinearLayout(h.a);content.setOrientation(LinearLayout.VERTICAL);
            content.setBackgroundColor(0xffffffff);list.addView(content);
            View above=new View(h.a);
            content.addView(above,new LinearLayout.LayoutParams(-1,Math.round(h.screenY(2960))));
            Button target=new Button(h.a);target.setText("목록 연결 검사");target.setAllCaps(false);
            target.setOnClickListener(v->taps.incrementAndGet());
            content.addView(target,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,64)));
            View below=new View(h.a);
            content.addView(below,new LinearLayout.LayoutParams(-1,Math.round(h.screenY(1900))));
            h.a.setContentView(list);
        });
        h.in.waitForIdleSync();
    }

    @After public void finish() throws Exception {
        h.end();
        if(original!=null)gestureField.set(h.svc,original);
    }

    private void start(boolean adaptive,String text) {
        Step search=new Step("TEXT_TAP");
        search.text=text;search.source="OCR";search.waitForever=true;search.immediate=true;
        search.failure="SCROLL_RETRY";search.timeout=350;search.retryDelay=300;search.retries=1;search.after=0;
        Macro macro=new Macro();macro.adaptiveWait=adaptive;macro.startDelay=0;macro.steps.add(search);
        h.main(()->h.svc.start(macro));
    }

    private void verifySearch(boolean adaptive) throws Exception {
        start(adaptive,"목록 연결 검사");
        h.waitFor(()->taps.get()==1,22000,"계속 대기 중 화면 아래로 이동해 실제 OCR 터치");
        h.waitFor(()->!h.svc.running,3000,"한 번 탐지 후 종료");
        assertTrue("저장 재시도 횟수 1을 넘어 계속 찾음",swipes.get()>=2);
        float expected=h.svc.size()[1]*(float)(ScrollMotion.START_Y-ScrollMotion.END_Y)/100f;
        assertEquals(expected,shortest,2);
        assertEquals(expected,longest,2);
        assertTrue(list.getScrollY()>0);
        assertEquals(1,taps.get());
        android.util.Log.i("PXE_SCROLL43_QA","adaptive="+adaptive+" swipes="+swipes.get()+" taps="+taps.get()+" distance="+longest);
    }

    @Test public void adaptiveWaitScrollsUntilItFindsTheTarget() throws Exception {verifySearch(true);}
    @Test public void legacyWaitScrollsUntilItFindsTheTarget() throws Exception {verifySearch(false);}

    private void verifyWatchEntry(boolean adaptive) throws Exception {
        AtomicInteger entries=new AtomicInteger(),captures=new AtomicInteger();
        Button entry=new Button(h.a);
        h.main(()->{
            entry.setText("진입 글자 대기");entry.setAllCaps(false);
            LinearLayout first=new LinearLayout(h.a);first.setOrientation(LinearLayout.VERTICAL);
            first.setPadding(0,Math.round(h.screenY(560)),0,0);first.setBackgroundColor(0xffffffff);
            first.addView(entry,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,64)));
            entry.setOnClickListener(v->{entries.incrementAndGet();h.a.setContentView(list);});
            h.a.setContentView(first);
        });
        Field screenField=MacroService.class.getDeclaredField("screenshotSource");screenField.setAccessible(true);
        MacroService.ScreenshotSource screenshot=(MacroService.ScreenshotSource)screenField.get(h.svc);
        screenField.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{
            captures.incrementAndGet();screenshot.take(executor,callback);
        });
        try{
            Step search=new Step("TEXT_TAP");
            search.text="목록 연결 검사";search.source="OCR";search.waitForever=true;search.immediate=true;
            search.timeout=350;search.retryDelay=300;search.retries=0;search.after=0;
            assertEquals("STOP",search.failure);
            Step hold=new Step("WAIT");hold.duration=60000;
            Macro macro=new Macro();macro.name="44차 진입 후 검사";macro.adaptiveWait=adaptive;
            macro.steps.add(search);macro.steps.add(hold);
            WatchConfig watch=new WatchConfig();watch.rule.text="첫 진입 검사";watch.rule.source="OCR";watch.rule.immediate=true;
            watch.targetPackage=h.a.getPackageName();watch.macroName=macro.name;watch.tapFound=true;
            watch.startMs=0;watch.entryMs=300;watch.intervalSeconds=60;watch.repetitions=1;watch.preventDuplicate=false;
            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
            h.waitFor(()->captures.get()>=2,12000,"첫 글자가 없는 목록에서 OCR 진행 확인");
            SystemClock.sleep(850);
            assertEquals(0,entries.get());assertEquals("진입 전에는 새 스크롤 없음",0,swipes.get());
            h.main(()->entry.setText("첫 진입 검사"));
            h.waitFor(()->entries.get()==1,10000,"목록 글자를 실제 터치");
            h.waitFor(()->taps.get()==1,22000,"진입 뒤 별도 옵션 없이 스크롤 후 글자 터치");
            assertTrue(swipes.get()>=2);
            float expected=h.svc.size()[1]*(float)(ScrollMotion.START_Y-ScrollMotion.END_Y)/100f;
            assertEquals(expected,shortest,2);assertEquals(expected,longest,2);
            assertEquals(1,entries.get());assertEquals(1,taps.get());
            android.util.Log.i("PXE_ENTRY44_QA","adaptive="+adaptive+" before=0 entries="+entries.get()+" swipes="+swipes.get()+" taps="+taps.get()+" distance="+longest);
        }finally{
            h.main(()->h.svc.stop());
            screenField.set(h.svc,screenshot);
        }
    }

    @Test public void onlyScrollsAfterWatchEntryWithAdaptiveWait() throws Exception {verifyWatchEntry(true);}
    @Test public void onlyScrollsAfterWatchEntryWithLegacyWait() throws Exception {verifyWatchEntry(false);}

    @Test public void pauseAndStopSuspendTheMissingTextSearch() throws Exception {
        start(true,"ＺＸＱ찾을수없는검사");
        h.waitFor(()->swipes.get()>=2,16000,"대상이 없는 동안 반복 스크롤");
        assertTrue(h.svc.running);
        h.main(()->h.svc.togglePause());
        int paused=swipes.get();
        SystemClock.sleep(1550);
        assertEquals(paused,swipes.get());
        h.main(()->h.svc.togglePause());
        h.waitFor(()->swipes.get()>paused,6000,"재개 후 스크롤");
        h.main(()->h.svc.stop());
        int stopped=swipes.get();
        SystemClock.sleep(1350);
        assertEquals(stopped,swipes.get());
        assertEquals(0,taps.get());
    }
}
