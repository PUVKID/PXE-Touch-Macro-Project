package kr.yunseok.touchmacro;
import android.content.*;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.view.*;
import android.widget.*;

/** 반복 수만 보이는 이동식 위젯이며, 화살표를 눌렀을 때만 상세를 펼칩니다. */
public final class RunHud {
    private final MacroService owner;
    private final WindowManager wm;
    private LinearLayout view,details,shortcuts;
    private ScrollView detailScroll;
    private TextView indicator,counter,progress,times;
    private ImageButton expand;
    private Button target;
    private WindowManager.LayoutParams params;
    private boolean expanded,gesturePassThrough;
    private boolean darkTheme;
    private String shortcutState="",watchState="",wordState="",activeState="";
    private int screenWidth,screenHeight;
    public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
    private int dp(float value){return Ui.dp(owner,value);}
    private ImageButton icon(Context c,int drawable,String description){
        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setColorFilter(Ui.ink(c));b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(Ui.ripple(c,android.graphics.Color.TRANSPARENT,10));b.setContentDescription(description);return b;
    }
    private void build(boolean visible){
        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_expanded",false);
        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(indicator,new LinearLayout.LayoutParams(dp(22),-1));drag(indicator);
        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1));drag(counter);
        expand=icon(c,R.drawable.pxe_chevron,"진행 상세 펼치기");expand.setPadding(dp(10),dp(10),dp(10),dp(10));header.addView(expand,new LinearLayout.LayoutParams(dp(36),-1));expand.setOnClickListener(v->setExpanded(!expanded));
        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
        LinearLayout state=new LinearLayout(c);state.setGravity(Gravity.CENTER_VERTICAL);details.addView(state);
        ImageView symbol=new ImageView(c);symbol.setImageResource(R.drawable.pxe_sun);symbol.setColorFilter(Ui.accent(c));symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);state.addView(symbol,new LinearLayout.LayoutParams(dp(20),dp(20)));
        TextView title=new TextView(c);title.setText("현재 실행");title.setTextSize(13);title.setTextColor(Ui.ink(c));title.setPadding(dp(8),0,0,0);state.addView(title);
        progress=new TextView(c);progress.setMinLines(3);progress.setTextSize(13);progress.setTextColor(Ui.ink(c));LinearLayout.LayoutParams progressSize=new LinearLayout.LayoutParams(-1,-2);progressSize.setMargins(0,dp(8),0,dp(8));details.addView(progress,progressSize);
        times=new TextView(c);times.setMinLines(2);times.setTextSize(11);times.setTextColor(Ui.muted(c));LinearLayout.LayoutParams timingSize=new LinearLayout.LayoutParams(-1,-2);timingSize.bottomMargin=dp(8);details.addView(times,timingSize);
        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
    }
    private int width(){return Math.min(dp(expanded?280:104),owner.size()[0]-dp(16));}
    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
    private void applyExpanded(){detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);expand.setRotation(expanded?270:90);expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");}
    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){owner.controller().overlayChanged();params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
            case MotionEvent.ACTION_CANCEL:return true;
            default:return false;
        }}
    });}
    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
    private String updateIndicator(){
        String status=owner.status;
        String label,symbol;
        int color;
        if(owner.paused){label="일시정지";symbol="Ⅱ";color=Ui.accent(owner);}
        else if(owner.running){
            boolean searching=owner.watching&&!"매크로 실행".equals(owner.watchPhase);
            label=searching?"탐지 또는 대기 중":"실행 중";
            symbol=searching?"◉":"▶";color=Ui.accent(owner);
        }else if(status.startsWith("탐지 중단")||status.startsWith("중단")){
            label="오류로 중단";symbol="!";color=Ui.ink(owner);
        }else if("완료".equals(status)){label="완료";symbol="✓";color=Ui.ink(owner);}
        else{label="정지";symbol="■";color=Ui.muted(owner);}
        Ui.textIfChanged(indicator,symbol);
        if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
        return label;
    }
    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);counter.setTextColor(owner.paused?Ui.muted(owner):Ui.ink(owner));android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
    public void update(String line,String timing,boolean visible){
        if(view!=null&&darkTheme!=Ui.dark(owner))close();if(view==null)build(visible);if(view==null)return;fitScreen();refreshState();Ui.textIfChanged(progress,line);Ui.textIfChanged(times,timing);float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}visible(visible);
    }
    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
    View gestureView(){return view;}
    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
    /** 자리를 비울 수 있을 때만 한 번 옮기며, 사용자가 저장한 끌기 위치는 바꾸지 않습니다. */
    boolean avoid(Rect[] avoid){
        if(view==null||params==null||view.getVisibility()!=View.VISIBLE||view.getWidth()==0||view.getHeight()==0)return false;
        int padding=dp(10),w=view.getWidth(),h=view.getHeight();Rect current=new Rect(params.x-padding,params.y-padding,params.x+w+padding,params.y+h+padding);boolean overlap=false;for(Rect r:avoid)overlap|=Rect.intersects(current,r);if(!overlap)return false;
        int[] size=owner.size();java.util.TreeSet<Integer> xs=new java.util.TreeSet<>(),ys=new java.util.TreeSet<>();xs.add(padding);xs.add(size[0]-w-padding);ys.add(dp(20)+padding);ys.add(size[1]-h-dp(20)-padding);
        for(Rect r:avoid){xs.add(r.left-w-padding);xs.add(r.right+padding);ys.add(r.top-h-padding);ys.add(r.bottom+padding);}int bestX=params.x,bestY=params.y;long best=Long.MAX_VALUE;
        for(int x:xs)for(int y:ys){Rect candidate=new Rect(x-padding,y-padding,x+w+padding,y+h+padding);if(candidate.left<0||candidate.top<dp(20)||candidate.right>size[0]||candidate.bottom>size[1]-dp(20))continue;boolean free=true;for(Rect r:avoid)if(Rect.intersects(candidate,r)){free=false;break;}if(!free)continue;long distance=(long)(x-params.x)*(x-params.x)+(long)(y-params.y)*(y-params.y);if(distance<best){best=distance;bestX=x;bestY=y;}}
        if(best==Long.MAX_VALUE)return false;params.x=bestX;params.y=bestY;owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);return true;
    }
    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
}
