package kr.yunseok.touchmacro;

import android.view.Choreographer;
import android.view.View;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

final class ExpandedWidgetTrace implements Choreographer.FrameCallback {
    private final GuidedFlowTest h;
    private RunHud hud;
    private View details, root, play, pause, stop;
    private int frames, lost;
    private boolean observing;

    ExpandedWidgetTrace(GuidedFlowTest h) { this.h=h; }

    private Object field(Object owner,String name) {
        try {
            Field f=owner.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(owner);
        } catch(ReflectiveOperationException e){throw new AssertionError(e);}
    }

    void open(WatchConfig watch) {
        h.main(()->{
            h.svc.controller().close();
            Ui.prefs(h.a).edit().putBoolean("hud_details_expanded",true)
                .putString("target_words","[\"예시\",\"추가 항목\",\"긴 이름의 단축 글자\"]").commit();
            WatchStore.save(h.a,watch);
            h.svc.controller().show();
            h.svc.controller().setVisible(true);
        });
        h.in.waitForIdleSync();
        h.main(()->{
            hud=(RunHud)field(h.svc.controller(),"hud");
            details=(View)field(hud,"detailScroll");
            root=hud.gestureView();
            play=(View)field(hud,"play");
            pause=(View)field(hud,"pause");
            stop=(View)field(hud,"stop");
            assertTrue(details.isShown());
            observing=true;
            Choreographer.getInstance().postFrameCallback(this);
        });
    }

    @Override public void doFrame(long time) {
        if(!observing)return;
        frames++;
        View panel=(View)field(h.svc.controller(),"panel");
        if(panel==null||!panel.isShown()||!details.isShown()||!play.isShown()||!pause.isShown()||
                !stop.isShown()||root!=hud.gestureView()||root.getAlpha()<=0||root.getTransitionAlpha()!=1f)lost++;
        Choreographer.getInstance().postFrameCallback(this);
    }

    void verify(){
        h.main(()->{
            android.util.Log.i("PXE_HUD49_QA","frames="+frames+" lost="+lost);
            assertTrue(frames>60);
            assertEquals("펼친 위젯 또는 조작부가 사라진 프레임",0,lost);
        });
    }

    void close(){
        h.main(()->{
            observing=false;
            Choreographer.getInstance().removeFrameCallback(this);
            h.svc.controller().close();
            Ui.prefs(h.a).edit().remove("hud_details_expanded").remove("target_words").apply();
        });
    }
}
