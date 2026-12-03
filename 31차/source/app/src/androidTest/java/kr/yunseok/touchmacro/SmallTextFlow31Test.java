package kr.yunseok.touchmacro;
import android.graphics.*;
import android.view.*;
import android.os.SystemClock;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.*;
import static org.junit.Assert.*;

/** 자체 화면의 실제 12픽셀 글자 → 시스템 캡처 → 제품 OCR → 실제 터치를 확인합니다. */
public class SmallTextFlow31Test {
 final GuidedFlowTest h=new GuidedFlowTest();final AtomicInteger taps=new AtomicInteger(),wrong=new AtomicInteger(),captures=new AtomicInteger();
 Field field;MacroService.ScreenshotSource previous;
 @Before public void begin()throws Exception{h.boot();h.fixture();field=MacroService.class.getDeclaredField("screenshotSource");field.setAccessible(true);previous=(MacroService.ScreenshotSource)field.get(h.svc);field.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();previous.take(executor,callback);});}
 @After public void end()throws Exception{h.end();if(field!=null&&previous!=null)field.set(h.svc,previous);}
 @Test public void twelvePixelKoreanLatinDigitsTapTheirActualScreenCoordinates()throws Exception{
  String[] labels={"교육용번들","Adobe","1234567890"};
  for(int dark=0;dark<2;dark++)for(String label:labels){
   taps.set(0);wrong.set(0);captures.set(0);Rect[] target={null};View[] fixture={null};final int theme=dark;
   h.main(()->{
    Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);paint.setTextSize(12);paint.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));paint.setColor(theme==0?Color.BLACK:Color.WHITE);
    Rect text=new Rect();paint.getTextBounds(label,0,label.length(),text);text.offset(320,480);text.inset(-4,-4);target[0]=text;
    View v=new View(h.a){protected void onDraw(Canvas c){c.drawColor(theme==0?Color.WHITE:Color.rgb(24,24,24));c.drawText(label,320,480,paint);c.drawText("AdobePro 어도비 교육용번들추가",320,620,paint);}public boolean onTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_UP){if(target[0].contains((int)e.getX(),(int)e.getY()))taps.incrementAndGet();else wrong.incrementAndGet();}return true;}};fixture[0]=v;h.a.setContentView(v);
   });h.in.waitForIdleSync();SystemClock.sleep(180);
   Rect[] screen={null};h.main(()->{int[] xy=new int[2];fixture[0].getLocationOnScreen(xy);screen[0]=new Rect(target[0]);screen[0].offset(xy[0],xy[1]);});int[] size=h.svc.size();Rect r=screen[0];
   Step s=new Step("TEXT_TAP");s.text=label;s.source="OCR";s.waitForever=true;s.immediate=true;s.after=0;s.left=(r.left-15)*100.0/size[0];s.right=(r.right+15)*100.0/size[0];s.top=(r.top-15)*100.0/size[1];s.bottom=(r.bottom+15)*100.0/size[1];
   Macro m=new Macro();m.name="12px 실제 좌표";m.startDelay=0;m.rounds=1;m.maxMinutes=0;m.steps.add(s);long start=SystemClock.elapsedRealtime();h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,15000,"작은 글자 터치 실패: "+label+" theme"+theme);
   assertEquals(label,1,taps.get());assertEquals("다른 위치 터치",0,wrong.get());assertEquals("동일 화면 반복 캡처 없음",1,captures.get());android.util.Log.i("PXE_SMALL31",label+" theme="+theme+" cycleMs="+(SystemClock.elapsedRealtime()-start));
  }
 }
}
