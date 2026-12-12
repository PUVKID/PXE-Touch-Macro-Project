package kr.yunseok.touchmacro;
import android.content.*;
import android.graphics.Insets;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.text.TextUtils;
import android.view.*;
import android.widget.*;

/** 이동식 조작부. 상세 내용은 화살표로 열고 닫습니다. */
public final class RunHud {
    private final MacroService owner;
    private final WindowManager wm;
    private LinearLayout view,details,shortcuts,footer;
    private ScrollView detailScroll;
    private ProgressBar repeatProgress;
    private TextView indicator,counter,phase,reader,recognized,previous,next,cycle,total,completedCaption;
    private String readerStage="";
    private long readerSince;
    private ImageButton expand, play, pause, stop;
    private Button target;
    private WindowManager.LayoutParams params;
    private boolean expanded,gesturePassThrough;
    private boolean darkTheme, runningLayout;
    private String shortcutState="",watchState="",wordState="",activeState="";
    private final Rect usableScreen=new Rect();
    public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
    private int dp(float value){return Ui.dp(owner,value);}
    private android.graphics.drawable.GradientDrawable glassSurface(Context context){
        boolean dark=Ui.dark(context);
        int[] colors=dark
                ?new int[]{0xf326344d,0xe9142033}
                :new int[]{0xfcffffff,0xe8e9f2fb};
        android.graphics.drawable.GradientDrawable material=new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR,colors);
        material.setCornerRadius(dp(16));
        material.setStroke(dp(1),dark?0xd87992b4:0xedb8cde2);
        return material;
    }
    private ImageButton icon(Context c,int drawable,String description){
        ImageButton b=new ImageButton(c);b.setImageResource(drawable);b.setColorFilter(Ui.ink(c));b.setPadding(dp(12),dp(12),dp(12),dp(12));b.setBackground(Ui.ripple(c,Ui.dark(c)?0x284e6687:0x226790b7,10));b.setContentDescription(description);return b;
    }
    private void build(boolean visible){
        Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);usableScreen.set(usableBounds());expanded=Ui.prefs(owner).getBoolean("hud_details_expanded",false);
        owner.controller().overlayChanged();
        view=new LinearLayout(c);
        view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{
            if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();
            // WindowManager positions the overlay again only if its measured size needs a correction.
            if(view==v&&params!=null&&clamp())v.post(()->{
                if(view==v&&v.isAttachedToWindow())wm.updateViewLayout(v,params);
            });
        });
        view.setOrientation(LinearLayout.VERTICAL);view.setBackground(glassSurface(c));view.setElevation(dp(3));
        LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(13);
        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(indicator,new LinearLayout.LayoutParams(dp(16),-1));drag(indicator);
        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);LinearLayout gauge=new LinearLayout(c);
        gauge.setOrientation(LinearLayout.VERTICAL);
        gauge.setPadding(dp(2),0,dp(2),dp(5));
        header.addView(gauge,new LinearLayout.LayoutParams(0,-1,1.25f));
        gauge.addView(counter,new LinearLayout.LayoutParams(-1,0,1));
        drag(counter);
        repeatProgress=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);
        repeatProgress.setMinHeight(0);
        repeatProgress.setMaxHeight(dp(3));
        repeatProgress.setPadding(0,0,0,0);
        repeatProgress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        android.graphics.drawable.GradientDrawable fill=new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Ui.accent(c),Ui.dark(c)?0xffb1a4ff:0xff6852c5});
        fill.setCornerRadius(dp(2));
        android.graphics.drawable.ClipDrawable scale=new android.graphics.drawable.ClipDrawable(
                fill,Gravity.START,android.graphics.drawable.ClipDrawable.HORIZONTAL);
        android.graphics.drawable.LayerDrawable track=new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{Ui.rounded(Ui.line(c),dp(2)),scale});
        track.setId(0,android.R.id.background);
        track.setId(1,android.R.id.progress);
        repeatProgress.setProgressDrawable(track);
        gauge.addView(repeatProgress,new LinearLayout.LayoutParams(-1,dp(3)));
        play=headerButton(c,header,R.drawable.pxe_control_play,"글자 탐지 시작");
        play.setOnClickListener(v->owner.controller().playDetection());
        pause=headerButton(c,header,R.drawable.pxe_control_pause,"일시정지");
        pause.setOnClickListener(v->{if(owner.running&&!owner.paused)owner.togglePause();});
        stop=headerButton(c,header,R.drawable.pxe_control_stop,"정지");
        stop.setOnClickListener(v->owner.stop());
        expand=headerButton(c,header,R.drawable.pxe_dropdown,"진행 상세 펼치기");
        expand.setOnClickListener(v->setExpanded(!expanded));
        runningLayout=owner.running;
        detailScroll=new ScrollView(c){
            @Override protected void onMeasure(int widthSpec,int heightSpec){
                // The footer is outside this ScrollView. Reserve its measured height even at large font sizes.
                footer.measure(View.MeasureSpec.makeMeasureSpec(View.MeasureSpec.getSize(widthSpec),View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
                int limit=HudViewport.detailHeight(usableScreen.height(),dp(44)+footer.getMeasuredHeight(),
                        dp(48),runningLayout);
                super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));
            }
        };
        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(4));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
        phase=detailRow(c,"현재");
        completedCaption=detailRow(c,"완료");
        reader=detailRow(c,"인식");
        recognized=detailRow(c,"최근 인식");
        previous=detailRow(c,"직전");
        next=detailRow(c,"다음 대기");
        cycle=detailRow(c,"한 바퀴");
        total=detailRow(c,"전체");
        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));
        footer=new LinearLayout(c);
        footer.setPadding(dp(12),dp(4),dp(12),dp(10));
        view.addView(footer,new LinearLayout.LayoutParams(-1,-2));
        target=Ui.button(c,"");
        target.setContentDescription("인식할 글자 바로 변경");
        target.setTextSize(13);
        target.setMaxLines(1);
        target.setEllipsize(TextUtils.TruncateAt.END);
        footer.addView(target,new LinearLayout.LayoutParams(-1,-2));
        target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
        refreshTargets();
        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        params.setFitInsetsTypes(0);params.gravity=Gravity.TOP|Gravity.LEFT;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
    }
    private TextView detailRow(Context context,String caption){
        LinearLayout row=new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBaselineAligned(true);
        row.setPadding(0,dp(2),0,dp(2));
        float fontScale=context.getResources().getConfiguration().fontScale;
        details.addView(row,new LinearLayout.LayoutParams(-1,dp(27*Math.max(1f,fontScale))));
        TextView label=new TextView(context);
        label.setText(caption);
        label.setTextSize(12);
        label.setTextColor(Ui.muted(context));
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        LinearLayout.LayoutParams labelSize=new LinearLayout.LayoutParams(dp(50*Math.min(1.6f,fontScale)),-2);
        labelSize.setMarginEnd(dp(8));
        row.addView(label,labelSize);

        TextView value=new TextView(context);
        value.setTextSize(13);
        value.setTextColor(Ui.ink(context));
        value.setLines(1);
        value.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
        return value;
    }
    private ImageButton headerButton(Context c,LinearLayout header,int drawable,String description){
        ImageButton button=icon(c,drawable,description);
        button.setPadding(dp(8),dp(10),dp(8),dp(10));
        header.addView(button,new LinearLayout.LayoutParams(0,-1,1));
        return button;
    }
    private Rect usableBounds(){
        int[] screen=owner.size();
        Insets bars=wm.getMaximumWindowMetrics().getWindowInsets().getInsetsIgnoringVisibility(
                WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
        return new Rect(bars.left,bars.top,Math.max(bars.left+1,screen[0]-bars.right),
                Math.max(bars.top+1,screen[1]-bars.bottom));
    }
    private int width(){
        return Math.min(dp(expanded?280:192),Math.max(1,usableScreen.width()-dp(16)));
    }
    private boolean clamp(){
        int x=params.x,y=params.y;
        int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());
        params.x=Math.max(usableScreen.left,Math.min(x,usableScreen.right-params.width));
        params.y=Math.max(usableScreen.top,Math.min(y,usableScreen.bottom-height));
        return params.x!=x||params.y!=y;
    }
    private void applyExpanded(){
        detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);
        footer.setVisibility(expanded?View.VISIBLE:View.GONE);
        expand.setImageResource(expanded?R.drawable.pxe_fold_up:R.drawable.pxe_dropdown);
        expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");
    }
    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_details_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
    private void fitScreen(){
        Rect available=usableBounds();
        if(available.equals(usableScreen))return;
        owner.controller().overlayChanged();
        usableScreen.set(available);
        params.width=width();
        detailScroll.requestLayout();
        clamp();
        if(view.isAttachedToWindow())wm.updateViewLayout(view,params);
    }
    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){int beforeX=params.x,beforeY=params.y;params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();
                if(!owner.controller().canMoveDuringDetection(view,params.x-beforeX,params.y-beforeY)){params.x=beforeX;params.y=beforeY;return true;}
                owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
            case MotionEvent.ACTION_CANCEL:return true;
            default:return false;
        }}
    });}
    void moveForDetection(int dx,int dy){
        if(view==null||!view.isAttachedToWindow())return;
        int[] location=new int[2];
        view.getLocationOnScreen(location);
        params.x=location[0]+dx;
        params.y=location[1]+dy;
        clamp();
        owner.controller().overlayChanged();
        wm.updateViewLayout(view,params);
    }
    void restoreDetectionPosition(){
        if(view==null||!view.isAttachedToWindow())return;
        params.x=Ui.prefs(owner).getInt("hud_x",dp(12));
        params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));
        clamp();
        wm.updateViewLayout(view,params);
    }
    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);}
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
    private void refreshState(){
        if(view==null)return;
        String current=owner.compactCounter();
        Ui.textIfChanged(counter,current);
        String description=updateIndicator()+" · 매크로 반복 "+current;
        int planned=owner.plannedRounds();
        int completed=owner.completedRounds();
        int progressVisibility=planned>0?View.VISIBLE:View.INVISIBLE;
        if(repeatProgress.getVisibility()!=progressVisibility)repeatProgress.setVisibility(progressVisibility);
        if(planned>0){
            if(repeatProgress.getMax()!=planned)repeatProgress.setMax(planned);
            if(repeatProgress.getProgress()!=completed)repeatProgress.setProgress(completed,false);
            String completion=completed+"/"+planned+"회 완료 · "+(completed*100L/planned)+"%";
            if(expanded)Ui.textIfChanged(completedCaption,completion);
            description+=" · "+completion;
        }else if(expanded){
            Ui.textIfChanged(completedCaption,owner.hasRunStats()?completed+"회 · 무한 반복":"—");
        }
        description+=" · 끌어서 이동";
        if(!TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);
        int color=owner.paused?Ui.muted(owner):Ui.ink(owner);
        if(counter.getCurrentTextColor()!=color)counter.setTextColor(color);
        android.content.SharedPreferences prefs=Ui.prefs(owner);
        if(!shortcutState.equals(prefs.getString("target_words","[]"))
                ||!watchState.equals(prefs.getString("watch_config",""))
                ||!wordState.equals(prefs.getString("word",""))
                ||!activeState.equals(owner.activeTargetWord()))refreshTargets();
    }
    public void update(boolean visible){
        if(view!=null&&darkTheme!=Ui.dark(owner))close();
        if(view==null)build(visible);
        if(view==null)return;
        if(runningLayout!=owner.running){
            runningLayout=owner.running;
            detailScroll.requestLayout();
            if(expanded)view.post(()->{
                if(view==null||!view.isAttachedToWindow())return;
                clamp();
                wm.updateViewLayout(view,params);
            });
        }
        fitScreen();
        refreshState();
        boolean running=owner.running;
        boolean paused=owner.paused;
        updateButton(play,!owner.controller().recording&&(!running||paused));
        updateButton(pause,running&&!paused);
        updateButton(stop,running);
        String playLabel=running?"계속 실행":"글자 탐지 시작";
        if(!TextUtils.equals(play.getContentDescription(),playLabel))play.setContentDescription(playLabel);
        if(expanded){
            Ui.textIfChanged(phase,owner.hudPhase());
            String stage=owner.hudReader();
            long now=android.os.SystemClock.elapsedRealtime();
            if(!readerStage.equals(stage)){readerStage=stage;readerSince=now;}
            boolean waiting=stage.endsWith("복구")||stage.endsWith("대기")||stage.equals("대상 화면 확인");
            Ui.textIfChanged(reader,waiting?stage+" · "+(now-readerSince)/1000+"초":stage);
            Ui.textIfChanged(recognized,owner.hudLastRecognition());
            Ui.textIfChanged(previous,owner.hudPrevious());
            Ui.textIfChanged(next,owner.hudNext());
            Ui.textIfChanged(cycle,owner.hudCycle());
            Ui.textIfChanged(total,owner.hudTotal());
        }
        visible(visible);
    }
    private void updateButton(ImageButton button,boolean enabled){
        if(button.isEnabled()==enabled)return;
        button.setEnabled(enabled);
        button.setAlpha(enabled?1f:0.52f);
    }
    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
    View gestureView(){return view;}
    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
}
