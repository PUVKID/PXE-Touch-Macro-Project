package kr.yunseok.touchmacro;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.io.File;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ProductPhoto66Test {
    @Test public void rejectsADistractorAndFindsTheRegisteredPhotoAtTheNewSize() {
        Bitmap target=art(168,240,false);
        Bitmap other=art(168,240,true);
        Bitmap screen=Bitmap.createBitmap(720,1280,Bitmap.Config.ARGB_8888);
        try{
            Canvas canvas=new Canvas(screen);
            canvas.drawColor(Color.WHITE);
            Rect wanted=new Rect(279,256,488,555);
            Rect distractor=new Rect(47,256,256,555);
            Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(other,null,distractor,paint);
            assertNull(OcrNative.productPhoto(screen,target,new Rect(0,190,267,655),1));
            assertNull(OcrNative.productPhoto(screen,target,new Rect(0,190,720,655),1));
            canvas.drawBitmap(target,null,wanted,paint);
            Rect match=OcrNative.productPhoto(screen,target,new Rect(260,551,515,585),1);
            assertNotNull(match);
            assertTrue(match.toString(),Math.abs(wanted.centerX()-match.centerX())<=12);
            assertTrue(match.toString(),Math.abs(wanted.centerY()-match.centerY())<=15);
            assertNull(OcrNative.productPhoto(screen,target,new Rect(0,190,720,655),2));
        }finally{screen.recycle();other.recycle();target.recycle();}
    }

    @Test public void photoOnlyRunsFifteenAndMarksTheRelocatedCard() throws Exception{
        runPhotoWatch(WatchConfig.PHOTO_ONLY,false,false);
    }

    @Test public void combinedModeFindsThePhotoWhenItsTextIsAbsent() throws Exception{
        runPhotoWatch(WatchConfig.TEXT_OR_PHOTO,false,false);
    }

    @Test public void combinedModeProcessesTextAndPhotoInPriorityOrderWithoutRefreshingBetween() throws Exception{
        runPhotoWatch(WatchConfig.TEXT_OR_PHOTO,true,false);
    }

    @Test public void compactPhotoRunsAndMarksAfterReturning() throws Exception{
        runPhotoWatch(WatchConfig.PHOTO_ONLY,false,true);
    }

    @Test public void smallPhotoInSixthPriorityRunsWithoutAnEarlierMatch() throws Exception{
        runPhotoWatch(WatchConfig.PHOTO_ONLY,false,true,5);
    }

    private void runPhotoWatch(int mode,boolean bothTargets,boolean compact)throws Exception{
        runPhotoWatch(mode,bothTargets,compact,0);
    }

    private void runPhotoWatch(int mode,boolean bothTargets,boolean compact,int blankRanks)throws Exception{
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        Set<String> original=new HashSet<>();
        for(File file:ProductPhotos.files(h.a))original.add(file.getName());
        Bitmap target=art(168,240,false),other=art(168,240,true);
        AtomicInteger opened=new AtomicInteger(),actions=new AtomicInteger(),marked=new AtomicInteger(),wrong=new AtomicInteger();
        AtomicInteger textMarked=new AtomicInteger();
        AtomicBoolean markedState=new AtomicBoolean();
        AtomicBoolean textSaved=new AtomicBoolean();
        int[] size=h.svc.size();
        FrameLayout[] thumbnail=new FrameLayout[1];
        TextView[] textLabel=new TextView[1];
        WatchConfig watch=new WatchConfig();
        watch.wishlistProducts=true;
        watch.photoMode=mode;
        watch.targetPackage=h.a.getPackageName();
        watch.rule.text=bothTargets?"글자로 찾는 상품":"목록에 없는 글자";
        watch.rule.source="ACCESS";
        watch.rule.immediate=true;
        watch.startMs=0;
        watch.entryMs=300;
        watch.returnMs=300;
        watch.repeatGapMs=0;
        watch.cooldownMs=60000;
        Macro routine=new Macro();
        routine.name="상품 사진 찜 검사";
        Step tap=new Step("TEXT_TAP");
        tap.text="실행 확인";
        tap.source="ACCESS";
        tap.after=0;
        tap.immediate=true;
        routine.steps.add(tap);
        watch.macroName=routine.name;
        try{
            ProductPhotos.save(h.a,target);
            assertEquals(mode,new WatchConfig(watch.json()).photoMode);
            h.main(()->{
                Store.put(h.a,routine);
                FrameLayout page=new FrameLayout(h.a);
                page.setBackgroundColor(Color.WHITE);
                int width=size[0],height=size[1];
                FrameLayout wanted=thumbnail[0]=card(h,page,target,width*37/100,height/3,
                    width,compact,markedState,()->{
                        if(actions.get()!=(bothTargets?30:15)||!markedState.compareAndSet(false,true))wrong.incrementAndGet();
                        else marked.incrementAndGet();
                    });
                FrameLayout distractor=card(h,page,other,width*6/100,height/3,width,compact,textSaved,()->{
                    if(!bothTargets||actions.get()!=15||!textSaved.compareAndSet(false,true))wrong.incrementAndGet();
                    else textMarked.incrementAndGet();
                });
                distractor.setOnClickListener(v->wrong.incrementAndGet());
                if(bothTargets){
                    TextView label=textLabel[0]=new TextView(h.a);
                    label.setText(watch.rule.text);
                    label.setTextSize(13);
                    label.setTextColor(Color.BLACK);
                    label.setGravity(Gravity.CENTER);
                    FrameLayout.LayoutParams labelBox=new FrameLayout.LayoutParams(width*29/100,width*55/1000);
                    labelBox.leftMargin=width*6/100;
                    labelBox.topMargin=height/3+width*416/1000;
                    page.addView(label,labelBox);
                    label.setOnClickListener(v->openActionDialog(h,actions,"글자 상품 상세",null));
                }
                wanted.setOnClickListener(v->{
                    opened.incrementAndGet();
                    if(bothTargets&&textMarked.get()!=1)wrong.incrementAndGet();
                    openActionDialog(h,actions,"상품 사진 상세",()->{
                        FrameLayout.LayoutParams moved=(FrameLayout.LayoutParams)wanted.getLayoutParams();
                        moved.leftMargin=width*68/100;
                        moved.topMargin=height/3+width/20;
                        wanted.setLayoutParams(moved);
                    });
                });
                h.a.setContentView(page);
            });
            h.in.waitForIdleSync();
            h.main(()->{
                if(bothTargets){
                    Rect label=h.bounds(textLabel[0]);
                    watch.priorityAreas.add(new WatchArea(label.left*100.0/size[0],label.top*100.0/size[1],
                        label.right*100.0/size[0],label.bottom*100.0/size[1]));
                }
                for(int i=0;i<blankRanks;i++)
                    watch.priorityAreas.add(new WatchArea(38,12+i*2,64,13+i*2));
                Rect box=h.bounds(thumbnail[0]);
                watch.priorityAreas.add(new WatchArea((box.left-4)*100.0/size[0],(box.top-4)*100.0/size[1],
                    (box.right+4)*100.0/size[0],(box.bottom+4)*100.0/size[1]));
                h.svc.startWatch(watch);
                h.svc.controller().setVisible(true);
            });
            try{h.waitFor(()->h.svc.watchCompleted>=(bothTargets?2:1),50000,"Photo wishlist cycle");}
            catch(AssertionError error){throw new AssertionError(h.svc.logText(),error);}
            assertEquals(h.svc.logText(),1,opened.get());
            assertEquals(h.svc.logText(),bothTargets?30:15,actions.get());
            assertEquals(h.svc.logText(),1,marked.get());
            assertEquals(h.svc.logText(),bothTargets?1:0,textMarked.get());
            assertEquals(h.svc.logText(),0,wrong.get());
            assertTrue(h.svc.logText(),h.svc.logText().contains((watch.areaCount())+"순위에서 발견 · 상품 사진"));
            if(bothTargets)assertFalse(h.svc.logText(),h.svc.logText().contains("탐지 · 아래로 당겨 새로고침"));
            Log.i("PXE_PHOTO66_QA","mode="+mode+" actions="+actions.get()+" marked="+marked.get()+" wrong="+wrong.get()
                +" textMarked="+textMarked.get()+" compact="+compact);
        }finally{
            h.end();
            for(File file:ProductPhotos.files(h.a))if(!original.contains(file.getName()))ProductPhotos.remove(h.a,file.getName());
            target.recycle();other.recycle();
        }
    }

    private static void openActionDialog(GuidedFlowTest h,AtomicInteger actions,String title,Runnable onReturn){
        Button action=new Button(h.a);
        action.setText("실행 확인");
        action.setOnClickListener(view->actions.incrementAndGet());
        h.detail=new AlertDialog.Builder(h.a).setTitle(title).setView(action).create();
        if(onReturn!=null)h.detail.setOnDismissListener(dialog->onReturn.run());
        h.detail.show();
    }

    private static FrameLayout card(GuidedFlowTest h,FrameLayout page,Bitmap bitmap,int x,int y,int width,
            boolean compact,AtomicBoolean saved,Runnable clickHeart){
        FrameLayout cell=new FrameLayout(h.a);
        int thumbnailWidth=width*(compact?13:29)/100;
        FrameLayout.LayoutParams box=new FrameLayout.LayoutParams(thumbnailWidth,thumbnailWidth*10/7);
        box.leftMargin=x;box.topMargin=y;
        page.addView(cell,box);
        View art=new View(h.a){
            final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
            @Override protected void onDraw(Canvas canvas){
                canvas.drawBitmap(bitmap,null,new Rect(0,0,getWidth(),getHeight()),paint);
            }
        };
        cell.addView(art,new FrameLayout.LayoutParams(-1,-1));
        View heart=new View(h.a){
            @Override protected void onDraw(Canvas canvas){
                float w=thumbnailWidth*145/1000f;
                canvas.save();
                canvas.translate(getWidth()/2f,getHeight()/2f);
                canvas.scale(w/25,w/25);
                Path path=new Path();
                path.moveTo(0,10);
                path.cubicTo(-3,7,-12,1,-12,-4);
                path.cubicTo(-12,-11,-5,-14,0,-7);
                path.cubicTo(5,-14,12,-11,12,-4);
                path.cubicTo(12,1,3,7,0,10);
                path.close();
                Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
                ink.setColor(saved.get()?0xffdf293e:Color.WHITE);
                ink.setStyle(saved.get()?Paint.Style.FILL:Paint.Style.STROKE);
                ink.setStrokeWidth(2.2f);
                canvas.drawPath(path,ink);
                canvas.restore();
            }
        };
        FrameLayout.LayoutParams corner=new FrameLayout.LayoutParams(thumbnailWidth*275/1000,thumbnailWidth*231/1000,Gravity.RIGHT|Gravity.TOP);
        corner.rightMargin=thumbnailWidth*24/1000;
        cell.addView(heart,corner);
        heart.setOnClickListener(v->{clickHeart.run();heart.invalidate();});
        return cell;
    }

    private static Bitmap art(int width,int height,boolean distractor){
        Bitmap bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        Canvas canvas=new Canvas(bitmap);
        canvas.drawColor(distractor?0xff16493c:0xff142342);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(distractor?0xff77358a:0xff326eae);
        canvas.drawRect(width*.09f,height*.16f,width*.73f,height*.46f,paint);
        paint.setColor(distractor?0xff1464b2:0xffe4aa47);
        canvas.drawCircle(width*.45f,height*.62f,width*.27f,paint);
        paint.setColor(distractor?0xffb55620:0xffbb574b);
        canvas.drawRect(width*.57f,height*.66f,width*.91f,height*.94f,paint);
        return bitmap;
    }
}
