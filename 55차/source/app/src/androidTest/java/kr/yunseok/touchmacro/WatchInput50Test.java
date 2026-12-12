package kr.yunseok.touchmacro;

import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class WatchInput50Test {
    @Test public void badRepetitionShowsInlineErrorAndKeepsSavedSettings() throws Exception {
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        try {
            java.lang.reflect.Method open=MainActivity.class.getDeclaredMethod("watchSettings");
            open.setAccessible(true);
            h.main(()->{
                try{open.invoke(h.a);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
            });
            h.in.waitForIdleSync();
            h.main(()->{
                for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){
                    Button save=root.findViewById(android.R.id.button1);
                    if(save==null||!save.isShown()||!"저장".contentEquals(save.getText()))continue;
                    TextView label=findLabel(root,"들어간 뒤 매크로 반복 · 회");
                    assertNotNull(label);
                    EditText repeat=root.findViewById(label.getLabelFor());
                    assertNotNull(repeat);
                    int previous=WatchStore.load(h.a).repetitions;
                    repeat.setText("0");
                    save.performClick();
                    assertEquals("반복 횟수 범위는 1~100000입니다",repeat.getError().toString());
                    assertEquals(previous,WatchStore.load(h.a).repetitions);
                    assertTrue(repeat.hasFocus());
                    root.<Button>findViewById(android.R.id.button2).performClick();
                    return;
                }
                fail("탐지 설정 저장 버튼이 표시되어야 합니다");
            });
        } finally {h.end();}
    }

    private TextView findLabel(View root,String label){
        if(root instanceof TextView text&&text.getLabelFor()!=View.NO_ID&&label.contentEquals(text.getText()))return text;
        if(root instanceof ViewGroup group){
            for(int i=0;i<group.getChildCount();i++){
                TextView found=findLabel(group.getChildAt(i),label);
                if(found!=null)return found;
            }
        }
        return null;
    }
}
