package kr.yunseok.touchmacro;

import android.graphics.*;
import android.os.Bundle;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import org.junit.*;
import org.junit.runner.RunWith;
import org.json.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

/** 실제 ML Kit 출력과 원본 비트맵을 보존합니다. 화면 캡처/터치 성공 검사와는 구분합니다. */
@RunWith(AndroidJUnit4.class)
public class KoreanBundleOcr28Test {
    final GuidedFlowTest h=new GuidedFlowTest();
    TextRecognizer client;
    Method detector;
    OcrWordGeometry geometry;
    File evidence;
    int ocrCalls;long ocrNanos,geometryNanos;
    Text recognize(Bitmap bitmap)throws Exception {
        ocrCalls++;long start=android.os.SystemClock.elapsedRealtimeNanos();
        Text result=Tasks.await(client.process(InputImage.fromBitmap(bitmap,0)),20,TimeUnit.SECONDS);
        ocrNanos=android.os.SystemClock.elapsedRealtimeNanos()-start;return result;
    }
    void measure(Text actual,Bitmap bitmap){long start=android.os.SystemClock.elapsedRealtimeNanos();geometry=OcrWordGeometry.read(actual,bitmap);geometryNanos=android.os.SystemClock.elapsedRealtimeNanos()-start;}
    void diagnostics(JSONObject result,Text actual)throws Exception {result.put("ocrNanos",ocrNanos).put("geometryNanos",geometryNanos).put("geometry",geometry.diagnostic(actual));}
    static final int WIDTH=720,HEIGHT=840;
    final String[] labels={"교육용번들","교육용 번들","교육용번들추가","Adobe","ADOBE","어도비"};
    @Before public void boot()throws Exception {
        h.boot();
        client=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());
        detector=MacroService.class.getDeclaredMethod("ocrHit",Step.class,Text.class,OcrWordGeometry.class);detector.setAccessible(true);
        for(String name:new String[]{"initialW","initialH"}){Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);f.setInt(h.svc,"initialW".equals(name)?WIDTH:HEIGHT);}
        evidence=new File(h.a.getExternalFilesDir(null),"korean_bundle_28_"+System.currentTimeMillis());
        assertTrue("근거 폴더 생성",evidence.mkdirs());
        report("KOREAN28_EVIDENCE="+evidence.getAbsolutePath());
    }
    @After public void end(){if(client!=null)client.close();h.end();}
    void report(String text){Bundle b=new Bundle();b.putString("stream",text+"\n");h.in.sendStatus(0,b);}
    JSONObject box(Rect r)throws Exception {if(r==null)return new JSONObject();return new JSONObject().put("left",r.left).put("top",r.top).put("right",r.right).put("bottom",r.bottom);}
    JSONObject elementEvidence(Text.Element element)throws Exception {
        JSONArray symbols=new JSONArray();for(Text.Symbol symbol:element.getSymbols())symbols.put(new JSONObject().put("text",symbol.getText()).put("box",box(symbol.getBoundingBox())));
        return new JSONObject().put("text",element.getText()).put("box",box(element.getBoundingBox())).put("symbols",symbols);
    }
    MacroService.Hit find(Text actual,int row,String wanted)throws Exception {
        Step s=new Step("TEXT_TAP");s.text=wanted;s.source="OCR";s.left=0;s.right=100;s.top=row*140.0/HEIGHT*100;s.bottom=(row+1)*140.0/HEIGHT*100;
        return (MacroService.Hit)detector.invoke(h.svc,s,actual,geometry);
    }
    @Test public void renderedKoreanBundleCorpus()throws Exception {
        StringBuilder failures=new StringBuilder();int cases=0,checks=0;
        // 실제 공백 유무가 정답인 행을 같은 이미지에 두고 글꼴/픽셀 크기/대비만 바꿉니다.
        for(int font=0;font<2;font++)for(int size:new int[]{20,32,48})for(int ink:new int[]{0,100}){
            String id="font"+font+"_px"+size+"_ink"+ink;
            Bitmap bitmap=Bitmap.createBitmap(WIDTH,HEIGHT,Bitmap.Config.ARGB_8888);
            Canvas canvas=new Canvas(bitmap);canvas.drawColor(Color.WHITE);
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);paint.setTextSize(size);paint.setColor(Color.rgb(ink,ink,ink));
            paint.setTypeface(font==0?Typeface.create("sans-serif",Typeface.NORMAL):h.a.getResources().getFont(R.font.nanum_gothic_bold));
            JSONObject result=new JSONObject().put("id",id).put("width",WIDTH).put("height",HEIGHT).put("font",font==0?"sans-serif":"nanum_gothic_bold").put("px",size).put("ink",ink);
            JSONArray truth=new JSONArray();
            for(int row=0;row<labels.length;row++){canvas.drawText(labels[row],40,row*140+85,paint);truth.put(new JSONObject().put("row",row).put("text",labels[row]).put("x",40).put("baseline",row*140+85).put("advance",paint.measureText(labels[row])));}
            result.put("rendered",truth);
            Text actual;
            try{
                try(FileOutputStream out=new FileOutputStream(new File(evidence,id+".png"))){assertTrue("원본 PNG 저장",bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
                actual=recognize(bitmap);
                measure(actual,bitmap);
            }finally{bitmap.recycle();}
            result.put("ocrText",actual.getText());JSONArray lines=new JSONArray();
            for(Text.TextBlock block:actual.getTextBlocks())for(Text.Line line:block.getLines()){
                JSONObject item=new JSONObject().put("text",line.getText()).put("box",box(line.getBoundingBox()));JSONArray elements=new JSONArray();
                for(Text.Element element:line.getElements())elements.put(elementEvidence(element));
                lines.put(item.put("elements",elements));
            }
            result.put("lines",lines);JSONArray verdicts=new JSONArray();
            int[] rows={0,1,1,2,3,4,5};String[] wanted={"교육용번들","교육용번들","교육용 번들","교육용번들","Adobe","Adobe","Adobe"};boolean[] expected={true,false,true,false,true,false,false};
            for(int i=0;i<rows.length;i++){
                MacroService.Hit hit=find(actual,rows[i],wanted[i]);boolean passed=(hit!=null)==expected[i];checks++;
                verdicts.put(new JSONObject().put("row",rows[i]).put("wanted",wanted[i]).put("expected",expected[i]).put("found",hit!=null).put("box",box(hit==null?null:hit.rect)).put("pass",passed));
                if(!passed)failures.append(id).append(" row=").append(rows[i]).append(" wanted=").append(wanted[i]).append(" expected=").append(expected[i]).append('\n');
            }
            diagnostics(result,actual);result.put("verdicts",verdicts);
            try(Writer out=new OutputStreamWriter(new FileOutputStream(new File(evidence,id+".json")),java.nio.charset.StandardCharsets.UTF_8)){out.write(result.toString(2));}
            report("KOREAN28_CASE="+result.toString());cases++;
        }
        report("KOREAN28_TOTAL cases="+cases+" checks="+checks+" evidence="+evidence);
        assertEquals("실제 ML Kit 미탐지/오탐 목록\n"+failures,0,failures.length());
    }
    /** 작은 원본을 그대로 읽은 결과와 같은 픽셀의 3배 확대 결과를 분리해서 기록합니다. */
    @Test public void smallContextAndScaledBitmapCorpus()throws Exception {
        StringBuilder failures=new StringBuilder();int cases=0,checks=0;
        String[] content={"내 교육용번들 사용하기","교육용번들 구매","교육용번들 15","교육용번들15","교육용 번들","교육용번들","교육용번들추가"};
        for(int font=0;font<2;font++)for(int size:new int[]{12,16})for(int ink:new int[]{0,140}){
            Bitmap original=Bitmap.createBitmap(WIDTH,HEIGHT,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(original);canvas.drawColor(Color.WHITE);
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);paint.setTextSize(size);paint.setColor(Color.rgb(ink,ink,ink));
            paint.setTypeface(font==0?Typeface.create("sans-serif",Typeface.NORMAL):h.a.getResources().getFont(R.font.nanum_gothic_bold));
            int[] baseline={60,140,220,300,380,540,540+size+2};JSONArray truth=new JSONArray();
            for(int row=0;row<content.length;row++){canvas.drawText(content[row],40,baseline[row],paint);truth.put(new JSONObject().put("row",row).put("text",content[row]).put("x",40).put("baseline",baseline[row]).put("advance",paint.measureText(content[row])));}
            try{for(int scale:new int[]{1,3}){
                String id="context_font"+font+"_px"+size+"_ink"+ink+"_scale"+scale;
                Bitmap bitmap=scale==1?original:Bitmap.createScaledBitmap(original,WIDTH*scale,HEIGHT*scale,true);Text actual;
                try{
                    try(FileOutputStream out=new FileOutputStream(new File(evidence,id+".png"))){assertTrue("원본/확대 PNG 저장",bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
                    actual=recognize(bitmap);
                measure(actual,bitmap);
                }finally{if(bitmap!=original)bitmap.recycle();}
                JSONObject result=new JSONObject().put("id",id).put("width",WIDTH*scale).put("height",HEIGHT*scale).put("originalPx",size).put("scale",scale).put("font",font==0?"sans-serif":"nanum_gothic_bold").put("ink",ink).put("rendered",truth).put("ocrText",actual.getText());
                JSONArray lines=new JSONArray();for(Text.TextBlock block:actual.getTextBlocks())for(Text.Line line:block.getLines()){
                    JSONArray elements=new JSONArray();for(Text.Element element:line.getElements())elements.put(elementEvidence(element));
                    lines.put(new JSONObject().put("text",line.getText()).put("box",box(line.getBoundingBox())).put("elements",elements));
                }result.put("lines",lines);
                for(String name:new String[]{"initialW","initialH"}){Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);f.setInt(h.svc,("initialW".equals(name)?WIDTH:HEIGHT)*scale);}
                JSONArray verdicts=new JSONArray();int[] rows={0,1,2,3,4,4,5,6};boolean[] expected={true,true,true,false,false,true,true,false};
                for(int i=0;i<rows.length;i++){
                    int row=rows[i];String wanted=i==5?"교육용 번들":"교육용번들";Step s=new Step("TEXT_TAP");s.text=wanted;s.source="OCR";
                    // 가까운 두 행도 원본의 실제 글자 사이 중간점을 기준으로 분리합니다.
                    double top=row==0?0:(baseline[row-1]+baseline[row]-size)/2.0;
                    double bottom=row==content.length-1?HEIGHT:(baseline[row]+baseline[row+1]-size)/2.0;
                    s.top=top*100/HEIGHT;s.bottom=bottom*100/HEIGHT;
                    MacroService.Hit hit=(MacroService.Hit)detector.invoke(h.svc,s,actual,geometry);boolean passed=(hit!=null)==expected[i];checks++;
                    verdicts.put(new JSONObject().put("row",row).put("wanted",wanted).put("expected",expected[i]).put("found",hit!=null).put("box",box(hit==null?null:hit.rect)).put("topPercent",s.top).put("bottomPercent",s.bottom).put("pass",passed));
                    // 확대 결과도 독립 검사하며 원본 실패를 확대 성공으로 덮지 않습니다.
                    if(!passed)failures.append(id).append(" row=").append(row).append(" wanted=").append(wanted).append(" expected=").append(expected[i]).append('\n');
                }
                diagnostics(result,actual);result.put("verdicts",verdicts);try(Writer out=new OutputStreamWriter(new FileOutputStream(new File(evidence,id+".json")),java.nio.charset.StandardCharsets.UTF_8)){out.write(result.toString(2));}
                report("KOREAN28_CONTEXT="+result.toString());cases++;
            }}finally{original.recycle();}
        }
        report("KOREAN28_CONTEXT_TOTAL cases="+cases+" checks="+checks+" evidence="+evidence);
        assertEquals("작은 글자 문맥/확대별 실제 ML Kit 미탐지/오탐 목록\n"+failures,0,failures.length());
    }
    /** 추가 OCR 없이 실제 원본의 심벌 경계와 다양한 표기의 인식 여부를 보존합니다. */
    @Test public void onePassSymbolsAndMixedCharactersCorpus()throws Exception {
        String[] content={"내 교육용번들 사용하기","내교육용번들 사용하기","교육용번들추가","교육용 번들","Adobe 15","Adobe15","ADOBE","어도비","12345","123456","A+B","안녕😀","😀"};
        String[] queries={"교육용번들","교육용번들","교육용번들","교육용번들","Adobe","Adobe","Adobe","Adobe","12345","12345","A+B","안녕😀","😀"};
        boolean[] expected={true,false,false,false,true,false,false,false,true,false,true};
        StringBuilder failures=new StringBuilder();int cases=0,checks=0;
        for(int font=0;font<2;font++)for(int size:new int[]{12,16,32}){
            int callsBefore=ocrCalls;String id="onepass_font"+font+"_px"+size;Bitmap bitmap=Bitmap.createBitmap(WIDTH,HEIGHT,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);canvas.drawColor(Color.WHITE);
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);paint.setTextSize(size);paint.setColor(Color.BLACK);paint.setTypeface(font==0?Typeface.create("sans-serif",Typeface.NORMAL):h.a.getResources().getFont(R.font.nanum_gothic_bold));
            JSONArray truth=new JSONArray();for(int row=0;row<content.length;row++){canvas.drawText(content[row],40,row*60+40,paint);truth.put(new JSONObject().put("row",row).put("text",content[row]).put("baseline",row*60+40).put("advance",paint.measureText(content[row])));}
            Text actual;try{
                try(FileOutputStream out=new FileOutputStream(new File(evidence,id+".png"))){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
                actual=recognize(bitmap);
                measure(actual,bitmap);
            }finally{bitmap.recycle();}
            assertEquals("한 이미지의 원본 OCR은 한 번",1,ocrCalls-callsBefore);
            JSONObject result=new JSONObject().put("id",id).put("ocrCalls",ocrCalls-callsBefore).put("rendered",truth).put("ocrText",actual.getText());JSONArray lines=new JSONArray();
            for(Text.TextBlock block:actual.getTextBlocks())for(Text.Line line:block.getLines()){
                JSONArray elements=new JSONArray();for(Text.Element element:line.getElements())elements.put(elementEvidence(element));
                lines.put(new JSONObject().put("text",line.getText()).put("box",box(line.getBoundingBox())).put("elements",elements));
            }result.put("lines",lines);JSONArray verdicts=new JSONArray();
            for(int row=0;row<queries.length;row++){
                Step s=new Step("TEXT_TAP");s.text=queries[row];s.source="OCR";s.top=row*60.0/HEIGHT*100;s.bottom=(row+1)*60.0/HEIGHT*100;
                MacroService.Hit hit=(MacroService.Hit)detector.invoke(h.svc,s,actual,geometry);JSONObject v=new JSONObject().put("row",row).put("wanted",s.text).put("found",hit!=null).put("box",box(hit==null?null:hit.rect));
                if(row<expected.length){boolean passed=(hit!=null)==expected[row];v.put("expected",expected[row]).put("pass",passed);checks++;if(!passed)failures.append(id).append(" row=").append(row).append(" expected=").append(expected[row]).append('\n');}
                else v.put("kind","이모지 OCR 지원 관측: 통과 기준으로 위장하지 않음");
                verdicts.put(v);
            }
            diagnostics(result,actual);result.put("verdicts",verdicts);try(Writer out=new OutputStreamWriter(new FileOutputStream(new File(evidence,id+".json")),java.nio.charset.StandardCharsets.UTF_8)){out.write(result.toString(2));}
            report("KOREAN28_ONEPASS="+result.toString());cases++;
        }
        report("KOREAN28_ONEPASS_TOTAL cases="+cases+" strictChecks="+checks+" emojiObservations="+(cases*2)+" ocrCalls="+cases+" evidence="+evidence);
        assertEquals("원본 단일 OCR 경계/문자 판정 실패\n"+failures,0,failures.length());
    }
    /** 큰 영문 자간을 공백으로 추정하여 일부만 선택하지 않는지 확인합니다. */
    @Test public void latinJoinedWordsAndMultilineExactRegression()throws Exception {
        Bitmap bitmap=Bitmap.createBitmap(WIDTH,HEIGHT,Bitmap.Config.ARGB_8888);Canvas canvas=new Canvas(bitmap);canvas.drawColor(Color.WHITE);
        Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);paint.setTextSize(32);paint.setColor(Color.BLACK);
        String[] tails={"Pro","15"};int row=0;
        for(String tail:tails)for(float extra:new float[]{0,3,6}){
            canvas.drawText("Adobe",40,row*100+50,paint);
            canvas.drawText(tail,40+paint.measureText("Adobe")+extra,row*100+50,paint);row++;
        }
        canvas.drawText("첫번째 문장",40,690,paint);canvas.drawText("두번째 문장",40,730,paint);
        Text actual;try{actual=recognize(bitmap);measure(actual,bitmap);
            try(FileOutputStream out=new FileOutputStream(new File(evidence,"latin_joined_multiline.png"))){assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,out));}
        }finally{bitmap.recycle();}
        JSONObject result=new JSONObject().put("ocrText",actual.getText());diagnostics(result,actual);report("KOREAN28_REGRESSION="+result);
        int strict=0,ambiguous=0;JSONArray observations=new JSONArray();
        for(int i=0;i<6;i++){
            Step s=new Step("TEXT_TAP");s.source="OCR";s.text="Adobe";s.top=i*100.0/HEIGHT*100;s.bottom=(i+1)*100.0/HEIGHT*100;
            String raw="";for(Text.TextBlock block:actual.getTextBlocks())for(Text.Line line:block.getLines()){
                Rect r=line.getBoundingBox();if(r!=null&&r.centerY()>=i*100&&r.centerY()<(i+1)*100)raw=line.getText();
            }
            MacroService.Hit hit=(MacroService.Hit)detector.invoke(h.svc,s,actual,geometry);
            boolean joined=raw.equals(i<3?"AdobePro":"Adobe15");
            observations.put(new JSONObject().put("row",i).put("rendered",i<3?"AdobePro":"Adobe15").put("extraPixels",(i%3)*3).put("ocrText",raw).put("foundAdobe",hit!=null).put("kind",joined?"원문 붙은 단어 엄격 검사":"큰 자간과 공백의 시각적 모호성 관측"));
            if(joined){strict++;assertNull("OCR 원문 붙은 단어 일부 선택 거절 row="+i,hit);}else ambiguous++;
        }
        assertTrue("붙은 원문 negative가 실제 검사되어야 함",strict>=2);
        JSONObject ambiguity=new JSONObject().put("strictNegatives",strict).put("ambiguityObservations",ambiguous).put("cases",observations);
        try(Writer out=new OutputStreamWriter(new FileOutputStream(new File(evidence,"latin_spacing_observations.json")),java.nio.charset.StandardCharsets.UTF_8)){out.write(ambiguity.toString(2));}
        report("KOREAN28_SPACING="+ambiguity);
        int blocks=0;
        for(Text.TextBlock block:actual.getTextBlocks())if(block.getText().indexOf('\n')>=0){
            Step s=new Step("TEXT_TAP");s.source="OCR";s.text=block.getText();
            assertNotNull("여러 줄 원문 전체 완전일치",detector.invoke(h.svc,s,actual,geometry));
            s.text=block.getText()+"X";assertNull("여러 줄 문자 추가 거절",detector.invoke(h.svc,s,actual,geometry));blocks++;
        }
        assertTrue("실제 여러 줄 블록이 있어야 검사됨",blocks>0);
    }
    String codePoints(String text){StringBuilder out=new StringBuilder();text.codePoints().forEach(cp->{if(out.length()>0)out.append(' ');out.append(String.format(java.util.Locale.ROOT,"U+%04X",cp));});return out.toString();}
    void nodeTexts(android.view.accessibility.AccessibilityNodeInfo node,JSONArray out,int depth)throws Exception {
        if(node==null||depth>8||out.length()>=80)return;
        CharSequence value=node.getText();if(value!=null)out.put(new JSONObject().put("text",value.toString()).put("codePoints",codePoints(value.toString())));
        for(int i=0;i<node.getChildCount();i++){android.view.accessibility.AccessibilityNodeInfo child=node.getChild(i);try{nodeTexts(child,out,depth+1);}finally{if(child!=null)child.recycle();}}
    }
    JSONArray nodeTexts()throws Exception {
        JSONArray out=new JSONArray();for(android.view.accessibility.AccessibilityWindowInfo window:h.auto.getWindows()){
            android.view.accessibility.AccessibilityNodeInfo root=window.getRoot();try{nodeTexts(root,out,0);}finally{if(root!=null)root.recycle();window.recycle();}
        }return out;
    }
    /** 실제 접근성 노드의 유니코드 글자는 OCR 모델 지원과 별도로 검사합니다. */
    @Test public void actualAccessibilityTextKeepsEmojiAndExactCharactersWithoutOcr()throws Exception {
        h.fixture();int[] size=h.svc.size();
        for(String name:new String[]{"initialW","initialH"}){Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);f.setInt(h.svc,"initialW".equals(name)?size[0]:size[1]);}
        Field recognizerField=MacroService.class.getDeclaredField("recognizer"),screenshotField=MacroService.class.getDeclaredField("screenshotSource"),generationField=MacroService.class.getDeclaredField("generation");
        recognizerField.setAccessible(true);screenshotField.setAccessible(true);generationField.setAccessible(true);
        TextRecognizer savedRecognizer=(TextRecognizer)recognizerField.get(h.svc);Object savedScreenshot=screenshotField.get(h.svc);
        java.util.concurrent.atomic.AtomicInteger calls=new java.util.concurrent.atomic.AtomicInteger(),captures=new java.util.concurrent.atomic.AtomicInteger();
        recognizerField.set(h.svc,java.lang.reflect.Proxy.newProxyInstance(TextRecognizer.class.getClassLoader(),new Class<?>[]{TextRecognizer.class},(proxy,method,args)->{if(method.getName().equals("process")){calls.incrementAndGet();throw new AssertionError("화면 정보 검사에서 OCR 호출 금지");}return method.invoke(savedRecognizer,args);}));
        screenshotField.set(h.svc,(MacroService.ScreenshotSource)(executor,callback)->{captures.incrementAndGet();throw new AssertionError("화면 정보 검사에서 캡처 금지");});
        Method find=MacroService.class.getDeclaredMethod("find",Step.class,long.class);find.setAccessible(true);
        String[][] samples={
            {"교육용번들","교육용 번들"},{"Adobe","ADOBE"},{"12345","１２３４５"},{"A+B","A-B"},{"안녕😀","안녕😃"},{"😀","😃"},
            {"[]{}()+-*?!@#%","[]{}()+-*?!@#&"},{"１２３","123"},{"123","１２３"},
            {"é","e\u0301"},{"e\u0301","é"},{"❤️","❤"},{"❤","❤️"},
            {"👨‍👩‍👧‍👦","👨👩👧👦"},{"👨👩👧👦","👨‍👩‍👧‍👦"},{"🇰🇷","🇰🇵"},{"🇰🇵","🇰🇷"}
        };
        int positives=0,negatives=0;JSONArray observed=new JSONArray();
        try{
            for(String[] sample:samples){String value=sample[0];
                h.main(()->{h.entry.setAllCaps(false);h.entry.setText(value);});h.in.waitForIdleSync();
                try{h.waitFor(()->{android.view.accessibility.AccessibilityNodeInfo current=h.find(value);if(current==null)return false;current.recycle();return true;},5000,"접근성 원문 갱신 대기 "+codePoints(value));}
                finally{report("KOREAN28_ACCESS_NODES="+new JSONObject().put("requested",value).put("requestedCodePoints",codePoints(value)).put("actualNodes",nodeTexts()));}
                android.view.accessibility.AccessibilityNodeInfo node=h.find(value);assertNotNull("실제 접근성 노드 원문 "+value,node);assertEquals(value,node.getText().toString());node.recycle();
                Step s=new Step("TEXT_TAP");s.source="ACCESS";s.text=value;long token=((java.util.concurrent.atomic.AtomicLong)generationField.get(h.svc)).get();
                MacroService.Hit hit=(MacroService.Hit)find.invoke(h.svc,s,token);assertNotNull("실제 노드에서 제품 완전일치 "+value,hit);assertEquals(value,hit.text);assertTrue(h.bounds(h.entry).contains(hit.rect.centerX(),hit.rect.centerY()));positives++;
                for(String different:new String[]{value+"X",sample[1]}){s.text=different;assertNull("다른 코드포인트 거절 "+codePoints(different),find.invoke(h.svc,s,token));negatives++;}
                observed.put(new JSONObject().put("text",value).put("codePoints",codePoints(value)).put("different",sample[1]).put("differentCodePoints",codePoints(sample[1])));
            }
            assertEquals(0,calls.get());assertEquals(0,captures.get());report("KOREAN28_ACCESS positives="+positives+" negatives="+negatives+" actualNodes=true ocrCalls="+calls.get()+" captures="+captures.get()+" samples="+observed);
        }finally{recognizerField.set(h.svc,savedRecognizer);screenshotField.set(h.svc,savedScreenshot);}
    }
}