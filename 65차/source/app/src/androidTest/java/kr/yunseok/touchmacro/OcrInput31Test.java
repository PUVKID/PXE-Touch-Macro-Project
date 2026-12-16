package kr.yunseok.touchmacro;
import android.graphics.*;
import org.junit.*;
import static org.junit.Assert.*;
/** 실제 비트맵 소유권·정수 반올림·부분 화면 증거 범위를 검사합니다. */
public class OcrInput31Test {
 @Test public void darkBackgroundIsInvertedInTheSameOutputWithoutChangingAlpha(){
  Bitmap raw=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);raw.eraseColor(Color.rgb(24,24,24));Canvas c=new Canvas(raw);Paint p=new Paint();p.setColor(Color.WHITE);c.drawRect(350,470,360,480,p);Step scope=new Step();scope.left=30;scope.right=55;scope.top=26;scope.bottom=33;OcrInput input=OcrInput.prepare(raw,scope);
  try{assertTrue(input.inverted);assertTrue(raw.isRecycled());assertTrue(Color.red(input.bitmap.getPixel(0,0))>220);int x=(int)((355-input.source.left)*input.scaleX),y=(int)((475-input.source.top)*input.scaleY);int ink=input.bitmap.getPixel(x,y);assertTrue(Color.red(ink)<16);assertEquals(255,Color.alpha(ink));}finally{input.bitmap.recycle();}
 }
 @Test public void allocationFailureReusesTheSameLiveOriginalWithoutAnotherCapture(){
  Bitmap original=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Step scope=new Step();scope.left=30;scope.right=55;scope.top=26;scope.bottom=65;
  final int[] calls={0};OcrInput input=OcrInput.prepare(original,scope,(w,h)->{calls[0]++;throw new OutOfMemoryError("제어된 할당 거절");});
  try{assertSame(original,input.bitmap);assertFalse(original.isRecycled());assertEquals(1,calls[0]);assertEquals(new Rect(0,0,960,1600),input.source);assertEquals(1,input.scaleX,0);assertEquals(1,input.scaleY,0);assertTrue(input.covers(new Step()));}finally{input.bitmap.recycle();}assertTrue(original.isRecycled());
 }
 @Test public void regionOwnsOneOutputAndRestoresCoordinates(){
  Bitmap original=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Step s=new Step();s.left=30;s.right=55;s.top=26;s.bottom=65;
  OcrInput input=OcrInput.prepare(original,s);try{assertTrue(original.isRecycled());assertTrue(input.covers(s));assertTrue(input.scaleX>=1&&input.scaleX<=3);Rect local=new Rect(100,100,200,160);Rect screen=input.screen(local);assertEquals(input.source.left+(int)Math.floor(100/input.scaleX),screen.left);assertEquals(input.source.top+(int)Math.floor(100/input.scaleY),screen.top);assertEquals((int)Math.ceil(200/input.scaleX)-(int)Math.floor(100/input.scaleX),screen.width());assertTrue(input.screen(new Rect(-5000,-5000,-4000,-4000)).isEmpty());assertTrue((long)input.bitmap.getWidth()*input.bitmap.getHeight()<=OcrInput.MAX_PIXELS);}finally{input.bitmap.recycle();}
 }
 @Test public void fullScreenRetainsAllEdgesAndLimitsEnlargement(){
  Bitmap original=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);OcrInput input=OcrInput.prepare(original,new Step());try{assertEquals(new Rect(0,0,1080,2280),input.source);assertTrue(input.scaleX>=1);assertTrue((long)input.bitmap.getWidth()*input.bitmap.getHeight()<=OcrInput.MAX_PIXELS);Rect mapped=input.screen(new Rect(0,0,input.bitmap.getWidth(),input.bitmap.getHeight()));assertEquals(new Rect(0,0,1080,2280),mapped);}finally{input.bitmap.recycle();}
 }
 @Test public void croppedWordEdgesCannotCreateFalseStandaloneWords(){
  Step s=new Step();s.left=40;s.right=50;s.top=40;s.bottom=50;OcrInput input=OcrInput.prepare(Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888),s);
  try{assertTrue(input.clippedWord(new Rect(1,100,80,130)));assertFalse(input.clippedWord(new Rect(20,100,80,130)));Step other=new Step();other.left=0;other.right=10;assertFalse(input.covers(other));}finally{input.bitmap.recycle();}
 }
 @Test public void priorityUnionContainsEveryConfiguredArea(){
  Step first=new Step(),second=new Step();first.left=15;first.right=25;first.top=30;first.bottom=40;second.left=70;second.right=85;second.top=60;second.bottom=75;
  Step scope=OcrInput.union(new Step[]{first,second});assertEquals(15,scope.left,0);assertEquals(85,scope.right,0);OcrInput input=OcrInput.prepare(Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888),scope);
  try{assertTrue(input.covers(first));assertTrue(input.covers(second));}finally{input.bitmap.recycle();}
 }
}
