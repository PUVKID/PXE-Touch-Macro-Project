package kr.yunseok.touchmacro;

import android.os.SystemClock;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class UnlimitedRun49Test {
    @Test public void importedOneMinuteLimitDoesNotStopWatchOrMacro() throws Exception {
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        try {
            h.fixture();
            Macro saved=new Macro();
            saved.name="이전 실행 시간 설정 확인";
            saved.startDelay=0;
            Step wait=new Step("WAIT");
            wait.duration=90000;
            saved.steps.add(wait);
            Macro macro=new Macro(saved.json().put("maxMinutes",1));
            WatchConfig config=new WatchConfig();
            config.rule.source="ACCESS";
            config.rule.text="안내 대상";
            config.startMs=0;
            config.tapFound=false;
            config.targetPackage=h.a.getPackageName();
            config.macroName=macro.name;
            WatchConfig watch=new WatchConfig(config.json().put("maxMinutes",1));
            h.main(()->{Store.put(h.a,macro);h.svc.startWatch(watch);});
            h.waitFor(()->"매크로 실행".equals(h.svc.watchPhase),10000,"매크로 진입");
            SystemClock.sleep(62000);
            assertTrue(h.svc.logText(),h.svc.running);
            assertEquals("매크로 실행",h.svc.watchPhase);
            h.main(()->h.svc.togglePause());
            assertTrue(h.svc.paused);
            h.main(()->h.svc.togglePause());
            assertFalse(h.svc.paused);
            h.main(()->h.svc.stop());
            h.waitFor(()->!h.svc.running,3000,"직접 정지");
        } finally {h.end();}
    }
}
