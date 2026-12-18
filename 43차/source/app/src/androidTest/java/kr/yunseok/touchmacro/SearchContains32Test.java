package kr.yunseok.touchmacro;
import android.os.SystemClock;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.*;import org.junit.runner.RunWith;import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class) public class SearchContains32Test {
 final GuidedFlowTest h=new GuidedFlowTest();volatile int taps;
 @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setAllCaps(false);h.entry.setTextSize(24);h.entry.setContentDescription("Adobe");h.entry.setText("어도비");h.entry.setOnClickListener(v->taps++);h.svc.controller().minimize();});}
 @After public void end(){h.end();}
 void verify(String source)throws Exception{
  Macro m=new Macro();m.name="포함 검색";m.startDelay=0;m.maxMinutes=0;Step s=new Step("TEXT_TAP");s.text="Adobe";s.source=source;s.match="EXACT";s.ignoreSpaces=false;s.ignoreCase=false;s.waitForever=true;s.timeout=0;s.immediate=true;s.after=0;m.steps.add(s);
  h.main(()->h.svc.start(m));SystemClock.sleep(1500);assertEquals("어도비/접근성 설명으로 Adobe를 대신하지 않음",0,taps);
  h.main(()->h.entry.setText("AdobePro Creative 15"));h.waitFor(()->!h.svc.running,12000,"긴 문구 안 Adobe 포함 검색");assertEquals(1,taps);
  h.main(()->{h.entry.setText("상품 교육용 번들 15개");s.text="교육용번들";h.svc.start(m);});h.waitFor(()->!h.svc.running,12000,"한글 공백 포함 검색");assertEquals(2,taps);
  h.main(()->{h.entry.setText("주문 번호 12345개");s.text="12345";h.svc.start(m);});h.waitFor(()->!h.svc.running,12000,"숫자 포함 검색");assertEquals(3,taps);
 }
 @Test public void visibleScreenTextFindsSubstringWithLegacyExactSetting()throws Exception{verify("ACCESS");}
 @Test public void ocrFindsSubstringWithLegacyExactSetting()throws Exception{verify("OCR");}
 @Test public void ocrTouchesOnlyMatchedGlyphsInsideLongLine()throws Exception{
  final android.graphics.RectF expected=new android.graphics.RectF();final int[] wrong={0};
  h.main(()->{android.view.View canvas=new android.view.View(h.a){final android.graphics.Paint p=new android.graphics.Paint(3);@Override protected void onDraw(android.graphics.Canvas c){c.drawColor(android.graphics.Color.WHITE);p.setColor(android.graphics.Color.BLACK);p.setTypeface(getResources().getFont(R.font.nanum_gothic_bold));p.setTextSize(Ui.dp(h.a,20));String prefix="Order 123456789 ";float x=Ui.dp(h.a,24),y=Ui.dp(h.a,110);expected.set(x+p.measureText(prefix)-Ui.dp(h.a,3),y+p.ascent()-Ui.dp(h.a,3),x+p.measureText(prefix+"Adobe")+Ui.dp(h.a,3),y+p.descent()+Ui.dp(h.a,3));c.drawText(prefix+"AdobePro bundle",x,y,p);} @Override public boolean performClick(){return super.performClick();}};canvas.setOnTouchListener((v,e)->{if(e.getAction()==android.view.MotionEvent.ACTION_UP){v.performClick();if(expected.contains(e.getX(),e.getY()))taps++;else wrong[0]++;}return true;});h.a.setContentView(canvas);h.svc.controller().minimize();});h.in.waitForIdleSync();
  Macro m=new Macro();m.startDelay=0;Step s=new Step("TEXT_TAP");s.source="OCR";s.text="Adobe";s.timeout=5000;s.immediate=true;s.after=0;m.steps.add(s);h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"긴 줄의 일부 글자 터치");assertEquals(1,taps);assertEquals("문구 전체 중심/다른 글자 터치 없음",0,wrong[0]);
 }
}
