package kr.yunseok.touchmacro;
import android.graphics.*;
import org.junit.Test;
import static org.junit.Assert.*;
/** 누락·잘못된 역변환·타일을 넘는 허위 문구·소유권 회귀를 검사합니다. */
public class Atlas34Test {
 private Step area(double l,double t,double r,double b){Step s=new Step();s.left=l;s.top=t;s.right=r;s.bottom=b;return s;}
 private Step[] pair(){return new Step[]{area(10,10,20,15),area(70,70,80,75)};}
 private Bitmap white(int w,int h){Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);return b;}
 private Rect marker(Bitmap bitmap,int color){
  Rect box=new Rect();int[] row=new int[bitmap.getWidth()];
  for(int y=0;y<bitmap.getHeight();y++){
   bitmap.getPixels(row,0,row.length,0,y,row.length,1);
   for(int x=0;x<row.length;x++)if(row[x]==color)box.union(x,y,x+1,y+1);
  }
  assertFalse(box.isEmpty());return box;
 }
 private Bitmap marked(){
  Bitmap raw=white(1200,2000);Canvas c=new Canvas(raw);Paint p=new Paint();
  p.setColor(Color.RED);c.drawRect(150,250,170,270,p);p.setColor(Color.BLUE);c.drawRect(870,1450,890,1470,p);
  return raw;
 }
 @Test public void separatedTilesRestoreBothOriginalCoordinatesAndOwnOneOutput(){
  Bitmap raw=marked();OcrInput in=OcrInput.prepareRegions(raw,pair());
  try{
   assertTrue(raw.isRecycled());assertFalse(in.fullScreen());assertEquals(4,in.scaleX,0);
   Rect first=marker(in.bitmap,Color.RED),second=marker(in.bitmap,Color.BLUE);
   assertTrue(in.accepts(pair()[0],first));assertTrue(in.accepts(pair()[1],second));
   assertFalse(in.accepts(pair()[0],second));assertFalse(in.accepts(pair()[1],first));
   assertEquals(new Rect(150,250,170,270),in.screen(first));
   assertEquals(new Rect(870,1450,890,1470),in.screen(second));
   assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);
  }finally{in.bitmap.recycle();}
 }
 @Test public void eachTileUsesItsOwnBackgroundInversion(){
  Bitmap raw=white(1200,2000);Canvas c=new Canvas(raw);Paint p=new Paint();p.setColor(Color.rgb(24,24,24));c.drawRect(0,0,500,500,p);
  p.setColor(Color.YELLOW);c.drawRect(150,250,170,270,p);p.setColor(Color.RED);c.drawRect(870,1450,890,1470,p);
  OcrInput in=OcrInput.prepareRegions(raw,pair());try{
   assertTrue(in.inverted);
   assertEquals(new Rect(150,250,170,270),in.screen(marker(in.bitmap,Color.BLUE)));
   assertEquals(new Rect(870,1450,890,1470),in.screen(marker(in.bitmap,Color.RED)));
  }finally{in.bitmap.recycle();}
 }
 @Test public void crossingTilesAndBlankSeparatorCannotBecomeCandidates(){
  OcrInput in=OcrInput.prepareRegions(marked(),pair());try{
   Rect first=marker(in.bitmap,Color.RED),second=marker(in.bitmap,Color.BLUE);
   Rect crossing=new Rect(first);crossing.union(second);
   assertTrue(in.screen(crossing).isEmpty());assertTrue(in.clippedWord(crossing));
   Rect gap=null;
   for(int i=1;i<128;i++){
    int x=first.centerX()+(second.centerX()-first.centerX())*i/128;
    int y=first.centerY()+(second.centerY()-first.centerY())*i/128;
    if(in.screen(new Rect(x-3,y-3,x-2,y-2)).isEmpty()
      &&in.screen(new Rect(x+2,y-3,x+3,y-2)).isEmpty()
      &&in.screen(new Rect(x-3,y+2,x-2,y+3)).isEmpty()
      &&in.screen(new Rect(x+2,y+2,x+3,y+3)).isEmpty()){gap=new Rect(x-3,y-3,x+3,y+3);break;}
   }
   assertNotNull("두 타일 사이의 빈 여백",gap);
   assertTrue(in.screen(gap).isEmpty());assertTrue(in.clippedWord(gap));
   assertFalse(in.clippedWord(first));assertFalse(in.covers(area(40,40,45,45)));
  }finally{in.bitmap.recycle();}
 }
 @Test public void duplicateSearchAreasDoNotDuplicatePixelsOrTouches(){
  Step a=pair()[0];OcrInput once=OcrInput.prepareRegions(white(1200,2000),new Step[]{a});Step[] repeated=new Step[100];java.util.Arrays.fill(repeated,a);OcrInput many=OcrInput.prepareRegions(white(1200,2000),repeated);try{assertEquals(once.inputWidth,many.inputWidth);assertEquals(once.inputHeight,many.inputHeight);assertEquals(once.screen(new Rect(300,300,360,360)),many.screen(new Rect(300,300,360,360)));}finally{once.bitmap.recycle();many.bitmap.recycle();}
 }
 @Test public void overlappingPaddingKeepsTheTwoPrioritiesIndependent(){
  Step left=area(10,10,20,15),right=area(21,10,31,15);
  OcrInput in=OcrInput.prepareRegions(white(1200,2000),new Step[]{left,right});
  try{assertTrue(in.covers(left));assertTrue(in.covers(right));assertFalse(in.covers(area(10,10,31,15)));assertFalse(in.fullScreen());}
  finally{in.bitmap.recycle();}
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
