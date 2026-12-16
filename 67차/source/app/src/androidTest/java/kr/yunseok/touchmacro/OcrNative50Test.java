package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.Arrays;
import java.util.Random;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class OcrNative50Test {
    @Test public void rankedFrameRejectsEarlierChangesAndNewGlyphInk(){
        Bitmap original=Bitmap.createBitmap(96,72,Bitmap.Config.ARGB_8888);
        Bitmap current=Bitmap.createBitmap(96,72,Bitmap.Config.ARGB_8888);
        Rect glyph=new Rect(30,35,62,61),above=new Rect(0,0,96,35),before=new Rect(0,35,30,61);
        try{
            original.eraseColor(Color.WHITE);
            current.eraseColor(Color.WHITE);
            for(int y=42;y<54;y++)for(int x=36;x<48;x++){
                original.setPixel(x,y,Color.BLACK);
                current.setPixel(x,y,Color.BLACK);
            }
            assertTrue(OcrNative.sameRankedGlyph(original,current,glyph,above,before));
            current.setPixel(62,9,Color.DKGRAY);
            assertFalse(OcrNative.sameRankedGlyph(original,current,glyph,above,before));
            current.setPixel(62,9,Color.WHITE);
            current.setPixel(12,55,Color.DKGRAY);
            assertFalse(OcrNative.sameRankedGlyph(original,current,glyph,above,before));
            current.setPixel(12,55,Color.WHITE);
            current.setPixel(39,49,Color.WHITE);
            assertFalse(OcrNative.sameRankedGlyph(original,current,glyph,above,before));
        }finally{original.recycle();current.recycle();}
    }
    @Test public void nativeAndJavaAgreeOnOpaquePaddingAndSinglePixels() {
        Bitmap bitmap=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);
        Rect bounds=new Rect(0,0,1080,2280);
        try {
            bitmap.eraseColor(Color.WHITE);
            assertSameBounds(bitmap,bounds);
            Random random=new Random(50);
            for(int i=0;i<20;i++){
                bitmap.eraseColor(i%2==0?Color.WHITE:Color.BLACK);
                bitmap.setPixel(random.nextInt(1080),random.nextInt(2280),Color.RED);
                assertSameBounds(bitmap,bounds);
            }
            bitmap.eraseColor(0x66003311);
            assertEquals(-1,OcrNative.edgeRows(bitmap));
            assertEquals(OcrInput.trimUniformRowsJava(bitmap,bounds),OcrInput.trimUniformRows(bitmap,bounds));
        } finally {bitmap.recycle();}
    }

    @Test public void compareFullScreenPreprocessingWithSamePixels() {
        Bitmap bitmap=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);
        Rect bounds=new Rect(0,0,1080,2280);
        int samples=30;
        long[] javaNanos=new long[samples],rustNanos=new long[samples];
        try {
            bitmap.eraseColor(Color.WHITE);
            Paint paint=new Paint();
            paint.setColor(Color.BLACK);
            new Canvas(bitmap).drawRect(180,960,920,1310,paint);
            assertSameBounds(bitmap,bounds);
            for(int i=0;i<6;i++)assertSameBounds(bitmap,bounds);
            Rect expected=OcrInput.trimUniformRowsJava(bitmap,bounds);
            for(int i=0;i<samples;i++){
                if(i%2==0){
                    javaNanos[i]=measure(bitmap,bounds,expected,false);
                    rustNanos[i]=measure(bitmap,bounds,expected,true);
                }else{
                    rustNanos[i]=measure(bitmap,bounds,expected,true);
                    javaNanos[i]=measure(bitmap,bounds,expected,false);
                }
            }
            Arrays.sort(javaNanos);
            Arrays.sort(rustNanos);
            android.util.Log.i("PXE_RUST50_QA","samples="+samples+" javaMinNs="+javaNanos[0]
                    +" javaMedianNs="+((javaNanos[14]+javaNanos[15])/2)+" javaMaxNs="+javaNanos[29]
                    +" rustMinNs="+rustNanos[0]+" rustMedianNs="+((rustNanos[14]+rustNanos[15])/2)
                    +" rustMaxNs="+rustNanos[29]);
        } finally {bitmap.recycle();}
    }

    @Test public void brightnessMatchesJavaAndIsMeasuredOnTheSamePixels(){
        Bitmap image=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);
        Rect bounds=new Rect(13,301,1051,1737);
        try{
            for(int color:new int[]{Color.WHITE,Color.BLACK,Color.rgb(95,95,95),
                    Color.rgb(96,96,96),Color.RED,Color.GREEN,Color.BLUE}){
                image.eraseColor(color);
                int actual=OcrNative.sampleBackground(image,bounds);
                assertTrue(actual>=0);
                assertEquals(OcrInput.darkBackgroundJava(image,bounds),actual==1);
            }
            image.eraseColor(0x77000000);
            assertEquals(-1,OcrNative.sampleBackground(image,bounds));
            assertEquals(OcrInput.darkBackgroundJava(image,bounds),OcrInput.darkBackground(image,bounds));
            image.eraseColor(Color.DKGRAY);
            for(int i=0;i<250;i++){OcrInput.darkBackgroundJava(image,bounds);OcrInput.darkBackground(image,bounds);}
            long[] javaNs=new long[31],rustNs=new long[31];
            for(int i=0;i<javaNs.length;i++){
                long begin=System.nanoTime();
                for(int j=0;j<200;j++)assertTrue(OcrInput.darkBackgroundJava(image,bounds));
                javaNs[i]=(System.nanoTime()-begin)/200;
                begin=System.nanoTime();
                for(int j=0;j<200;j++)assertTrue(OcrInput.darkBackground(image,bounds));
                rustNs[i]=(System.nanoTime()-begin)/200;
            }
            Arrays.sort(javaNs);Arrays.sort(rustNs);
            android.util.Log.i("PXE_RUST51_QA","brightnessBatches=31 javaMedianNs="+javaNs[15]+" rustMedianNs="+rustNs[15]);
        } finally {image.recycle();}
    }

    @Test public void exactPixelComparisonRejectsEvenOneChangedPixel(){
        Bitmap original=Bitmap.createBitmap(397,305,Bitmap.Config.ARGB_8888);
        Bitmap replica=Bitmap.createBitmap(397,305,Bitmap.Config.ARGB_8888);
        try{
            original.eraseColor(Color.WHITE);
            replica.eraseColor(Color.WHITE);
            assertTrue(OcrNative.samePixels(original,replica));
            replica.setPixel(396,304,Color.BLACK);
            assertFalse(OcrNative.samePixels(original,replica));
            original.setPixel(396,304,Color.BLACK);
            assertTrue(OcrNative.samePixels(original,replica));
            replica.setPixel(0,0,Color.rgb(255,254,255));
            assertFalse(OcrNative.samePixels(original,replica));
            replica.setPixel(0,0,Color.WHITE);
            assertTrue(OcrNative.samePixels(original,replica));
        }finally{replica.recycle();original.recycle();}
    }

    @Test public void regionComparisonRejectsChangedPixelsAndGeometry(){
        Bitmap image=Bitmap.createBitmap(77,61,Bitmap.Config.ARGB_8888);
        Bitmap patch=Bitmap.createBitmap(11,7,Bitmap.Config.ARGB_8888);
        Rect region=new Rect(21,41,32,48);
        try{
            image.eraseColor(Color.WHITE);
            patch.eraseColor(Color.WHITE);
            assertTrue(OcrNative.sameRegion(patch,image,region));
            image.setPixel(0,0,Color.BLACK);
            assertTrue(OcrNative.sameRegion(patch,image,region));
            image.setPixel(31,47,Color.BLACK);
            assertFalse(OcrNative.sameRegion(patch,image,region));
            patch.setPixel(10,6,Color.BLACK);
            assertTrue(OcrNative.sameRegion(patch,image,region));
            assertFalse(OcrNative.sameRegion(patch,image,new Rect(70,59,81,66)));
        }finally{patch.recycle();image.recycle();}
    }

    @Test public void freshGlyphRegionRejectsMovedOrMissingInk(){
        Bitmap old=Bitmap.createBitmap(80,60,Bitmap.Config.ARGB_8888);
        Bitmap current=Bitmap.createBitmap(84,66,Bitmap.Config.ARGB_8888);
        Rect from=new Rect(11,12,35,32),to=new Rect(15,14,39,34);
        try{
            old.eraseColor(Color.WHITE);current.eraseColor(Color.WHITE);
            for(int y=0;y<9;y++)for(int x=0;x<7;x++){
                old.setPixel(from.left+5+x,from.top+4+y,Color.BLACK);
                current.setPixel(to.left+5+x,to.top+4+y,Color.BLACK);
            }
            current.setPixel(0,0,Color.BLACK);
            assertTrue(OcrNative.sameGlyphRegion(old,from,current,to));
            assertTrue(OcrNative.sameExactGlyphRegion(old,from,current,to));
            current.setPixel(to.left,to.top,0xfffefefe);
            assertFalse(OcrNative.sameExactGlyphRegion(old,from,current,to));
            current.setPixel(to.left,to.top,Color.WHITE);
            current.setPixel(to.left+5,to.top+4,Color.WHITE);
            assertFalse(OcrNative.sameGlyphRegion(old,from,current,to));
            assertFalse(OcrNative.sameGlyphRegion(old,from,current,new Rect(81,14,105,34)));
        }finally{old.recycle();current.recycle();}
    }

    private static void assertSameBounds(Bitmap image,Rect bounds){
        assertTrue("JNI should accept the opaque sRGB bitmap",OcrNative.edgeRows(image)>=0);
        assertEquals(OcrInput.trimUniformRowsJava(image,bounds),OcrInput.trimUniformRows(image,bounds));
    }

    private static long measure(Bitmap image,Rect bounds,Rect expected,boolean nativePath){
        long started=System.nanoTime();
        Rect result=nativePath?OcrInput.trimUniformRows(image,bounds):OcrInput.trimUniformRowsJava(image,bounds);
        long elapsed=System.nanoTime()-started;
        assertEquals(expected,result);
        return elapsed;
    }
}
