package kr.yunseok.touchmacro;

import android.graphics.*;
import android.os.Bundle;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import com.google.android.gms.tasks.Tasks;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.*;
import org.junit.runner.RunWith;
import org.json.*;
import java.util.concurrent.TimeUnit;
import java.io.*;
import static org.junit.Assert.*;

/** 같은 원본/모델/문구에서 픽셀 전처리의 재현율과 소요 시간을 비교합니다. */
@RunWith(AndroidJUnit4.class)
public class SmallText31Test {
    final String[] labels={"교육용번들","Adobe","1234567890","교육용번들추가","어도비","AdobePro"};
    TextRecognizer client;
    @Before public void begin(){client=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());}
    @After public void end(){client.close();}
    void report(String text){Bundle b=new Bundle();b.putString("stream",text+"\n");InstrumentationRegistry.getInstrumentation().sendStatus(0,b);}
    boolean exact(Text text,String wanted,int row,int offset,float scale){
        for(Text.TextBlock b:text.getTextBlocks())for(Text.Line l:b.getLines()){
            Rect r=l.getBoundingBox();if(r==null)continue;
            float y=r.exactCenterY()/scale+offset;
            if(y>=420+row*100&&y<=510+row*100&&TextRules.prepareExact(wanted).matches(l.getText()))return true;
        }return false;
    }
    @Test public void compareSmallTextNativeAndFocusedScale()throws Exception{
        File dir=new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getExternalFilesDir(null),"small31");assertTrue(dir.isDirectory()||dir.mkdirs());
        JSONArray cases=new JSONArray();int nativeHits=0,focusedHits=0,fullHits=0,total=0;
        for(int size:new int[]{12,14,16})for(int dark=0;dark<2;dark++){
            Bitmap original=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(original);c.drawColor(dark==0?Color.WHITE:Color.rgb(24,24,24));
            Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));p.setColor(dark==0?Color.BLACK:Color.WHITE);
            for(int i=0;i<labels.length;i++)c.drawText(labels[i],320,480+i*100,p);
            String id="px"+size+"_dark"+dark;try(FileOutputStream out=new FileOutputStream(new File(dir,id+".png"))){original.compress(Bitmap.CompressFormat.PNG,100,out);}
            JSONObject item=new JSONObject().put("id",id);JSONArray modes=new JSONArray();
            for(int mode=0;mode<3;mode++){
                Bitmap input=original;OcrInput prepared=null;float scale=1;int offset=0;
                if(mode==1){Step scope=new Step("TEXT_WAIT");scope.left=30;scope.right=55;scope.top=26;scope.bottom=65;prepared=OcrInput.prepare(original.copy(Bitmap.Config.ARGB_8888,false),scope);input=prepared.bitmap;scale=(float)prepared.scaleY;offset=prepared.source.top;}
                if(mode==2){prepared=OcrInput.prepare(original.copy(Bitmap.Config.ARGB_8888,false),new Step());input=prepared.bitmap;scale=(float)prepared.scaleY;offset=prepared.source.top;}
                long start=android.os.SystemClock.elapsedRealtimeNanos();Text text=Tasks.await(client.process(InputImage.fromBitmap(input,0)),20,TimeUnit.SECONDS);long nanos=android.os.SystemClock.elapsedRealtimeNanos()-start;
                int hits=0;for(int row=0;row<3;row++)if(exact(text,labels[row],row,offset,scale))hits++;
                if(mode==0){nativeHits+=hits;total+=3;}else if(mode==1)focusedHits+=hits;else fullHits+=hits;
                modes.put(new JSONObject().put("mode",mode==0?"native":mode==1?"productFocused":"productFull").put("hits",hits).put("pixels",(long)input.getWidth()*input.getHeight()).put("nanos",nanos).put("text",text.getText()));
                if(mode!=0)input.recycle();
            }original.recycle();item.put("modes",modes);cases.put(item);report("SMALL31_CASE="+item);
        }
        JSONObject result=new JSONObject().put("total",total).put("nativeHits",nativeHits).put("focusedHits",focusedHits).put("fullHits",fullHits).put("cases",cases);
        try(Writer out=new OutputStreamWriter(new FileOutputStream(new File(dir,"compare.json")),java.nio.charset.StandardCharsets.UTF_8)){out.write(result.toString(2));}report("SMALL31_TOTAL="+result);
        assertEquals("동일 원본의 제품 경로 작은 한글·영어·숫자 전체 인식",total,focusedHits);
        assertEquals("제품 전체 화면 경로 작은 한글·영어·숫자 전체 인식",total,fullHits);
    }
    @Test public void interiorWordRemainsSelectableWhenOtherWordsCrossCropEdges()throws Exception{
        GuidedFlowTest h=new GuidedFlowTest();h.boot();
        try{
            for(String name:new String[]{"initialW","initialH"}){java.lang.reflect.Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);f.setInt(h.svc,name.equals("initialW")?960:1600);}
            Bitmap original=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(original);c.drawColor(Color.WHITE);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setTextSize(16);p.setColor(Color.BLACK);
            c.drawText("XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX",0,480,p);c.drawText("Adobe",470,480,p);c.drawText("ZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZ",550,480,p);
            Step scope=new Step("TEXT_TAP");scope.text="Adobe";scope.left=47;scope.right=56;scope.top=28;scope.bottom=31;OcrInput input=OcrInput.prepare(original,scope);
            try{
                Text text=Tasks.await(client.process(InputImage.fromBitmap(input.bitmap,0)),20,TimeUnit.SECONDS);OcrWordGeometry geometry=OcrWordGeometry.read(text,input.bitmap);
                java.lang.reflect.Method detector=MacroService.class.getDeclaredMethod("ocrHit",Step.class,Text.class,OcrWordGeometry.class,OcrInput.class);detector.setAccessible(true);
                report("SMALL31_INTERIOR="+text.getText());MacroService.Hit hit=(MacroService.Hit)detector.invoke(h.svc,scope,text,geometry,input);assertNotNull("다른 단어가 crop 끝에 있어도 중앙 Adobe는 유지: "+text.getText(),hit);assertTrue(hit.rect.toString(),hit.rect.centerX()>=470&&hit.rect.centerX()<=520);
            }finally{input.bitmap.recycle();}
        }finally{h.end();}
    }
    @Test public void croppedAbsenceIsUnknownWhileFullAbsenceAndSameHitStillWork()throws Exception{
        GuidedFlowTest h=new GuidedFlowTest();h.boot();
        OcrInput crop=null,full=null;
        try{
            for(String name:new String[]{"initialW","initialH"}){java.lang.reflect.Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);f.setInt(h.svc,name.equals("initialW")?960:1600);}
            Bitmap raw=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(raw);c.drawColor(Color.WHITE);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setColor(Color.BLACK);p.setTextSize(24);c.drawText("Adobe",320,480,p);
            Step scope=new Step("TEXT_TAP");scope.text="Adobe";scope.source="OCR";scope.left=30;scope.right=55;scope.top=26;scope.bottom=33;scope.after=1000;scope.immediate=false;
            crop=OcrInput.prepare(raw,scope);Text text=Tasks.await(client.process(InputImage.fromBitmap(crop.bitmap,0)),20,TimeUnit.SECONDS);OcrWordGeometry geometry=OcrWordGeometry.read(text,crop.bitmap);
            java.lang.reflect.Method detector=MacroService.class.getDeclaredMethod("ocrHit",Step.class,Text.class,OcrWordGeometry.class,OcrInput.class);detector.setAccessible(true);MacroService.Hit hit=(MacroService.Hit)detector.invoke(h.svc,scope,text,geometry,crop);assertNotNull(hit);
            Class<?> frameClass=Class.forName("kr.yunseok.touchmacro.MacroService$ScanFrame");java.lang.reflect.Constructor<?> constructor=frameClass.getDeclaredConstructor(String.class);constructor.setAccessible(true);Object frame=constructor.newInstance(h.a.getPackageName());
            for(String field:new String[]{"text","geometry","input"}){java.lang.reflect.Field f=frameClass.getDeclaredField(field);f.setAccessible(true);f.set(frame,field.equals("text")?text:field.equals("geometry")?geometry:crop);}
            java.lang.reflect.Method transition=MacroService.class.getDeclaredMethod("prepareTransition",Step.class,Step.class,MacroService.Hit.class,frameClass,String.class,long.class,long.class);transition.setAccessible(true);
            long[] versions=new long[2];int n=0;for(String name:new String[]{"generation","pauseRevision"}){java.lang.reflect.Field f=MacroService.class.getDeclaredField(name);f.setAccessible(true);versions[n++]=((java.util.concurrent.atomic.AtomicLong)f.get(h.svc)).get();}
            Step next=new Step(scope.json());next.text="아직 없는 글자";
            Object unknown=transition.invoke(h.svc,scope,next,hit,frame,h.a.getPackageName(),versions[0],versions[1]);assertNull("부분 화면 미발견을 전체 부재 증거로 사용하면 안 됩니다",unknown);
            Object same=transition.invoke(h.svc,scope,scope,hit,frame,h.a.getPackageName(),versions[0],versions[1]);assertNotNull("실제 같은 글자는 재등장 gate 유지",same);java.lang.reflect.Field gate=same.getClass().getDeclaredField("gate");gate.setAccessible(true);assertNotNull(gate.get(same));
            full=OcrInput.prepare(Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888),new Step());java.lang.reflect.Field input=frameClass.getDeclaredField("input");input.setAccessible(true);input.set(frame,full);
            Object early=transition.invoke(h.svc,scope,next,hit,frame,h.a.getPackageName(),versions[0],versions[1]);assertNotNull("전체 화면의 기존 부재 단축 유지",early);java.lang.reflect.Field flag=early.getClass().getDeclaredField("early");flag.setAccessible(true);assertTrue(flag.getBoolean(early));
        }finally{if(crop!=null)crop.bitmap.recycle();if(full!=null)full.bitmap.recycle();h.end();}
    }
}
