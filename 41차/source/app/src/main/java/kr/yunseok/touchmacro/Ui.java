package kr.yunseok.touchmacro;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
public final class Ui {
 public static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("nex_ui",0);}
 public static boolean dark(Context c){int mode=prefs(c).getInt("theme",0);return mode==2||(mode==0&&(c.getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES);}
 public static int theme(Context c){return dark(c)?R.style.NexDark:R.style.AppTheme;}
 public static Context themed(Context c){return new android.view.ContextThemeWrapper(c,theme(c));}
 public static int bg(Context c){return c.getColor(dark(c)?R.color.astryx_background_dark:R.color.astryx_background_light);}
 public static int card(Context c){return c.getColor(dark(c)?R.color.astryx_surface_dark:R.color.astryx_surface_light);}
 public static int ink(Context c){return c.getColor(dark(c)?R.color.astryx_text_dark:R.color.astryx_text_light);}
 public static int muted(Context c){return c.getColor(dark(c)?R.color.astryx_muted_dark:R.color.astryx_muted_light);}
 public static int accent(Context c){return c.getColor(dark(c)?R.color.astryx_accent_dark:R.color.astryx_accent_light);}
 public static int accentInk(Context c){return c.getColor(dark(c)?R.color.pxe_accent_ink_dark:R.color.pxe_accent_ink_light);}
 public static int soft(Context c){return c.getColor(dark(c)?R.color.nex_soft_dark:R.color.nex_soft_light);}
 public static int line(Context c){return c.getColor(dark(c)?R.color.astryx_border_dark:R.color.astryx_border_light);}
 // 같은 문구를 주기적으로 다시 설정해 불필요한 배치 갱신을 만들지 않습니다.
 public static void textIfChanged(TextView view,CharSequence value){if(view!=null&&!android.text.TextUtils.equals(view.getText(),value))view.setText(value);}
 public static String[] recognitionNames(){return new String[]{"자동 · 화면 정보 → OCR","화면 정보","한글 OCR"};}
 public static String recognitionName(String source){return "ACCESS".equals(source)?"화면 정보":"OCR".equals(source)?"한글 OCR":"자동 · 화면 정보 → OCR";}
 public static GradientDrawable outline(Context c,int color,int radius){GradientDrawable g=rounded(color,dp(c,radius));g.setStroke(dp(c,1),line(c));return g;}
 // 시스템 애니메이션 설정을 따르며 동작 실행을 지연하지 않는 짧은 진입 전환입니다.
 public static void enter(View v){if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;v.setAlpha(0f);v.setTranslationY(0);v.animate().alpha(1f).setDuration(180).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
 public static int dp(Context c,float n){return (int)(n*c.getResources().getDisplayMetrics().density+.5f);}
 public static GradientDrawable rounded(int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(radius);return g;}
 // 배경과 포커스 테두리를 분리해 누름·선택·키보드 탐색을 함께 표시합니다.
 public static android.graphics.drawable.StateListDrawable controlStates(Context c,int color,int radius){return stateBackground(c,color,radius,true);}
 private static android.graphics.drawable.StateListDrawable stateBackground(Context c,int color,int radius,boolean border){
  android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();
  GradientDrawable disabled=rounded(color,dp(c,radius));disabled.setAlpha(110);if(border)disabled.setStroke(dp(c,1),line(c));
  states.addState(new int[]{-android.R.attr.state_enabled},disabled);
  GradientDrawable focused=rounded(color,dp(c,radius));focused.setStroke(dp(c,2),accentInk(c));
  states.addState(new int[]{android.R.attr.state_focused},focused);
  GradientDrawable pressed=rounded(color==Color.TRANSPARENT?soft(c):color,dp(c,radius));if(border)pressed.setStroke(dp(c,1),accent(c));
  states.addState(new int[]{android.R.attr.state_pressed},pressed);
  GradientDrawable selected=rounded(color==Color.TRANSPARENT?soft(c):color,dp(c,radius));if(border)selected.setStroke(dp(c,1),accent(c));
  states.addState(new int[]{android.R.attr.state_selected},selected);
  states.addState(new int[]{android.R.attr.state_hovered},rounded(color==Color.TRANSPARENT?soft(c):color,dp(c,radius)));
  states.addState(new int[]{},border?outline(c,color,radius):rounded(color,dp(c,radius)));return states;
 }
 // 일반 행은 평평하게, 버튼과 입력은 경계를 표시해 같은 테두리의 반복을 줄입니다.
 public static android.graphics.drawable.RippleDrawable ripple(Context c,int color,int radius){return interaction(c,color,radius,false);}
 public static android.graphics.drawable.RippleDrawable outlinedRipple(Context c,int color,int radius){return interaction(c,color,radius,true);}
 public static android.graphics.drawable.RippleDrawable buttonBackground(Context c){return interaction(c,card(c),12,true);}
 private static android.graphics.drawable.RippleDrawable interaction(Context c,int color,int radius,boolean border){return new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(dark(c)?0x26FFFFFF:0x14000000),stateBackground(c,color,radius,border),rounded(Color.WHITE,dp(c,radius)));}
 public static android.graphics.drawable.StateListDrawable focusRing(Context c){
  android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();GradientDrawable focus=rounded(Color.TRANSPARENT,dp(c,10));focus.setStroke(dp(c,2),accentInk(c));states.addState(new int[]{android.R.attr.state_focused},focus);states.addState(new int[]{},rounded(Color.TRANSPARENT,dp(c,10)));return states;
 }
 public static void font(View v){if(v instanceof TextView){TextView text=(TextView)v;if(text.getId()==android.R.id.text1)text.setTextSize(14);if(text.getId()==android.R.id.text2)text.setTextSize(12);String label=text.getText().toString().trim();boolean symbolOnly=!label.isEmpty()&&label.matches("[Ⅱ▶■⋮↗＋]+");text.setTypeface(symbolOnly?android.graphics.Typeface.DEFAULT:v.getResources().getFont(R.font.nanum_gothic_bold));text.setIncludeFontPadding(false);text.setFallbackLineSpacing(true);text.setLineSpacing(0,1.2f);text.setLetterSpacing(0f);if(!(text instanceof EditText))text.setBreakStrategy(android.graphics.text.LineBreaker.BREAK_STRATEGY_BALANCED);}if(v instanceof Button){Button b=(Button)v;if(b.getTag(R.id.pxe_control_icon) instanceof Integer){b.setMinHeight(0);b.setMinimumHeight(0);}else b.setMinHeight(Math.max(b.getMinHeight(),dp(v.getContext(),48)));if(!(b.getTag(R.id.pxe_control_icon) instanceof Integer))b.setForeground(focusRing(v.getContext()));b.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{muted(v.getContext()),b.getTextColors().getDefaultColor()}));}if(v instanceof CompoundButton){CompoundButton b=(CompoundButton)v;b.setMinHeight(dp(v.getContext(),48));b.setButtonTintList(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{android.R.attr.state_checked},new int[]{}},new int[]{line(v.getContext()),accentInk(v.getContext()),muted(v.getContext())}));}if(v instanceof SeekBar)((SeekBar)v).setMinHeight(dp(v.getContext(),48));if(v instanceof CompoundButton||v instanceof SeekBar||v instanceof Spinner){v.setForeground(focusRing(v.getContext()));}if(v instanceof ListView){ListView list=(ListView)v;list.setSelector(ripple(v.getContext(),Color.TRANSPARENT,10));}if(v instanceof EditText){EditText e=(EditText)v;Context c=e.getContext();e.setBackground(controlStates(c,card(c),12));e.setPadding(Math.max(e.getPaddingLeft(),dp(c,16)),Math.max(e.getPaddingTop(),dp(c,12)),Math.max(e.getPaddingRight(),dp(c,16)),Math.max(e.getPaddingBottom(),dp(c,12)));e.setMinHeight(Math.max(e.getMinHeight(),dp(c,48)));}if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)font(((ViewGroup)v).getChildAt(i));}
 public static void controlIcon(Button button,int resource){
  if(Integer.valueOf(resource).equals(button.getTag(R.id.pxe_control_icon)))return;
  button.setTag(R.id.pxe_control_icon,resource);button.setText("");button.setPadding(0,0,0,0);button.setMinWidth(0);button.setMinimumWidth(0);
  Context c=button.getContext();android.graphics.drawable.Drawable icon=androidx.appcompat.content.res.AppCompatResources.getDrawable(c,resource).mutate();icon.setTint(ink(c));
  android.graphics.drawable.Drawable centered=new android.graphics.drawable.Drawable(){public void draw(android.graphics.Canvas canvas){android.graphics.Rect b=getBounds();int size=Math.min(dp(c,20),Math.min(b.width(),b.height()));int x=b.centerX()-size/2,y=b.centerY()-size/2;icon.setBounds(x,y,x+size,y+size);icon.draw(canvas);}public void setAlpha(int alpha){icon.setAlpha(alpha);}public void setColorFilter(android.graphics.ColorFilter filter){icon.setColorFilter(filter);}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}};
  button.setForeground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{focusRing(c),centered}));
 }
 public static int onAccent(Context c){return 0xff17243b;}
 // 선택값과 펼친 목록이 같은 글꼴·여백·줄바꿈 규칙을 사용합니다.
 public static Spinner spinner(Context c,String[] labels,int selected){
  Spinner spinner=new Spinner(c);spinner.setMinimumHeight(dp(c,48));
  ArrayAdapter<String> adapter=new ArrayAdapter<String>(c,android.R.layout.simple_spinner_item,labels){
   private View row(int position,View recycled,ViewGroup parent,boolean dropdown){
    TextView text=(TextView)(dropdown?super.getDropDownView(position,recycled,parent):super.getView(position,recycled,parent));
    font(text);text.setTextSize(14);text.setTextColor(ink(c));text.setSingleLine(false);text.setMaxLines(Integer.MAX_VALUE);text.setEllipsize(null);text.setHorizontallyScrolling(false);text.setMinHeight(dp(c,48));text.setGravity(Gravity.CENTER_VERTICAL);text.setPadding(dp(c,12),dp(c,12),dp(c,38),dp(c,12));
    if(dropdown)text.setBackgroundColor(card(c));return text;
   }
   @Override public View getView(int p,View v,ViewGroup parent){return row(p,v,parent,false);}
   @Override public View getDropDownView(int p,View v,ViewGroup parent){return row(p,v,parent,true);}
  };
  adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);spinner.setAdapter(adapter);spinner.setSelection(Math.max(0,selected));android.graphics.drawable.Drawable arrow=androidx.appcompat.content.res.AppCompatResources.getDrawable(c,R.drawable.pxe_dropdown).mutate();arrow.setTint(muted(c));
  android.graphics.drawable.LayerDrawable background=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{controlStates(c,card(c),12),arrow});background.setLayerSize(1,dp(c,18),dp(c,18));background.setLayerGravity(1,Gravity.END|Gravity.CENTER_VERTICAL);background.setLayerInset(1,0,0,dp(c,12),0);spinner.setBackgroundTintList(null);spinner.setBackground(background);return spinner;
 }
 // 기본 메뉴의 재활용 행도 긴 제목을 생략하지 않고 내용 높이로 측정합니다.
 private static final class MenuAdapter extends BaseAdapter implements WrapperListAdapter {
  private final ListAdapter source;
  MenuAdapter(ListAdapter source){this.source=source;}
  public ListAdapter getWrappedAdapter(){return source;}
  public int getCount(){return source.getCount();}
  public Object getItem(int p){return source.getItem(p);}
  public long getItemId(int p){return source.getItemId(p);}
  public boolean hasStableIds(){return source.hasStableIds();}
  public boolean areAllItemsEnabled(){return source.areAllItemsEnabled();}
  public boolean isEnabled(int p){return source.isEnabled(p);}
  public int getItemViewType(int p){return source.getItemViewType(p);}
  public int getViewTypeCount(){return source.getViewTypeCount();}
  public void registerDataSetObserver(android.database.DataSetObserver o){source.registerDataSetObserver(o);}
  public void unregisterDataSetObserver(android.database.DataSetObserver o){source.unregisterDataSetObserver(o);}
  public View getView(int p,View recycled,ViewGroup parent){
   View row=source.getView(p,recycled,parent);font(row);Context c=row.getContext();
   TextView text=row instanceof TextView?(TextView)row:row.findViewById(android.R.id.text1);
   if(text!=null){text.setSingleLine(false);text.setMaxLines(Integer.MAX_VALUE);text.setEllipsize(null);text.setHorizontallyScrolling(false);text.setTextSize(14);text.setTextColor(ink(c));text.setGravity(Gravity.CENTER_VERTICAL);text.setPadding(dp(c,20),dp(c,12),dp(c,20),dp(c,12));text.setMinHeight(dp(c,48));}
   ViewGroup.LayoutParams size=row.getLayoutParams();if(size==null)size=new AbsListView.LayoutParams(-1,-2);size.height=ViewGroup.LayoutParams.WRAP_CONTENT;row.setLayoutParams(size);return row;
  }
 }
 // 시스템 확인창은 세로 버튼의 전체 높이를 예약하지 않는 경우가 있어 본문도 직접 제한합니다.
 private static final class DialogScroll extends ScrollView {
  private final android.app.AlertDialog dialog;
  private final android.graphics.Rect visibleFrame=new android.graphics.Rect();
  DialogScroll(Context c,android.app.AlertDialog dialog){super(c);this.dialog=dialog;setClipToPadding(false);}
  @Override protected void onMeasure(int widthSpec,int heightSpec){
   dialog.getWindow().getDecorView().getWindowVisibleDisplayFrame(visibleFrame);
   int available=visibleFrame.height();if(available<=0)available=getResources().getDisplayMetrics().heightPixels;
   Button button=dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE);int actions=0;
   if(button!=null&&button.getParent() instanceof View)actions=Math.max(((View)button.getParent()).getMinimumHeight(),((View)button.getParent()).getMeasuredHeight());
   int limit=Math.max(dp(getContext(),48),available-actions-dp(getContext(),112));
   if(View.MeasureSpec.getMode(heightSpec)!=View.MeasureSpec.UNSPECIFIED)limit=Math.min(limit,View.MeasureSpec.getSize(heightSpec));
   super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));
  }
 }
 private static int dialogTitleId=-1;
 // framework alertTitle에는 공개 R.id가 없어 이름으로 한 번만 조회합니다. 없으면 제목 보정을 생략합니다.
 @android.annotation.SuppressLint("DiscouragedApi")
 private static synchronized int dialogTitleId(Context c){if(dialogTitleId==-1)dialogTitleId=c.getResources().getIdentifier("alertTitle","id","android");return dialogTitleId;}
 public static void styleDialog(android.app.AlertDialog dialog){
  Window window=dialog.getWindow();if(window==null)return;Context c=dialog.getContext();font(window.getDecorView());window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  ListView menu=dialog.getListView();if(menu!=null&&menu.getAdapter()!=null&&!(menu.getAdapter() instanceof MenuAdapter)){int checked=menu.getCheckedItemPosition();menu.setAdapter(new MenuAdapter(menu.getAdapter()));if(checked>=0)menu.setItemChecked(checked,true);}
  View custom=dialog.findViewById(android.R.id.custom);
  if(custom instanceof FrameLayout){FrameLayout host=(FrameLayout)custom;if(host.getChildCount()==1&&!(host.getChildAt(0) instanceof DialogScroll)){View body=host.getChildAt(0);host.removeView(body);DialogScroll scroll=new DialogScroll(c,dialog);if(body instanceof ScrollView){ScrollView old=(ScrollView)body;scroll.setPadding(old.getPaddingLeft(),old.getPaddingTop(),old.getPaddingRight(),old.getPaddingBottom());body=old.getChildAt(0);old.removeView(body);}scroll.addView(body,new ScrollView.LayoutParams(-1,-2));host.addView(scroll,new FrameLayout.LayoutParams(-1,-2));}}
  int available=((WindowManager)c.getSystemService(Context.WINDOW_SERVICE)).getCurrentWindowMetrics().getBounds().width();window.setLayout(Math.min(dp(c,560),available-dp(c,32)),WindowManager.LayoutParams.WRAP_CONTENT);
  int titleId=dialogTitleId(c);TextView title=titleId==0?null:dialog.findViewById(titleId);if(title!=null){title.setSingleLine(false);title.setMaxLines(Integer.MAX_VALUE);title.setEllipsize(null);title.setTextSize(18);}
  TextView message=dialog.findViewById(android.R.id.message);if(message!=null){message.setTextColor(muted(c));message.setTextSize(14);message.setLineSpacing(0,1.2f);}
  for(int id:new int[]{android.app.AlertDialog.BUTTON_POSITIVE,android.app.AlertDialog.BUTTON_NEGATIVE,android.app.AlertDialog.BUTTON_NEUTRAL}){Button b=dialog.getButton(id);if(b==null)continue;b.setMinHeight(dp(c,48));b.setPadding(dp(c,16),dp(c,10),dp(c,16),dp(c,10));b.setTextSize(14);b.setSingleLine(false);b.setMaxLines(Integer.MAX_VALUE);b.setBackground(ripple(c,id==android.app.AlertDialog.BUTTON_POSITIVE?accent(c):Color.TRANSPARENT,12));b.setTextColor(id==android.app.AlertDialog.BUTTON_POSITIVE?onAccent(c):muted(c));}
  // 시스템 ButtonBarLayout의 자동 방향 전환과 충돌하지 않도록 실제 버튼은 일반 행으로 옮깁니다.
  Button positive=dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
  if(positive!=null&&positive.getParent() instanceof LinearLayout){LinearLayout old=(LinearLayout)positive.getParent();LinearLayout actions=old;
   if(old.getClass()!=LinearLayout.class&&old.getParent() instanceof ViewGroup){ViewGroup parent=(ViewGroup)old.getParent();int index=parent.indexOfChild(old);actions=new LinearLayout(c);actions.setId(old.getId());actions.setPadding(old.getPaddingLeft(),old.getPaddingTop(),old.getPaddingRight(),old.getPaddingBottom());actions.setBackground(old.getBackground());ViewGroup.LayoutParams position=old.getLayoutParams();while(old.getChildCount()>0){View child=old.getChildAt(0);old.removeViewAt(0);actions.addView(child);}parent.removeViewAt(index);parent.addView(actions,index,position);}
   int panelWidth=Math.max(dp(c,48),Math.min(dp(c,560),available-dp(c,32))-dp(c,32));int naturalWidth=actions.getPaddingLeft()+actions.getPaddingRight();
   for(int i=0;i<actions.getChildCount();i++){View child=actions.getChildAt(i);if(child instanceof Button){LinearLayout.LayoutParams size=(LinearLayout.LayoutParams)child.getLayoutParams();size.width=ViewGroup.LayoutParams.WRAP_CONTENT;size.height=ViewGroup.LayoutParams.WRAP_CONTENT;size.weight=0;child.setLayoutParams(size);if(child.getVisibility()!=View.GONE){child.measure(View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));naturalWidth+=child.getMeasuredWidth()+size.leftMargin+size.rightMargin;}}else if(child instanceof Space||child.getClass()==View.class)child.setVisibility(View.GONE);}
   boolean stack=naturalWidth>panelWidth;actions.setOrientation(stack?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);actions.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);actions.setMinimumHeight(0);
   for(int i=0;i<actions.getChildCount();i++){View child=actions.getChildAt(i);if(child instanceof Button){LinearLayout.LayoutParams size=(LinearLayout.LayoutParams)child.getLayoutParams();size.width=stack?ViewGroup.LayoutParams.MATCH_PARENT:ViewGroup.LayoutParams.WRAP_CONTENT;child.setLayoutParams(size);}}
   actions.measure(View.MeasureSpec.makeMeasureSpec(panelWidth,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
   actions.setMinimumHeight(actions.getMeasuredHeight());
  }
 }
 public static final class EqualRows extends LinearLayout {
  public EqualRows(Context c,boolean horizontal){super(c);setOrientation(horizontal?HORIZONTAL:VERTICAL);setBaselineAligned(false);setGravity(Gravity.CENTER_VERTICAL);}
  @Override protected void onMeasure(int w,int h){
   super.onMeasure(w,h);int height=0,count=0,margins=0;
   for(int i=0;i<getChildCount();i++){View child=getChildAt(i);if(child.getVisibility()==GONE)continue;LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)child.getLayoutParams();height=Math.max(height,child.getMeasuredHeight());count++;margins+=p.topMargin+p.bottomMargin;}
   int[] natural=new int[getChildCount()];
   for(int i=0;i<getChildCount();i++){LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)getChildAt(i).getLayoutParams();natural[i]=p.height;if(getChildAt(i).getVisibility()!=GONE)p.height=height;}
   // LinearLayout의 내부 전체 길이도 같은 높이로 다시 계산해야 세로 행이 밖으로 밀리지 않는다.
   try{super.onMeasure(w,h);}finally{for(int i=0;i<getChildCount();i++)((LinearLayout.LayoutParams)getChildAt(i).getLayoutParams()).height=natural[i];}
  }
 }
 public static final class PageScroll extends ScrollView {
  public boolean holdPosition;
  public PageScroll(Context c){super(c);setSmoothScrollingEnabled(false);}
  @Override public boolean requestChildRectangleOnScreen(View child,android.graphics.Rect rect,boolean immediate){return !holdPosition&&super.requestChildRectangleOnScreen(child,rect,immediate);}
 }
 public static android.graphics.Bitmap brandBitmap(Context c){int s=dp(c,48);android.graphics.Bitmap b=android.graphics.Bitmap.createBitmap(s,s,android.graphics.Bitmap.Config.ARGB_8888);android.graphics.drawable.Drawable d=androidx.core.content.ContextCompat.getDrawable(c,R.drawable.ic_macro);d.setBounds(0,0,s,s);d.draw(new android.graphics.Canvas(b));return b;}
 public static Button button(Context c,String text){Button b=new Button(c);b.setStateListAnimator(null);b.setElevation(0);b.setText(text);b.setAllCaps(false);b.setGravity(Gravity.CENTER);b.setTextColor(ink(c));b.setTextSize(14);b.setSingleLine(false);b.setMaxLines(Integer.MAX_VALUE);b.setEllipsize(null);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinimumHeight(dp(c,48));b.setPadding(dp(c,12),dp(c,10),dp(c,12),dp(c,10));b.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{muted(c),ink(c)}));b.setBackground(buttonBackground(c));font(b);return b;}
}
