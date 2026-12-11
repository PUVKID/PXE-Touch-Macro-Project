# PXE 48 → 49 · 전체 비교 7

[비교 목차](../pxe49.md)

~~~~~~~~diff
+            if(req==101||req==103){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException("파일을 열지 못했습니다");out.write(exportText.getBytes(StandardCharsets.UTF_8));}toast("저장했습니다");}
+            if(req==102){try(InputStream in=getContentResolver().openInputStream(data.getData())){if(in==null)throw new IOException("파일을 열지 못했습니다");ByteArrayOutputStream buffer=new ByteArrayOutputStream();byte[] chunk=new byte[8192];int count;while((count=in.read(chunk))!=-1){buffer.write(chunk,0,count);if(buffer.size()>2*1024*1024)throw new IOException("파일이 너무 큽니다");}byte[] b=buffer.toByteArray();if(b.length>2*1024*1024)throw new IOException("파일이 너무 큽니다");Macro loaded=new Macro(new JSONObject(new String(b,StandardCharsets.UTF_8)));loaded.validate();macro=loaded;save();render();toast("불러왔습니다");}}
+        }catch(Exception e){toast("파일 처리 실패 · "+e.getMessage());}
+    }
+    private void logs(){String log=MacroService.get()==null?getSharedPreferences("macros",0).getString("last_log","기록 없음"):MacroService.get().logText();LinearLayout f=form();text(f,log.isEmpty()?"기록 없음":log,12,ink);show(new AlertDialog.Builder(this).setTitle("최근 실행 기록").setView(wrap(f)).setPositiveButton("닫기",null).setNeutralButton("파일 저장",(d,w)->{exportText=log;startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"매크로 실행기록.txt"),103);}),null);}
+    private void errorLogs(){
+        try{String log=new ErrorJournal(getFilesDir()).read();LinearLayout f=form();text(f,"최근 실행 150줄과 별도로 보관합니다. 시각·오류 종류·실행 상태만 저장하며, 128KB 파일 두 개로 순환합니다.",12,muted);text(f,log.isEmpty()?"오류 기록 없음":log,12,ink);
+            show(new AlertDialog.Builder(this).setTitle("지속 오류 기록").setView(wrap(f)).setPositiveButton("닫기",null).setNeutralButton("파일 저장",(d,w)->{exportText=log;startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/plain").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"PXE 오류기록.txt"),103);}),null);
+        }catch(IOException e){toast("오류 기록 파일을 읽지 못했습니다 · 저장 공간을 확인하세요");}
+    }
+    private void help(){
+      LinearLayout f=form();text(f,"PXE · 원하는 글자를 자동 터치",21,ink);
+      text(f,"순서대로 설정",18,blue);text(f,"탐지 탭에서 글자 → 최대 6개 순위 영역 → 매크로 녹화 → 대기 시간 → 실행 준비를 차례대로 진행합니다. 영역을 저장하거나 녹화를 완료하면 안내로 돌아옵니다. 기존 매크로를 선택해 사용할 수도 있습니다.",14,ink);
+      text(f,"순위와 새로고침",18,blue);text(f,"매번 1순위부터 6순위까지 확인하고 처음 글자가 있는 영역을 실행합니다. 1순위가 없고 2순위에 있으면 2순위를 실행합니다. 완료 후 기본 10분을 쉬고 첫 새로고침을 합니다. 그때도 같은 2순위에 글자가 있으면 다시 실행합니다. 아무 영역에도 글자가 없으면 기본 10초마다 새로고침합니다. 쉬는 시간은 분과 초로 직접 정할 수 있습니다. 쉬는 동안에는 재실행하지 않습니다.",14,ink);
+      text(f,"하단 실행 표시",18,blue);text(f,"현재 순위, 매크로 반복과 동작, 대기 남은 시간, 직전 한 바퀴와 전체 경과 시간을 하단에 표시합니다. 한 바퀴는 글자를 눌러 들어간 순간부터 매크로와 뒤로가기를 마치고 목록 화면 대기를 끝낼 때까지입니다. 전체 경과 시간에는 새로고침 대기와 일시정지도 포함됩니다. 하단 표시는 터치를 통과시키고 OCR 캡처 순간에는 인식에 섞이지 않도록 잠깐 숨깁니다.",14,ink);
+      text(f,"시간 입력은 초 단위",18,blue);text(f,"1은 1초, 0.5는 반 초, 1.5는 1.5초입니다. 기존 저장본과 녹화 시간도 자동으로 초 단위로 표시됩니다.",14,ink);
+      text(f,"글자 탭에서 문구를 입력하세요. ‘글자 찾기 시작’을 누르면 3초 뒤 인식해 터치합니다. ‘미리보기’는 초록 테두리로 위치만 표시합니다. 다른 앱에서 쓰려면 ‘다른 앱에서 사용’을 눌러 그 앱으로 이동해 ‘글자’를 누르세요.",14,ink);
+      text(f,"곡선·멀티터치 녹화",18,blue);text(f,"매크로 탭의 ‘녹화’ 또는 컨트롤 더보기의 ‘녹화’를 누릅니다. 손가락으로 탭, 곡선 스와이프, 두 손가락 확대·축소를 그리세요. 손을 떼면 원래 앱에 같은 제스처를 재생한 뒤 다음 동작을 녹화합니다. ‘녹화 끝내기’로 저장합니다. 녹화 영역에서는 제스처가 손을 뗀 뒤 전달됩니다. 동시 경로는 최대 20개, 한 제스처는 최대 59초입니다.",14,ink);
+      text(f,"다른 앱 위에서 편집",18,blue);text(f,"PXE 아이콘을 누르면 바로 접고 펼칩니다. 끌면 이동하고 길게 누르면 정지합니다. 더보기에서 탐지 시작과 영역 지정, 녹화와 동작 편집을 선택합니다. 번호 점을 끌면 터치 위치가 수정됩니다. 모양은 설정 탭에서 크기·불투명도·라이트/다크를 조절하세요.",14,ink);
+      text(f,"글자가 없을 때",18,blue);text(f,"글자 동작을 편집하면 정지, 건너뛰기, 뒤로가기 후 재검색, 같은 화면 재확인, 스크롤 재검색을 선택할 수 있습니다. 최대 횟수 후에도 못 찾으면 중단합니다. 검색 영역과 터치 보정도 지정할 수 있습니다. 캡처·OCR 오류는 글자 없음으로 처리하지 않습니다.",14,ink);
+      text(f,"실행과 데이터",18,blue);text(f,"실행 중에는 알림의 정지 버튼도 사용할 수 있습니다. 설정의 ‘화면 켜짐 유지’는 실행 동안만 적용됩니다. 잠금 화면이나 화면 회전 시 중단합니다. 이미 전달된 긴 제스처는 정지 후 잠깐 마무리될 수 있습니다. 이름별 저장과 JSON 파일로 백업하세요. 앱을 삭제하면 앱 안의 저장본은 사라집니다.",13,muted);
+      text(f,"한글 OCR은 기기 안에서 동작합니다. 보안 화면은 캡처가 막힐 수 있고, 폰트·화질에 따라 오인식할 수 있으므로 인식 테스트와 미리보기로 확인하세요. 문자 입력은 접근성 입력을 지원하는 입력 칸에서 가능합니다.",13,muted);show(new AlertDialog.Builder(this).setView(wrap(f)).setPositiveButton("닫기",null),null);
+    }
+    private void testScreen(){
+        testing=true;LinearLayout box=form();box.setBackgroundColor(Ui.bg(this));content(box);
+        text(box,"인식 테스트",24,ink);text(box,"아래 버튼은 화면 정보, 파란 캔버스 글자는 OCR로 테스트할 수 있습니다.",13,muted);
+        TextView result=text(box,"성공 횟수: 0",20,ink);int[] taps={0};button(box,"화면 확인",()->result.setText(getString(R.string.test_taps,++taps[0])));
+        View canvas=new View(this){@Override public boolean performClick(){return super.performClick();}Paint p=new Paint(3);@Override protected void onDraw(Canvas c){super.onDraw(c);c.drawColor(Ui.card(MainActivity.this));p.setColor(Ui.ink(MainActivity.this));p.setTypeface(getResources().getFont(R.font.nanum_gothic_bold));p.setTextSize(dp(27));p.setTextAlign(Paint.Align.CENTER);c.drawText("테스트 확인",getWidth()/2f,getHeight()/2f+dp(9),p);}};
+        box.addView(canvas,new LinearLayout.LayoutParams(-1,dp(160)));canvas.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_UP){v.performClick();result.setText(getString(R.string.ocr_taps,++taps[0]));}return true;});
+        button(box,"화면 정보 테스트 실행",()->demo("ACCESS","화면 확인"));button(box,"OCR 테스트 실행",()->demo("OCR","테스트 확인"));button(box,"편집 화면으로",this::render);font(box);
+    }
+    private void demo(String source,String value){if(!service())return;if(MacroService.get().running){toast("먼저 정지하세요");return;}Macro m=new Macro();m.name="인식 테스트";m.startDelay=1000;Step s=new Step("TEXT_TAP");s.text=value;s.source=source;s.timeout=5000;m.steps.add(s);MacroService.get().start(m);}
+    private void toast(String s){Toast.makeText(this,s==null?"설정을 확인하세요":s,Toast.LENGTH_LONG).show();}
+}
--- 48차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
+++ 49차/source/app/src/main/java/kr/yunseok/touchmacro/RunHud.java
@@ -11,12 +11,14 @@
     private final WindowManager wm;
     private LinearLayout view,details,shortcuts;
     private ScrollView detailScroll;
-    private TextView indicator,counter,phase,reader,previous,next,cycle,total;
+    private TextView indicator,counter,phase,reader,recognized,previous,next,cycle,total;
+    private String readerStage="";
+    private long readerSince;
     private ImageButton expand, play, pause, stop;
     private Button target;
     private WindowManager.LayoutParams params;
     private boolean expanded,gesturePassThrough;
-    private boolean darkTheme;
+    private boolean darkTheme, runningLayout;
     private String shortcutState="",watchState="",wordState="",activeState="";
     private int screenWidth,screenHeight;
     public RunHud(MacroService owner){this.owner=owner;wm=(WindowManager)owner.getSystemService(Context.WINDOW_SERVICE);}
@@ -26,9 +28,9 @@
     }
     private void build(boolean visible){
         Context c=Ui.themed(owner);darkTheme=Ui.dark(owner);int[] size=owner.size();screenWidth=size[0];screenHeight=size[1];expanded=Ui.prefs(owner).getBoolean("hud_details_expanded",false);
-        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),12));view.setElevation(dp(2));
+        owner.controller().overlayChanged();view=new LinearLayout(c);view.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(l!=ol||t!=ot||r!=or||b!=ob)owner.controller().overlayChanged();});view.setOrientation(LinearLayout.VERTICAL);view.setBackground(Ui.outline(c,Ui.card(c),16));view.setElevation(dp(2));
         LinearLayout header=new LinearLayout(c);header.setGravity(Gravity.CENTER_VERTICAL);view.addView(header,new LinearLayout.LayoutParams(-1,dp(44)));
-        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(12);
+        indicator=new TextView(c);indicator.setGravity(Gravity.CENTER);indicator.setTextSize(13);
         indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
         header.addView(indicator,new LinearLayout.LayoutParams(dp(16),-1));drag(indicator);
         counter=new TextView(c);counter.setTextSize(13);counter.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);counter.setTextColor(Ui.ink(c));counter.setGravity(Gravity.CENTER);counter.setSingleLine(true);counter.setPadding(0,0,0,0);header.addView(counter,new LinearLayout.LayoutParams(0,-1,1.25f));drag(counter);
@@ -41,13 +43,23 @@
         expand=headerButton(c,header,R.drawable.pxe_dropdown,"진행 상세 펼치기");
         expand.setOnClickListener(v->setExpanded(!expanded));
         // 가로 화면과 큰 글꼴에서도 상세가 창 밖으로 밀려나지 않게 스크롤 높이를 제한합니다.
-        detailScroll=new ScrollView(c){@Override protected void onMeasure(int widthSpec,int heightSpec){int limit=Math.max(dp(48),owner.size()[1]-dp(140));super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST));}};
+        runningLayout=owner.running;
+        detailScroll=new ScrollView(c){
+            @Override protected void onMeasure(int widthSpec,int heightSpec){
+                int screenHeight=owner.size()[1];
+                // Keep the control strip visible and let only the details scroll.
+                int limit=runningLayout ? screenHeight/3-dp(44) : screenHeight-dp(140);
+                super.onMeasure(widthSpec,View.MeasureSpec.makeMeasureSpec(
+                        Math.max(dp(48),limit),View.MeasureSpec.AT_MOST));
+            }
+        };
         detailScroll.setFillViewport(false);view.addView(detailScroll,new LinearLayout.LayoutParams(-1,-2));
         details=new LinearLayout(c);details.setOrientation(LinearLayout.VERTICAL);details.setPadding(dp(12),0,dp(12),dp(12));detailScroll.addView(details,new ScrollView.LayoutParams(-1,-2));
         phase=detailRow(c,"현재");
         reader=detailRow(c,"인식");
+        recognized=detailRow(c,"최근 인식");
         previous=detailRow(c,"직전");
-        next=detailRow(c,"대기");
+        next=detailRow(c,"다음 대기");
         cycle=detailRow(c,"한 바퀴");
         total=detailRow(c,"전체");
         target=Ui.button(c,"");target.setContentDescription("인식할 글자 바로 변경");target.setTextSize(13);target.setMaxLines(1);target.setEllipsize(TextUtils.TruncateAt.END);details.addView(target,new LinearLayout.LayoutParams(-1,-2));target.setOnClickListener(v->TargetWords.showEditor(owner,this::refreshTargets));
@@ -63,13 +75,17 @@
         row.setBaselineAligned(true);
         row.setPadding(0,dp(2),0,dp(2));
         float fontScale=context.getResources().getConfiguration().fontScale;
-        details.addView(row,new LinearLayout.LayoutParams(-1,dp(23*Math.max(1f,fontScale))));
+        details.addView(row,new LinearLayout.LayoutParams(-1,dp(27*Math.max(1f,fontScale))));
         TextView label=new TextView(context);
         label.setText(caption);
         label.setTextSize(12);
         label.setTextColor(Ui.muted(context));
-        label.setLines(1);
-        row.addView(label,new LinearLayout.LayoutParams(dp(48*Math.min(1.6f,fontScale)),-2));
+        label.setSingleLine(true);
+        label.setEllipsize(TextUtils.TruncateAt.END);
+        label.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
+        LinearLayout.LayoutParams labelSize=new LinearLayout.LayoutParams(dp(50*Math.min(1.6f,fontScale)),-2);
+        labelSize.setMarginEnd(dp(8));
+        row.addView(label,labelSize);
 
         TextView value=new TextView(context);
         value.setTextSize(13);
@@ -150,6 +166,15 @@
         if(view!=null&&darkTheme!=Ui.dark(owner))close();
         if(view==null)build(visible);
         if(view==null)return;
+        if(runningLayout!=owner.running){
+            runningLayout=owner.running;
+            detailScroll.requestLayout();
+            if(expanded)view.post(()->{
+                if(view==null||!view.isAttachedToWindow())return;
+                clamp();
+                wm.updateViewLayout(view,params);
+            });
+        }
         fitScreen();
         refreshState();
         boolean running=owner.running;
@@ -161,7 +186,12 @@
         if(!TextUtils.equals(play.getContentDescription(),playLabel))play.setContentDescription(playLabel);
         if(expanded){
             Ui.textIfChanged(phase,owner.hudPhase());
-            Ui.textIfChanged(reader,owner.hudReader());
+            String stage=owner.hudReader();
+            long now=android.os.SystemClock.elapsedRealtime();
+            if(!readerStage.equals(stage)){readerStage=stage;readerSince=now;}
+            boolean waiting=stage.endsWith("복구")||stage.endsWith("대기")||stage.equals("대상 화면 확인");
+            Ui.textIfChanged(reader,waiting?stage+" · "+(now-readerSince)/1000+"초":stage);
+            Ui.textIfChanged(recognized,owner.hudLastRecognition());
             Ui.textIfChanged(previous,owner.hudPrevious());
             Ui.textIfChanged(next,owner.hudNext());
             Ui.textIfChanged(cycle,owner.hudCycle());
--- 48차/source/app/src/main/java/kr/yunseok/touchmacro/Ui.java
+++ 49차/source/app/src/main/java/kr/yunseok/touchmacro/Ui.java
@@ -58,7 +58,7 @@
   android.graphics.drawable.Drawable centered=new android.graphics.drawable.Drawable(){public void draw(android.graphics.Canvas canvas){android.graphics.Rect b=getBounds();int size=Math.min(dp(c,20),Math.min(b.width(),b.height()));int x=b.centerX()-size/2,y=b.centerY()-size/2;icon.setBounds(x,y,x+size,y+size);icon.draw(canvas);}public void setAlpha(int alpha){icon.setAlpha(alpha);}public void setColorFilter(android.graphics.ColorFilter filter){icon.setColorFilter(filter);}public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}};
   button.setForeground(new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{focusRing(c),centered}));
  }
- public static int onAccent(Context c){return 0xff17243b;}
+ public static int onAccent(Context c){return 0xff0c2534;}
  // 선택값과 펼친 목록이 같은 글꼴·여백·줄바꿈 규칙을 사용합니다.
  public static Spinner spinner(Context c,String[] labels,int selected){
   Spinner spinner=new Spinner(c);spinner.setMinimumHeight(dp(c,48));
--- 48차/source/app/src/main/java/kr/yunseok/touchmacro/WatchConfig.java
+++ 49차/source/app/src/main/java/kr/yunseok/touchmacro/WatchConfig.java
@@ -9,7 +9,7 @@
     public final java.util.ArrayList<String> targetTexts=new java.util.ArrayList<>();
     public Step rule = new Step("TEXT_WAIT");
     public String macroName = "";
-    public int intervalSeconds = 10, repetitions = 15, entryMs = 1500, settleMs = 1500, returnMs = 1500, backCount = 1, maxMinutes = 0;
+    public int intervalSeconds = 10, repetitions = 15, entryMs = 1500, settleMs = 1500, returnMs = 1500, backCount = 1;
     public int startMs=3000,repeatGapMs=1000,beforeBackMs=0,rearmMs=2000;
     public int cooldownMs=600000;
     public String targetPackage="";
@@ -31,7 +31,7 @@
         org.json.JSONArray areas=o.optJSONArray("priorityAreas");if(areas!=null){if(areas.length()>6)throw new IllegalArgumentException("우선순위 영역은 최대 6개입니다");for(int i=0;i<areas.length();i++)priorityAreas.add(new WatchArea(areas.optJSONObject(i)));}
         targetPackage=o.optString("targetPackage","");preventDuplicate=o.optBoolean("preventDuplicate",false);
         settleMs=o.optInt("settleMs",1500);returnMs=o.optInt("returnMs",1500);
-        backCount=o.optInt("backCount",1);maxMinutes=o.optInt("maxMinutes",0);
+        backCount=o.optInt("backCount",1);
         direction=o.optString("direction","PULL_DOWN");tapFound=o.optBoolean("tapFound",true);waitForRefresh=o.optBoolean("waitForRefresh",true);
         // This requested workflow is the new preset; retain the old word, region and macro.
         if(!o.has("repetitions")){intervalSeconds=10;tapFound=true;waitForRefresh=true;}
@@ -43,7 +43,7 @@
             .put("intervalSeconds",intervalSeconds).put("repetitions",repetitions).put("entryMs",entryMs).put("settleMs",settleMs).put("returnMs",returnMs)
             .put("startMs",startMs).put("repeatGapMs",repeatGapMs).put("beforeBackMs",beforeBackMs).put("rearmMs",rearmMs).put("targetPackage",targetPackage).put("preventDuplicate",preventDuplicate)
             .put("cooldownMs",cooldownMs)
-            .put("backCount",backCount).put("maxMinutes",maxMinutes).put("direction",direction).put("tapFound",tapFound).put("waitForRefresh",waitForRefresh);
+            .put("backCount",backCount).put("maxMinutes",0).put("direction",direction).put("tapFound",tapFound).put("waitForRefresh",waitForRefresh);
         }catch(Exception e){throw new IllegalStateException(e);}
     }
     public void validate() {
@@ -63,7 +63,7 @@
         if(cooldownMs<0||cooldownMs>86400000)throw new IllegalArgumentException("완료 후 대기는 0~86400초입니다");
         if(!targetPackage.isEmpty()&&!targetPackage.matches("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+"))throw new IllegalArgumentException("대상 앱을 다시 지정하세요");
         if(backCount<1||backCount>10)throw new IllegalArgumentException("뒤로가기는 1~10회입니다");
-        if(maxMinutes<0||maxMinutes>1440)throw new IllegalArgumentException("탐지 제한 시간은 0~1440분입니다");
+
         if(!direction.equals("PULL_DOWN")&&!direction.equals("SCROLL_DOWN"))throw new IllegalArgumentException("새로고침 방향을 확인하세요");
     }
     public void validateMacro(Macro m) {
--- 48차/source/app/src/main/res/drawable/ic_launcher_foreground.xml
+++ 49차/source/app/src/main/res/drawable/ic_launcher_foreground.xml
@@ -1,3 +1,8 @@
-<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108"><group android:scaleX="1.35" android:scaleY="1.35" android:translateX="21.6" android:translateY="21.6"><path android:fillColor="#00000000" android:strokeColor="#F5C84C" android:strokeWidth="3.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M12,25C11,15 21,10 29,13L35,17M30,18L36,18L35,12"/>
-<path android:fillColor="#00000000" android:strokeColor="#F0F4FA" android:strokeWidth="3.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M36,23C37,33 27,38 19,35L13,31M18,30L12,30L13,36"/>
-<path android:fillColor="#F5C84C" android:pathData="M22,19.5L29,24L22,28.5Z"/></group></vector>
+<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
+    <group android:scaleX="1.4" android:scaleY="1.4" android:translateX="20.4" android:translateY="20.4">
+    <path android:fillColor="#00000000" android:strokeColor="#53D7FF" android:strokeWidth="2.1" android:strokeLineCap="round" android:pathData="M9,32 C8,26 14,18 23,14 C31,10 39,11 40,16 C42,22 36,29 27,34 C19,38 11,38 9,32Z"/>
+    <path android:fillColor="#00000000" android:strokeColor="#9380FF" android:strokeWidth="1.6" android:strokeLineCap="round" android:pathData="M13,12 C17,8 25,11 32,18 C39,25 42,33 38,37 C34,41 26,38 19,31 C12,24 9,16 13,12Z"/>
+    <path android:fillColor="#F1F5FF" android:pathData="M24,18 A6,6 0,1 1,24,30 A6,6 0,1 1,24,18Z"/>
+    <path android:fillColor="#FF7EBD" android:pathData="M37,13 A3,3 0,1 1,37,19 A3,3 0,1 1,37,13Z"/>
+    </group>
+</vector>
--- 48차/source/app/src/main/res/drawable/ic_macro.xml
+++ 49차/source/app/src/main/res/drawable/ic_macro.xml
@@ -1,3 +1,7 @@
-<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="48dp" android:height="48dp" android:viewportWidth="48" android:viewportHeight="48"><path android:fillColor="#17243B" android:pathData="M12,0H36Q48,0 48,12V36Q48,48 36,48H12Q0,48 0,36V12Q0,0 12,0Z"/><path android:fillColor="#00000000" android:strokeColor="#F5C84C" android:strokeWidth="3.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M12,25C11,15 21,10 29,13L35,17M30,18L36,18L35,12"/>
-<path android:fillColor="#00000000" android:strokeColor="#F0F4FA" android:strokeWidth="3.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M36,23C37,33 27,38 19,35L13,31M18,30L12,30L13,36"/>
-<path android:fillColor="#F5C84C" android:pathData="M22,19.5L29,24L22,28.5Z"/></vector>
+<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="48dp" android:height="48dp" android:viewportWidth="48" android:viewportHeight="48">
+    <path android:fillColor="#0C111D" android:pathData="M12,0 H36 Q48,0 48,12 V36 Q48,48 36,48 H12 Q0,48 0,36 V12 Q0,0 12,0Z"/>
+    <path android:fillColor="#00000000" android:strokeColor="#53D7FF" android:strokeWidth="2.1" android:strokeLineCap="round" android:pathData="M9,32 C8,26 14,18 23,14 C31,10 39,11 40,16 C42,22 36,29 27,34 C19,38 11,38 9,32Z"/>
+    <path android:fillColor="#00000000" android:strokeColor="#9380FF" android:strokeWidth="1.6" android:strokeLineCap="round" android:pathData="M13,12 C17,8 25,11 32,18 C39,25 42,33 38,37 C34,41 26,38 19,31 C12,24 9,16 13,12Z"/>
+    <path android:fillColor="#F1F5FF" android:pathData="M24,18 A6,6 0,1 1,24,30 A6,6 0,1 1,24,18Z"/>
+    <path android:fillColor="#FF7EBD" android:pathData="M37,13 A3,3 0,1 1,37,19 A3,3 0,1 1,37,13Z"/>
+</vector>
--- 48차/source/app/src/main/res/drawable/ic_stat_nex.xml
+++ 49차/source/app/src/main/res/drawable/ic_stat_nex.xml
@@ -1,3 +1,4 @@
-<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="48" android:viewportHeight="48"><path android:fillColor="#00000000" android:strokeColor="#FFFFFF" android:strokeWidth="3.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M12,25C11,15 21,10 29,13L35,17M30,18L36,18L35,12"/>
-<path android:fillColor="#00000000" android:strokeColor="#FFFFFF" android:strokeWidth="3.8" android:strokeLineCap="round" android:strokeLineJoin="round" android:pathData="M36,23C37,33 27,38 19,35L13,31M18,30L12,30L13,36"/>
-<path android:fillColor="#FFFFFF" android:pathData="M22,19.5L29,24L22,28.5Z"/></vector>
+<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="48" android:viewportHeight="48">
+    <path android:fillColor="#00000000" android:strokeColor="#FFFFFF" android:strokeWidth="3.6" android:strokeLineCap="round" android:pathData="M9,32 C8,26 14,18 23,14 C31,10 39,11 40,16 C42,22 36,29 27,34 C19,38 11,38 9,32Z"/>
+    <path android:fillColor="#FFFFFF" android:pathData="M24,18 A6,6 0,1 1,24,30 A6,6 0,1 1,24,18Z"/>
+</vector>
--- 48차/source/app/src/main/res/values/astryx_colors.xml
+++ 49차/source/app/src/main/res/values/astryx_colors.xml
@@ -1,15 +1,15 @@
-<?xml version="1.0" encoding="utf-8"?>
-<resources>
-    <color name="astryx_accent_light">#F5C84C</color>
-    <color name="astryx_background_light">#F3F5F8</color>
-    <color name="astryx_border_light">#D6DFEA</color>
-    <color name="astryx_muted_light">#59667A</color>
-    <color name="astryx_surface_light">#FFFFFF</color>
-    <color name="astryx_text_light">#17243B</color>
-    <color name="astryx_accent_dark">#F5C84C</color>
-    <color name="astryx_background_dark">#101827</color>
-    <color name="astryx_border_dark">#334159</color>
-    <color name="astryx_muted_dark">#ADBBD0</color>
-    <color name="astryx_surface_dark">#192438</color>
-    <color name="astryx_text_dark">#F0F4FA</color>
-</resources>
+<?xml version="1.0" encoding="utf-8"?>
+<resources>
+    <color name="astryx_accent_light">#53D7FF</color>
+    <color name="astryx_background_light">#F4F7FD</color>
+    <color name="astryx_border_light">#D8E1EF</color>
+    <color name="astryx_muted_light">#4D5D75</color>
+    <color name="astryx_surface_light">#FFFFFF</color>
+    <color name="astryx_text_light">#151E32</color>
+    <color name="astryx_accent_dark">#53D7FF</color>
+    <color name="astryx_background_dark">#0C111D</color>
+    <color name="astryx_border_dark">#303C57</color>
+    <color name="astryx_muted_dark">#A9B7D0</color>
+    <color name="astryx_surface_dark">#151E30</color>
+    <color name="astryx_text_dark">#F1F5FF</color>
+</resources>
--- 48차/source/app/src/main/res/values/nex_colors.xml
+++ 49차/source/app/src/main/res/values/nex_colors.xml
@@ -1,8 +1,8 @@
 <?xml version="1.0" encoding="utf-8"?>
 <resources>
- <color name="nex_blue">#17243B</color>
- <color name="nex_soft_light">#FFF2C4</color>
- <color name="nex_soft_dark">#393426</color>
- <color name="pxe_accent_ink_light">#17243B</color>
- <color name="pxe_accent_ink_dark">#F5C84C</color>
+ <color name="nex_blue">#151E32</color>
+ <color name="nex_soft_light">#E1F5FF</color>
+ <color name="nex_soft_dark">#1A344C</color>
+ <color name="pxe_accent_ink_light">#075B79</color>
+ <color name="pxe_accent_ink_dark">#53D7FF</color>
 </resources>
--- 48차/source/app/src/test/java/kr/yunseok/touchmacro/ContinuousWaitTest.java
+++ 49차/source/app/src/test/java/kr/yunseok/touchmacro/ContinuousWaitTest.java
@@ -1,24 +1,36 @@
-package kr.yunseok.touchmacro;
-import org.json.JSONObject;
-import org.junit.Test;
-import static org.junit.Assert.*;
-
-public class ContinuousWaitTest {
-    @Test public void oldZeroTimeoutRemainsSingleCheckAndKeepsAfter()throws Exception{
-        Step step=new Step(new JSONObject("{\"type\":\"TEXT_TAP\",\"text\":\"확인\",\"timeout\":0,\"after\":1234}"));
-        step.validate(1);assertFalse(step.waitForever);assertFalse(step.immediate);assertEquals(0,step.timeout);assertEquals(1234,step.completionDelay());
-    }
-    @Test public void oldFiniteTimeoutDoesNotAcquireNewOptions(){
-        Step step=new Step("TEXT_WAIT");step.text="다음";step.timeout=600000;Step loaded=new Step(step.json());
-        loaded.validate(1);assertFalse(loaded.waitForever);assertFalse(loaded.immediate);assertEquals(600000,loaded.timeout);
-    }
-    @Test public void explicitOptionsRoundTripWithoutOverwritingSavedDelay(){
-        Step step=new Step("TEXT_TAP");step.text="계속";step.timeout=0;step.after=9999;step.afterJitter=100;step.waitForever=true;step.immediate=true;
-        Step loaded=new Step(step.json());loaded.validate(1);assertTrue(loaded.waitForever);assertTrue(loaded.immediate);assertEquals(0,loaded.completionDelay());assertEquals(9999,loaded.after);assertEquals(100,loaded.afterJitter);
-        loaded.immediate=false;assertEquals(9999,loaded.completionDelay());
-    }
-    @Test(expected=IllegalArgumentException.class) public void branchCannotHideMissingBranchForever(){Step step=new Step("TEXT_BRANCH");step.text="확인";step.waitForever=true;step.validate(1);}
-    @Test(expected=IllegalArgumentException.class) public void coordinateActionCannotEnableTextImmediate(){Step step=new Step("TAP");step.immediate=true;step.validate(1);}
-    @Test public void explicitUnlimitedWaitHasNoHiddenThirtyMinuteWatchDeadline(){Macro m=new Macro();m.maxMinutes=0;Step s=new Step("TEXT_WAIT");s.text="다음";s.waitForever=true;m.steps.add(s);assertEquals(0,m.watchDeadline(1000,0));assertEquals(5000,m.watchDeadline(1000,5000));m.maxMinutes=2;assertEquals(121000,m.watchDeadline(1000,0));}
-    @Test public void oldUnlimitedWatchSequenceKeepsExistingThirtyMinuteBoundary(){Macro m=new Macro();m.maxMinutes=0;m.steps.add(new Step("WAIT"));assertEquals(1801000,m.watchDeadline(1000,0));}
-}
+package kr.yunseok.touchmacro;
+import org.json.JSONObject;
+import org.junit.Test;
+import static org.junit.Assert.*;
+
+public class ContinuousWaitTest {
+    @Test public void oldZeroTimeoutRemainsSingleCheckAndKeepsAfter()throws Exception{
+        Step step=new Step(new JSONObject("{\"type\":\"TEXT_TAP\",\"text\":\"확인\",\"timeout\":0,\"after\":1234}"));
+        step.validate(1);assertFalse(step.waitForever);assertFalse(step.immediate);assertEquals(0,step.timeout);assertEquals(1234,step.completionDelay());
+    }
+    @Test public void oldFiniteTimeoutDoesNotAcquireNewOptions(){
+        Step step=new Step("TEXT_WAIT");step.text="다음";step.timeout=600000;Step loaded=new Step(step.json());
+        loaded.validate(1);assertFalse(loaded.waitForever);assertFalse(loaded.immediate);assertEquals(600000,loaded.timeout);
+    }
+    @Test public void explicitOptionsRoundTripWithoutOverwritingSavedDelay(){
+        Step step=new Step("TEXT_TAP");step.text="계속";step.timeout=0;step.after=9999;step.afterJitter=100;step.waitForever=true;step.immediate=true;
+        Step loaded=new Step(step.json());loaded.validate(1);assertTrue(loaded.waitForever);assertTrue(loaded.immediate);assertEquals(0,loaded.completionDelay());assertEquals(9999,loaded.after);assertEquals(100,loaded.afterJitter);
+        loaded.immediate=false;assertEquals(9999,loaded.completionDelay());
+    }
+    @Test(expected=IllegalArgumentException.class) public void branchCannotHideMissingBranchForever(){Step step=new Step("TEXT_BRANCH");step.text="확인";step.waitForever=true;step.validate(1);}
+    @Test(expected=IllegalArgumentException.class) public void coordinateActionCannotEnableTextImmediate(){Step step=new Step("TAP");step.immediate=true;step.validate(1);}
+    @Test public void oldMacroTimeLimitIsDiscardedOnImport() throws Exception {
+        Macro macro=new Macro();
+        macro.steps.add(new Step("WAIT"));
+        Macro imported=new Macro(macro.json().put("maxMinutes",30));
+        assertEquals(0,imported.json().getInt("maxMinutes"));
+        assertEquals(1,imported.rounds);
+    }
+    @Test public void oldWatchTimeLimitIsDiscardedOnImport() throws Exception {
+        WatchConfig watch=new WatchConfig();
+        watch.repetitions=15;
+        WatchConfig imported=new WatchConfig(watch.json().put("maxMinutes",1));
+        assertEquals(0,imported.json().getInt("maxMinutes"));
+        assertEquals(15,imported.repetitions);
+    }
+}
--- 48차/source/tools/project_paths.py
+++ 49차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""48차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""49차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '48차':
+if _source.parent.name == '49차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build48' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build49' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('48차 기준 소스 또는 실제 build48 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '48차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build48/source')))
-DELIVERY = PROJECT / '48차'
+    raise RuntimeError('49차 기준 소스 또는 실제 build49 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '49차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build49/source')))
+DELIVERY = PROJECT / '49차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

~~~~~~~~
