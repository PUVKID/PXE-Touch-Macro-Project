package kr.yunseok.touchmacro;

import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ListWishlist61Test {
    @Test public void marksOnlyTheProcessedCardAfterFifteenAndBack() throws Exception{
        runCard(false,false,false,false,false);
    }

    @Test public void movedCardDoesNotStopTheWatchOrTapAnotherCard() throws Exception{
        runCard(true,false,false,false,false);
    }

    @Test public void alreadyReturnedToListDoesNotSendAnotherBack() throws Exception{
        runCard(false,true,false,false,false);
    }

    @Test public void aCancelledTapThenBackDoesNotMarkOrBackAgain() throws Exception{
        runCard(false,true,true,false,false);
    }

    @Test public void narrowerGridAndSlowReturnMarkAfterFifteenWithAndroid11CapturePacing() throws Exception{
        runCard(false,false,false,true,false);
    }

    @Test public void sixthPriorityTinyOcrExecutesFifteenAndMarksRelocatedCard() throws Exception{
        runCard(false,false,false,true,true);
    }

    @Test public void thirdPriorityAlreadySavedOnReturnDoesNotToggle() throws Exception{
        runCard(false,false,false,true,false,true,false);
    }

    @Test public void threeSavedPrioritiesRewindBeforeRefreshing() throws Exception{
        runCard(false,false,false,true,false,false,true);
    }

    private void runCard(boolean moved,boolean macroBack,boolean cancelTap,boolean emulatorLayout,boolean fullOcr)throws Exception{
        runCard(moved,macroBack,cancelTap,emulatorLayout,fullOcr,false,false);
    }

    private void runCard(boolean moved,boolean macroBack,boolean cancelTap,boolean emulatorLayout,boolean fullOcr,
            boolean savedOnReturn,boolean allSaved)throws Exception{
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        AtomicInteger actions=new AtomicInteger(),marked=new AtomicInteger(),opened=new AtomicInteger(),wrong=new AtomicInteger();
        AtomicBoolean detailOpen=new AtomicBoolean(),saved=new AtomicBoolean(),swapped=new AtomicBoolean();
        TextView[] wantedTitle=new TextView[1];
        TextView[] priorityTitles=new TextView[3];
        long[] actionTiming=new long[2];
        WatchConfig watch=new WatchConfig();
        watch.wishlistProducts=true;
        watch.targetPackage=h.a.getPackageName();
        watch.rule.text=fullOcr?"교육용번들":"같은 상품";
        watch.rule.source=fullOcr?"OCR":"ACCESS";
        watch.rule.immediate=true;
        watch.repetitions=macroBack?1:15;
        watch.startMs=0;watch.entryMs=300;watch.returnMs=300;
        watch.repeatGapMs=0;watch.waitForRefresh=true;watch.cooldownMs=60000;
        if(allSaved){watch.intervalSeconds=3;watch.settleMs=300;}
        Macro macro=new Macro();
        macro.name="목록 찜 시험";
        Step tap=new Step("TEXT_TAP");tap.text="실행 확인";tap.source=fullOcr?"OCR":"ACCESS";
        tap.immediate=!fullOcr;tap.waitForever=fullOcr;tap.after=0;tap.timeout=3000;
        macro.steps.add(tap);
        if(macroBack)macro.steps.add(new Step("BACK"));
        var gestureSource=MacroService.class.getDeclaredField("gestureSource");
        gestureSource.setAccessible(true);
        MacroService.GestureSource original=(MacroService.GestureSource)gestureSource.get(h.svc);
        var pacer=MacroService.class.getDeclaredField("capturePacer");
        pacer.setAccessible(true);
        Object originalPacer=pacer.get(h.svc);
        if(emulatorLayout&&!fullOcr)pacer.set(h.svc,new CapturePacer(0,CapturePacer.minimumForSdk(30)));
        if(cancelTap){
            AtomicInteger inputs=new AtomicInteger();
            gestureSource.set(h.svc,(MacroService.GestureSource)(description,callback,handler)->{
                if(inputs.incrementAndGet()!=2)return original.send(description,callback,handler);
                handler.post(()->callback.onCancelled(description));
                return true;
            });
        }
        watch.macroName=macro.name;
        try{
            h.main(()->{
                Store.put(h.a,macro);
                int width=h.svc.size()[0];
                LinearLayout page=new LinearLayout(h.a);
                page.setOrientation(LinearLayout.VERTICAL);
                page.setBackgroundColor(Color.WHITE);
                page.setPadding(emulatorLayout?width*58/1000:0,h.svc.size()[1]/4,0,0);
                LinearLayout row=new LinearLayout(h.a);
                page.addView(row);
                for(int i=0;i<3;i++){
                    int column=i;
                    LinearLayout cell=new LinearLayout(h.a);
                    cell.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams cellParams=new LinearLayout.LayoutParams(emulatorLayout?width*290/1000:width/3,-2);
                    if(emulatorLayout)cellParams.rightMargin=width*22/1000;
                    row.addView(cell,cellParams);
                    FrameLayout thumb=new FrameLayout(h.a);
                    cell.addView(thumb,new LinearLayout.LayoutParams(-1,width*416/1000));
                    View art=new View(h.a){
                        @Override protected void onDraw(Canvas canvas){
                            canvas.drawColor(column==1&&swapped.get()?0xff123519:0xff192b46+column*0x080703);
                        }
                    };
                    thumb.addView(art,new FrameLayout.LayoutParams(-1,-1));
                    FrameLayout.LayoutParams iconParams=new FrameLayout.LayoutParams(width*80/1000,width*67/1000,Gravity.RIGHT|Gravity.TOP);
                    iconParams.rightMargin=width*(emulatorLayout?7:25)/1000;
                    View icon=new View(h.a){
                        @Override protected void onDraw(Canvas canvas){
                            boolean active=allSaved||column==0||savedOnReturn&&column==1||saved.get()&&column==2&&savedOnReturn
                                ||!savedOnReturn&&column==1&&saved.get();
                            boolean pale=savedOnReturn&&column==2&&saved.get();
                            drawHeart(canvas,getWidth()/2f,getHeight()/2f,width*42/1000f,active,pale);
                        }
                    };
                    thumb.addView(icon,iconParams);
                    icon.setOnClickListener(v->{
                        if(allSaved||column!=(savedOnReturn?2:1)||detailOpen.get()||actions.get()!=watch.repetitions||swapped.get()){
                            wrong.incrementAndGet();return;
                        }
                        marked.incrementAndGet();
                        saved.set(!saved.get());
                        icon.invalidate();
                        actionTiming[1]=android.os.SystemClock.elapsedRealtime();
                    });
                    TextView title=new TextView(h.a);
                    title.setText(fullOcr?(column==1?"교육용번들":"다른 상품"):
                        (!savedOnReturn&&!allSaved&&column==2?"다른 상품":"같은 상품"));
                    priorityTitles[i]=title;
                    title.setTextColor(Color.BLACK);
                    if(fullOcr){
                        title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,Math.max(10,width/100));
                        if(column==1)wantedTitle[0]=title;
                    }else title.setTextSize(17);
                    title.setGravity(Gravity.CENTER);
                    cell.addView(title,new LinearLayout.LayoutParams(-1,width*55/1000));
                    title.setOnClickListener(v->{
                        opened.incrementAndGet();
                        if(allSaved||column!=(savedOnReturn?2:1)){wrong.incrementAndGet();return;}
                        Button run=new Button(h.a);
                        run.setText("실행 확인");
                        if(fullOcr)run.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                        run.setOnClickListener(v2->actions.incrementAndGet());
                        h.detail=new AlertDialog.Builder(h.a).setTitle("상세").setView(run).create();
                        detailOpen.set(true);
                        h.detail.setOnDismissListener(d->{
                            detailOpen.set(false);
                            if(savedOnReturn){saved.set(true);icon.invalidate();}
                            if(moved){swapped.set(true);art.invalidate();}
                            if(emulatorLayout){
                                row.setVisibility(View.INVISIBLE);
                                row.removeView(cell);
                                row.addView(cell,0,cellParams);
                                row.setTranslationY(width*68/1000f);
                                row.postDelayed(()->row.setVisibility(View.VISIBLE),1750);
                            }
                        });
                        h.detail.show();
                    });
                }
                h.a.setContentView(page);
            });
            h.in.waitForIdleSync();
            h.main(()->{
                if(fullOcr){
                    int[] size=h.svc.size();
                    android.graphics.Rect title=h.bounds(wantedTitle[0]);
                    for(int i=0;i<5;i++){
                        double top=12+i*2;
                        watch.priorityAreas.add(new WatchArea(14,top,36,top+1.5));
                    }
                    watch.priorityAreas.add(new WatchArea((title.centerX()-28)*100.0/size[0],
                        (title.centerY()-10)*100.0/size[1],(title.centerX()+28)*100.0/size[0],
                        (title.centerY()+10)*100.0/size[1]));
                }
                if(savedOnReturn||allSaved){
                    int[] size=h.svc.size();
                    for(TextView titleView:priorityTitles){
                        android.graphics.Rect title=h.bounds(titleView);
                        watch.priorityAreas.add(new WatchArea(title.left*100.0/size[0],title.top*100.0/size[1],
                            title.right*100.0/size[0],title.bottom*100.0/size[1]));
                    }
                }
                actionTiming[0]=android.os.SystemClock.elapsedRealtime();
                h.svc.startWatch(watch);
                h.svc.controller().setVisible(true);
            });
            if(allSaved){
                try{h.waitFor(()->h.svc.logText().contains("탐지 · 아래로 당겨 새로고침"),45000,"List sweep refresh");}
                catch(AssertionError timeout){throw new AssertionError(h.svc.logText(),timeout);}
                String log=h.svc.logText();
                int rewind=log.indexOf("지정 순위 확인 완료 · 1순위부터 다시 확인");
                int refresh=log.indexOf("탐지 · 아래로 당겨 새로고침");
                assertTrue(log,log.indexOf("3순위에서 발견")>=0&&log.indexOf("3순위에서 발견")<rewind);
                int rescanned=log.indexOf("1순위에서 발견",rewind);
                assertTrue(log,rescanned>rewind&&rescanned<refresh);
                assertEquals(0,opened.get());
                assertEquals(0,wrong.get());
                assertTrue(h.svc.running);
                return;
            }
            try{h.waitFor(()->h.svc.watchCompleted==1,fullOcr?120000:30000,"List timing");}
            catch(AssertionError timeout){throw new AssertionError(h.svc.logText(),timeout);}
            assertEquals(cancelTap?0:watch.repetitions,actions.get());
            assertEquals(1,opened.get());
            assertFalse(detailOpen.get());
            assertEquals(0,wrong.get());
            assertEquals(moved||cancelTap||savedOnReturn?0:1,marked.get());
            if(savedOnReturn){
                assertTrue(saved.get());
                assertTrue(h.svc.logText(),h.svc.logText().contains("3순위에서 발견"));
                assertTrue(h.svc.logText(),h.svc.logText().contains("이미 찜한 카드"));
            }
            assertFalse(h.a.isFinishing());
            if(cancelTap)assertTrue(h.svc.logText().contains("입력이 취소되어 찜 생략"));
            if(fullOcr){
                assertTrue(h.svc.logText().contains("6순위에서 발견"));
                assertTrue(saved.get());
                android.util.Log.i("PXE_LIST64_QA","priority=6 actions="+actions.get()+" hearts="+marked.get()
                    +" wrong="+wrong.get()+" totalToHeartMs="+(actionTiming[1]-actionTiming[0])
                    +" sharedCapture="+h.svc.logText().contains("글자 탐지 화면 사용"));
            }
            assertTrue(h.svc.running);
        }finally{gestureSource.set(h.svc,original);h.end();pacer.set(h.svc,originalPacer);}
    }

    private static void drawHeart(Canvas c,float x,float y,float w,boolean saved,boolean pale){
        c.save();c.translate(x,y);c.scale(w/25,w/25);
        Path shape=new Path();
        shape.moveTo(0,10);
        shape.cubicTo(-3,7,-12,1,-12,-4);
        shape.cubicTo(-12,-11,-5,-14,0,-7);
        shape.cubicTo(5,-14,12,-11,12,-4);
        shape.cubicTo(12,1,3,7,0,10);
        shape.close();
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(pale?0xffbf9ba4:saved?0xffdf293e:0xffffffff);
        paint.setStyle(saved?Paint.Style.FILL:Paint.Style.STROKE);
        paint.setStrokeWidth(2.2f);
        c.drawPath(shape,paint);
        if(pale){
            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            c.drawPath(shape,paint);
        }
        c.restore();
    }
}
