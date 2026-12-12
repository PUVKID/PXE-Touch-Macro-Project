package kr.yunseok.touchmacro;
import android.app.*;import android.os.SystemClock;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.*;import org.junit.runner.RunWith;import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class) public class KeepAliveLifecycle32Test {
 final GuidedFlowTest h=new GuidedFlowTest();
 @Before public void boot()throws Exception{h.boot();h.main(()->h.svc.controller().close());}
 @After public void end(){h.main(()->KeepAliveService.close(h.a));h.end();}
 boolean running(){ActivityManager am=(ActivityManager)h.a.getSystemService(android.content.Context.ACTIVITY_SERVICE);for(ActivityManager.RunningServiceInfo s:am.getRunningServices(100))if(s.service.getClassName().equals(KeepAliveService.class.getName()))return true;return false;}
 @Test public void pendingForegroundStartCanBeClosedAndReopenedWithoutTimeout(){
  h.main(()->{for(int i=0;i<12;i++){KeepAliveService.show(h.a);KeepAliveService.close(h.a);}});SystemClock.sleep(6500);assertFalse("취소한 서비스가 남지 않음",running());
  h.main(()->KeepAliveService.show(h.a));h.waitFor(this::running,4000,"서비스 재시작");h.main(()->{for(int i=0;i<12;i++){KeepAliveService.close(h.a);KeepAliveService.show(h.a);}KeepAliveService.close(h.a);});h.waitFor(()->!running(),4000,"서비스 종료");SystemClock.sleep(6500);assertFalse(running());assertFalse(h.a.isDestroyed());
 }
}
