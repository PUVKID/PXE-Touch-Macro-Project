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
                    TextView label=findLabel(root,"기본 반복 횟수 · 회");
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

    @Test public void productLinkModeCanBeSavedOnAndOff() throws Exception {
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        WatchConfig original=WatchStore.load(h.a);
        try{
            WatchStore.save(h.a,new WatchConfig());
            java.lang.reflect.Method open=MainActivity.class.getDeclaredMethod("watchSettings");
            open.setAccessible(true);
            for(boolean enabled:new boolean[]{true,false}){
                h.main(()->{
                    try{open.invoke(h.a);}catch(ReflectiveOperationException e){throw new AssertionError(e);}
                });
                h.in.waitForIdleSync();
                h.main(()->{
                    for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){
                        Button save=root.findViewById(android.R.id.button1);
                        if(save==null||!save.isShown()||!"저장".contentEquals(save.getText()))continue;
                        TextView options=findText(root,h.a.getString(R.string.pxe_section_show,"세부 설정"));
                        assertNotNull(options);
                        options.performClick();
                        var toggle=(android.widget.CheckBox)findText(root,"공유 후 링크 확인으로 중복 방지");
                        assertNotNull(toggle);
                        assertTrue(toggle.isShown());
                        assertNotEquals(enabled,toggle.isChecked());
                        toggle.performClick();
                        assertEquals(enabled,toggle.isChecked());
                        TextView copy=findLabel(root,"링크 복사 버튼 글자");
                        assertNotNull(copy);
                        assertEquals(enabled,copy.isShown());
                        save.performClick();
                        return;
                    }
                    fail("탐지 설정 저장 버튼이 표시되어야 합니다");
                });
                assertEquals(enabled,WatchStore.load(h.a).productLinks);
            }
        }finally{WatchStore.save(h.a,original);h.end();}
    }

    private TextView findText(View root,String value){
        if(root instanceof TextView text&&value.contentEquals(text.getText()))return text;
        if(root instanceof ViewGroup group)for(int i=0;i<group.getChildCount();i++){
            TextView found=findText(group.getChildAt(i),value);
            if(found!=null)return found;
        }
        return null;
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
