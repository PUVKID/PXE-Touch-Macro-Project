package kr.yunseok.touchmacro;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** 단축창의 단독 글자 실행이 저장된 탐지 글자와 같은 값을 표시하는지 확인합니다. */
@RunWith(AndroidJUnit4.class)
public class WordDialogPersistence28Test {
    private final GuidedFlowTest h=new GuidedFlowTest();
    @Before public void boot() throws Exception {h.boot();}
    @After public void end(){h.end();}
    @Test public void successfulSingleWordPersistsBothTargetsWithoutEditingMacro(){
        h.main(()->{
            WatchConfig watch=new WatchConfig();watch.rule.text="이전 글자";watch.intervalSeconds=19;WatchStore.save(h.a,watch);
            String macro=Store.load(h.a).json().toString();
            h.svc.controller().applyWordDialog("새로운 한글",false,1);
            assertEquals("새로운 한글",Ui.prefs(h.a).getString("word",""));
            assertEquals("새로운 한글",WatchStore.load(h.a).rule.text);
            assertEquals(19,WatchStore.load(h.a).intervalSeconds);
            assertEquals("새로운 한글",TargetWords.current(h.a));
            h.svc.stop();assertEquals("실행 종료 뒤 표시", "새로운 한글",TargetWords.current(h.a));
            assertEquals("일반 매크로 불변",macro,Store.load(h.a).json().toString());
        });
    }
    @Test public void invalidOrRejectedStartKeepsSavedTargetsAndMacro(){
        h.main(()->{
            WatchConfig watch=new WatchConfig();watch.rule.text="원래 글자";WatchStore.save(h.a,watch);
            Ui.prefs(h.a).edit().putString("word","원래 글자").putBoolean("word_back",true).commit();
            String original=Ui.prefs(h.a).getString("watch_config",""),macro=Store.load(h.a).json().toString();long revision=h.svc.runRevision();
            try{h.svc.controller().applyWordDialog("  ",false,0);fail("빈 입력 허용");}catch(IllegalArgumentException expected){}
            h.svc.controller().recording=true;
            try{h.svc.controller().applyWordDialog("거절할 새 글자",false,0);fail("녹화 중 실행 허용");}catch(IllegalStateException expected){}finally{h.svc.controller().recording=false;}
            assertEquals(revision,h.svc.runRevision());
            assertEquals("원래 글자",Ui.prefs(h.a).getString("word",""));
            assertEquals(original,Ui.prefs(h.a).getString("watch_config",""));
            assertTrue(Ui.prefs(h.a).getBoolean("word_back",false));
            assertEquals(macro,Store.load(h.a).json().toString());
        });
    }
}
