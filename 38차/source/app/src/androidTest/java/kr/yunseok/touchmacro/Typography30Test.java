package kr.yunseok.touchmacro;

import android.view.*;
import android.widget.*;
import android.text.Layout;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.lang.reflect.*;
import org.junit.*;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

/** 잘림뿐 아니라 빈 줄 예약·글자 내부 여백·레이블 간격을 실제 배치에서 확인합니다. */
@RunWith(AndroidJUnit4.class)
public class Typography30Test {
 private final GuidedFlowTest h=new GuidedFlowTest();private int originalTheme;
 @Before public void boot() throws Exception {
  h.boot();originalTheme=Ui.prefs(h.a).getInt("theme",0);String mode=androidx.test.platform.app.InstrumentationRegistry.getArguments().getString("typeTheme");
  h.main(()->{SetupFlow.finished(h.a);h.svc.controller().close();if(mode!=null)Ui.prefs(h.a).edit().putInt("theme",Integer.parseInt(mode)).commit();});
  if(mode!=null){h.a=(MainActivity)h.in.startActivitySync(new android.content.Intent(h.in.getTargetContext(),MainActivity.class).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK|android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK));h.in.waitForIdleSync();h.main(()->h.svc.controller().close());}
 }
 @After public void end(){h.main(()->{for(View root:android.view.inspector.WindowInspector.getGlobalWindowViews()){Button cancel=root.findViewById(android.R.id.button2);if(root.isShown()&&cancel!=null)cancel.performClick();}SetupFlow.finished(h.a);Ui.prefs(h.a).edit().putInt("theme",originalTheme).commit();});h.end();}
 private void set(String field,Object value){try{Field f=MainActivity.class.getDeclaredField(field);f.setAccessible(true);f.set(h.a,value);}catch(Exception e){throw new AssertionError(e);}}
 private void invoke(String method){try{Method m=MainActivity.class.getDeclaredMethod(method);m.setAccessible(true);m.invoke(h.a);}catch(Exception e){throw new AssertionError(e);}}
 private TextView text(View view,String value){if(view instanceof TextView&&value.contentEquals(((TextView)view).getText()))return (TextView)view;if(view instanceof ViewGroup){ViewGroup g=(ViewGroup)view;for(int i=0;i<g.getChildCount();i++){TextView t=text(g.getChildAt(i),value);if(t!=null)return t;}}return null;}
 private String config(){android.content.res.Configuration c=h.a.getResources().getConfiguration();return c.screenWidthDp+"x"+c.screenHeightDp+"_font"+c.fontScale+"_theme"+Ui.prefs(h.a).getInt("theme",0);}
 private void metrics(TextView t){
  Layout l=t.getLayout();if(l==null||t.length()==0||t.getHeight()==0)return;
  int lines=Math.min(l.getLineCount(),t.getMaxLines());
  if(lines>0)assertTrue("실제 글자 세로 잘림: "+t.getText(),l.getLineBottom(lines-1)<=t.getHeight()-t.getCompoundPaddingTop()-t.getCompoundPaddingBottom()+1);
  android.util.Log.i("PXE_TYPE_QA","text="+t.getText()+", size="+t.getTextSize()+", baseline="+t.getBaseline()+", lineHeight="+t.getLineHeight()+", padding="+t.getPaddingTop()+"/"+t.getPaddingBottom()+", minLines="+t.getMinLines());
 }
 @Test public void fontSpacingIsProportionalAndStylingIsIdempotent(){
  h.main(()->{for(int size:new int[]{11,12,13,14,16,20,24}){TextView t=new TextView(h.a);t.setText("교육용번들 Adobe 15\n한글 English 123 Ág");t.setTextSize(size);Ui.font(t);
   assertFalse("글자 위아래 숨은 fontPadding 제거",t.getIncludeFontPadding());
   assertEquals("고정 dp 줄 간격을 더하지 않음",0f,t.getLineSpacingExtra(),0.01f);assertEquals("공통 줄 간격 배수",1.2f,t.getLineSpacingMultiplier(),0.01f);assertEquals("공통 자간",0f,t.getLetterSpacing(),0.001f);
   int height=t.getLineHeight();Ui.font(t);assertEquals("반복 스타일링 뒤 행 높이",height,t.getLineHeight());
  }});
 }
 @Test public void fallbackGlyphInkFitsNaturalLineBoxes(){
  h.main(()->{for(int sp:new int[]{11,13,16,24}){
   TextView t=new TextView(h.a);t.setText("교육용번들 Adobe 15 Ág\nA\u0301 e\u0301 한글 123 ☀️ 👨‍👩‍👧‍👦");t.setTextColor(android.graphics.Color.BLACK);t.setTextSize(sp);Ui.font(t);
   int width=Ui.dp(h.a,280);t.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));t.layout(0,0,width,t.getMeasuredHeight());
   int margin=Ui.dp(h.a,32),height=t.getHeight();android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(width+margin*2,height+margin*2,android.graphics.Bitmap.Config.ARGB_8888);
   android.graphics.Canvas canvas=new android.graphics.Canvas(bitmap);canvas.translate(margin,margin);t.getLayout().draw(canvas);
   int[] pixels=new int[bitmap.getWidth()*bitmap.getHeight()];bitmap.getPixels(pixels,0,bitmap.getWidth(),0,0,bitmap.getWidth(),bitmap.getHeight());int top=bitmap.getHeight(),bottom=-1;
   for(int y=0;y<bitmap.getHeight();y++)for(int x=0;x<bitmap.getWidth();x++)if((pixels[y*bitmap.getWidth()+x]>>>24)!=0){top=Math.min(top,y);bottom=Math.max(bottom,y);}
   assertTrue("실제 글리프 잉크 존재",bottom>=top);assertTrue("상단 잉크 잘림 size="+sp,top>=margin);assertTrue("하단 잉크 잘림 size="+sp,bottom<margin+height);
   android.util.Log.i("PXE_TYPE_QA","ink sp="+sp+", font="+h.a.getResources().getConfiguration().fontScale+", top="+(top-margin)+", bottom="+(bottom-margin)+", view="+height);bitmap.recycle();
  }});
 }
 @Test public void shortTitlesAndDescriptionsDoNotReserveBlankLines() throws Exception {
  Step step=new Step("TAP");Macro macro=new Macro();macro.name="작업";macro.steps.add(step);
  h.main(()->{set("macro",macro);set("tab",1);invoke("render");});h.in.waitForIdleSync();h.screenshot("30_type_"+config()+"_actions.png");
  h.main(()->{View root=h.a.getWindow().getDecorView();for(String s:new String[]{"작업","01 · "+step.name(),step.detail()}){TextView t=text(root,s);assertNotNull(s,t);assertTrue("짧은 문구에 빈 줄 예약: "+s,t.getMinLines()<=1);metrics(t);}TextView title=text(root,"작업"),summary=text(root,"1개 동작 · 1회 반복");assertNotNull(summary);assertEquals("작업 제목 행과 설명 사이8dp",Ui.dp(h.a,8),summary.getTop()-((View)title.getParent()).getBottom());});
 }
 @Test public void formCaptionsUseOuterEightDpGapInsteadOfTextPadding() throws Exception {
  h.main(()->invoke("watchSettings"));h.in.waitForIdleSync();
  h.main(()->{TextView caption=null;View root=null;for(View candidate:android.view.inspector.WindowInspector.getGlobalWindowViews()){TextView found=text(candidate,"탐지할 글자");if(candidate.isShown()&&found!=null){caption=found;root=candidate;break;}}
   assertNotNull("실제 설정 레이블",caption);View input=root.findViewById(caption.getLabelFor());assertNotNull(input);assertSame(caption.getParent(),input.getParent());
   assertEquals("레이블 위쪽 글자 padding",0,caption.getPaddingTop());assertEquals("레이블 아래쪽 글자 padding",0,caption.getPaddingBottom());assertEquals("레이블과 입력칸 간격",Ui.dp(h.a,8),input.getTop()-caption.getBottom());metrics(caption);
  });h.screenshot("30_type_"+config()+"_fields.png");
 }
 private void fields(View view){if(view.getVisibility()!=View.VISIBLE)return;if(view instanceof TextView){metrics((TextView)view);}if(view instanceof EditText){assertTrue("입력 최소 터치 높이",view.getHeight()>=Ui.dp(h.a,48));}if(view instanceof ViewGroup){ViewGroup g=(ViewGroup)view;for(int i=0;i<g.getChildCount();i++)fields(g.getChildAt(i));}}
 @Test public void cooldownInputsStackAtLargeFontsAndHeadingActionsFit() throws Exception {
  h.main(()->{SetupFlow.stage(h.a,3);LinearLayout body=new LinearLayout(h.a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(Ui.dp(h.a,20),0,Ui.dp(h.a,20),0);ScrollView scroll=new ScrollView(h.a);scroll.addView(body);h.a.setContentView(scroll);new SetupWizard(h.a).render(body);Ui.font(body);});h.in.waitForIdleSync();
  h.main(()->{View root=h.a.getWindow().getDecorView();TextView a=text(root,"완료 후 쉬는 시간 · 분"),b=text(root,"추가 · 초");assertNotNull(a);assertNotNull(b);View ea=root.findViewById(a.getLabelFor()),eb=root.findViewById(b.getLabelFor());assertNotNull(ea);assertNotNull(eb);int[] xy=new int[2],yz=new int[2];ea.getLocationOnScreen(xy);eb.getLocationOnScreen(yz);boolean stack=h.a.getResources().getConfiguration().screenWidthDp<400||h.a.getResources().getConfiguration().fontScale>1.15f;
   if(stack){assertEquals("세로 배치 입력 왼쪽 정렬",xy[0],yz[0]);assertTrue("세로 배치 입력 겹침 없음",yz[1]>=xy[1]+ea.getHeight());}else assertEquals("가로 배치 입력 윗선 정렬",xy[1],yz[1]);
   Macro macro=new Macro();macro.name="작업";macro.steps.add(new Step("TAP"));set("macro",macro);set("tab",1);invoke("render");});h.in.waitForIdleSync();
  h.main(()->{TextView more=text(h.a.getWindow().getDecorView(),"더보기");assertNotNull(more);metrics(more);TextView title=text(h.a.getWindow().getDecorView(),"작업");int[] txy=new int[2],bxy=new int[2];title.getLocationOnScreen(txy);more.getLocationOnScreen(bxy);assertTrue("제목과 버튼 세로 중심 정렬",Math.abs((txy[1]+title.getHeight()/2)-(bxy[1]+more.getHeight()/2))<=1);});
 }
 @Test public void allWizardStagesKeepInputGlyphsInsideTheirContent() throws Exception {
  for(int stage=0;stage<5;stage++){final int current=stage;h.main(()->{SetupFlow.stage(h.a,current);ScrollView scroll=new ScrollView(h.a);LinearLayout body=new LinearLayout(h.a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(Ui.dp(h.a,20),Ui.dp(h.a,16),Ui.dp(h.a,20),Ui.dp(h.a,16));scroll.addView(body);h.a.setContentView(scroll);new SetupWizard(h.a).render(body);Ui.font(body);});h.in.waitForIdleSync();h.main(()->fields(h.a.getWindow().getDecorView()));h.screenshot("30_type_"+config()+"_wizard"+stage+".png");}
 }
}
