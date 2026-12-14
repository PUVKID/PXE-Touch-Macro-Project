package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class RepeatProgress56Test {
    @Test public void rustCurveClampsAndAdvancesMonotonically() throws Exception {
        Field field=HudViewport.class.getDeclaredField("NATIVE_AVAILABLE");
        field.setAccessible(true);
        assertTrue(field.getBoolean(null));
        assertEquals(0f,HudViewport.progressCurve(-.1f),0f);
        assertEquals(1f,HudViewport.progressCurve(1.2f),0f);
        assertEquals(.5f,HudViewport.progressCurve(.5f),.0001f);
        float previous=0;
        for(int i=1;i<=100;i++){
            float amount=HudViewport.progressCurve(i/100f);
            assertTrue(amount>previous&&amount<=1f);
            previous=amount;
        }
    }

    @Test public void barDrawsIntermediateFramesThenPulsesOnlyItsBorder() throws Exception {
        var in=InstrumentationRegistry.getInstrumentation();
        RepeatProgress[] bar={null};
        in.runOnMainSync(()->{
            bar[0]=new RepeatProgress(in.getTargetContext());
            bar[0].setLayoutParams(new android.view.ViewGroup.LayoutParams(160,16));
            bar[0].measure(View.MeasureSpec.makeMeasureSpec(160,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(16,View.MeasureSpec.EXACTLY));
            bar[0].layout(0,0,160,16);
            bar[0].sync(1,2,0,false,false,false);
            bar[0].sync(1,2,1,false,false,false);
        });
        
        Set<Integer> samples=new HashSet<>();
        int last=0;
        for(int i=0;i<7;i++){
            SystemClock.sleep(45);
            int n=pixels(in,bar[0],false)[0];
            assertTrue(n>=last&&n<=80);
            last=n;samples.add(n);
        }
        assertTrue("The fill must progress through visible intermediate widths",samples.size()>=4);
        in.runOnMainSync(()->bar[0].sync(1,2,1,true,false,false));
        int frozen=pixels(in,bar[0],false)[0];
        SystemClock.sleep(170);
        assertEquals(frozen,pixels(in,bar[0],false)[0]);
        in.runOnMainSync(()->bar[0].sync(1,2,2,false,false,true));
        SystemClock.sleep(560);
        int[] first=pixels(in,bar[0],false);
        SystemClock.sleep(205);
        int[] second=pixels(in,bar[0],false);
        assertTrue(first[0]>140);
        assertEquals(first[0],second[0]);
        assertNotEquals("The fill shows two shades across its width",first[2],first[3]);
        assertNotEquals(first[1],second[1]);

        in.runOnMainSync(()->bar[0].sync(1,2,2,false,true,false));
        assertTrue(pixels(in,bar[0],true)[0]>140);
        assertEquals(0,pixels(in,bar[0],false)[0]);
        assertEquals(0,field(bar[0],"pulseStart").getLong(bar[0]));
    }

    @Test public void realRunShowsCompletedOutlineAndErrorColor() throws Exception {
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        try{
            Macro good=new Macro();
            good.rounds=2;good.startDelay=0;good.gap=700;
            Step wait=new Step("WAIT");
            wait.duration=900;wait.after=0;
            good.steps.add(wait);
            h.main(()->{
                h.svc.controller().close();
                Ui.prefs(h.a).edit().putBoolean("hud_details_expanded",false).commit();
                h.svc.start(good);
            });
            h.waitFor(()->bar(h)!=null,6000,"Overlay and progress bar");
            RepeatProgress progress=bar(h);
            h.waitFor(()->progress.getProgress()==1,5000,"Confirmed first round");
            h.screenshot("56_progress_run.png");
            h.waitFor(()->!h.svc.running&&progress.getProgress()==2&&readLong(progress,"pulseStart")!=0,
                6000,"Completion border pulse");
            h.screenshot("56_progress_completed.png");
            Macro bad=new Macro();
            bad.startDelay=0;
            Step app=new Step("APP");
            app.packageName="kr.pxe.qa.missing";
            bad.steps.add(app);
            h.main(()->h.svc.start(bad));
            h.waitFor(()->!h.svc.running&&h.svc.status.startsWith("중단")&&readBoolean(progress,"problem"),
                6000,"Execution failure turns the bar red");
            h.screenshot("56_progress_error.png");
        }finally{
            h.end();
            h.main(()->h.svc.controller().close());
        }
    }

    private static int[] pixels(android.app.Instrumentation in,RepeatProgress bar,boolean error){
        int[] result=new int[4];
        in.runOnMainSync(()->{
            Bitmap bitmap=Bitmap.createBitmap(160,16,Bitmap.Config.ARGB_8888);
            try{
                bar.draw(new Canvas(bitmap));
                for(int x=0;x<160;x++){
                    int pixel=bitmap.getPixel(x,8);
                    int red=Color.red(pixel),blue=Color.blue(pixel);
                    if(error?red>blue+45:blue>red+55)result[0]++;
                }
                result[2]=bitmap.getPixel(40,8);
                result[3]=bitmap.getPixel(120,8);
                result[1]=bitmap.getPixel(80,1);
                assertTrue(Color.alpha(result[1])>0);
            }finally{bitmap.recycle();}
        });
        return result;
    }

    private static RepeatProgress bar(GuidedFlowTest h){
        RepeatProgress[] result={null};
        h.main(()->{
            try{
                h.svc.controller().setVisible(true);
                RunHud hud=(RunHud)field(h.svc.controller(),"hud").get(h.svc.controller());
                if(hud==null)return;
                RepeatProgress found=(RepeatProgress)field(hud,"repeatProgress").get(hud);
                if(found!=null&&found.getWidth()>0)result[0]=found;
            }catch(ReflectiveOperationException e){throw new AssertionError(e);}
        });
        return result[0];
    }

    private static Field field(Object owner,String name) throws ReflectiveOperationException {
        Field field=owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static long readLong(Object owner,String name){
        try{return field(owner,name).getLong(owner);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }

    private static boolean readBoolean(Object owner,String name){
        try{return field(owner,name).getBoolean(owner);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }
}
