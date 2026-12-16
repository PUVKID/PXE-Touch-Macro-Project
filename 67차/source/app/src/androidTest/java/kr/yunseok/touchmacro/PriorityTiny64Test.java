package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.app.AlertDialog;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class PriorityTiny64Test {
    private static final String[] WORDS={"교육용번들","Adobe","1234567890","설치대행","A-12","어도비"};

    @Test public void nativeAtlasKeepsJavaScaleAndColumnSelection() throws Exception{
        var javaLayout=OcrInput.class.getDeclaredMethod("chooseAtlasLayoutJava",
            java.util.List.class,double[].class,double.class);
        javaLayout.setAccessible(true);
        java.util.Random random=new java.util.Random(67);
        int layouts=0;
        for(int sample=0;sample<600;sample++){
            int count=2+random.nextInt(5);
            java.util.List<android.graphics.Rect> regions=new java.util.ArrayList<>();
            double[] limits=new double[count];
            double scale=sample%2==0?5.25:6;
            for(int i=0;i<count;i++){
                regions.add(new android.graphics.Rect(0,0,25+random.nextInt(1600),20+random.nextInt(1100)));
                limits[i]=new double[]{1,3,3.25,scale}[random.nextInt(4)];
            }
            Object expected=javaLayout.invoke(null,regions,limits,scale);
            long choice=OcrNative.atlasLayout(regions,limits,scale,32,OcrInput.MAX_PIXELS);
            if(expected==null){assertEquals(0L,choice);continue;}
            layouts++;
            var factor=expected.getClass().getDeclaredField("factor");
            var widths=expected.getClass().getDeclaredField("columnWidths");
            factor.setAccessible(true);
            widths.setAccessible(true);
            assertEquals(((int[])widths.get(expected)).length,(int)(choice>>>56));
            assertEquals(Double.doubleToRawLongBits(factor.getDouble(expected)),
                (choice&0x00ff_ffff_ffff_ffffL)+Double.doubleToRawLongBits(1));
        }
        assertEquals(441,layouts);
    }

    @Test public void nearbyBoxesKeepTheirOwnTinyKoreanEnglishNumberAndSymbolResults() throws Exception{
        boolean current;
        try{OcrInput.class.getDeclaredMethod("accepts",Step.class,Rect.class);current=true;}
        catch(NoSuchMethodException baseline){current=false;}
        scanTinyBoxes(current,0);
    }

    @Test public void comparesSmallerAtlasScalesForSpeedAtTheSameAccuracy() throws Exception{
        for(double scale:new double[]{3.25,3.5,3.75,4.0})scanTinyBoxes(true,scale);
    }

    private void scanTinyBoxes(boolean current,double scale)throws Exception{
        try(var recognizer=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build())){
            int supported=0,correct=0;
            for(int font:new int[]{8,9,10,12,14})for(boolean dark:new boolean[]{false,true}){
                Bitmap screen=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);
                Canvas canvas=new Canvas(screen);
                canvas.drawColor(dark?0xff181818:Color.WHITE);
                Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
                ink.setColor(dark?Color.WHITE:Color.BLACK);
                ink.setTextSize(font);
                Step[] steps=new Step[WORDS.length];
                Rect[] positions=new Rect[WORDS.length];
                for(int i=0;i<WORDS.length;i++){
                    int x=215+(i%2)*114, y=425+(i/2)*36;
                    canvas.drawText(WORDS[i],x,y,ink);
                    Rect box=new Rect(x-4,y-font-4,x+96,y+6);
                    positions[i]=box;
                    Step step=steps[i]=new Step("TEXT_TAP");
                    step.left=box.left*100.0/960;step.right=box.right*100.0/960;
                    step.top=box.top*100.0/1600;step.bottom=box.bottom*100.0/1600;
                }
                long start=SystemClock.elapsedRealtime();
                OcrInput input=scale==0?OcrInput.prepareRegions(screen,steps):OcrInput.prepareRegions(screen,steps,
                    (width,height)->Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888),scale);
                int hits=0;
                try{
                    OcrSearchIndex index=new OcrSearchIndex(Tasks.await(
                        recognizer.process(InputImage.fromBitmap(input.bitmap,0)),30,TimeUnit.SECONDS));
                    for(int i=0;i<WORDS.length;i++)for(MacroService.Hit hit:index.find(WORDS[i])){
                        if(current&&!input.accepts(steps[i],hit.rect))continue;
                        Rect mapped=input.screen(hit.rect);
                        if(!mapped.isEmpty()&&positions[i].contains(mapped.centerX(),mapped.centerY())){hits++;break;}
                    }
                    assertTrue((long)input.inputWidth*input.inputHeight<=OcrInput.MAX_PIXELS);
                    Log.i("PXE_TINY64_QA","scale="+scale+" font="+font+" dark="+dark+" hits="+hits
                        +" total=6 input="+input.inputWidth+"x"+input.inputHeight+" ms="+(SystemClock.elapsedRealtime()-start));
                }finally{input.bitmap.recycle();}
                supported+=6;correct+=hits;
            }
            if(current&&scale==0)assertEquals(supported,correct);
        }
    }

    @Test public void sixPrioritySlotsChooseTheFirstVisibleSmallTextEvenWhenScreenOrderDiffers() throws Exception{
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        AtomicInteger chosen=new AtomicInteger(-1);
        TextView[] labels=new TextView[6];
        int[] size=h.svc.size();
        WatchConfig watch=new WatchConfig();
        watch.targetPackage=h.a.getPackageName();
        watch.rule.text="교육용번들";
        watch.rule.source="OCR";
        watch.rule.immediate=true;
        watch.repetitions=1;
        watch.startMs=0;
        watch.entryMs=300;
        watch.returnMs=300;
        watch.waitForRefresh=true;
        watch.cooldownMs=60000;
        Macro routine=new Macro();
        routine.name="6순위 글자 검증";
        Step hold=new Step("WAIT");
        hold.duration=100;
        hold.after=0;
        routine.steps.add(hold);
        watch.macroName=routine.name;
        try{
            h.main(()->{
                Store.put(h.a,routine);
                FrameLayout page=new FrameLayout(h.a);
                page.setBackgroundColor(Color.WHITE);
                for(int i=0;i<labels.length;i++){
                    int priority=i;
                    TextView label=labels[i]=new TextView(h.a);
                    label.setGravity(Gravity.CENTER);
                    label.setTextSize(TypedValue.COMPLEX_UNIT_PX,11);
                    label.setTextColor(Color.BLACK);
                    label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    FrameLayout.LayoutParams box=new FrameLayout.LayoutParams(106,27);
                    box.leftMargin=(int)(size[0]*(i%2==0?.17:.49));
                    box.topMargin=(int)(size[1]*.42)-(i/2)*Math.max(68,size[1]/24);
                    page.addView(label,box);
                    label.setOnClickListener(view->{
                        chosen.compareAndSet(-1,priority);
                        h.detail=new AlertDialog.Builder(h.a).setMessage("구역 확인").create();
                        h.detail.setOnDismissListener(d->h.detail=null);
                        h.detail.show();
                    });
                }
                h.a.setContentView(page);
            });
            h.in.waitForIdleSync();
            h.main(()->{
                for(TextView label:labels){
                    Rect bounds=h.bounds(label);
                    watch.priorityAreas.add(new WatchArea(bounds.left*100.0/size[0],bounds.top*100.0/size[1],
                        bounds.right*100.0/size[0],bounds.bottom*100.0/size[1]));
                }
            });
            for(int i=0;i<labels.length;i++){
                int expected=i;
                chosen.set(-1);
                h.main(()->{
                    watch.rule.immediate=(expected%2==0);
                    for(int j=0;j<labels.length;j++)labels[j].setText(j>=expected?watch.rule.text:"다른글자");
                });
                h.in.waitForIdleSync();
                h.main(()->h.svc.startWatch(watch));
                h.waitFor(()->h.svc.watchCompleted==1,20000,"선택 순위 "+(i+1));
                assertEquals(i,chosen.get());
                assertTrue(h.svc.logText().contains((i+1)+"순위에서 발견"));
                h.waitFor(()->h.detail==null,2500,"테스트 상세 화면 복귀");
                h.main(()->h.svc.stop());
                h.in.waitForIdleSync();
            }
        }finally{h.end();}
    }
}
