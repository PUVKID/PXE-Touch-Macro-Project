package kr.yunseok.touchmacro;

import org.junit.Test;
import static org.junit.Assert.*;

public class WatchRoutes57Test {
    @Test public void mappingsFollowNormalizedWordsAcrossReorderAndPruneRemovedEntries(){
        WatchConfig profile=new WatchConfig();
        profile.anyText=true;
        profile.setTargetInput("Adobe\n교육용 번들");
        profile.assignMacro("aDoBe","영문 동작");
        profile.assignMacro("교육용번들","한글 동작");
        WatchConfig saved=new WatchConfig(profile.json());
        saved.setTargetInput("교육용번들\nAdobe PROD\nADOBE");
        assertEquals("영문 동작",saved.assignedMacro("ADOBE"));
        assertEquals("한글 동작",saved.assignedMacro("교육용 번들"));
        assertEquals("",saved.assignedMacro("Adobe PROD"));
        saved.setTargetInput("Adobe PROD");
        assertEquals("",saved.assignedMacro("Adobe"));
        assertEquals("",saved.assignedMacro("교육용번들"));
    }

    @Test public void oldProfilesReadWithoutBindingsAndKeepTheirRecognitionRules(){
        WatchConfig profile=new WatchConfig();
        profile.anyText=true;
        profile.setTargetInput("Adobe\n교육용번들");
        profile.macroName="기존 기본";
        profile.rule.source="OCR";
        profile.rule.immediate=true;
        org.json.JSONObject prior=profile.json();
        prior.remove("targetMacros");
        WatchConfig restored=new WatchConfig(prior);
        assertEquals("기존 기본",restored.macroName);
        assertEquals("",restored.assignedMacro("Adobe"));
        WatchConfig detector=restored.detectionRule(restored.rule,"교육용번들");
        assertEquals("CONTAINS",detector.rule.match);
        assertEquals("OCR",detector.rule.source);
        assertTrue(detector.rule.immediate);
        assertEquals("교육용번들",detector.rule.text);
    }
    @Test public void repetitionsSurviveReloadAndUseLegacyCommonWhenMissing() throws Exception {
        WatchConfig profile=new WatchConfig();
        profile.anyText=true;
        profile.setTargetInput("Adobe\n교육용 번들\n예시");
        profile.repetitions=6;
        profile.assignRepetitions("aDoBe",3);
        profile.assignRepetitions("교육용번들",8);
        WatchConfig saved=new WatchConfig(profile.json());
        saved.setTargetInput("예시\n교육용번들\nADOBE");
        assertEquals(3,saved.assignedRepetitions("Adobe"));
        assertEquals(8,saved.assignedRepetitions("교육용 번들"));
        saved.assignRepetitions("교육용번들",0);
        assertEquals(0,saved.assignedRepetitions("교육용 번들"));
        saved.setTargetInput("예시");
        assertEquals(0,saved.assignedRepetitions("Adobe"));
        org.json.JSONObject old=profile.json();
        old.remove("targetRepetitions");
        assertEquals(0,new WatchConfig(old).assignedRepetitions("Adobe"));
        assertEquals(6,new WatchConfig(old).repetitions);

        java.lang.reflect.Field nativeLoaded=WatchRepetitions.class.getDeclaredField("NATIVE_AVAILABLE");
        nativeLoaded.setAccessible(true);
        assertTrue(nativeLoaded.getBoolean(null));
        assertEquals(6,WatchRepetitions.effective(6,0));
        assertEquals(100000,WatchRepetitions.effective(6,100000));
        assertEquals(0,WatchRepetitions.effective(6,100001));
        assertEquals(0,WatchRepetitions.effective(6,-1));
        assertEquals(0,WatchRepetitions.effective(0,6));
    }

    @Test public void identicalMacroUsesSharedDefinitionWithDifferentRunCounts(){
        WatchConfig profile=new WatchConfig();
        profile.anyText=true;
        profile.setTargetInput("Adobe\n교육용 번들");
        profile.repetitions=4;
        profile.assignRepetitions("교육용 번들",11);
        var context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
        WatchStore.Route[] routes=WatchStore.resolveTargets(context,profile);
        assertEquals(4,routes[0].rounds());
        assertEquals(11,routes[1].rounds());
        assertSame(routes[0].macro(),routes[1].macro());
    }
}
