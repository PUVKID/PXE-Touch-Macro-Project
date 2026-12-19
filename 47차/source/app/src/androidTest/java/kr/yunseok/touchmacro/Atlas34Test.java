package kr.yunseok.touchmacro;
import android.graphics.*;
import org.junit.Test;
import static org.junit.Assert.*;
/** 누락·잘못된 역변환·타일을 넘는 허위 문구·소유권 회귀를 검사합니다. */
public class Atlas34Test {
 private Step area(double l,double t,double r,double b){Step s=new Step();s.left=l;s.top=t;s.right=r;s.bottom=b;return s;}
 private Step[] pair(){return new Step[]{area(10,10,20,15),area(70,70,80,75)};}
 private Bitmap white(int w,int h){Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);return b;}
 @Test public void separatedTilesRestoreBothOriginalCoordinatesAndOwnOneOutput(){
  Bitmap raw=white(1200,2000);OcrInput in=OcrInput.prepareRegions(raw,pair());
  try{assertTrue(raw.isRecycled());assertFalse(in.fullScreen());assertTrue(in.covers(pair()[0]));assertTrue(in.covers(pair()[1]));assertEquals(3,in.scaleX,0);assertEquals(new Rect(152,252,172,272),in.screen(new Rect(300,300,360,360)));int bottom=in.inputHeight;assertEquals(new Rect(872,1452,892,1472),in.screen(new Rect(300,bottom-288,360,bottom-228)));assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}
 }
 @Test public void eachTileUsesItsOwnBackgroundInversion(){
  Bitmap raw=white(1200,2000);Canvas c=new Canvas(raw);Paint p=new Paint();p.setColor(Color.rgb(24,24,24));c.drawRect(0,0,500,500,p);p.setColor(Color.WHITE);c.drawRect(150,250,170,270,p);p.setColor(Color.BLACK);c.drawRect(870,1450,890,1470,p);
  OcrInput in=OcrInput.prepareRegions(raw,pair());try{assertTrue(in.inverted);int first=in.bitmap.getPixel(310,310),last=in.bitmap.getPixel(310,in.inputHeight-278);assertTrue(Color.red(first)<16);assertTrue(Color.red(last)<16);assertEquals(255,Color.alpha(first));assertTrue(Color.red(in.bitmap.getPixel(0,0))>220);assertEquals(Color.WHITE,in.bitmap.getPixel(0,in.inputHeight-1));}finally{in.bitmap.recycle();}
 }
 @Test public void crossingTilesAndBlankSeparatorCannotBecomeCandidates(){
  OcrInput in=OcrInput.prepareRegions(white(1200,2000),pair());try{Rect crossing=new Rect(300,570,360,640),gap=new Rect(300,590,360,610);assertTrue(in.screen(crossing).isEmpty());assertTrue(in.clippedWord(crossing));assertTrue(in.screen(gap).isEmpty());assertTrue(in.clippedWord(gap));assertTrue(in.clippedWord(new Rect(-1,300,60,330)));assertFalse(in.clippedWord(new Rect(300,300,360,330)));assertFalse(in.covers(area(40,40,45,45)));}finally{in.bitmap.recycle();}
 }
 @Test public void duplicateSearchAreasDoNotDuplicatePixelsOrTouches(){
  Step a=pair()[0];OcrInput once=OcrInput.prepareRegions(white(1200,2000),new Step[]{a});Step[] repeated=new Step[100];java.util.Arrays.fill(repeated,a);OcrInput many=OcrInput.prepareRegions(white(1200,2000),repeated);try{assertEquals(once.inputWidth,many.inputWidth);assertEquals(once.inputHeight,many.inputHeight);assertEquals(once.screen(new Rect(300,300,360,360)),many.screen(new Rect(300,300,360,360)));}finally{once.bitmap.recycle();many.bitmap.recycle();}
 }
 @Test public void overlappingPaddedRegionsMergeAndCoverTheirBridge(){
  OcrInput in=OcrInput.prepareRegions(white(1200,2000),new Step[]{area(10,10,20,15),area(22,10,32,15)});try{assertTrue(in.covers(area(10,10,32,15)));assertEquals(new Rect(52,152,452,348),in.source);assertEquals(1,in.inputWidth/(double)in.inputHeight/(400.0/196.0),.01);assertFalse(in.fullScreen());}finally{in.bitmap.recycle();}
 }
 @Test public void sixSeparatedAreasKeepEveryAreaWithinPixelBudget(){
  Step[] areas=new Step[6];for(int i=0;i<6;i++)areas[i]=area(i%2==0?5:70,5+(i/2)*35,i%2==0?15:80,10+(i/2)*35);OcrInput in=OcrInput.prepareRegions(white(1200,2000),areas);try{for(Step s:areas)assertTrue(in.covers(s));assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}
 }
 @Test public void budgetBelowOneFallsBackToUnionWithoutDroppingEitherArea(){
  Step[] areas={area(0,0,46.7,100),area(53.3,0,100,100)};OcrInput in=OcrInput.prepareRegions(white(2000,2000),areas);try{assertTrue(in.fullScreen());for(Step s:areas)assertTrue(in.covers(s));assertEquals(4_000_000,(long)in.inputWidth*in.inputHeight);}finally{in.bitmap.recycle();}
 }
 @Test public void atlasAllocationFailureKeepsOriginalAliveExactlyOnce(){
  Bitmap raw=white(1200,2000);final int[] calls={0};OcrInput in=OcrInput.prepareRegions(raw,pair(),(w,h)->{calls[0]++;throw new OutOfMemoryError("제어된 atlas 할당 거절");});try{assertSame(raw,in.bitmap);assertFalse(raw.isRecycled());assertEquals(1,calls[0]);assertTrue(in.fullScreen());assertEquals(new Rect(0,0,1200,2000),in.screen(new Rect(0,0,1200,2000)));}finally{in.bitmap.recycle();}
 }
}
