package kr.yunseok.touchmacro;
import android.app.*;import android.graphics.*;import android.os.*;import android.widget.*;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.*;import org.junit.runner.RunWith;import java.lang.reflect.*;import java.util.concurrent.atomic.AtomicInteger;import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class) public class AnyText33FlowTest {
 final GuidedFlowTest h=new GuidedFlowTest();volatile int topTaps,bottomTaps;Button lower;Field source;MacroService.ScreenshotSource original;AtomicInteger captures=new AtomicInteger();
 @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setAllCaps(false);h.entry.setText("Adobe Pro");LinearLayout parent=(LinearLayout)h.entry.getParent();lower=new Button(h.a);lower.setAllCaps(false);lower.setText("교육용 번들");LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,Ui.dp(h.a,72));lp.topMargin=Ui.dp(h.a,60);parent.addView(lower,lp);h.entry.setOnClickListener(v->topTaps++);lower.setOnClickListener(v->bottomTaps++);h.svc.controller().minimize();});h.in.waitForIdleSync();}
 @After public void end()throws Exception{h.end();if(source!=null&&original!=null)source.set(h.svc,original);}
 WatchArea area(Button b){Rect r=h.bounds(b);int[] size=h.svc.size();return new WatchArea((r.left-2)*100.0/size[0],(r.top-2)*100.0/size[1],(r.right+2)*100.0/size[0],(r.bottom+2)*100.0/size[1]);}
 WatchConfig config(String mode,String words){WatchConfig p=new WatchConfig();p.anyText=true;p.setTargetInput(words);p.rule.source=mode;p.rule.immediate=true;p.startMs=0;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.repeatGapMs=0;p.cooldownMs=1000;p.intervalSeconds=60;p.repetitions=1;p.targetPackage=h.a.getPackageName();h.main(()->{p.priorityAreas.add(area(lower));p.priorityAreas.add(area(h.entry));});Macro m=new Macro();m.name="33차 여러 글자 검증";Step wait=new Step("WAIT");wait.duration=10000;wait.after=0;m.steps.add(wait);p.macroName=m.name;h.main(()->Store.put(h.a,m));return p;}
 int priority(){try{Field f=MacroService.class.getDeclaredField("currentPriority");f.setAccessible(true);return f.getInt(h.svc);}catch(Exception e){throw new AssertionError(e);}}
 void start(WatchConfig p){h.main(()->h.svc.startWatch(p));}
 @Test public void secondAreaAndSecondWordAreSelected()throws Exception{h.main(()->lower.setText("없는 대상"));WatchConfig p=config("ACCESS","불가능단어\nAdobe");start(p);h.waitFor(()->topTaps==1,8000,"2순위 두 번째 글자 선택");assertEquals(0,bottomTaps);assertEquals(2,priority());}
 @Test public void areaOrderWinsOverWordOrder()throws Exception{WatchConfig p=config("ACCESS","Adobe\n교육용번들");start(p);h.waitFor(()->bottomTaps==1,8000,"영역 우선");assertEquals(0,topTaps);assertEquals(1,priority());}
 @Test public void registeredWordOrderWinsWithinSameArea()throws Exception{WatchConfig p=config("ACCESS","교육용번들\nAdobe");h.main(()->p.priorityAreas.clear());start(p);h.waitFor(()->bottomTaps==1,8000,"같은 영역 등록 순서");assertEquals(0,topTaps);}
 @Test public void absentTargetsNeverTapAndPauseStopStillWork()throws Exception{WatchConfig p=config("ACCESS","없는글자1\n없는글자2");start(p);SystemClock.sleep(1200);assertTrue(h.svc.running);assertEquals(0,topTaps+bottomTaps);h.main(()->h.svc.togglePause());h.main(()->h.entry.setText("없는글자2"));SystemClock.sleep(800);assertEquals(0,topTaps+bottomTaps);h.main(()->h.svc.togglePause());h.waitFor(()->topTaps==1,8000,"재개 후 새 글자");h.main(()->h.svc.stop());assertFalse(h.svc.running);}
 @Test public void blockedWordDoesNotBlockDifferentRegisteredWord()throws Exception{WatchConfig p=config("ACCESS","교육용번들\nAdobe");p.preventDuplicate=true;h.main(()->{p.priorityAreas.clear();WatchStore.blocked(h.a,p.forText("교육용번들"),true);WatchStore.blocked(h.a,p.forText("Adobe"),false);});start(p);h.waitFor(()->topTaps==1,8000,"다른 글자는 별도 잠금");assertEquals(0,bottomTaps);assertTrue(WatchStore.blocked(h.a,p.forText("교육용번들")));}
 @Test public void realOcrMultipleWordsAndAreasShareOneCapture()throws Exception{WatchConfig p=config("OCR","불가능단어\nAdobe");h.main(()->lower.setText("없는 대상"));h.in.waitForIdleSync();h.screenshot("33_single_capture_fixture.png");source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);original=(MacroService.ScreenshotSource)source.get(h.svc);source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});start(p);h.waitFor(()->topTaps==1,20000,"실제 OCR 두 번째 검색어");assertEquals(0,bottomTaps);assertEquals("검색어별 추가 캡처 없음",1,captures.get());assertEquals(2,priority());}
 @Test public void sixthPriorityCanSelectOneOfManyWords()throws Exception{WatchConfig p=config("ACCESS","다른검색어\nAdobe");h.main(()->{p.priorityAreas.clear();for(int i=0;i<5;i++)p.priorityAreas.add(new WatchArea(0,5+i*3,8,7+i*3));p.priorityAreas.add(area(h.entry));});start(p);h.waitFor(()->topTaps==1,8000,"6순위 검색어 선택");assertEquals(6,priority());assertEquals(0,bottomTaps);}
 @Test public void eachMatchedWordRunsItsAssignedMacroAndUnassignedUsesDefault()throws Exception{
  WatchConfig profile=config("ACCESS","Adobe\n교육용 번들");
  AtomicInteger defaultHits=new AtomicInteger(),linkedHits=new AtomicInteger();
  Button[] actions=new Button[2];
  h.main(()->{
   LinearLayout row=new LinearLayout(h.a);
   ((LinearLayout)h.entry.getParent()).addView(row,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,62)));
   for(int index=0;index<actions.length;index++){
    Button action=new Button(h.a);
    action.setText(index==0?"첫 경로 실행":"둘째 경로 실행");
    row.addView(action,new LinearLayout.LayoutParams(0,-1,1));
    actions[index]=action;
   }
   actions[0].setOnClickListener(v->defaultHits.incrementAndGet());
   actions[1].setOnClickListener(v->linkedHits.incrementAndGet());
  });
  h.in.waitForIdleSync();
  h.main(()->{
   for(int index=0;index<2;index++){
    Macro macro=new Macro();macro.name=index==0?"기본 경로 검사":"번들 전용 검사";
    Rect bounds=h.bounds(actions[index]);int[] display=h.svc.size();
    Step tap=new Step("TAP");tap.x=bounds.exactCenterX()*100/display[0];tap.y=bounds.exactCenterY()*100/display[1];tap.after=0;
    macro.steps.add(tap);Store.put(h.a,macro);
   }
   profile.macroName="기본 경로 검사";
   profile.assignMacro("교육용번들","번들 전용 검사");
   profile.repetitions=2;
   profile.assignRepetitions("교육용번들",3);
   profile.beforeBackMs=5000;
   WatchStore.save(h.a,profile);
  });
  WatchConfig saved=WatchStore.load(h.a);
  start(saved);
  h.waitFor(()->linkedHits.get()==3&&h.svc.completedRounds()==3,8000,"1순위의 연결 매크로 3회 실행");
  assertEquals("3/3",h.svc.compactCounter());
  assertEquals(0,defaultHits.get());
  h.main(()->{h.svc.stop();lower.setText("없는 대상");});
  h.waitFor(()->!h.svc.running,5000,"Stop between routes");
  start(saved);
  h.waitFor(()->defaultHits.get()==2&&h.svc.completedRounds()==2,8000,"연결하지 않은 검색어는 기본 매크로 2회 실행");
  assertEquals("2/2",h.svc.compactCounter());
  assertEquals(3,linkedHits.get());
 }

 @Test public void wordMacroSettingsShowSavedAssignmentsAndCanClearOne()throws Exception{
  WatchConfig profile=config("ACCESS","Adobe\n교육용 번들");
  h.main(()->{
   profile.assignMacro("Adobe",profile.macroName);
   WatchStore.save(h.a,profile);
  });
  Method settings=MainActivity.class.getDeclaredMethod("watchSettings");
  settings.setAccessible(true);
  h.main(()->{try{settings.invoke(h.a);}catch(ReflectiveOperationException error){throw new AssertionError(error);}});
  h.click("글자별 매크로 지정");
  h.waitFor(()->h.find("기본 매크로 사용")!=null&&h.find(profile.macroName)!=null,5000,"Per-word options show saved assignment");
  h.setAfter("반복 횟수 · 회","7");
  h.screenshot("58_word_repeats.png");
  var node=h.find(profile.macroName);
  android.view.accessibility.AccessibilityNodeInfo spinner=node;
  while(spinner!=null&&!"android.widget.Spinner".contentEquals(spinner.getClassName())){
   var parent=spinner.getParent();spinner.recycle();spinner=parent;
  }
  assertNotNull(spinner);
  assertTrue(spinner.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK));
  spinner.recycle();
  h.click("기본 매크로 사용");
  h.click("적용");
  h.click("저장");
  h.waitFor(()->WatchStore.load(h.a).assignedMacro("Adobe").isEmpty()
     &&WatchStore.load(h.a).assignedRepetitions("Adobe")==7,5000,"Default macro and explicit repeats are saved");
 }

 @Test public void rejectedEntryRestoresUnlimitedWatchBudgetAndDoesNotReserveWord()throws Exception{
  WatchConfig p=config("ACCESS","교육용번들\nAdobe");p.preventDuplicate=true;Macro m=Store.library(h.a).get(p.macroName);h.main(()->{Store.put(h.a,m);for(int a=0;a<p.areaCount();a++)for(String word:p.effectiveTexts())WatchStore.blocked(h.a,p.areaConfig(a).forText(word),false);});
  Field field=MacroService.class.getDeclaredField("windowSource");field.setAccessible(true);MacroService.WindowSource window=(MacroService.WindowSource)field.get(h.svc);java.util.concurrent.atomic.AtomicBoolean rejected=new java.util.concurrent.atomic.AtomicBoolean();
  try{field.set(h.svc,(MacroService.WindowSource)()->{if(rejected.get()||"매크로 실행".equals(h.svc.watchPhase)){rejected.set(true);return java.util.Collections.emptyList();}return window.read();});start(p);h.waitFor(rejected::get,8000,"진입 직전 대상 창 거절을 재현하지 못함");SystemClock.sleep(300);Field cycle=MacroService.class.getDeclaredField("cycleStartedAt");cycle.setAccessible(true);assertEquals(0,cycle.getLong(h.svc));assertEquals(0,priority());assertEquals(0,topTaps+bottomTaps);assertEquals(0,h.svc.watchCompleted);assertTrue(h.svc.running);assertFalse(WatchStore.blocked(h.a,p.areaConfig(0).forText("교육용번들")));}finally{h.main(()->h.svc.stop());field.set(h.svc,window);}
 }
}
