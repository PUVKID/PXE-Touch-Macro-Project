package kr.yunseok.touchmacro;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Rect;
import android.text.Layout;
import android.view.*;
import android.widget.*;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** 해상도와 글꼴 배율은 실행자가 설정하며, 현재 기기 구성의 실제 배치를 검사합니다. */
@RunWith(AndroidJUnit4.class)
public class ResponsiveUi28Test {
    private final GuidedFlowTest h=new GuidedFlowTest();
    private AlertDialog dialog;
    private int originalTheme;
    private int measuredText;

    @Before public void boot() throws Exception {
        h.boot();originalTheme=Ui.prefs(h.a).getInt("theme",0);
        h.main(()->{SetupFlow.finished(h.a);h.svc.controller().close();});
    }
    @After public void end(){
        h.main(()->{if(dialog!=null)dialog.dismiss();View editor=editorRoot();if(editor!=null){Button cancel=editor.findViewById(android.R.id.button2);if(cancel!=null)cancel.performClick();}Ui.prefs(h.a).edit().putInt("theme",originalTheme).apply();});h.end();
    }
    private void set(String name,Object value){try{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);f.set(h.a,value);}catch(Exception e){throw new AssertionError(e);}}
    private void render(){try{Method m=MainActivity.class.getDeclaredMethod("render");m.setAccessible(true);m.invoke(h.a);}catch(Exception e){throw new AssertionError(e);}}
    private void theme(int value){
        h.main(()->Ui.prefs(h.a).edit().putInt("theme",value).apply());
        h.a=(MainActivity)h.in.startActivitySync(new Intent(h.in.getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));h.in.waitForIdleSync();
    }
    private String configuration(){android.content.res.Configuration c=h.a.getResources().getConfiguration();return c.screenWidthDp+"x"+c.screenHeightDp+"_font"+c.fontScale;}

    private void measure(View view,boolean horizontalScroll){
        if(view.getVisibility()!=View.VISIBLE||view.getWidth()==0||view.getHeight()==0)return;
        boolean scrolling=horizontalScroll||view instanceof HorizontalScrollView;
        if(view instanceof TextView){
            TextView text=(TextView)view;Layout lines=text.getLayout();
            if(lines!=null&&text.length()>0){
                measuredText++;String label=text.getText().toString();
                int visibleLines=Math.min(lines.getLineCount(),text.getMaxLines());
                if(!(text instanceof EditText)&&visibleLines>0){
                    assertTrue("글자 세로 잘림: "+label,lines.getLineBottom(visibleLines-1)<=text.getHeight()-text.getCompoundPaddingTop()-text.getCompoundPaddingBottom()+1);
                    // getLineWidth는 줄 끝 공백까지 포함하므로 가시 문자는 getLineMax로 검사합니다.
                    // https://developer.android.com/reference/android/text/Layout#getLineMax(int)
                    if(!scrolling&&text.getEllipsize()==null){for(int i=0;i<visibleLines;i++){
                        int available=text.getWidth()-text.getCompoundPaddingLeft()-text.getCompoundPaddingRight();
                        float visibleWidth=lines.getLineMax(i),withWhitespace=lines.getLineWidth(i);
                        if(withWhitespace>available+2)android.util.Log.i("PXE_UI_QA","width diagnostic: visible="+visibleWidth+", whitespace="+withWhitespace+", available="+available+", line="+i+", text="+label);
                        assertTrue("글자 가로 잘림: "+label+" visible="+visibleWidth+" whitespace="+withWhitespace+" available="+available,visibleWidth<=available+2);
                    }}
                }
            }
        }
        if(view instanceof ViewGroup){ViewGroup parent=(ViewGroup)view;for(int i=0;i<parent.getChildCount();i++){
            View child=parent.getChildAt(i);if(child.getVisibility()!=View.VISIBLE)continue;
            if(!scrolling&&!(parent instanceof Spinner)){assertTrue("자식 왼쪽 이탈: "+child,child.getLeft()>=-1);assertTrue("자식 오른쪽 이탈: "+child,child.getRight()<=parent.getWidth()+1);}
            measure(child,scrolling);
        }}
    }
    private void check(View root){measuredText=0;measure(root,false);assertTrue("실제 글자 측정 없음",measuredText>3);}

    private View editorRoot(){
        for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){
            Button apply=root.findViewById(android.R.id.button1);
            if(root.isShown()&&apply!=null&&"적용".contentEquals(apply.getText()))return root;
        }
        return null;
    }
    private <T extends View> T first(View root,Class<T> type){
        if(type.isInstance(root))return type.cast(root);
        if(root instanceof ViewGroup){ViewGroup group=(ViewGroup)root;for(int i=0;i<group.getChildCount();i++){T found=first(group.getChildAt(i),type);if(found!=null)return found;}}
        return null;
    }
    private Button labelledButton(View root,String label){
        if(root instanceof Button&&label.contentEquals(((Button)root).getText()))return (Button)root;
        if(root instanceof ViewGroup){ViewGroup group=(ViewGroup)root;for(int i=0;i<group.getChildCount();i++){Button found=labelledButton(group.getChildAt(i),label);if(found!=null)return found;}}
        return null;
    }
    private void fieldSpacing(View view){
        if(view.getVisibility()!=View.VISIBLE)return;
        if(view instanceof EditText){
            assertEquals("입력칸 왼쪽 여백",Ui.dp(h.a,16),view.getPaddingLeft());
            assertEquals("입력칸 오른쪽 여백",Ui.dp(h.a,16),view.getPaddingRight());
            assertEquals("입력칸 위쪽 여백",Ui.dp(h.a,12),view.getPaddingTop());
            assertEquals("입력칸 아래쪽 여백",Ui.dp(h.a,12),view.getPaddingBottom());
            assertTrue("입력칸 최소 높이",view.getHeight()>=Ui.dp(h.a,48));
        }
        if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++)fieldSpacing(group.getChildAt(i));}
    }
    private void editorGeometry(String type){
        View root=editorRoot();assertNotNull(type+" 실제 편집창",root);check(root);fieldSpacing(root);
        Rect frame=new Rect();root.getWindowVisibleDisplayFrame(frame);
        for(int id:new int[]{android.R.id.button1,android.R.id.button2}){
            Button action=root.findViewById(id);assertNotNull(type+" 확인/취소",action);
            assertTrue(type+" 버튼이 창 밖: "+h.bounds(action)+" / "+frame,frame.contains(h.bounds(action)));
            assertTrue(type+" 버튼 최소 높이",action.getHeight()>=Ui.dp(h.a,48));
        }
    }

    @Test public void everyStepEditorFitsAndCancelPreservesOriginal() throws Exception {
        assertEquals("동작 종류 전체",22,Step.TYPES.length);
        int inspected=0;
        for(int mode:new int[]{1,2}){
            theme(mode);
            for(String type:Step.TYPES){
                Step original=new Step(type);if(original.textAction()||"INPUT".equals(type))original.text="한글 편집창의 긴 입력 내용 확인";if("APP".equals(type))original.packageName=h.a.getPackageName();
                Macro macro=new Macro();macro.steps.add(original);String before=original.json().toString(),macroBefore=macro.json().toString(),saved=Store.load(h.a).json().toString();
                h.main(()->{set("macro",macro);try{Method edit=MainActivity.class.getDeclaredMethod("edit",Step.class);edit.setAccessible(true);edit.invoke(h.a,original);}catch(Exception e){throw new AssertionError(type,e);}});h.in.waitForIdleSync();
                h.main(()->{editorGeometry(type);Button detail=labelledButton(editorRoot(),"세부 설정 보기");assertNotNull(type+" 세부 설정",detail);assertTrue(detail.performClick());});h.in.waitForIdleSync();
                h.main(()->editorGeometry(type));
                if(java.util.Arrays.asList("TEXT_TAP","TEXT_BRANCH","INPUT","GESTURE").contains(type))h.screenshot("28_editor_"+configuration()+"_"+mode+"_"+type+".png");
                h.main(()->{ScrollView scroll=first(editorRoot(),ScrollView.class);assertNotNull(type+" 본문 스크롤",scroll);scroll.fullScroll(View.FOCUS_DOWN);});h.in.waitForIdleSync();
                h.main(()->{editorGeometry(type);EditText input=first(editorRoot(),EditText.class);assertNotNull(type+" 편집 입력",input);input.setText("987");CheckBox option=first(editorRoot(),CheckBox.class);assertNotNull(type+" 사용 설정",option);option.setChecked(!option.isChecked());Button cancel=editorRoot().findViewById(android.R.id.button2);assertTrue(cancel.performClick());});h.in.waitForIdleSync();
                assertEquals(type+" 취소 뒤 원본 동작",before,original.json().toString());assertEquals(type+" 취소 뒤 편집 매크로",macroBefore,macro.json().toString());assertEquals(type+" 취소 뒤 저장 매크로",saved,Store.load(h.a).json().toString());inspected++;
            }
        }
        assertEquals("두 테마 전체 편집창 검사 수",44,inspected);
        android.util.Log.i("PXE_UI_QA","actual step editors="+inspected+", configuration="+configuration()+", cancel preservation checked");
    }

    @Test public void tabsFitCurrentWindowInBothThemes() throws Exception {
        for(int mode:new int[]{1,2}){
            theme(mode);
            for(int page:new int[]{4,1,0,3}){
                h.main(()->{Macro macro=new Macro();macro.name="긴 작업 이름의 화면 배치 확인";for(String type:new String[]{"TAP","TEXT_WAIT","SWIPE","BACK"}){Step step=new Step(type);step.text="한글로 된 긴 탐지 글자와 설명";macro.steps.add(step);}set("macro",macro);set("tab",page);render();});h.in.waitForIdleSync();
                h.main(()->check(h.a.getWindow().getDecorView()));
                if(page==4||page==1)h.screenshot("28_responsive_"+configuration()+"_"+mode+"_tab"+page+".png");
            }
        }
    }

    @Test public void dialogRowsFieldsAndActionsFitCurrentWindow() throws Exception {
        for(int mode:new int[]{1,2}){
            theme(mode);
            h.main(()->{
                LinearLayout body=new LinearLayout(h.a);body.setOrientation(LinearLayout.VERTICAL);int pad=Ui.dp(h.a,20);body.setPadding(pad,0,pad,0);
                TextView caption=new TextView(h.a);caption.setText("한글 인식 방식과 실행할 동작을 선택하세요");body.addView(caption);
                Spinner spinner=Ui.spinner(h.a,new String[]{"자동 · 화면 정보에서 찾은 뒤 한글 OCR로 다시 찾기","현재 동작 목록에 추가"},0);body.addView(spinner,new LinearLayout.LayoutParams(-1,-2));
                EditText input=new EditText(h.a);input.setText("찾을 글자를 입력하는 칸");body.addView(input,new LinearLayout.LayoutParams(-1,-2));
                for(int i=0;i<8;i++){CheckBox option=new CheckBox(h.a);option.setText("여러 줄로 표시되는 긴 매크로 설정 옵션 "+i);body.addView(option);}
                dialog=new AlertDialog.Builder(h.a).setTitle("글자 · 매크로 설정").setView(body).setPositiveButton("설정 적용",null).setNegativeButton("취소",null).setNeutralButton("기록 파일 저장",null).create();dialog.show();Ui.styleDialog(dialog);
            });h.in.waitForIdleSync();
            h.main(()->{check(dialog.getWindow().getDecorView());View custom=dialog.findViewById(android.R.id.custom);assertTrue(((ViewGroup)custom).getChildAt(0) instanceof ScrollView);Rect frame=new Rect();dialog.getWindow().getDecorView().getWindowVisibleDisplayFrame(frame);Rect action=h.bounds(dialog.getButton(AlertDialog.BUTTON_POSITIVE));assertTrue("확인 버튼이 창 밖",frame.contains(action));});
            h.screenshot("28_responsive_"+configuration()+"_"+mode+"_dialog.png");
            h.main(()->{dialog.dismiss();dialog=new AlertDialog.Builder(h.a).setTitle("동작 목록").setSingleChoiceItems(new String[]{"현재 동작 목록에 길고 자세한 한글 설명을 함께 표시하는 항목","인식 위치 미리보기"},1,(d,p)->{}).setNegativeButton("닫기",null).create();dialog.show();Ui.styleDialog(dialog);});h.in.waitForIdleSync();
            h.main(()->{check(dialog.getWindow().getDecorView());assertEquals("선택 상태 보존",1,dialog.getListView().getCheckedItemPosition());TextView row=(TextView)dialog.getListView().getAdapter().getView(0,null,dialog.getListView());assertNull("메뉴 생략 없음",row.getEllipsize());assertEquals(Integer.MAX_VALUE,row.getMaxLines());dialog.dismiss();});
        }
    }
}
