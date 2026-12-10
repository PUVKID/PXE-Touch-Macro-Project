package kr.yunseok.touchmacro;
import android.graphics.*;import android.view.*;import android.os.*;import org.junit.*;import static org.junit.Assert.*;import java.lang.reflect.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.runner.RunWith;
@RunWith(AndroidJUnit4.class) public class Recovery34Test {
 final GuidedFlowTest h=new GuidedFlowTest();Field source;MacroService.ScreenSource original;CountDownLatch release=new CountDownLatch(1);AtomicInteger queries=new AtomicInteger(),taps=new AtomicInteger();
 @Before public void boot()throws Exception{h.boot();h.fixture();source=MacroService.class.getDeclaredField("accessibilitySource");source.setAccessible(true);original=(MacroService.ScreenSource)source.get(h.svc);h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));}
 @After public void close()throws Exception{release.countDown();h.end();if(source!=null&&h.svc!=null)source.set(h.svc,original);if(h.svc!=null)h.main(()->h.svc.controller().setCaptureMode(false));}
 void watch(){Macro m=new Macro();m.name="34차 복구";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);WatchConfig p=new WatchConfig();p.rule.text="안내 대상";p.rule.source="ACCESS";p.rule.immediate=true;p.targetPackage=h.a.getPackageName();p.startMs=0;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.intervalSeconds=60;p.repetitions=1;p.macroName=m.name;h.main(()->{Store.put(h.a,m);h.svc.startWatch(p);});}
 @Test public void delayedAccessRecoversWithoutEndingWatchOrTouchingLateSnapshot()throws Exception{
  source.set(h.svc,(MacroService.ScreenSource)token->{if(queries.incrementAndGet()==1)release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4400);assertTrue("화면 응답 지연이 지속 탐지를 종료하면 안 됨: "+h.svc.logText(),h.svc.running);assertEquals(0,taps.get());release.countDown();h.waitFor(()->taps.get()==1,7000,"새 조회 복구");assertTrue(queries.get()>=2);assertTrue(h.svc.watching);
 }
 @Test public void stopWhileAccessIsBlockedIsImmediateAndDoesNotQueueAnotherQuery()throws Exception{
  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4300);assertTrue(h.svc.running);h.main(()->h.svc.stop());assertFalse(h.svc.running);assertEquals(1,queries.get());release.countDown();SystemClock.sleep(400);assertEquals(0,taps.get());
 }
 @Test public void expandedHudKeepsSameViewVisibilityAndOpacityDuringCaptureAndTouch()throws Exception{
  Macro m=new Macro();m.rounds=15;Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);h.main(()->h.svc.start(m));h.waitFor(()->h.svc.progressText()!=null,3000,"실행 시작");SystemClock.sleep(400);
  Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());assertNotNull(hud);Method e=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);e.setAccessible(true);h.main(()->{try{e.invoke(hud,true);}catch(Exception x){throw new RuntimeException(x);}});h.in.waitForIdleSync();View view=hud.gestureView();float alpha=view.getAlpha();
  for(int i=0;i<5;i++){h.main(()->h.svc.controller().setCaptureMode(true));assertSame(view,hud.gestureView());assertEquals("캡처 중 진행창이 사라짐",View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(true);hud.visible(true);});assertEquals("자동 터치 때도 깜빡이지 않음",alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(false);h.svc.controller().setCaptureMode(false);});}
 }
 @Test public void focusedInputGivesTwelvePixelTextThreeTimesSampling(){Bitmap raw=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);new Canvas(raw).drawColor(Color.WHITE);Step p=new Step();p.left=40;p.right=50;p.top=40;p.bottom=45;OcrInput in=OcrInput.prepare(raw,p);try{assertTrue("좁은 영역 작은 글자 3배 확대",in.scaleX>=2.99);assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}}

 @Test public void finiteTextWaitStillEndsOnItsConfiguredDeadline()throws Exception{
  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});Macro m=new Macro();m.startDelay=0;Step text=new Step("TEXT_WAIT");text.source="ACCESS";text.text="안내 대상";text.timeout=1500;text.waitForever=false;m.steps.add(text);h.main(()->h.svc.start(m));h.waitFor(()->queries.get()==1,4000,"유한 조회 시작");h.waitFor(()->!h.svc.running,4000,"유한 설정 시간 보존");assertEquals(0,taps.get());assertTrue(h.svc.logText(),h.svc.logText().contains("설정한 글자 대기 시간"));
 }
 @Test public void permissionFailureIsNotDisguisedAsTemporaryTimeout()throws Exception{
  source.set(h.svc,(MacroService.ScreenSource)token->{throw new SecurityException("검사 권한 거부");});watch();h.waitFor(()->!h.svc.running,4000,"권한 오류 구분");assertEquals(0,taps.get());assertTrue(h.svc.logText().contains("검사 권한 거부"));assertFalse(h.svc.logText().contains("화면 정보 응답 복구 대기"));
 }
 @Test public void overlayAbaMovementInvalidatesAnOtherwiseIdenticalCapture()throws Exception{
  OverlaySnapshot[] frames=new OverlaySnapshot[2];h.main(()->{frames[0]=h.svc.controller().captureMask();h.svc.controller().overlayChanged();h.svc.controller().overlayChanged();frames[1]=h.svc.controller().captureMask();});assertEquals(frames[0].areas,frames[1].areas);assertFalse("같은 좌표로 돌아와도 중간 변경은 폐기",frames[0].same(frames[1]));
 }
 @Test public void overlayMaskErasesOnlyCoveredPixelsAndTracksUnknownArea(){
  Bitmap image=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLACK);OverlaySnapshot mask=new OverlaySnapshot(100,100,java.util.Arrays.asList(new Rect(20,30,50,60)));mask.mask(image);assertEquals(Color.WHITE,image.getPixel(30,40));assertEquals(Color.BLACK,image.getPixel(10,10));assertTrue(mask.intersects(new Rect(40,50,60,70)));assertFalse(mask.intersects(new Rect(0,0,10,10)));image.recycle();
 }

 @Test public void capturePreparationCreatesHudBeforeItsFirstScreenshot()throws Exception{Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{h.svc.controller().close();h.svc.running=true;h.svc.controller().show();h.svc.controller().captureLayoutPending();});assertNotNull("첫 캡처 전에 생성",field.get(h.svc.controller()));h.in.waitForIdleSync();View view=((RunHud)field.get(h.svc.controller())).gestureView();h.waitFor(()->view.getWidth()>0&&view.getHeight()>0,2000,"첫 회피 전 실제 레이아웃");assertEquals(View.VISIBLE,view.getVisibility());h.main(()->assertFalse(h.svc.controller().captureLayoutPending()));Field mode=FloatingController.class.getDeclaredField("captureMode");mode.setAccessible(true);assertFalse("준비만으로 캡처 모드를 켜지 않음",mode.getBoolean(h.svc.controller()));}

}
