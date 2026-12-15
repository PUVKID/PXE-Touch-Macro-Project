package kr.yunseok.touchmacro;

import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;

/** A saved detection profile. It owns no macro steps and never changes the user's macro. */
public final class WatchConfig {
    public final java.util.ArrayList<WatchArea> priorityAreas=new java.util.ArrayList<>();
    public boolean anyText=false;
    public final java.util.ArrayList<String> targetTexts=new java.util.ArrayList<>();
    private final LinkedHashMap<String,String> targetMacros=new LinkedHashMap<>();
    private final LinkedHashMap<String,Integer> targetRepetitions=new LinkedHashMap<>();
    public Step rule = new Step("TEXT_WAIT");
    public String macroName = "";
    public int intervalSeconds = 10, repetitions = 15, entryMs = 1500, settleMs = 1500, returnMs = 1500, backCount = 1;
    public int startMs=3000,repeatGapMs=1000,beforeBackMs=0,rearmMs=2000;
    public int cooldownMs=600000;
    public String targetPackage="";
    public boolean preventDuplicate=false, productLinks=false, wishlistProducts=false;
    public String shareLabel="공유",copyLinkLabel="링크 복사";
    public String direction = "PULL_DOWN";
    public boolean tapFound = true, waitForRefresh = true;
    public WatchConfig() { rule.text="확인"; rule.timeout=0; rule.failure="STOP"; }
    public WatchConfig(JSONObject o) {
        this();
        if(o.has("rule")) rule=new Step(o.optJSONObject("rule"));
        rule.type="TEXT_WAIT";rule.timeout=0;
        anyText=o.optBoolean("anyText",false);
        org.json.JSONArray targets=o.optJSONArray("targetTexts");if(targets!=null){if(targets.length()>100)throw new IllegalArgumentException("찾을 글자는 최대 100개입니다");for(int i=0;i<targets.length();i++)targetTexts.add(targets.optString(i,""));}
        if(anyText&&!targetTexts.isEmpty())setTargetInput(String.join("\n",targetTexts));
        JSONObject bindings=o.optJSONObject("targetMacros");
        JSONObject counts=o.optJSONObject("targetRepetitions");
        if(anyText){
            for(String text:targetTexts){
                String key=TextRules.searchKey(text);
                String assigned=bindings==null?"":bindings.optString(key,"");
                if(!assigned.isEmpty())targetMacros.put(key,assigned);
                long count=counts==null?0:counts.optLong(key,0);
                if(count>=1&&count<=WatchRepetitions.MAX)targetRepetitions.put(key,(int)count);
            }
        }
        macroName=o.optString("macroName","");intervalSeconds=o.optInt("intervalSeconds",10);
        repetitions=o.optInt("repetitions",15);entryMs=o.optInt("entryMs",1500);
        startMs=o.optInt("startMs",3000);repeatGapMs=o.optInt("repeatGapMs",1000);beforeBackMs=o.optInt("beforeBackMs",0);rearmMs=o.optInt("rearmMs",2000);
        cooldownMs=o.optInt("cooldownMs",600000);
        org.json.JSONArray areas=o.optJSONArray("priorityAreas");if(areas!=null){if(areas.length()>6)throw new IllegalArgumentException("우선순위 영역은 최대 6개입니다");for(int i=0;i<areas.length();i++)priorityAreas.add(new WatchArea(areas.optJSONObject(i)));}
        targetPackage=o.optString("targetPackage","");preventDuplicate=o.optBoolean("preventDuplicate",false);
        wishlistProducts=o.optBoolean("wishlistProducts",false);
        productLinks=!wishlistProducts&&o.optBoolean("productLinks",false);
        shareLabel=o.optString("shareLabel","공유");
        copyLinkLabel=o.optString("copyLinkLabel","링크 복사");
        settleMs=o.optInt("settleMs",1500);returnMs=o.optInt("returnMs",1500);
        backCount=o.optInt("backCount",1);
        direction=o.optString("direction","PULL_DOWN");tapFound=o.optBoolean("tapFound",true);waitForRefresh=o.optBoolean("waitForRefresh",true);
        // This requested workflow is the new preset; retain the old word, region and macro.
        if(!o.has("repetitions")){intervalSeconds=10;tapFound=true;waitForRefresh=true;}
    }
    public JSONObject json() {
        org.json.JSONArray areas=new org.json.JSONArray();for(WatchArea area:priorityAreas)areas.put(area.json());
        org.json.JSONArray targets=new org.json.JSONArray();for(String text:targetTexts)targets.put(text);
        try{return new JSONObject().put("anyText",anyText).put("targetTexts",targets).put("targetMacros",new JSONObject(targetMacros)).put("targetRepetitions",new JSONObject(targetRepetitions)).put("priorityAreas",areas).put("rule",rule.json()).put("macroName",macroName)
            .put("intervalSeconds",intervalSeconds).put("repetitions",repetitions).put("entryMs",entryMs).put("settleMs",settleMs).put("returnMs",returnMs)
            .put("startMs",startMs).put("repeatGapMs",repeatGapMs).put("beforeBackMs",beforeBackMs).put("rearmMs",rearmMs).put("targetPackage",targetPackage).put("preventDuplicate",preventDuplicate).put("productLinks",productLinks).put("wishlistProducts",wishlistProducts).put("shareLabel",shareLabel).put("copyLinkLabel",copyLinkLabel)
            .put("cooldownMs",cooldownMs)
            .put("backCount",backCount).put("maxMinutes",0).put("direction",direction).put("tapFound",tapFound).put("waitForRefresh",waitForRefresh);
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    public void validate() {
        if(anyText){
            if(!targetTexts.isEmpty())setTargetInput(String.join("\n",targetTexts));
            if(targetTexts.isEmpty()||targetTexts.size()>100)throw new IllegalArgumentException("찾을 글자를 1~100개 입력하세요");
            for(String text:targetTexts){if(text==null||text.trim().isEmpty()||text.length()>200)throw new IllegalArgumentException("글자 하나는 1~200자로 입력하세요");Step check=new Step(rule.json());check.text=text;check.match="CONTAINS";check.validate(1);}
            rule.text=targetTexts.get(0);
        }
        rule.validate(1);
        if(wishlistProducts&&(!tapFound||productLinks))
            throw new IllegalArgumentException("찜 중복 방지는 글자를 눌러 들어가야 하며 링크 확인과 함께 사용할 수 없습니다");
        if(productLinks&&(!tapFound||shareLabel.trim().isEmpty()||copyLinkLabel.trim().isEmpty()
                ||shareLabel.length()>80||copyLinkLabel.length()>80
                ||TextRules.searchKey(shareLabel).equals(TextRules.searchKey(copyLinkLabel))))
            throw new IllegalArgumentException("상품 링크 중복 방지는 글자를 눌러 들어가기와 서로 다른 공유·복사 버튼 문구가 필요합니다");
        if(priorityAreas.size()>6)throw new IllegalArgumentException("우선순위 영역은 최대 6개입니다");
        for(int i=0;i<priorityAreas.size();i++){Step s=new Step(rule.json());priorityAreas.get(i).apply(s);s.validate(1);for(int j=0;j<i;j++)if(priorityAreas.get(i).overlaps(priorityAreas.get(j)))throw new IllegalArgumentException("우선순위 영역은 서로 겹치지 않게 그려 주세요");}
        if(intervalSeconds<1||intervalSeconds>86400)throw new IllegalArgumentException("새로고침 간격은 1~86400초입니다");
        if(repetitions<1||repetitions>WatchRepetitions.MAX)throw new IllegalArgumentException("매크로 반복은 1~100000회입니다");
        if(entryMs<300||entryMs>60000||settleMs<300||settleMs>60000||returnMs<300||returnMs>60000)throw new IllegalArgumentException("화면 대기는 0.3~60초입니다");
        if(startMs<0||startMs>600000||repeatGapMs<0||repeatGapMs>600000||beforeBackMs<0||beforeBackMs>600000||rearmMs<1000||rearmMs>60000)throw new IllegalArgumentException("단계 대기는 0~600초, 사라짐 확인은 1~60초입니다");
        if(cooldownMs<0||cooldownMs>86400000)throw new IllegalArgumentException("완료 후 대기는 0~86400초입니다");
        if(!targetPackage.isEmpty()&&!targetPackage.matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+"))throw new IllegalArgumentException("대상 앱을 다시 지정하세요");
        if(backCount<1||backCount>10)throw new IllegalArgumentException("뒤로가기는 1~10회입니다");

        if(!direction.equals("PULL_DOWN")&&!direction.equals("SCROLL_DOWN"))throw new IllegalArgumentException("새로고침 방향을 확인하세요");
    }
    public void validateMacro(Macro m) {
        m.validate();
        boolean active=false;for(Step s:m.steps)if(s.enabled)active=true;
        if(!active)throw new IllegalArgumentException("실행할 동작을 한 개 이상 켜 주세요");
    }
    public Macro prepareMacro(Macro original) {
        validate();
        return prepareSelectedMacro(original);
    }
    Macro prepareSelectedMacro(Macro original){
        Macro m=new Macro(original.json());
        m.rounds=repetitions;m.startAt=1;m.gap=repeatGapMs;m.startDelay=0;
        validateMacro(m);return m;
    }
    /** Area order precedes word order; every word shares one scan result. */
    public java.util.List<String> effectiveTexts(){return anyText?new java.util.ArrayList<>(targetTexts):java.util.Collections.singletonList(rule.text);}
    public String targetInput(){return anyText?String.join("\n",targetTexts):rule.text;}
    public String targetSummary(){if(!anyText)return rule.text;String first=targetTexts.isEmpty()?"글자를 설정하세요":targetTexts.get(0);return "여러 글자 "+targetTexts.size()+"개 · "+first+(targetTexts.size()>1?" 외 "+(targetTexts.size()-1)+"개":"");}
    public void setTargetInput(String input){
        if(!anyText){rule.text=input.trim();return;}
        ArrayList<String> parsed=parseTargets(input);
        targetTexts.clear();targetTexts.addAll(parsed);rule.text=targetTexts.get(0);
        HashSet<String> retained=new HashSet<>();
        for(String text:parsed)retained.add(TextRules.searchKey(text));
        targetMacros.keySet().retainAll(retained);
        targetRepetitions.keySet().retainAll(retained);
    }
    static ArrayList<String> parseTargets(String input){
        ArrayList<String> parsed=new ArrayList<>();
        HashSet<String> keys=new HashSet<>();
        for(String line:input.split("\\R")){
            String word=line.trim();
            String key=TextRules.searchKey(word);
            if(!key.isEmpty()&&keys.add(key))parsed.add(word);
        }
        if(parsed.isEmpty()||parsed.size()>100)throw new IllegalArgumentException("찾을 글자를 1~100개 입력하세요");
        for(String word:parsed)if(word.length()>200)throw new IllegalArgumentException("글자 하나는 1~200자로 입력하세요");
        return parsed;
    }
    String assignedMacro(String text){return targetMacros.getOrDefault(TextRules.searchKey(text),"");}
    void assignMacro(String text,String name){
        String key=TextRules.searchKey(text);
        if(name.isEmpty())targetMacros.remove(key);
        else targetMacros.put(key,name);
    }
    int assignedRepetitions(String text){
        return targetRepetitions.getOrDefault(TextRules.searchKey(text),0);
    }
    void assignRepetitions(String text,int count){
        if(count<0||count>WatchRepetitions.MAX)throw new IllegalArgumentException("반복 횟수는 1~100000회입니다");
        String key=TextRules.searchKey(text);
        if(count==0)targetRepetitions.remove(key);
        else targetRepetitions.put(key,count);
    }
    public void selectSingleText(String text){
        anyText=false;
        targetTexts.clear();
        targetMacros.clear();
        targetRepetitions.clear();
        rule.text=text;
    }
    public WatchConfig forText(String text){WatchConfig copy=new WatchConfig(json());copy.selectSingleText(text);if(anyText)copy.rule.match="CONTAINS";return copy;}
    WatchConfig detectionRule(Step area,String text){
        WatchConfig detector=new WatchConfig();
        detector.rule=new Step(area.json());
        detector.rule.text=text;
        detector.targetPackage=targetPackage;
        if(anyText)detector.rule.match="CONTAINS";
        return detector;
    }
    public String lockKey(){return targetPackage+"|"+rule.text+"|"+rule.match+"|"+rule.source+"|"+rule.occurrence+"|"+rule.left+","+rule.top+","+rule.right+","+rule.bottom;}
    public int areaCount(){return priorityAreas.isEmpty()?1:priorityAreas.size();}
    public WatchConfig areaConfig(int index){WatchConfig p=new WatchConfig(json());if(!priorityAreas.isEmpty()){priorityAreas.get(index).apply(p.rule);p.rule.occurrence=1;}p.priorityAreas.clear();return p;}
    public double swipeStartY(){return direction.equals("PULL_DOWN")?30:ScrollMotion.START_Y;}
    public double swipeEndY(){return direction.equals("PULL_DOWN")?75:ScrollMotion.END_Y;}
}
