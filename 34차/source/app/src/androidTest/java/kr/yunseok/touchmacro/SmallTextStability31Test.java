package kr.yunseok.touchmacro;
import android.graphics.*;
import android.os.*;
import androidx.test.platform.app.InstrumentationRegistry;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.*;
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions;
import com.google.android.gms.tasks.Tasks;
import org.junit.Test;
import org.json.*;
import java.util.concurrent.TimeUnit;
import static org.junit.Assert.*;

/** 짧은 반복의 소유권과 실제 추론 확인입니다. 장기 운용 보장으로 해석하지 않습니다. */
public class SmallTextStability31Test {
 @Test public void sixtySequentialFramesKeepExactResultsAndReleaseEveryOutput()throws Exception{
  TextRecognizer client=TextRecognition.getClient(new KoreanTextRecognizerOptions.Builder().build());String[] labels={"교육용번들","Adobe","1234567890"};JSONArray samples=new JSONArray();long started=SystemClock.elapsedRealtime();int completed=0;
  try{
   for(int i=0;i<60;i++){
    Bitmap raw=Bitmap.createBitmap(960,1600,Bitmap.Config.ARGB_8888);Canvas c=new Canvas(raw);c.drawColor(i%2==0?Color.WHITE:Color.rgb(24,24,24));Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);p.setTextSize(12);p.setColor(i%2==0?Color.BLACK:Color.WHITE);String wanted=labels[i%labels.length];c.drawText(wanted,320,480,p);
    Step scope=new Step();scope.left=30;scope.right=55;scope.top=26;scope.bottom=33;OcrInput input=OcrInput.prepare(raw,scope);
    try{Text text=Tasks.await(client.process(InputImage.fromBitmap(input.bitmap,0)),15,TimeUnit.SECONDS);boolean found=false;for(Text.TextBlock b:text.getTextBlocks())for(Text.Line l:b.getLines())if(wanted.equals(l.getText()))found=true;assertTrue("frame="+i+" wanted="+wanted+" actual="+text.getText(),found);completed++;}
    finally{input.bitmap.recycle();}assertTrue(raw.isRecycled());assertTrue(input.bitmap.isRecycled());
    if(i%20==19){Debug.MemoryInfo memory=new Debug.MemoryInfo();Debug.getMemoryInfo(memory);samples.put(new JSONObject().put("frames",i+1).put("pssKb",memory.getTotalPss()).put("nativeAllocatedBytes",Debug.getNativeHeapAllocatedSize()));}
   }
  }finally{client.close();}
  assertEquals(60,completed);Bundle report=new Bundle();report.putString("stream","SMALL31_STABILITY="+new JSONObject().put("completed",completed).put("elapsedMs",SystemClock.elapsedRealtime()-started).put("samples",samples)+"\n");InstrumentationRegistry.getInstrumentation().sendStatus(0,report);
 }
}
