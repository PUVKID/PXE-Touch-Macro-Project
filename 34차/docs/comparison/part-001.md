# 33차 → 34차 · 1

```diff
--- 33차/source/README.md
+++ 34차/source/README.md
@@ -1,15 +1,17 @@
-# PXE 33차 소스 · 3.3.0
+# PXE 34차 · 3.4.0 소스
 
-새 ‘여러 글자 중 하나 찾기’는 1~6순위 영역에서 등록한 글자 중 하나를 찾아 기존 매크로를 실행합니다. 단일 글자 모드와 기존 매크로 동작은 유지합니다.
+| 구성 | 역할 |
+|---|---|
+| MacroService | 화면 읽기 지연 복구, 실제 터치와 OCR 단일 실행, 정지/일시정지 |
+| RunHud / FloatingController | 표시를 유지하는 이동식 진행창, 입력 통과, 자동 빈자리 배치 |
+| OverlaySnapshot | 자체 창 OCR 제외, 변경 세대 검사, 가림 미관측 보호 |
+| OcrInput | 작은 영역 최대3배, 단색 바깥 여백 축소, 분리된1~6영역 단일 atlas, 원좌표 복원 |
+| OcrSearchIndex / TextRules | 프레임 한정 원문·좌표 색인 공유, 한글 자모·영문·숫자 포함 검색 |
 
-| 기능 | 33차 동작 |
-|---|---|
-| 여러 글자 | 한 줄에 하나씩 최대 100개, 영역 순위 다음 등록 순서 |
-| 인식 | 같은 ScanFrame 캡처·OCR 결과를 모든 검색어가 공유 |
-| 중복 방지 | 영역과 검색어별로 처리 여부 저장, 해당 글자의 사라짐을 확인해 재무장 |
-| 빠른 변경 | 자주 쓰는 글자/하단 편집은 단일 글자로 전환, 여러 목록은 탐지 설정에서 편집 |
-| 화면 | 기존 네이비·옐로우 유지, 여러 글자 수 요약·자동 줄바꿈·짧은 설정창 제목 |
+기존 단일/다중 검색어·영역 순위·녹화·분기·초 단위 대기·반복·자주 쓰는 글자·라이트/다크를 유지합니다. AI/LLM은 추가하지 않습니다.
 
-[사용 안내](../사용안내.md) · [검증 결과](../검증_결과.md) · [빌드 방법](빌드방법.txt)
+빌드: `tools/project_paths.py`의 환경 경로와 `tools/sync_build.py`로 기준 소스를 일반 빌드 사본에 동기화합니다. Android SDK35/Java17 바이트코드/Gradle8.13, 기존 서명은 외부 `NEX_SIGNING_DIR`에서만 읽습니다. 키·비밀번호는 소스에 포함하지 않습니다.
 
-포함 검색은 배치 공백·대소문자를 정리하며 번역하지 않습니다. 모든 이미지의 완전한 인식이나 수년 무중단을 보장하지 않습니다. AI 행동 학습 모델은 없습니다. source/docs의 과거 차수 문서는 역사적 구현 참고이며 이번 완료 근거가 아닙니다.
+atlas 출력은4MP 예산이며, 기존 원본 유지 fallback은 화면 원본 크기가4MP를 넘을 수 있습니다. 확대는 손실된 원본 획을 복원하지 않습니다. 진행창이 물리적으로 가린 픽셀은 OCR에서 미관측으로 처리합니다. 인식할 영역과 겹치지 않게 이동시키면 됩니다. 가능한 빈자리는 자동 배치합니다. 권한 해제·보안 캡처 제한·명시한 유한 대기/실행 제한을 무시하지 않습니다.
+
+이전33차 원본은 별도 보존합니다. 최종 검사 범위·실측 수치는 차수 폴더 검증 문서를 확인하세요.
--- 33차/source/app/build.gradle
+++ 34차/source/app/build.gradle
@@ -5,7 +5,7 @@
 if (signingFile.exists()) { signingFile.withInputStream { signingProps.load(it) } }
 android { signingConfigs { personal { storeFile rootProject.file(signingDir + '/macro.jks'); storePassword signingProps.getProperty('storePassword', ''); keyAlias 'yunseokmacro'; keyPassword signingProps.getProperty('storePassword', '') } }
  namespace 'kr.yunseok.touchmacro'; compileSdk 35
- defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 33; versionName '3.3.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
+ defaultConfig { applicationId 'kr.yunseok.touchmacro'; minSdk 30; targetSdk 35; versionCode 34; versionName '3.4.0'; testInstrumentationRunner 'androidx.test.runner.AndroidJUnitRunner'; testProguardFiles 'test-proguard-rules.pro' }
  // 휴대전화용은 ARM64, PC용은 ARM64와 x86_64를 함께 포함합니다.
  lint { disable 'ChromeOsAbiSupport' }
  testBuildType 'release'
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Atlas34Test.java
@@ -0,0 +1,36 @@
+package kr.yunseok.touchmacro;
+import android.graphics.*;
+import org.junit.Test;
+import static org.junit.Assert.*;
+/** 누락·잘못된 역변환·타일을 넘는 허위 문구·소유권 회귀를 검사합니다. */
+public class Atlas34Test {
+ private Step area(double l,double t,double r,double b){Step s=new Step();s.left=l;s.top=t;s.right=r;s.bottom=b;return s;}
+ private Step[] pair(){return new Step[]{area(10,10,20,15),area(70,70,80,75)};}
+ private Bitmap white(int w,int h){Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);b.eraseColor(Color.WHITE);return b;}
+ @Test public void separatedTilesRestoreBothOriginalCoordinatesAndOwnOneOutput(){
+  Bitmap raw=white(1200,2000);OcrInput in=OcrInput.prepareRegions(raw,pair());
+  try{assertTrue(raw.isRecycled());assertFalse(in.fullScreen());assertTrue(in.covers(pair()[0]));assertTrue(in.covers(pair()[1]));assertEquals(3,in.scaleX,0);assertEquals(new Rect(152,252,172,272),in.screen(new Rect(300,300,360,360)));int bottom=in.inputHeight;assertEquals(new Rect(872,1452,892,1472),in.screen(new Rect(300,bottom-288,360,bottom-228)));assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}
+ }
+ @Test public void eachTileUsesItsOwnBackgroundInversion(){
+  Bitmap raw=white(1200,2000);Canvas c=new Canvas(raw);Paint p=new Paint();p.setColor(Color.rgb(24,24,24));c.drawRect(0,0,500,500,p);p.setColor(Color.WHITE);c.drawRect(150,250,170,270,p);p.setColor(Color.BLACK);c.drawRect(870,1450,890,1470,p);
+  OcrInput in=OcrInput.prepareRegions(raw,pair());try{assertTrue(in.inverted);int first=in.bitmap.getPixel(310,310),last=in.bitmap.getPixel(310,in.inputHeight-278);assertTrue(Color.red(first)<16);assertTrue(Color.red(last)<16);assertEquals(255,Color.alpha(first));assertTrue(Color.red(in.bitmap.getPixel(0,0))>220);assertEquals(Color.WHITE,in.bitmap.getPixel(0,in.inputHeight-1));}finally{in.bitmap.recycle();}
+ }
+ @Test public void crossingTilesAndBlankSeparatorCannotBecomeCandidates(){
+  OcrInput in=OcrInput.prepareRegions(white(1200,2000),pair());try{Rect crossing=new Rect(300,570,360,640),gap=new Rect(300,590,360,610);assertTrue(in.screen(crossing).isEmpty());assertTrue(in.clippedWord(crossing));assertTrue(in.screen(gap).isEmpty());assertTrue(in.clippedWord(gap));assertTrue(in.clippedWord(new Rect(-1,300,60,330)));assertFalse(in.clippedWord(new Rect(300,300,360,330)));assertFalse(in.covers(area(40,40,45,45)));}finally{in.bitmap.recycle();}
+ }
+ @Test public void duplicateSearchAreasDoNotDuplicatePixelsOrTouches(){
+  Step a=pair()[0];OcrInput once=OcrInput.prepareRegions(white(1200,2000),new Step[]{a});Step[] repeated=new Step[100];java.util.Arrays.fill(repeated,a);OcrInput many=OcrInput.prepareRegions(white(1200,2000),repeated);try{assertEquals(once.inputWidth,many.inputWidth);assertEquals(once.inputHeight,many.inputHeight);assertEquals(once.screen(new Rect(300,300,360,360)),many.screen(new Rect(300,300,360,360)));}finally{once.bitmap.recycle();many.bitmap.recycle();}
+ }
+ @Test public void overlappingPaddedRegionsMergeAndCoverTheirBridge(){
+  OcrInput in=OcrInput.prepareRegions(white(1200,2000),new Step[]{area(10,10,20,15),area(22,10,32,15)});try{assertTrue(in.covers(area(10,10,32,15)));assertEquals(new Rect(52,152,452,348),in.source);assertEquals(1,in.inputWidth/(double)in.inputHeight/(400.0/196.0),.01);assertFalse(in.fullScreen());}finally{in.bitmap.recycle();}
+ }
+ @Test public void sixSeparatedAreasKeepEveryAreaWithinPixelBudget(){
+  Step[] areas=new Step[6];for(int i=0;i<6;i++)areas[i]=area(i%2==0?5:70,5+(i/2)*35,i%2==0?15:80,10+(i/2)*35);OcrInput in=OcrInput.prepareRegions(white(1200,2000),areas);try{for(Step s:areas)assertTrue(in.covers(s));assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}
+ }
+ @Test public void budgetBelowOneFallsBackToUnionWithoutDroppingEitherArea(){
+  Step[] areas={area(0,0,46.7,100),area(53.3,0,100,100)};OcrInput in=OcrInput.prepareRegions(white(2000,2000),areas);try{assertTrue(in.fullScreen());for(Step s:areas)assertTrue(in.covers(s));assertEquals(4_000_000,(long)in.inputWidth*in.inputHeight);}finally{in.bitmap.recycle();}
+ }
+ @Test public void atlasAllocationFailureKeepsOriginalAliveExactlyOnce(){
+  Bitmap raw=white(1200,2000);final int[] calls={0};OcrInput in=OcrInput.prepareRegions(raw,pair(),(w,h)->{calls[0]++;throw new OutOfMemoryError("제어된 atlas 할당 거절");});try{assertSame(raw,in.bitmap);assertFalse(raw.isRecycled());assertEquals(1,calls[0]);assertTrue(in.fullScreen());assertEquals(new Rect(0,0,1200,2000),in.screen(new Rect(0,0,1200,2000)));}finally{in.bitmap.recycle();}
+ }
+}
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AtlasLayout34Test.java
@@ -0,0 +1,150 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.Bitmap;
+import android.graphics.Canvas;
+import android.graphics.Color;
+import android.graphics.Paint;
+import android.graphics.Rect;
+import org.junit.Test;
+
+import static org.junit.Assert.assertEquals;
+import static org.junit.Assert.assertFalse;
+import static org.junit.Assert.assertTrue;
+
+public class AtlasLayout34Test {
+    private static final int WIDTH = 1200;
+    private static final int HEIGHT = 2000;
+
+    @Test
+    public void sixRegionsKeepThreeTimesScaleInACompactAtlasAndRestoreTheirCenters() {
+        Step[] areas = sixAreas();
+        OcrInput input = prepareMarkedAreas(areas);
+        try {
+            assertBudget(input);
+            assertEquals(3.0, input.scaleX, 0.0);
+            assertEquals(3.0, input.scaleY, 0.0);
+            // 248×196 원본 타일을 3배 확대한 뒤, 두 열·세 행으로 배치한 최대 변입니다.
+            assertTrue(Math.max(input.inputWidth, input.inputHeight) <= 1828);
+            Rect[] markers = findMarkers(input.bitmap, areas.length);
+            for (int i = 0; i < areas.length; i++) {
+                assertTrue(input.covers(areas[i]));
+                assertFalse(markers[i].isEmpty());
+                Rect restored = input.screen(markers[i]);
+                assertFalse(restored.isEmpty());
+                assertEquals(centerX(i), restored.centerX());
+                assertEquals(centerY(i), restored.centerY());
+            }
+        } finally {
+            input.bitmap.recycle();
+        }
+    }
+
+    @Test
+    public void crossingAdjacentTilesAndTheirHorizontalGapAreRejected() {
+        Step[] areas = sixAreas();
+        OcrInput input = prepareMarkedAreas(areas);
+        try {
+            Rect[] markers = findMarkers(input.bitmap, areas.length);
+            Rect first = markers[0];
+            Rect second = markers[1];
+            assertFalse(first.isEmpty());
+            assertFalse(second.isEmpty());
+            assertEquals(first.centerY(), second.centerY());
+            assertTrue(first.right < second.left);
+            Rect crossing = new Rect(first);
+            crossing.union(second);
+            int middle = (first.centerX() + second.centerX()) / 2;
+            Rect gap = new Rect(middle - 8, first.top, middle + 8, first.bottom);
+            assertTrue(input.screen(crossing).isEmpty());
+            assertTrue(input.clippedWord(crossing));
+            assertTrue(input.screen(gap).isEmpty());
+            assertTrue(input.clippedWord(gap));
+        } finally {
+            input.bitmap.recycle();
+        }
+    }
+
+    @Test
+    public void pixelBudgetKeepsTheLargerScaleWhenAShorterLayoutWouldShrinkTiles() {
+        Step[] areas = {area(5, 5, 22, 45), area(65, 65, 82, 67)};
+        OcrInput input = OcrInput.prepareRegions(white(2000, 2000), areas);
+        try {
+            assertBudget(input);
+            // 468×896과 468×136 타일은 한 열에서 약 2.86배가 들어가지만 두 열에서는 불가능합니다.
+            assertTrue(input.scaleX >= 2.85);
+            assertTrue(input.scaleX < 3.0);
+            assertTrue(input.covers(areas[0]));
+            assertTrue(input.covers(areas[1]));
+        } finally {
+            input.bitmap.recycle();
+        }
+    }
+
+    private static void assertBudget(OcrInput input) {
+        assertTrue((long) input.inputWidth * input.inputHeight <= OcrInput.MAX_PIXELS);
+    }
+
+    private static Step[] sixAreas() {
+        Step[] areas = new Step[6];
+        for (int i = 0; i < areas.length; i++) {
+            int left = i % 2 == 0 ? 10 : 70;
+            int top = 10 + i / 2 * 30;
+            areas[i] = area(left, top, left + 10, top + 5);
+        }
+        return areas;
+    }
+
+    private static Step area(int left, int top, int right, int bottom) {
+        Step area = new Step();
+        area.left = left;
+        area.top = top;
+        area.right = right;
+        area.bottom = bottom;
+        return area;
+    }
+
+    private static Bitmap white(int width, int height) {
+        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
+        bitmap.eraseColor(Color.WHITE);
+        return bitmap;
+    }
+
+    private static OcrInput prepareMarkedAreas(Step[] areas) {
+        Bitmap raw = white(WIDTH, HEIGHT);
+        Canvas canvas = new Canvas(raw);
+        Paint paint = new Paint();
+        for (int i = 0; i < areas.length; i++) {
+            paint.setColor(Color.rgb(30 + i * 30, 70, 120));
+            canvas.drawRect(centerX(i) - 10, centerY(i) - 10, centerX(i) + 10, centerY(i) + 10, paint);
+        }
+        return OcrInput.prepareRegions(raw, areas);
+    }
+
+    private static int centerX(int index) {
+        return index % 2 == 0 ? 180 : 900;
+    }
+
+    private static int centerY(int index) {
+        return 250 + index / 2 * 600;
+    }
+
+    private static Rect[] findMarkers(Bitmap bitmap, int count) {
+        Rect[] markers = new Rect[count];
+        for (int i = 0; i < count; i++) markers[i] = new Rect();
+        int[] row = new int[bitmap.getWidth()];
+        // 내부 타일 좌표를 사용하지 않고, 출력에 남아 있는 각 색상의 경계를 찾습니다.
+        for (int y = 0; y < bitmap.getHeight(); y++) {
+            bitmap.getPixels(row, 0, row.length, 0, y, row.length, 1);
+            for (int x = 0; x < row.length; x++) {
+                int color = row[x];
+                if (Color.green(color) != 70 || Color.blue(color) != 120) continue;
+                int red = Color.red(color);
+                int index = red / 30 - 1;
+                if (red % 30 == 0 && index >= 0 && index < count) {
+                    markers[index].union(x, y, x + 1, y + 1);
+                }
+            }
+        }
+        return markers;
+    }
+}
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/AutoTrim34Test.java
@@ -0,0 +1,7 @@
+package kr.yunseok.touchmacro;
+import android.graphics.*;import org.junit.*;import static org.junit.Assert.*;import org.junit.runner.RunWith;import androidx.test.ext.junit.runners.AndroidJUnit4;
+@RunWith(AndroidJUnit4.class) public class AutoTrim34Test {
+ @Test public void trimsOnlyVerifiedBlankEdgesAndRetainsFullObservationAndCoordinates(){Bitmap raw=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);raw.eraseColor(Color.WHITE);Paint ink=new Paint();ink.setColor(Color.BLACK);new Canvas(raw).drawRect(400,600,650,640,ink);OcrInput input=OcrInput.prepare(raw,new Step());try{assertTrue(input.source.toString(),input.source.height()<1000);assertTrue(input.fullScreen());assertTrue(input.covers(new Step()));assertEquals(new Rect(0,504,1080,736),input.source);Rect r=input.screen(new Rect((int)(400*input.scaleX),(int)((600-input.source.top)*input.scaleY),(int)(650*input.scaleX),(int)((640-input.source.top)*input.scaleY)));assertTrue(r.toString(),Math.abs(r.centerX()-525)<=1&&Math.abs(r.centerY()-620)<=1);}finally{input.bitmap.recycle();}}
+ @Test public void singleFaintPixelIsNotDiscarded(){Bitmap raw=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);raw.eraseColor(Color.WHITE);raw.setPixel(800,2100,Color.rgb(254,254,254));OcrInput input=OcrInput.prepare(raw,new Step());try{assertTrue(input.source.toString(),input.source.contains(800,2100));assertTrue(input.fullScreen());}finally{input.bitmap.recycle();}}
+ @Test public void uniformWholeFrameRemainsWholeAndPartialRoiDoesNotGainFullScreenCoverage(){Bitmap raw=Bitmap.createBitmap(100,200,Bitmap.Config.ARGB_8888);raw.eraseColor(Color.WHITE);OcrInput full=OcrInput.prepare(raw,new Step());try{assertEquals(new Rect(0,0,100,200),full.source);assertTrue(full.fullScreen());}finally{full.bitmap.recycle();}Step roi=new Step();roi.left=40;roi.right=50;roi.top=40;roi.bottom=50;OcrInput partial=OcrInput.prepareRegions(Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888),new Step[]{roi});try{assertFalse(partial.fullScreen());assertFalse(partial.covers(new Step()));}finally{partial.bitmap.recycle();}}
+}
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/BaselineInput33.java
@@ -0,0 +1,70 @@
+package kr.yunseok.touchmacro;
+
+import android.graphics.*;
+
+/** 한 캡처를 요청 영역의 문맥과 함께 확대합니다. 좌표만 역변환하며 원문은 바꾸지 않습니다. */
+final class BaselineInput33 {
+    static final long MAX_PIXELS=4_000_000;
+    interface Allocator {Bitmap create(int width,int height);}
+    final Bitmap bitmap;
+    final Rect source;
+    final int screenWidth,screenHeight,inputWidth,inputHeight;
+    final double scaleX,scaleY;
+    final boolean inverted;
+    private BaselineInput33(Bitmap bitmap,Rect source,int width,int height){
+        this(bitmap,source,width,height,false);
+    }
+    private BaselineInput33(Bitmap bitmap,Rect source,int width,int height,boolean inverted){
+        this.bitmap=bitmap;this.source=new Rect(source);screenWidth=width;screenHeight=height;
+        this.inverted=inverted;
+        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=inputWidth/(double)source.width();scaleY=inputHeight/(double)source.height();
+    }
+    static Rect region(Step s,int width,int height){
+        int l=(int)Math.floor(Math.max(0,Math.min(100,s.left))*width/100.0),t=(int)Math.floor(Math.max(0,Math.min(100,s.top))*height/100.0);
+        int r=(int)Math.ceil(Math.max(0,Math.min(100,s.right))*width/100.0),b=(int)Math.ceil(Math.max(0,Math.min(100,s.bottom))*height/100.0);
+        return new Rect(Math.min(l,width-1),Math.min(t,height-1),Math.max(Math.min(width,r),Math.min(l,width-1)+1),Math.max(Math.min(height,b),Math.min(t,height-1)+1));
+    }
+    /** 원본의 소유권을 넘겨받으며 성공/실패 모두 더 이상 필요 없는 원본을 해제합니다. */
+    static BaselineInput33 prepare(Bitmap original,Step scope){return prepare(original,scope,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
+    static BaselineInput33 prepare(Bitmap original,Step scope,Allocator allocator){
+        Bitmap output=null;
+        try{
+            int width=original.getWidth(),height=original.getHeight();Rect r=region(scope,width,height);
+            int px=Math.max(64,(256-r.width()+1)/2),py=Math.max(48,(96-r.height()+1)/2);
+            r.inset(-px,-py);if(!r.intersect(0,0,width,height))throw new IllegalArgumentException("탐지 영역이 화면 밖입니다");
+            double factor=Math.max(1,Math.min(2,Math.sqrt(MAX_PIXELS/(double)((long)r.width()*r.height()))));
+            int ow=Math.max(1,(int)Math.floor(r.width()*factor)),oh=Math.max(1,(int)Math.floor(r.height()*factor));
+            boolean invert=darkBackground(original,r);
+            if(!invert&&r.left==0&&r.top==0&&r.right==width&&r.bottom==height&&ow==width&&oh==height)return new BaselineInput33(original,r,width,height);
+            output=allocator.create(ow,oh);
+            Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
+            if(invert)paint.setColorFilter(new ColorMatrixColorFilter(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0}));
+            new Canvas(output).drawBitmap(original,r,new Rect(0,0,ow,oh),paint);
+            BaselineInput33 result=new BaselineInput33(output,r,width,height,invert);original.recycle();return result;
+        }catch(OutOfMemoryError memory){
+            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();
+            if(original.isRecycled())throw memory;
+            android.util.Log.w("PXE_OCR","확대 메모리 부족 · 같은 원본 1회 인식으로 전환");
+            return new BaselineInput33(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
+        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
+    }
+    private static boolean darkBackground(Bitmap original,Rect r){
+        int[] light=new int[64];int i=0;
+        for(int y=0;y<8;y++)for(int x=0;x<8;x++){
+            int pixel=original.getPixel(r.left+(int)((x+.5)*r.width()/8),r.top+(int)((y+.5)*r.height()/8));
+            light[i++]=(Color.red(pixel)*299+Color.green(pixel)*587+Color.blue(pixel)*114)/1000;
+        }
+        java.util.Arrays.sort(light);return light[32]<96;
+    }
+    Rect screen(Rect r){Rect mapped=new Rect(source.left+(int)Math.floor(r.left/scaleX),source.top+(int)Math.floor(r.top/scaleY),source.left+(int)Math.ceil(r.right/scaleX),source.top+(int)Math.ceil(r.bottom/scaleY));if(!mapped.intersect(source))mapped.setEmpty();return mapped;}
+    boolean covers(Step s){return source.contains(region(s,screenWidth,screenHeight));}
+    boolean fullScreen(){return source.left==0&&source.top==0&&source.right==screenWidth&&source.bottom==screenHeight;}
+    boolean clippedWord(Rect r){
+        double margin=3*Math.max(scaleX,scaleY);
+        return source.left>0&&r.left<=margin||source.right<screenWidth&&r.right>=inputWidth-margin;
+    }
+    static Step union(Step[] rules){
+        Step scope=new Step("TEXT_WAIT");scope.left=100;scope.top=100;scope.right=0;scope.bottom=0;
+        for(Step s:rules){scope.left=Math.min(scope.left,s.left);scope.top=Math.min(scope.top,s.top);scope.right=Math.max(scope.right,s.right);scope.bottom=Math.max(scope.bottom,s.bottom);}return scope;
+    }
+}
--- 33차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ContinuousOcrTest.java
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/ContinuousOcrTest.java
@@ -1,69 +1,69 @@
-package kr.yunseok.touchmacro;
-
-import android.accessibilityservice.AccessibilityService;
-import android.os.*;
-import android.provider.Settings;
-import android.content.Intent;
-import android.view.accessibility.AccessibilityNodeInfo;
-import androidx.test.ext.junit.runners.AndroidJUnit4;
-import org.junit.*;
-import org.junit.runner.RunWith;
-import java.lang.reflect.*;
-import java.util.concurrent.atomic.*;
-import static org.junit.Assert.*;
-
-/** 소유 검사 화면에서 실제 글자 인식과 제어된 캡처 지연을 검증합니다. */
-@RunWith(AndroidJUnit4.class) public class ContinuousOcrTest {
-    final GuidedFlowTest h=new GuidedFlowTest();
-    final AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();
-    Field source;MacroService.ScreenshotSource original;
-    volatile AccessibilityService.TakeScreenshotCallback delayed;
-    volatile java.util.concurrent.Executor callbackExecutor;
-    @Before public void boot()throws Exception{
-        h.boot();h.fixture();source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);original=(MacroService.ScreenshotSource)source.get(h.svc);
-        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
-        h.waitFor(()->h.a.getPackageName().equals(h.svc.activePackage()),4000,"검사 앱 확인 실패");
-    }
-    @After public void end()throws Exception{h.end();if(source!=null&&original!=null)source.set(h.svc,original);}
-    Step text(String value,String mode){Step s=new Step("TEXT_TAP");s.text=value;s.match="EXACT";s.source=mode;s.timeout=0;s.waitForever=true;s.immediate=true;s.after=60000;return s;}
-    void start(Step... steps){Macro m=new Macro();m.name="계속 기다리기 검증";m.startDelay=0;m.maxMinutes=0;for(Step s:steps)m.steps.add(s);h.main(()->h.svc.start(m));}
-    void delayFirst()throws Exception{source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{if(captures.incrementAndGet()==1){callbackExecutor=executor;delayed=callback;}else original.take(executor,callback);});}
-    void releaseDelayed(){h.main(()->original.take(callbackExecutor,delayed));}
-    @Test public void delayedTextThenNextTextRunsWithoutSavedSixtySecondDelay()throws Exception{
-        h.main(()->{h.entry.setText("아직 없음");h.entry.setOnClickListener(v->{int n=taps.incrementAndGet();h.entry.setText(n==1?"두번째 대상":"끝");});});
-        start(text("첫번째 대상","ACCESS"),text("두번째 대상","ACCESS"));SystemClock.sleep(900);assertEquals(0,taps.get());assertTrue(h.svc.running);
-        long before=SystemClock.elapsedRealtime();h.main(()->h.entry.setText("첫번째 대상"));h.waitFor(()->!h.svc.running,5000,"추가 대기가 생략되지 않았습니다");assertEquals(2,taps.get());assertTrue(SystemClock.elapsedRealtime()-before<5000);
-    }
-    @Test public void actualOcrTapUsesOneFreshCaptureAndNoSecondFixedCaptureDelay()throws Exception{
-        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});
-        start(text("안내 대상","OCR"));h.waitFor(()->!h.svc.running,18000,"OCR 인식 후 완료 실패");assertEquals(1,taps.get());assertEquals(1,captures.get());
-    }
-    @Test public void captureTimeoutUsesOneReserveThenDiscardsLateImage()throws Exception{
-        delayFirst();start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");
-        // 13차는 첫 무응답 뒤 예비 한 개를 허용하며 오래된 결과를 사용하지 않습니다.
-        h.waitFor(()->!h.svc.running,22000,"예비 캡처 복구 실패");assertEquals(2,captures.get());assertEquals(1,taps.get());
-        assertTrue(new ErrorJournal(h.a.getFilesDir()).read().contains("OCR_CAPTURE_TIMEOUT"));releaseDelayed();SystemClock.sleep(2500);
-        assertEquals(2,captures.get());assertEquals(1,taps.get());
-    }
-    @Test public void realStopButtonWorksDuringUnansweredCaptureAndLateCallbackCannotTap()throws Exception{
-        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{if(captures.incrementAndGet()==1){callbackExecutor=executor;delayed=callback;}});
-        start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");
-        h.waitFor(()->h.svc.progressText().contains("캡처 2개 무응답"),22000,"예비까지 무응답인 복구 대기 실패");assertEquals(2,captures.get());
-        AccessibilityNodeInfo button=h.find("■");assertNotNull("캡처 중 실제 정지 버튼이 없습니다\n"+(button==null?ControlDiagnostics.capture(h,"capture-stop-missing"):""),button);assertTrue(button.isVisibleToUser());long before=SystemClock.elapsedRealtime();assertTrue(button.performAction(AccessibilityNodeInfo.ACTION_CLICK));button.recycle();h.waitFor(()->!h.svc.running,1000,"정지가 응답하지 않습니다");assertTrue(SystemClock.elapsedRealtime()-before<1200);
-        releaseDelayed();SystemClock.sleep(3000);assertEquals(0,taps.get());assertEquals(2,captures.get());
-    }
-    @Test public void stopWhileTextNeverAppearsWorks()throws Exception{
-        start(text("없는 글자","ACCESS"));SystemClock.sleep(800);assertTrue(h.svc.running);try{h.click("■");}catch(AssertionError error){throw new AssertionError(error.getMessage()+"\n"+ControlDiagnostics.capture(h,"text-stop-missing"),error);}h.waitFor(()->!h.svc.running,1000,"무한 글자 대기 정지 실패");assertEquals(0,taps.get());
-    }
-    @Test public void pauseDuringCaptureRequiresFreshScreenAfterResume()throws Exception{
-        delayFirst();start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");h.main(()->h.svc.togglePause());releaseDelayed();SystemClock.sleep(900);assertEquals(0,taps.get());assertEquals(1,captures.get());assertTrue(h.svc.paused);
-        h.main(()->h.svc.togglePause());h.waitFor(()->!h.svc.running,16000,"일시정지 후 재확인 실패");assertEquals(2,captures.get());assertEquals(1,taps.get());
-    }
-    @Test public void targetChangeDuringDelayedCaptureNeverTouchesOtherApp()throws Exception{
-        delayFirst();start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");
-        h.main(()->h.a.startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));h.waitFor(()->!h.a.getPackageName().equals(h.svc.activePackage()),5000,"대상 변경 실패");releaseDelayed();SystemClock.sleep(3500);assertEquals(0,taps.get());assertTrue(h.svc.running);h.main(()->h.svc.stop());
-    }
-    @Test public void permissionFailureIsNotRetriedAsMissingText()throws Exception{
-        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();callback.onFailure(2);});start(text("안내 대상","OCR"));h.waitFor(()->!h.svc.running,10000,"권한 오류 중단 실패");assertEquals(1,captures.get());assertEquals(0,taps.get());assertTrue(h.svc.status.contains("권한 없음"));assertTrue(new ErrorJournal(h.a.getFilesDir()).read().contains("OCR_CAPTURE_ERROR_2"));
-    }
-}
+package kr.yunseok.touchmacro;
+
+import android.accessibilityservice.AccessibilityService;
+import android.os.*;
+import android.provider.Settings;
+import android.content.Intent;
+import android.view.accessibility.AccessibilityNodeInfo;
+import androidx.test.ext.junit.runners.AndroidJUnit4;
+import org.junit.*;
+import org.junit.runner.RunWith;
+import java.lang.reflect.*;
+import java.util.concurrent.atomic.*;
+import static org.junit.Assert.*;
+
+/** 소유 검사 화면에서 실제 글자 인식과 제어된 캡처 지연을 검증합니다. */
+@RunWith(AndroidJUnit4.class) public class ContinuousOcrTest {
+    final GuidedFlowTest h=new GuidedFlowTest();
+    final AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();
+    Field source;MacroService.ScreenshotSource original;
+    volatile AccessibilityService.TakeScreenshotCallback delayed;
+    volatile java.util.concurrent.Executor callbackExecutor;
+    @Before public void boot()throws Exception{
+        h.boot();h.fixture();source=MacroService.class.getDeclaredField("screenshotSource");source.setAccessible(true);original=(MacroService.ScreenshotSource)source.get(h.svc);
+        h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));
+        h.waitFor(()->h.a.getPackageName().equals(h.svc.activePackage()),4000,"검사 앱 확인 실패");
+    }
+    @After public void end()throws Exception{h.end();if(source!=null&&original!=null)source.set(h.svc,original);}
+    Step text(String value,String mode){Step s=new Step("TEXT_TAP");s.text=value;s.match="EXACT";s.source=mode;s.timeout=0;s.waitForever=true;s.immediate=true;s.after=60000;return s;}
+    void start(Step... steps){Macro m=new Macro();m.name="계속 기다리기 검증";m.startDelay=0;m.maxMinutes=0;for(Step s:steps)m.steps.add(s);h.main(()->h.svc.start(m));}
+    void delayFirst()throws Exception{source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{if(captures.incrementAndGet()==1){callbackExecutor=executor;delayed=callback;}else original.take(executor,callback);});}
+    void releaseDelayed(){h.main(()->original.take(callbackExecutor,delayed));}
+    @Test public void delayedTextThenNextTextRunsWithoutSavedSixtySecondDelay()throws Exception{
+        h.main(()->{h.entry.setText("아직 없음");h.entry.setOnClickListener(v->{int n=taps.incrementAndGet();h.entry.setText(n==1?"두번째 대상":"끝");});});
+        start(text("첫번째 대상","ACCESS"),text("두번째 대상","ACCESS"));SystemClock.sleep(900);assertEquals(0,taps.get());assertTrue(h.svc.running);
+        long before=SystemClock.elapsedRealtime();h.main(()->h.entry.setText("첫번째 대상"));h.waitFor(()->!h.svc.running,5000,"추가 대기가 생략되지 않았습니다");assertEquals(2,taps.get());assertTrue(SystemClock.elapsedRealtime()-before<5000);
+    }
+    @Test public void actualOcrTapUsesOneFreshCaptureAndNoSecondFixedCaptureDelay()throws Exception{
+        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});
+        start(text("안내 대상","OCR"));h.waitFor(()->!h.svc.running,18000,"OCR 인식 후 완료 실패");try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_single_capture.json"))){out.write(new org.json.JSONObject().put("taps",taps.get()).put("captures",captures.get()).put("log",h.svc.logText()).put("errors",new ErrorJournal(h.a.getFilesDir()).read()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertEquals("실제 터치 횟수",1,taps.get());assertEquals("실제 캡처 횟수",1,captures.get());
+    }
+    @Test public void captureTimeoutUsesOneReserveThenDiscardsLateImage()throws Exception{
+        delayFirst();start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");
+        // 13차는 첫 무응답 뒤 예비 한 개를 허용하며 오래된 결과를 사용하지 않습니다.
+        h.waitFor(()->!h.svc.running,22000,"예비 캡처 복구 실패");assertEquals(2,captures.get());assertEquals(1,taps.get());
+        assertTrue(new ErrorJournal(h.a.getFilesDir()).read().contains("OCR_CAPTURE_TIMEOUT"));releaseDelayed();SystemClock.sleep(2500);
+        assertEquals(2,captures.get());assertEquals(1,taps.get());
+    }
+    @Test public void realStopButtonWorksDuringUnansweredCaptureAndLateCallbackCannotTap()throws Exception{
+        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{if(captures.incrementAndGet()==1){callbackExecutor=executor;delayed=callback;}});
+        start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");
+        h.waitFor(()->h.svc.progressText().contains("캡처 2개 무응답"),22000,"예비까지 무응답인 복구 대기 실패");assertEquals(2,captures.get());
+        AccessibilityNodeInfo button=h.find("■");assertNotNull("캡처 중 실제 정지 버튼이 없습니다\n"+(button==null?ControlDiagnostics.capture(h,"capture-stop-missing"):""),button);assertTrue(button.isVisibleToUser());long before=SystemClock.elapsedRealtime();assertTrue(button.performAction(AccessibilityNodeInfo.ACTION_CLICK));button.recycle();h.waitFor(()->!h.svc.running,1000,"정지가 응답하지 않습니다");assertTrue(SystemClock.elapsedRealtime()-before<1200);
+        releaseDelayed();SystemClock.sleep(3000);assertEquals(0,taps.get());assertEquals(2,captures.get());
+    }
+    @Test public void stopWhileTextNeverAppearsWorks()throws Exception{
+        start(text("없는 글자","ACCESS"));SystemClock.sleep(800);assertTrue(h.svc.running);try{h.click("■");}catch(AssertionError error){throw new AssertionError(error.getMessage()+"\n"+ControlDiagnostics.capture(h,"text-stop-missing"),error);}h.waitFor(()->!h.svc.running,1000,"무한 글자 대기 정지 실패");assertEquals(0,taps.get());
+    }
+    @Test public void pauseDuringCaptureRequiresFreshScreenAfterResume()throws Exception{
+        delayFirst();start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");h.main(()->h.svc.togglePause());releaseDelayed();SystemClock.sleep(900);assertEquals(0,taps.get());assertEquals(1,captures.get());assertTrue(h.svc.paused);
+        h.main(()->h.svc.togglePause());h.waitFor(()->!h.svc.running,16000,"일시정지 후 재확인 실패");assertEquals(2,captures.get());assertEquals(1,taps.get());
+    }
+    @Test public void targetChangeDuringDelayedCaptureNeverTouchesOtherApp()throws Exception{
+        delayFirst();start(text("안내 대상","OCR"));h.waitFor(()->delayed!=null,5000,"캡처 시작 실패");
+        h.main(()->h.a.startActivity(new Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)));h.waitFor(()->!h.a.getPackageName().equals(h.svc.activePackage()),5000,"대상 변경 실패");releaseDelayed();SystemClock.sleep(3500);assertEquals(0,taps.get());assertTrue(h.svc.running);h.main(()->h.svc.stop());
+    }
+    @Test public void permissionFailureIsNotRetriedAsMissingText()throws Exception{
+        source.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();callback.onFailure(2);});start(text("안내 대상","OCR"));h.waitFor(()->!h.svc.running,10000,"권한 오류 중단 실패");assertEquals(1,captures.get());assertEquals(0,taps.get());assertTrue(h.svc.status.contains("권한 없음"));assertTrue(new ErrorJournal(h.a.getFilesDir()).read().contains("OCR_CAPTURE_ERROR_2"));
+    }
+}
--- 33차/source/app/src/androidTest/java/kr/yunseok/touchmacro/GestureLease33Test.java
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/GestureLease33Test.java
@@ -9,6 +9,6 @@
  View panel(){return (View)field(h.svc.controller(),"panel");}RunHud hud(){return (RunHud)field(h.svc.controller(),"hud");}View hudView(){return (View)field(hud(),"view");}
  boolean touchable(Object o){return (((WindowManager.LayoutParams)field(o,"params")).flags&WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)==0;}
  JSONArray strokes()throws Exception{Rect[] boxes=new Rect[2];h.main(()->{boxes[0]=h.bounds(panel());boxes[1]=h.bounds(hudView());});JSONArray all=new JSONArray();int[] size=h.svc.size();for(Rect r:boxes)all.put(new JSONObject().put("points",new JSONArray().put(new JSONArray().put(r.exactCenterX()*100.0/size[0]).put(r.exactCenterY()*100.0/size[1]))).put("start",0).put("duration",100));return all;}
- @Test public void restartClearsPreviousGenerationGestureLease()throws Exception{JSONArray paths=strokes();h.main(()->{assertTrue(h.svc.controller().prepareGesture(paths,h.svc.size()[0],h.svc.size()[1]));assertFalse(touchable(h.svc.controller()));assertFalse(touchable(hud()));assertEquals(0f,panel().getAlpha(),0f);h.svc.restart(waiting());});h.waitFor(()->touchable(h.svc.controller())&&touchable(hud())&&panel().getAlpha()>0&&hudView().getAlpha()>0,2000,"새 실행에 이전 입력 통과 상태가 남음");}
+ @Test public void restartClearsPreviousGenerationGestureLease()throws Exception{JSONArray paths=strokes();h.main(()->{assertTrue(h.svc.controller().prepareGesture(paths,h.svc.size()[0],h.svc.size()[1]));assertFalse(touchable(h.svc.controller()));assertFalse(touchable(hud()));assertTrue("입력만 통과시키고 컨트롤 표시는 유지",panel().getAlpha()>0);h.svc.restart(waiting());});h.waitFor(()->touchable(h.svc.controller())&&touchable(hud())&&panel().getAlpha()>0&&hudView().getAlpha()>0,2000,"새 실행에 이전 입력 통과 상태가 남음");}
  @Test public void goneWindowsDoNotWaitForHardwareFrameCommit()throws Exception{JSONArray paths=strokes();CompletableFuture<?>[] pending=new CompletableFuture<?>[1];try{h.main(()->{h.svc.controller().setVisible(false);assertTrue(h.svc.controller().prepareGesture(paths,h.svc.size()[0],h.svc.size()[1]));assertEquals(View.GONE,hudView().getVisibility());pending[0]=h.svc.controller().gestureWindowsApplied();});pending[0].get(500,TimeUnit.MILLISECONDS);h.main(()->{h.svc.controller().finishGesture();assertEquals(View.GONE,panel().getVisibility());assertEquals(View.GONE,hudView().getVisibility());});}finally{h.main(()->{h.svc.controller().finishGesture();h.svc.controller().setVisible(true);});}}
 }
--- 33차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OcrInput31Test.java
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OcrInput31Test.java
@@ -15,7 +15,7 @@
  }
  @Test public void regionOwnsOneOutputAndRestoresCoordinates(){
   Bitmap original=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Step s=new Step();s.left=30;s.right=55;s.top=26;s.bottom=65;
-  OcrInput input=OcrInput.prepare(original,s);try{assertTrue(original.isRecycled());assertTrue(input.covers(s));assertEquals(2,input.scaleX,0);Rect local=new Rect(100,100,200,160);Rect screen=input.screen(local);assertEquals(input.source.left+50,screen.left);assertEquals(input.source.top+50,screen.top);assertEquals(50,screen.width());assertTrue(input.screen(new Rect(-5000,-5000,-4000,-4000)).isEmpty());assertTrue((long)input.bitmap.getWidth()*input.bitmap.getHeight()<=OcrInput.MAX_PIXELS);}finally{input.bitmap.recycle();}
+  OcrInput input=OcrInput.prepare(original,s);try{assertTrue(original.isRecycled());assertTrue(input.covers(s));assertTrue(input.scaleX>=1&&input.scaleX<=3);Rect local=new Rect(100,100,200,160);Rect screen=input.screen(local);assertEquals(input.source.left+(int)Math.floor(100/input.scaleX),screen.left);assertEquals(input.source.top+(int)Math.floor(100/input.scaleY),screen.top);assertEquals((int)Math.ceil(200/input.scaleX)-(int)Math.floor(100/input.scaleX),screen.width());assertTrue(input.screen(new Rect(-5000,-5000,-4000,-4000)).isEmpty());assertTrue((long)input.bitmap.getWidth()*input.bitmap.getHeight()<=OcrInput.MAX_PIXELS);}finally{input.bitmap.recycle();}
  }
  @Test public void fullScreenRetainsAllEdgesAndLimitsEnlargement(){
   Bitmap original=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);OcrInput input=OcrInput.prepare(original,new Step());try{assertEquals(new Rect(0,0,1080,2280),input.source);assertTrue(input.scaleX>=1);assertTrue((long)input.bitmap.getWidth()*input.bitmap.getHeight()<=OcrInput.MAX_PIXELS);Rect mapped=input.screen(new Rect(0,0,input.bitmap.getWidth(),input.bitmap.getHeight()));assertEquals(new Rect(0,0,1080,2280),mapped);}finally{input.bitmap.recycle();}
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/OverlayWatch34Test.java
@@ -0,0 +1,12 @@
+package kr.yunseok.touchmacro;
+import android.os.*;import android.view.*;import java.lang.reflect.*;import java.util.concurrent.atomic.*;import org.junit.*;import static org.junit.Assert.*;import org.junit.runner.RunWith;import androidx.test.ext.junit.runners.AndroidJUnit4;
+@RunWith(AndroidJUnit4.class) public class OverlayWatch34Test {
+ final GuidedFlowTest h=new GuidedFlowTest();final AtomicInteger captures=new AtomicInteger(),taps=new AtomicInteger();Field screen,engine;MacroService.ScreenshotSource original;com.google.mlkit.vision.text.TextRecognizer originalEngine;final AtomicInteger recognitions=new AtomicInteger();volatile String latestText="";WatchConfig profile;@Rule public org.junit.rules.TestName caseName=new org.junit.rules.TestName();
+ @Before public void boot()throws Exception{h.boot();h.fixture();h.main(()->{h.entry.setText("빈 검사 화면");h.entry.setOnClickListener(v->taps.incrementAndGet());});screen=MacroService.class.getDeclaredField("screenshotSource");screen.setAccessible(true);original=(MacroService.ScreenshotSource)screen.get(h.svc);engine=MacroService.class.getDeclaredField("recognizer");engine.setAccessible(true);originalEngine=(com.google.mlkit.vision.text.TextRecognizer)engine.get(h.svc);engine.set(h.svc,Proxy.newProxyInstance(com.google.mlkit.vision.text.TextRecognizer.class.getClassLoader(),new Class<?>[]{com.google.mlkit.vision.text.TextRecognizer.class},(proxy,method,args)->{Object result=method.invoke(originalEngine,args);if(method.getName().equals("process")){recognitions.incrementAndGet();((com.google.android.gms.tasks.Task<com.google.mlkit.vision.text.Text>)result).addOnSuccessListener(Runnable::run,text->latestText=text.getText());}return result;}));screen.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();original.take(executor,callback);});}
+ @After public void close()throws Exception{if(h.a!=null){h.screenshot("34_overlay_"+caseName.getMethodName()+".png");org.json.JSONObject data=new org.json.JSONObject().put("captures",captures.get()).put("recognitions",recognitions.get()).put("ocr",latestText).put("entry_text",h.entry.getText().toString()).put("entry_attached",h.entry.isAttachedToWindow()).put("entry_shown",h.entry.isShown()).put("log",h.svc==null?"":h.svc.logText());Field input=MacroService.class.getDeclaredField("lastOcrInput");input.setAccessible(true);OcrInput last=(OcrInput)input.get(h.svc);if(last!=null)data.put("input_source",last.source.toString()).put("input_width",last.inputWidth).put("input_height",last.inputHeight).put("scale_x",last.scaleX);try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_overlay_"+caseName.getMethodName()+".json"))){out.write(data.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}}h.end();if(engine!=null&&h.svc!=null)engine.set(h.svc,originalEngine);if(screen!=null&&h.svc!=null)screen.set(h.svc,original);if(profile!=null)WatchStore.blocked(h.a,profile,false);}
+ void start(boolean blocked)throws Exception{Macro m=new Macro();m.name="가림 검사";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);profile=new WatchConfig();profile.rule.text="ZXQ991실험";profile.rule.match="CONTAINS";profile.rule.source="OCR";profile.rule.immediate=true;profile.targetPackage=h.a.getPackageName();profile.macroName=m.name;profile.startMs=0;profile.entryMs=300;profile.returnMs=300;profile.settleMs=300;profile.intervalSeconds=60;profile.repetitions=1;profile.rearmMs=1000;profile.preventDuplicate=blocked;h.main(()->{Store.put(h.a,m);WatchStore.blocked(h.a,profile,blocked);h.svc.startWatch(profile);});h.waitFor(()->captures.get()>=1,12000,"캡처 시작");Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{try{RunHud hud=(RunHud)field.get(h.svc.controller());assertNotNull(hud);Method expand=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);expand.setAccessible(true);expand.invoke(hud,true);}catch(Exception e){throw new RuntimeException(e);}});}
+ @Test public void expandedHudNeverBecomesItsOwnOcrTargetAndDoesNotBlink()throws Exception{start(false);Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());View view=hud.gestureView();float alpha=view.getAlpha();java.util.concurrent.atomic.AtomicBoolean tracing=new java.util.concurrent.atomic.AtomicBoolean(true);AtomicInteger frames=new AtomicInteger(),hidden=new AtomicInteger();h.main(()->android.view.Choreographer.getInstance().postFrameCallback(new android.view.Choreographer.FrameCallback(){public void doFrame(long time){if(!tracing.get())return;frames.incrementAndGet();if(view!=hud.gestureView()||view.getVisibility()!=View.VISIBLE||Math.abs(view.getAlpha()-alpha)>.001)hidden.incrementAndGet();android.view.Choreographer.getInstance().postFrameCallback(this);}}));for(int i=0;i<25;i++){h.main(()->{assertSame(view,hud.gestureView());assertEquals(View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);});SystemClock.sleep(100);}h.waitFor(()->captures.get()>=3,12000,"반복 캡처");tracing.set(false);assertTrue("실제화면프레임60회이상",frames.get()>=60);assertEquals("프레임단위깜빡임0",0,hidden.get());try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(h.a.getExternalFilesDir(null),"34_steady_frames.json"))){out.write(new org.json.JSONObject().put("frames",frames.get()).put("hidden_frames",hidden.get()).put("opacity",alpha).put("recognitions",recognitions.get()).toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue("실제 OCR 처리: "+recognitions+" / "+latestText,recognitions.get()>=2);assertTrue(h.svc.running);assertEquals(0,taps.get());assertFalse(h.svc.logText(),h.svc.logText().contains("순위에서 발견"));h.screenshot("34_steady_expanded_hud.png");}
+ @Test public void maskedAbsenceDoesNotUnlockUntilARealUncoveredAbsenceIsObserved()throws Exception{start(true);h.waitFor(()->captures.get()>=3,12000,"가림 관측");SystemClock.sleep(1600);assertTrue("가림을 사라짐으로 취급하면 안 됨",WatchStore.blocked(h.a,profile));h.main(()->h.svc.controller().setVisible(false));h.waitFor(()->!WatchStore.blocked(h.a,profile),12000,"가림 없는 실제 부재 확인");h.main(()->{h.entry.setText("ZXQ991실험");h.svc.controller().setVisible(true);});h.waitFor(()->taps.get()==1,12000,"진짜 재등장 · OCR="+latestText+" · 캡처="+captures+" · 추론="+recognitions);assertEquals(1,taps.get());}
+
+ @Test public void coveredFiniteBranchNeverExecutesTheMissingAction()throws Exception{Macro m=new Macro();m.startDelay=0;Step branch=new Step("TEXT_BRANCH");branch.source="OCR";branch.text="화면에없는검사문구";branch.timeout=500;branch.missing=2;branch.waitForever=false;m.steps.add(branch);Step tap=new Step("TAP");android.graphics.Rect[] box={null};h.main(()->box[0]=h.bounds(h.entry));tap.x=box[0].exactCenterX()*100/h.svc.size()[0];tap.y=box[0].exactCenterY()*100/h.svc.size()[1];tap.after=0;m.steps.add(tap);h.main(()->h.svc.start(m));h.waitFor(()->!h.svc.running,12000,"미관측 유한 분기 종료");assertEquals("가린 영역에서 missing 분기를 실행하면 안 됨",0,taps.get());assertTrue(h.svc.logText(),h.svc.logText().contains("가린 영역"));}
+}
--- 33차/source/app/src/androidTest/java/kr/yunseok/touchmacro/RecognitionRegionTest.java
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/RecognitionRegionTest.java
@@ -58,7 +58,7 @@
         h.main(()->h.svc.start(macro(text())));h.waitFor(()->!h.svc.running,12000,"기준 화면의 실제 OCR 터치가 완료되지 않음");
         assertEquals(evidence(),1,taps.get());h.waitFor(()->firstText.get()!=null,2000,"기준 실제 OCR 결과가 없습니다");
         Rect nativeButton=bounds();Text actualText=firstText.get();
-        OcrInput metadata=transform(text());Method detector=MacroService.class.getDeclaredMethod("ocrHit",Step.class,Text.class,OcrWordGeometry.class,OcrInput.class);detector.setAccessible(true);
+        Field actualInput=field("lastOcrInput");OcrInput metadata=(OcrInput)actualInput.get(h.svc);assertNotNull("실제 입력 변환 기록",metadata);Method detector=MacroService.class.getDeclaredMethod("ocrHit",Step.class,Text.class,OcrWordGeometry.class,OcrInput.class);detector.setAccessible(true);
         MacroService.Hit fullHit=(MacroService.Hit)detector.invoke(h.svc,text(),actualText,null,metadata);
         assertNotNull("같은 실제 OCR 결과의 전체 영역에서 글자가 없습니다",fullHit);assertEquals("안내대상",normalized(fullHit.text));
         Rect word=new Rect(fullHit.rect);assertTrue(word.toString(),word.width()>12&&word.height()>8);
@@ -92,7 +92,8 @@
         value.targetPackage=h.a.getPackageName();value.macroName=macro.name;value.startMs=0;value.repetitions=1;value.entryMs=300;value.returnMs=300;value.settleMs=300;
         h.main(()->{Store.put(h.a,macro);h.svc.startWatch(value);});h.waitFor(()->taps.get()==1,12000,"두 번째 우선 영역의 실제 터치가 없습니다");
         assertEquals(evidence(),1,captures.get());assertEquals(evidence(),1,recognitions.get());assertTrue(evidence(),h.svc.logText().contains("2순위에서 발견"));
-        Rect all=new Rect(first[0]);all.union(second);Step union=text();region(union,all);assertInput(transform(union));
+        Step[] scopes=new Step[value.priorityAreas.size()];for(int i=0;i<scopes.length;i++){scopes[i]=new Step(value.rule.json());value.priorityAreas.get(i).apply(scopes[i]);}
+        OcrInput expected=OcrInput.prepareRegions(android.graphics.Bitmap.createBitmap(size[0],size[1],android.graphics.Bitmap.Config.ARGB_8888),scopes);try{assertInput(expected);assertTrue((long)inputWidth.get()*inputHeight.get()<=OcrInput.MAX_PIXELS);}finally{expected.bitmap.recycle();}
     }
     @Test public void occurrenceTwoTouchesOnlyTheSecondIdenticalWord()throws Exception{
         AtomicInteger firstTaps=new AtomicInteger();h.main(()->{LinearLayout parent=(LinearLayout)h.entry.getParent();Button first=new Button(h.a);first.setText("안내 대상");first.setOnClickListener(v->firstTaps.incrementAndGet());parent.addView(first,0,new LinearLayout.LayoutParams(-1,Ui.dp(h.a,70)));});h.in.waitForIdleSync();
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/Recovery34Test.java
@@ -0,0 +1,36 @@
+package kr.yunseok.touchmacro;
+import android.graphics.*;import android.view.*;import android.os.*;import org.junit.*;import static org.junit.Assert.*;import java.lang.reflect.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;import androidx.test.ext.junit.runners.AndroidJUnit4;import org.junit.runner.RunWith;
+@RunWith(AndroidJUnit4.class) public class Recovery34Test {
+ final GuidedFlowTest h=new GuidedFlowTest();Field source;MacroService.ScreenSource original;CountDownLatch release=new CountDownLatch(1);AtomicInteger queries=new AtomicInteger(),taps=new AtomicInteger();
+ @Before public void boot()throws Exception{h.boot();h.fixture();source=MacroService.class.getDeclaredField("accessibilitySource");source.setAccessible(true);original=(MacroService.ScreenSource)source.get(h.svc);h.main(()->h.entry.setOnClickListener(v->taps.incrementAndGet()));}
+ @After public void close()throws Exception{release.countDown();h.end();if(source!=null&&h.svc!=null)source.set(h.svc,original);if(h.svc!=null)h.main(()->h.svc.controller().setCaptureMode(false));}
+ void watch(){Macro m=new Macro();m.name="34차 복구";Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);WatchConfig p=new WatchConfig();p.rule.text="안내 대상";p.rule.source="ACCESS";p.rule.immediate=true;p.targetPackage=h.a.getPackageName();p.startMs=0;p.entryMs=300;p.returnMs=300;p.settleMs=300;p.intervalSeconds=60;p.repetitions=1;p.macroName=m.name;h.main(()->{Store.put(h.a,m);h.svc.startWatch(p);});}
+ @Test public void delayedAccessRecoversWithoutEndingWatchOrTouchingLateSnapshot()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{if(queries.incrementAndGet()==1)release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4400);assertTrue("화면 응답 지연이 지속 탐지를 종료하면 안 됨: "+h.svc.logText(),h.svc.running);assertEquals(0,taps.get());release.countDown();h.waitFor(()->taps.get()==1,7000,"새 조회 복구");assertTrue(queries.get()>=2);assertTrue(h.svc.watching);
+ }
+ @Test public void stopWhileAccessIsBlockedIsImmediateAndDoesNotQueueAnotherQuery()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});watch();h.waitFor(()->queries.get()==1,4000,"조회 시작");SystemClock.sleep(4300);assertTrue(h.svc.running);h.main(()->h.svc.stop());assertFalse(h.svc.running);assertEquals(1,queries.get());release.countDown();SystemClock.sleep(400);assertEquals(0,taps.get());
+ }
+ @Test public void expandedHudKeepsSameViewVisibilityAndOpacityDuringCaptureAndTouch()throws Exception{
+  Macro m=new Macro();m.rounds=15;Step wait=new Step("WAIT");wait.duration=60000;m.steps.add(wait);h.main(()->h.svc.start(m));h.waitFor(()->h.svc.progressText()!=null,3000,"실행 시작");SystemClock.sleep(400);
+  Field f=FloatingController.class.getDeclaredField("hud");f.setAccessible(true);RunHud hud=(RunHud)f.get(h.svc.controller());assertNotNull(hud);Method e=RunHud.class.getDeclaredMethod("setExpanded",boolean.class);e.setAccessible(true);h.main(()->{try{e.invoke(hud,true);}catch(Exception x){throw new RuntimeException(x);}});h.in.waitForIdleSync();View view=hud.gestureView();float alpha=view.getAlpha();
+  for(int i=0;i<5;i++){h.main(()->h.svc.controller().setCaptureMode(true));assertSame(view,hud.gestureView());assertEquals("캡처 중 진행창이 사라짐",View.VISIBLE,view.getVisibility());assertEquals(alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(true);hud.visible(true);});assertEquals("자동 터치 때도 깜빡이지 않음",alpha,view.getAlpha(),.001);h.main(()->{hud.gesturePassThrough(false);h.svc.controller().setCaptureMode(false);});}
+ }
+ @Test public void focusedInputGivesTwelvePixelTextThreeTimesSampling(){Bitmap raw=Bitmap.createBitmap(1080,2280,Bitmap.Config.ARGB_8888);new Canvas(raw).drawColor(Color.WHITE);Step p=new Step();p.left=40;p.right=50;p.top=40;p.bottom=45;OcrInput in=OcrInput.prepare(raw,p);try{assertTrue("좁은 영역 작은 글자 3배 확대",in.scaleX>=2.99);assertTrue((long)in.inputWidth*in.inputHeight<=OcrInput.MAX_PIXELS);}finally{in.bitmap.recycle();}}
+
+ @Test public void finiteTextWaitStillEndsOnItsConfiguredDeadline()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{queries.incrementAndGet();release.await();return original.read(token);});Macro m=new Macro();m.startDelay=0;Step text=new Step("TEXT_WAIT");text.source="ACCESS";text.text="안내 대상";text.timeout=1500;text.waitForever=false;m.steps.add(text);h.main(()->h.svc.start(m));h.waitFor(()->queries.get()==1,4000,"유한 조회 시작");h.waitFor(()->!h.svc.running,4000,"유한 설정 시간 보존");assertEquals(0,taps.get());assertTrue(h.svc.logText(),h.svc.logText().contains("설정한 글자 대기 시간"));
+ }
+ @Test public void permissionFailureIsNotDisguisedAsTemporaryTimeout()throws Exception{
+  source.set(h.svc,(MacroService.ScreenSource)token->{throw new SecurityException("검사 권한 거부");});watch();h.waitFor(()->!h.svc.running,4000,"권한 오류 구분");assertEquals(0,taps.get());assertTrue(h.svc.logText().contains("검사 권한 거부"));assertFalse(h.svc.logText().contains("화면 정보 응답 복구 대기"));
+ }
+ @Test public void overlayAbaMovementInvalidatesAnOtherwiseIdenticalCapture()throws Exception{
+  OverlaySnapshot[] frames=new OverlaySnapshot[2];h.main(()->{frames[0]=h.svc.controller().captureMask();h.svc.controller().overlayChanged();h.svc.controller().overlayChanged();frames[1]=h.svc.controller().captureMask();});assertEquals(frames[0].areas,frames[1].areas);assertFalse("같은 좌표로 돌아와도 중간 변경은 폐기",frames[0].same(frames[1]));
+ }
+ @Test public void overlayMaskErasesOnlyCoveredPixelsAndTracksUnknownArea(){
+  Bitmap image=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888);image.eraseColor(Color.BLACK);OverlaySnapshot mask=new OverlaySnapshot(100,100,java.util.Arrays.asList(new Rect(20,30,50,60)));mask.mask(image);assertEquals(Color.WHITE,image.getPixel(30,40));assertEquals(Color.BLACK,image.getPixel(10,10));assertTrue(mask.intersects(new Rect(40,50,60,70)));assertFalse(mask.intersects(new Rect(0,0,10,10)));image.recycle();
+ }
+
+ @Test public void capturePreparationCreatesHudBeforeItsFirstScreenshot()throws Exception{Field field=FloatingController.class.getDeclaredField("hud");field.setAccessible(true);h.main(()->{h.svc.controller().close();h.svc.running=true;h.svc.controller().show();h.svc.controller().captureLayoutPending();});assertNotNull("첫 캡처 전에 생성",field.get(h.svc.controller()));h.in.waitForIdleSync();View view=((RunHud)field.get(h.svc.controller())).gestureView();h.waitFor(()->view.getWidth()>0&&view.getHeight()>0,2000,"첫 회피 전 실제 레이아웃");assertEquals(View.VISIBLE,view.getVisibility());h.main(()->assertFalse(h.svc.controller().captureLayoutPending()));Field mode=FloatingController.class.getDeclaredField("captureMode");mode.setAccessible(true);assertFalse("준비만으로 캡처 모드를 켜지 않음",mode.getBoolean(h.svc.controller()));}
+
+}
--- /dev/null
+++ 34차/source/app/src/androidTest/java/kr/yunseok/touchmacro/SmallMulti34Test.java
@@ -0,0 +1,13 @@
+package kr.yunseok.touchmacro;
+import android.graphics.*;import android.os.*;import org.json.*;import java.io.*;import java.util.*;import java.util.concurrent.TimeUnit;import com.google.mlkit.vision.text.*;import com.google.mlkit.vision.common.InputImage;import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;import com.google.android.gms.tasks.Tasks;import org.junit.*;import static org.junit.Assert.*;import org.junit.runner.RunWith;import androidx.test.ext.junit.runners.AndroidJUnit4;import androidx.test.platform.app.InstrumentationRegistry;
+@RunWith(AndroidJUnit4.class) public class SmallMulti34Test {
+ final String[] words={"교육용번들","Adobe","1234567890","AdobePro","어도비","기본123"};final Rect[] expected=new Rect[6];final Step[] scopes=new Step[6];
+ Bitmap sample(int font,boolean dark){Bitmap image=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(image);c.drawColor(dark?Color.rgb(24,24,24):Color.WHITE);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));p.setTextSize(font);p.setColor(dark?Color.WHITE:Color.BLACK);for(int i=0;i<6;i++){int x=i%2==0?100:650,y=200+(i/2)*500;c.drawText(words[i],x,y,p);expected[i]=new Rect(x-4,y-font-4,x+(int)Math.ceil(p.measureText(words[i]))+4,y+6);Step scope=new Step();scope.left=(x-10)*100.0/960;scope.right=(x+155)*100.0/960;scope.top=(y-font-10)*100.0/1600;scope.bottom=(y+12)*100.0/1600;scopes[i]=scope;}return image;}
+ int count(Text text,java.util.function.Function<Rect,Rect> map){OcrSearchIndex index=new OcrSearchIndex(text);int hits=0;for(int i=0;i<words.length;i++){boolean found=false;for(MacroService.Hit h:index.find(words[i])){Rect r=map.apply(h.rect);if(!r.isEmpty()&&expected[i].contains(r.centerX(),r.centerY()))found=true;if(i==1&&!r.isEmpty())assertFalse("Adobe를 어도비로 변환하면 안 됨",expected[4].contains(r.centerX(),r.centerY()));}if(found)hits++;}return hits;}
+ @Test public void sameSourceSmallKoreanEnglishDigitsCompareUnionAndPackedRegions()throws Exception{
+  TextRecognizer client=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());JSONArray cases=new JSONArray();int baselineHits=0,packedHits=0;try{for(int font:new int[]{8,9,10,12,14})for(boolean dark:new boolean[]{false,true}){
+   Bitmap raw=sample(font,dark);long begin=SystemClock.elapsedRealtimeNanos();BaselineInput33 old=BaselineInput33.prepare(raw.copy(Bitmap.Config.ARGB_8888,true),BaselineInput33.union(scopes));Text oldText=Tasks.await(client.process(InputImage.fromBitmap(old.bitmap,0)),30,TimeUnit.SECONDS);long oldMs=(SystemClock.elapsedRealtimeNanos()-begin)/1000000;int oldHits=count(oldText,old::screen);old.bitmap.recycle();
+   begin=SystemClock.elapsedRealtimeNanos();OcrInput packed=OcrInput.prepareRegions(raw.copy(Bitmap.Config.ARGB_8888,true),scopes);Text newText=Tasks.await(client.process(InputImage.fromBitmap(packed.bitmap,0)),30,TimeUnit.SECONDS);long newMs=(SystemClock.elapsedRealtimeNanos()-begin)/1000000;int newHits=count(newText,packed::screen);if(font>=10)assertEquals("기존10~14px표본인식보존",6,newHits);assertTrue((long)packed.inputWidth*packed.inputHeight<=OcrInput.MAX_PIXELS);JSONObject row=new JSONObject().put("font_px",font).put("dark",dark).put("baseline_hits",oldHits).put("packed_hits",newHits).put("words",6).put("baseline_total_ms",oldMs).put("packed_total_ms",newMs).put("packed_width",packed.inputWidth).put("packed_height",packed.inputHeight);cases.put(row);baselineHits+=oldHits;packedHits+=newHits;packed.bitmap.recycle();raw.recycle();
+  }}finally{client.close();}File out=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getExternalFilesDir(null),"34_small_multi_comparison.json");JSONObject result=new JSONObject().put("baseline_hits",baselineHits).put("packed_hits",packedHits).put("total",60).put("cases",cases);try(FileOutputStream f=new FileOutputStream(out)){f.write(result.toString(2).getBytes(java.nio.charset.StandardCharsets.UTF_8));}assertTrue(result.toString(),packedHits>=baselineHits);assertTrue("작은 글자 비교가 실제로 인식해야 함",packedHits>=40);
+ }
+}
--- 33차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/FloatingController.java
@@ -26,7 +26,7 @@
   if(!Ui.prefs(owner).contains("watch_config")){toast("찾을 글자·영역·매크로를 먼저 설정하세요");openSettings(true);return;}
   owner.restartWatch(WatchStore.load(owner));
  }
- private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(owner.progressText(),owner.timingText(),visible&&!captureMode);}}
+ private void updateHud(){if(panel==null)return;if(hud==null&&(owner.running||owner.hasRunStats()))hud=new RunHud(owner);if(hud!=null){hud.gesturePassThrough(hudGesturePassThrough);hud.update(owner.progressText(),owner.timingText(),visible);}}
  public void showSetupCoach(String kind){
   if(owner.running||recording)throw new IllegalStateException("먼저 실행과 녹화를 정지하세요");
   show();if(coach!=null)coach.close();coach=new SetupCoach(owner);setVisible(false);
@@ -47,6 +47,7 @@
  public void minimize(){if(recording)return;collapsed=true;refresh();}
  public boolean isCollapsed(){return collapsed;}
  private void build(){
+  overlayChanged();
   if(!usable())return;
   builtRunning=owner.running;
   Context c=ctx();LinearLayout box=new LinearLayout(c);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(0,0,0,0);box.setBackground(Ui.outline(c,Ui.card(c),12));box.setElevation(dp(2));box.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
@@ -61,7 +62,7 @@
    Button more=button(r,"⋮",()->{if(recording){endRecording();return;}moreMenu();});Ui.controlIcon(more,R.drawable.pxe_more);more.setContentDescription(recording?"녹화 끝내기":"컨트롤 더보기");
   }
   params=layout(collapsed&&!recording?scaled(44):scaled(176),scaled(44),true);int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,Ui.prefs(owner).getInt("panel_x",dp(6))));params.y=Math.max(dp(30),Math.min(s[1]-scaled(60),Ui.prefs(owner).getInt("panel_y",dp(95))));
-  panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(visible&&gesturePassThrough?0f:Ui.prefs(owner).getInt("opacity",95)/100f);
+  panel=box;Ui.font(box);updatePlay();if(!visible||gesturePassThrough)params.flags|=WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;panel.setVisibility(visible?View.VISIBLE:View.GONE);panel.setAlpha(Ui.prefs(owner).getInt("opacity",95)/100f);
   // 시스템의 토큰 제거가 해제 콜백보다 먼저 도착하면 해당 연결을 종료합니다.
   try{wm.addView(panel,params);}catch(WindowManager.BadTokenException error){panel=null;status=null;play=null;owner.overlayTokenInvalid(error);return;}
   if(!visible)setVisible(false);rebuildMarkers();
@@ -80,7 +81,7 @@
  }
  private LinearLayout row(LinearLayout b){LinearLayout r=new LinearLayout(ctx());b.addView(r);return r;}
  private Button button(LinearLayout r,String text,Runnable action){Button b=Ui.button(ctx(),text);b.setTextSize(10);b.setPadding(0,0,0,0);b.setBackgroundColor(Color.TRANSPARENT);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,scaled(44),1);p.setMargins(0,0,0,0);r.addView(b,p);b.setOnClickListener(v->action.run());return b;}
- @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));params.y=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
+ @android.annotation.SuppressLint("ClickableViewAccessibility") private void drag(View v){v.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View view,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){sx=e.getRawX();sy=e.getRawY();ox=params.x;oy=params.y;moved=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){moved|=Math.abs(e.getRawX()-sx)+Math.abs(e.getRawY()-sy)>dp(5);if(moved){overlayChanged();int[] s=owner.size();params.x=Math.max(0,Math.min(s[0]-params.width,ox+(int)(e.getRawX()-sx)));params.y=Math.max(dp(24),Math.min(s[1]-Math.max(scaled(44),panel==null?scaled(44):panel.getHeight()),oy+(int)(e.getRawY()-sy)));if(panel!=null)wm.updateViewLayout(panel,params);return true;}}if(e.getActionMasked()==MotionEvent.ACTION_UP){Ui.prefs(owner).edit().putInt("panel_x",params.x).putInt("panel_y",params.y).apply();if(moved)return true;return false;}return false;}});}
  public boolean prepareGesture(JSONArray strokes,int width,int height){
   RectF panelBox=panel==nu
```
