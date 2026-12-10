# Source comparison

```diff
or.setTextSize(12);
+        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
+        header.addView(indicator,new LinearLayout.LayoutParams(dp(16),-1));drag(indicator);
+        counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1.25f));drag(counter);
+        play=headerButton(c,header,R.drawable.pxe_control_play,"글자 탐지 시작");
+        play.setOnClickListener(v->owner.controller().playDetection());
+        pause=headerButton(c,header,R.drawable.pxe_control_pause,"일시정지");
+        pause.setOnClickListener(v->{if(owner.running&&!owner.paused)owner.togglePause();});
+        stop=headerButton(c,header,R.drawable.pxe_control_stop,"정지");
+        stop.setOnClickListener(v->owner.stop());
+        expand=headerButton(c,header,R.drawable.pxe_dropdown,"진행 상세 펼치기");
+        expand.setOnClickListener(v->setExpanded(!expanded));
+        // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
+        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
+        detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
+        details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
+        phase=detailRow(c,"현재");
+        reader=detailRow(c,"인식");
+        previous=detailRow(c,"직전");
+        next=detailRow(c,"대기");
+        cycle=detailRow(c,"한 바퀴");
+        total=detailRow(c,"전체");
+        target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);target.setMaxLines(1);target.setEllipsize(TextUtils.TruncateAt.END);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
+        shortcuts=new LinearLayout(c);details.addView(shortcuts,new LinearLayout.LayoutParams(-1,-2));refreshTargets();
+        Ui.font(view);params=new WindowManager.LayoutParams(width(),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED|WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
+        params.gravity=Gravity.TOP|Gravity.START;params.x=Ui.prefs(owner).getInt("hud_x",dp(12));params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));applyExpanded();clamp();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;view.setVisibility(visible?View.VISIBLE:View.GONE);view.setAlpha(Ui.prefs(owner).getInt("hud_opacity",95)/100f);
+        try{wm.addView(view,params);}catch(WindowManager.BadTokenException error){view=null;owner.overlayTokenInvalid(error);return;}
+        view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});
+    }
+    private TextView detailRow(Context context,String caption){
+        LinearLayout row=new LinearLayout(context);
+        row.setGravity(Gravity.CENTER_VERTICAL);
+        row.setBaselineAligned(true);
+        row.setPadding(0,dp(2),0,dp(2));
+        float fontScale=context.getResources().getConfiguration().fontScale;
+        details.addView(row,new LinearLayout.LayoutParams(-1,dp(23*Math.max(1f,fontScale))));
+        TextView label=new TextView(context);
+        label.setText(caption);
+        label.setTextSize(12);
+        label.setTextColor(Ui.muted(context));
+        label.setLines(1);
+        row.addView(label,new LinearLayout.LayoutParams(dp(48*Math.min(1.6f,fontScale)),-2));
+
+        TextView value=new TextView(context);
+        value.setTextSize(13);
+        value.setTextColor(Ui.ink(context));
+        value.setLines(1);
+        value.setEllipsize(TextUtils.TruncateAt.END);
+        row.addView(value,new LinearLayout.LayoutParams(0,-2,1));
+        return value;
+    }
+    private ImageButton headerButton(Context c,LinearLayout header,int drawable,String description){
+        ImageButton button=icon(c,drawable,description);
+        button.setPadding(dp(8),dp(10),dp(8),dp(10));
+        header.addView(button,new LinearLayout.LayoutParams(0,-1,1));
+        return button;
+    }
+    private int width(){
+        return Math.min(dp(expanded?280:192),owner.size()[0]-dp(16));
+    }
+    private void clamp(){int[] size=owner.size();params.x=Math.max(0,Math.min(params.x,Math.max(0,size[0]-params.width)));int height=view==null?dp(44):Math.max(dp(44),view.getMeasuredHeight());params.y=Math.max(dp(24),Math.min(params.y,Math.max(dp(24),size[1]-height-dp(24))));}
+    private void applyExpanded(){
+        detailScroll.setVisibility(expanded?View.VISIBLE:View.GONE);
+        expand.setImageResource(expanded?R.drawable.pxe_fold_up:R.drawable.pxe_dropdown);
+        expand.setContentDescription(expanded?"진행 상세 접기":"진행 상세 펼치기");
+    }
+    private void setExpanded(boolean value){if(view==null)return;expanded=value;owner.controller().overlayChanged();Ui.prefs(owner).edit().putBoolean("hud_details_expanded",value).apply();applyExpanded();params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void savePosition(){Ui.prefs(owner).edit().putInt("hud_x",params.x).putInt("hud_y",params.y).apply();}
+    // 실제 창 좌표로 충돌을 판단해 자동 터치가 위젯 버튼에 전달되지 않게 합니다.
+    android.graphics.RectF touchBounds(){if(view==null||view.getVisibility()!=View.VISIBLE)return null;int[] location=new int[2];view.getLocationOnScreen(location);return new android.graphics.RectF(location[0],location[1],location[0]+view.getWidth(),location[1]+view.getHeight());}
+    private void fitScreen(){int[] size=owner.size();if(size[0]==screenWidth&&size[1]==screenHeight)return;owner.controller().overlayChanged();screenWidth=size[0];screenHeight=size[1];params.width=width();clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
+    private void drag(View handle){handle.setOnTouchListener(new View.OnTouchListener(){float x,y;int left,top;boolean moved;
+        public boolean onTouch(View target,MotionEvent event){switch(event.getActionMasked()){
+            case MotionEvent.ACTION_DOWN:x=event.getRawX();y=event.getRawY();left=params.x;top=params.y;moved=false;return true;
+            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){int beforeX=params.x,beforeY=params.y;params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();
+                if(!owner.controller().canMoveDuringDetection(view,params.x-beforeX,params.y-beforeY)){params.x=beforeX;params.y=beforeY;return true;}
+                owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
+            case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
+            case MotionEvent.ACTION_CANCEL:return true;
+            default:return false;
+        }}
+    });}
+    void moveForDetection(int dx,int dy){
+        if(view==null||!view.isAttachedToWindow())return;
+        int[] location=new int[2];
+        view.getLocationOnScreen(location);
+        params.x=location[0]+dx;
+        params.y=location[1]+dy;
+        clamp();
+        owner.controller().overlayChanged();
+        wm.updateViewLayout(view,params);
+    }
+    void restoreDetectionPosition(){
+        if(view==null||!view.isAttachedToWindow())return;
+        params.x=Ui.prefs(owner).getInt("hud_x",dp(12));
+        params.y=Ui.prefs(owner).getInt("hud_y",owner.size()[1]-dp(120));
+        clamp();
+        wm.updateViewLayout(view,params);
+    }
+    private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}});}
+    private String updateIndicator(){
+        String status=owner.status;
+        String label,symbol;
+        int color;
+        if(owner.paused){label="일시정지";symbol="Ⅱ";color=Ui.accent(owner);}
+        else if(owner.running){
+            boolean searching=owner.watching&&!"매크로 실행".equals(owner.watchPhase);
+            label=searching?"탐지 또는 대기 중":"실행 중";
+            symbol=searching?"◉":"▶";color=Ui.accent(owner);
+        }else if(status.startsWith("탐지 중단")||status.startsWith("중단")){
+            label="오류로 중단";symbol="!";color=Ui.ink(owner);
+        }else if("완료".equals(status)){label="완료";symbol="✓";color=Ui.ink(owner);}
+        else{label="정지";symbol="■";color=Ui.muted(owner);}
+        Ui.textIfChanged(indicator,symbol);
+        if(indicator.getCurrentTextColor()!=color)indicator.setTextColor(color);
+        return label;
+    }
+    private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description=updateIndicator()+" · 매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);int color=owner.paused?Ui.muted(owner):Ui.ink(owner);if(counter.getCurrentTextColor()!=color)counter.setTextColor(color);android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
+    public void update(boolean visible){
+        if(view!=null&&darkTheme!=Ui.dark(owner))close();
+        if(view==null)build(visible);
+        if(view==null)return;
+        fitScreen();
+        refreshState();
+        boolean running=owner.running;
+        boolean paused=owner.paused;
+        updateButton(play,!owner.controller().recording&&(!running||paused));
+        updateButton(pause,running&&!paused);
+        updateButton(stop,running);
+        String playLabel=running?"계속 실행":"글자 탐지 시작";
+        if(!TextUtils.equals(play.getContentDescription(),playLabel))play.setContentDescription(playLabel);
+        if(expanded){
+            Ui.textIfChanged(phase,owner.hudPhase());
+            Ui.textIfChanged(reader,owner.hudReader());
+            Ui.textIfChanged(previous,owner.hudPrevious());
+            Ui.textIfChanged(next,owner.hudNext());
+            Ui.textIfChanged(cycle,owner.hudCycle());
+            Ui.textIfChanged(total,owner.hudTotal());
+        }
+        visible(visible);
+    }
+    private void updateButton(ImageButton button,boolean enabled){
+        if(button.isEnabled()==enabled)return;
+        button.setEnabled(enabled);
+        button.setAlpha(enabled?1f:0.52f);
+    }
+    void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
+    View gestureView(){return view;}
+    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
+    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
+}
--- /dev/null
+++ 42차/source/app/src/main/res/drawable/pxe_fold_up.xml
@@ -0,0 +1 @@
+<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24"><path android:fillColor="#00000000" android:strokeColor="#17243B" android:strokeWidth="1.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M6,15L12,9L18,15"/></vector>
--- 41차/source/tools/project_paths.py
+++ 42차/source/tools/project_paths.py
@@ -1,29 +1,29 @@
-"""41차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
-from pathlib import Path
-import os
-
-_source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '41차':
-    PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build41' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
-    PROJECT = _source.parents[2]
-else:
-    raise RuntimeError('41차 기준 소스 또는 실제 build41 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '41차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build41/source')))
-DELIVERY = PROJECT / '41차'
-def runtime(relative, variable):
-    explicit = os.environ.get(variable)
-    if explicit:
-        return Path(explicit)
-    current = PROJECT / relative
-    if current.exists():
-        return current
-    previous = Path('D:/2026/PXE Project') / relative
-    if previous.exists():
-        return previous
-    raise RuntimeError('실제 실행 환경 경로를 지정하세요: ' + variable)
-SDK = runtime('코드/NEXTools/android-sdk', 'ANDROID_HOME')
-JDK = runtime('work/tools/jdk-17.0.20.1+1', 'JAVA_HOME')
-GRADLE = runtime('work/tools/gradle-8.13/bin/gradle.bat', 'PXE_GRADLE')
-SIGNING = runtime('코드/NEXSigning', 'NEX_SIGNING_DIR')
+"""42차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+from pathlib import Path
+import os
+
+_source = Path(__file__).resolve().parents[1]
+if _source.parent.name == '42차':
+    PROJECT = _source.parent.parent
+elif (_source.parent.name == 'build42' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+    PROJECT = _source.parents[2]
+else:
+    raise RuntimeError('42차 기준 소스 또는 실제 build42 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '42차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build42/source')))
+DELIVERY = PROJECT / '42차'
+def runtime(relative, variable):
+    explicit = os.environ.get(variable)
+    if explicit:
+        return Path(explicit)
+    current = PROJECT / relative
+    if current.exists():
+        return current
+    previous = Path('D:/2026/PXE Project') / relative
+    if previous.exists():
+        return previous
+    raise RuntimeError('실제 실행 환경 경로를 지정하세요: ' + variable)
+SDK = runtime('코드/NEXTools/android-sdk', 'ANDROID_HOME')
+JDK = runtime('work/tools/jdk-17.0.20.1+1', 'JAVA_HOME')
+GRADLE = runtime('work/tools/gradle-8.13/bin/gradle.bat', 'PXE_GRADLE')
+SIGNING = runtime('코드/NEXSigning', 'NEX_SIGNING_DIR')

```
