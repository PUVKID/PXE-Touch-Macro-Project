package kr.yunseok.touchmacro;

import android.app.Notification;
import android.app.NotificationManager;
import android.graphics.Rect;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class DetectionLayout39Test {
    private final GuidedFlowTest h=new GuidedFlowTest();

    @Test public void sixPriorityAreasRemainClearAndPlacementIsStable() {
        Rect screen=new Rect(0,0,320,600);
        List<Rect> priorities=Arrays.asList(new Rect(0,0,200,110),new Rect(0,120,200,220),
            new Rect(0,230,200,330),new Rect(0,340,200,420),new Rect(0,430,200,510),new Rect(0,520,200,600));
        Rect candidate=DetectionPlacement.nearest(new Rect(12,230,112,390),screen,priorities);
        assertNotNull(candidate);
        assertFalse(DetectionPlacement.intersects(candidate,priorities));
        assertEquals(candidate,DetectionPlacement.nearest(candidate,screen,priorities));
        assertNull(DetectionPlacement.nearest(new Rect(12,20,112,180),screen,Arrays.asList(screen)));
    }

    @Test public void fullScreenReadsWithVisibleBadgeAndNotificationControls() throws Exception {
        h.boot();h.fixture();
        try {
            AtomicInteger taps=new AtomicInteger();
            h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
            Macro m=new Macro();m.startDelay=0;
            Step text=new Step("TEXT_TAP");text.source="OCR";text.text="안내 대상";
            text.immediate=true;text.waitForever=true;text.after=0;m.steps.add(text);
            Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);
            h.main(()->h.svc.start(m));
            h.waitFor(()->taps.get()==1,12000,"가림 없는 전체 화면 실제 OCR 클릭");
            h.main(()->{
                assertTrue(h.svc.controller().detectionEdgeBadge());
                assertEquals(2,h.svc.controller().captureMask().areas.size());
            });
            NotificationManager manager=h.a.getSystemService(NotificationManager.class);
            Notification[] ongoing=new Notification[1];
            h.waitFor(()->{
                for(android.service.notification.StatusBarNotification entry:manager.getActiveNotifications())
                    if(entry.getId()==20&&entry.getNotification().actions!=null&&entry.getNotification().getSmallIcon().getResId()==R.drawable.pxe_control_play){ongoing[0]=entry.getNotification();return true;}
                return false;
            },4000,"실행 알림");
            assertEquals(R.drawable.pxe_control_play,ongoing[0].getSmallIcon().getResId());
            Notification.Action pause=ongoing[0].actions[0],stop=ongoing[0].actions[1];
            assertEquals("일시정지 / 계속",pause.title.toString());
            assertEquals("정지",stop.title.toString());
            pause.actionIntent.send();
            h.waitFor(()->h.svc.paused,2500,"알림 일시정지");
            h.waitFor(()->{
                for(android.service.notification.StatusBarNotification n:manager.getActiveNotifications())
                    if(n.getId()==20&&n.getNotification().getSmallIcon().getResId()==R.drawable.pxe_control_pause)return true;
                return false;
            },2500,"상태 바 일시정지 아이콘");
            pause.actionIntent.send();
            h.waitFor(()->!h.svc.paused,2500,"알림 계속");
            stop.actionIntent.send();
            h.waitFor(()->!h.svc.running,2500,"알림 정지");
            assertEquals(1,taps.get());
        } finally {h.end();}
    }
}
