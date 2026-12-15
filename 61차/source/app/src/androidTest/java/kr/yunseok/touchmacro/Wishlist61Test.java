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

    @Test public void skipsAlreadySavedAndMarksNewItemAfterFifteen() throws Exception{
        sameTitleScenario(false,false);
    }

    @Test public void visualOnlyWishlistUsesOcrToLocateHeart() throws Exception{
        sameTitleScenario(true,false);
    }

    @Test public void circularDetailHeartUsesVisualProductTitle() throws Exception{
        sameTitleScenario(true,true);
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

    private void sameTitleScenario(boolean visualOnly,boolean round)throws Exception{
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        AtomicBoolean first=new AtomicBoolean(true),second=new AtomicBoolean(false);
        AtomicInteger actions=new AtomicInteger(),heartTaps=new AtomicInteger();
        WatchConfig watch=new WatchConfig();
        watch.wishlistProducts=true;
        watch.targetPackage=h.a.getPackageName();
        watch.rule.text="같은 상품 제목";
        watch.rule.source="ACCESS";
        watch.rule.immediate=true;
        watch.repetitions=15;
        watch.startMs=0;watch.entryMs=300;watch.returnMs=300;
        watch.repeatGapMs=0;watch.waitForRefresh=false;watch.intervalSeconds=300;
        Macro macro=new Macro();
        macro.name="찜 상태 검사";
        Step tap=new Step("TEXT_TAP");
        tap.text="실행 확인";tap.source="ACCESS";tap.immediate=true;tap.after=0;tap.timeout=3000;
        macro.steps.add(tap);watch.macroName=macro.name;
        assertTrue(new WatchConfig(watch.json()).wishlistProducts);
        try{
            h.main(()->{
                Store.put(h.a,macro);
                h.entry.setText(watch.rule.text);
                h.entry.setOnClickListener(v->detail(h,first,actions,heartTaps,visualOnly,round));
                Button next=new Button(h.a);
                next.setText(watch.rule.text);
                ((LinearLayout)h.entry.getParent()).addView(next,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,70)));
                next.setOnClickListener(v->detail(h,second,actions,heartTaps,visualOnly,round));
                h.svc.startWatch(watch);
                h.svc.controller().setVisible(true);
            });
            h.waitFor(()->h.svc.watchCompleted==1,45000,"New product completed. "+h.svc.logText());
            assertEquals(15,actions.get());
            assertEquals(1,heartTaps.get());
            assertTrue(first.get());
            assertTrue(second.get());
            h.waitFor(()->h.svc.logText().contains("이미 찜한 상품"),10000,"Previously saved product was skipped");
            assertTrue(h.svc.logText().contains("빨간 하트 확인"));
            h.main(h.svc::stop);
            h.main(()->{if(h.detail!=null)h.detail.dismiss();});
            int skipped=countSkips(h);
            h.main(()->h.svc.startWatch(watch));
            h.waitFor(()->countSkips(h)>=skipped+2,25000,"Both saved products were skipped after restart");
            assertEquals(15,actions.get());
            assertEquals(1,heartTaps.get());
        }finally{h.end();}
    }

    private static int countSkips(GuidedFlowTest h){
        return (int)java.util.Arrays.stream(h.svc.logText().split("\\R")).filter(row->row.endsWith("이미 찜한 상품 · 목록 복귀")).count();
    }

    private static void detail(GuidedFlowTest h,AtomicBoolean saved,AtomicInteger actions,AtomicInteger heartTaps,boolean visualOnly,boolean round){
        LinearLayout body=new LinearLayout(h.a);
        body.setBackgroundColor(Color.WHITE);
        body.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row=new LinearLayout(h.a);
        row.setGravity(round?Gravity.CENTER_VERTICAL:Gravity.CENTER);
        body.addView(row,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,58)));
        View icon=new View(h.a){
            @Override protected void onDraw(Canvas canvas){
                if(round){
                    drawRing(canvas,getWidth()/2f,getHeight()/2f,Ui.dp(h.a,23),Ui.dp(h.a,2));
                    drawHeart(canvas,saved.get(),getWidth()/2f-Ui.dp(h.a,12),
                        getHeight()/2f-Ui.dp(h.a,11),Ui.dp(h.a,24));
                }else{
                    drawHeart(canvas,saved.get(),Ui.dp(h.a,4),Ui.dp(h.a,12),Ui.dp(h.a,24));
                }
            }
        };
        icon.setOnClickListener(v->{saved.set(!saved.get());heartTaps.incrementAndGet();icon.invalidate();});
        if(!round)row.addView(icon,new LinearLayout.LayoutParams(Ui.dp(h.a,36),Ui.dp(h.a,48)));
        TextView label=new TextView(h.a);
        label.setText(round?"같은 상품 제목":"찜");
        if(visualOnly)label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        label.setTextSize(23);
        label.setTextColor(0xff202020);
        if(round){
            label.setPadding(Ui.dp(h.a,12),0,0,0);
            row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(Ui.dp(h.a,50),Ui.dp(h.a,50));
            params.rightMargin=Ui.dp(h.a,6);
            row.addView(icon,params);
        }else row.addView(label);
        Button use=new Button(h.a);
        use.setText("실행 확인");
        use.setOnClickListener(v->actions.incrementAndGet());
        body.addView(use);
        h.detail=new AlertDialog.Builder(h.a).setTitle("상품 정보").setView(body).create();
        h.detail.show();
    }
}
