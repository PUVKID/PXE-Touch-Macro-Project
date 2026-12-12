package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.view.View;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.lang.reflect.Field;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class RepeatCounter55Test {
    @Test public void nativeScaleHandlesBothColumnsAndVerticalClipping() throws Exception {
        Field loaded=HudViewport.class.getDeclaredField("NATIVE_AVAILABLE");
        loaded.setAccessible(true);
        assertTrue(loaded.getBoolean(null));
        assertEquals(1f,HudViewport.counterScale(12,12,12,72,12,30),0.001f);
        assertEquals(.5f,HudViewport.counterScale(60,12,12,66,12,30),0.001f);
        assertEquals(.5f,HudViewport.counterScale(12,12,60,66,12,30),0.001f);
        assertEquals(.5f,HudViewport.counterScale(12,12,12,70,20,10),0.001f);
        assertEquals(0f,HudViewport.counterScale(12,12,12,0,12,10),0.001f);
    }

    @Test public void countDrawsAcrossBothColumnsInsideNarrowAndWideBoxes() {
        var instrumentation=InstrumentationRegistry.getInstrumentation();
        instrumentation.runOnMainSync(()->{
            var context=instrumentation.getTargetContext();
            RepeatCounter count=new RepeatCounter(context);
            count.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,32);
            count.setTextColor(Color.WHITE);
            Ui.font(count);
            for(int width:new int[]{82,140}){
                count.setLayoutParams(new android.view.ViewGroup.LayoutParams(width,48));
                count.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(48,View.MeasureSpec.EXACTLY));
                count.layout(0,0,width,48);
                for(String label:new String[]{"1/2","2/2","1/15","15/15","0/∞","100000/100000"}){
                    count.setText(label);
                    Bitmap bitmap=Bitmap.createBitmap(width,48,Bitmap.Config.ARGB_8888);
                    try{
                        count.draw(new Canvas(bitmap));
                        Rect ink=new Rect(width,48,0,0);
                        boolean slashVisible=false;
                        for(int y=0;y<48;y++)for(int x=0;x<width;x++){
                            if(Color.alpha(bitmap.getPixel(x,y))<48)continue;
                            if(x>=width/2-1&&x<=width/2+1)slashVisible=true;
                            ink.left=Math.min(ink.left,x);ink.right=Math.max(ink.right,x);
                            ink.top=Math.min(ink.top,y);ink.bottom=Math.max(ink.bottom,y);
                        }
                        assertTrue(label,slashVisible);
                        assertTrue(label,ink.left>0&&ink.right<width-1&&ink.top>0&&ink.bottom<47);
                        assertTrue(label,ink.left<width/2&&ink.right>width/2);
                        assertEquals(label,count.getText().toString());
                    }finally{bitmap.recycle();}
                }
            }
        });
    }

    @Test public void realWidgetShowsOneOfTwoInBothStates() throws Exception {
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        try{
            Macro macro=new Macro();
            macro.rounds=2;
            macro.startDelay=0;
            Step wait=new Step("WAIT");
            wait.duration=30000;
            macro.steps.add(wait);
            h.main(()->{
                h.svc.controller().close();
                Ui.prefs(h.a).edit().putBoolean("hud_details_expanded",false).commit();
                h.svc.start(macro);
            });
            Field hudField=FloatingController.class.getDeclaredField("hud");
            hudField.setAccessible(true);
            Field counterField=RunHud.class.getDeclaredField("counter");
            counterField.setAccessible(true);
            Field expandField=RunHud.class.getDeclaredField("expand");
            expandField.setAccessible(true);
            RepeatCounter[] count={null};
            View[] expand={null};
            h.waitFor(()->{
                h.main(()->{
                    try{
                        h.svc.controller().setVisible(true);
                        RunHud hud=(RunHud)hudField.get(h.svc.controller());
                        if(hud==null||hud.gestureView()==null)return;
                        RepeatCounter v=(RepeatCounter)counterField.get(hud);
                        if(v.isShown()&&v.getWidth()>0&&v.getText().toString().equals("1/2")){
                            count[0]=v;expand[0]=(View)expandField.get(hud);
                        }
                    }catch(Exception e){throw new AssertionError(e);}
                });
                return count[0]!=null;
            },7000,"Real widget counter reads 1/2");
            h.screenshot("55_1of2_compact.png");
            h.main(()->assertTrue(expand[0].performClick()));
            h.waitFor(()->"진행 상세 접기".contentEquals(expand[0].getContentDescription()),3000,"Expanded");
            h.screenshot("55_1of2_expanded.png");
            h.main(()->{
                assertEquals("1/2",count[0].getText().toString());
                assertTrue(count[0].getContentDescription().toString().contains("1/2"));
                assertTrue(count[0].getGlobalVisibleRect(new Rect()));
            });
        }finally{
            h.end();
            h.main(()->{
                h.svc.controller().close();
                Ui.prefs(h.a).edit().remove("hud_details_expanded").apply();
            });
        }
    }
}
