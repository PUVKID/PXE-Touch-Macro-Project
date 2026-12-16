package kr.yunseok.touchmacro;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class Wishlist61Test {
    private static void drawHeart(Canvas canvas,boolean saved,float x,float y,float size){
        canvas.save();
        canvas.translate(x,y);
        canvas.scale(size/24,size/24);
        Path heart=new Path();
        heart.moveTo(12,21);
        heart.cubicTo(10,19,1.7f,13.1f,1.7f,7.5f);
        heart.cubicTo(1.7f,1.9f,8,-.1f,12,5);
        heart.cubicTo(16,-.1f,22.3f,1.9f,22.3f,7.5f);
        heart.cubicTo(22.3f,13.1f,14,19,12,21);
        heart.close();
        Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
        ink.setColor(saved?0xffdf303e:0xff282828);
        ink.setStyle(saved?Paint.Style.FILL:Paint.Style.STROKE);
        ink.setStrokeWidth(1.7f);
        canvas.drawPath(heart,ink);
        canvas.restore();
    }

    @Test public void nativeClassifiesHeartAndRejectsBlankAndRectangle(){
        Bitmap image=Bitmap.createBitmap(56,40,Bitmap.Config.ARGB_8888);
        Rect box=new Rect(1,0,53,40);
        Canvas canvas=new Canvas(image);
        try{
            image.eraseColor(Color.WHITE);
            assertEquals(0,OcrNative.wishlistHeart(image,box,8,28));
            drawHeart(canvas,false,25,8,24);
            assertEquals(1,OcrNative.wishlistHeart(image,box,8,28)>>>32);
            image.eraseColor(Color.WHITE);
            drawHeart(canvas,true,25,8,24);
            assertEquals(2,OcrNative.wishlistHeart(image,box,8,28)>>>32);
            image.eraseColor(Color.WHITE);
            Paint paint=new Paint();
            paint.setColor(0xffe2293e);
            canvas.drawRect(26,10,48,28,paint);
            assertEquals(0,OcrNative.wishlistHeart(image,box,8,28));
        }finally{image.recycle();}
    }

    @Test public void savedLinkModeMigratesToWishlistWithoutChangingTiming() throws Exception{
        WatchConfig config=new WatchConfig();
        config.repeatGapMs=750;
        config.repetitions=19;
        config.entryMs=460;
        config.cooldownMs=14000;
        var saved=config.json().put("productLinks",true);
        WatchConfig migrated=new WatchConfig(saved);
        assertTrue(migrated.wishlistProducts);
        assertEquals(750,migrated.repeatGapMs);
        assertEquals(19,migrated.repetitions);
        assertEquals(460,migrated.entryMs);
        assertEquals(14000,migrated.cooldownMs);
        assertFalse(migrated.json().has("productLinks"));
    }

    @Test public void recognizesCircleAndRejectsHeartWithoutIt(){
        Bitmap image=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(image);
        Rect area=new Rect(0,0,100,100);
        try{
            for(boolean saved:new boolean[]{false,true}){
                image.eraseColor(Color.WHITE);
                drawHeart(canvas,saved,38,39,24);
                assertEquals(0,OcrNative.wishlistHeart(image,area,10,32,true));
                drawRing(canvas,50,50,24,1.5f);
                assertEquals(saved?2:1,OcrNative.wishlistHeart(image,area,10,32,true)>>>32);
            }
        }finally{image.recycle();}
    }

    private static void drawRing(Canvas canvas,float x,float y,float radius,float stroke){
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(0xffdddddd);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        canvas.drawCircle(x,y,radius,paint);
    }

}
