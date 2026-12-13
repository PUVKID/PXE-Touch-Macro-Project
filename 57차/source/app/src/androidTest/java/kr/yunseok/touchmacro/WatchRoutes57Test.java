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
}
