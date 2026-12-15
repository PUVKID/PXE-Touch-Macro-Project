package kr.yunseok.touchmacro;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.TextView;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;

/** Reads only the copy requested by a live product-check step while PXE has input focus. */
public final class ProductClipboardActivity extends Activity {
    private record Request(long id,long copySince,BooleanSupplier valid,CompletableFuture<String> result){}
    private static final AtomicLong IDS=new AtomicLong();
    private static Request current;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private Request request;

    static CompletableFuture<String> request(Context context,long copySince,BooleanSupplier valid){
        CompletableFuture<String> result=new CompletableFuture<>();
        long id=IDS.incrementAndGet();
        current=new Request(id,copySince,valid,result);
        try{
            context.startActivity(new Intent(context,ProductClipboardActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("productCopy",id));
        }catch(RuntimeException unavailable){current=null;result.complete(null);}
        return result;
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        request=current;
        if(request==null||request.id()!=getIntent().getLongExtra("productCopy",0)){request=null;finish();return;}
        TextView message=new TextView(this);
        message.setText("PXE · 상품 링크 확인 중");
        message.setTextSize(16);
        message.setGravity(Gravity.CENTER);
        int pad=Ui.dp(this,24);
        message.setPadding(pad,pad,pad,pad);
        setContentView(message);
        handler.postDelayed(()->complete(null),1700);
    }

    @Override public void onWindowFocusChanged(boolean focused){
        super.onWindowFocusChanged(focused);
        if(focused&&request!=null)readCopy();
    }

    private void readCopy(){
        if(request==null||request.result().isDone()||!request.valid().getAsBoolean()){complete(null);return;}
        if(!hasWindowFocus())return;
        ClipboardManager clipboard=getSystemService(ClipboardManager.class);
        if(clipboard==null){complete(null);return;}
        ClipDescription stamp=clipboard.getPrimaryClipDescription();
        if(stamp!=null&&ProductLinks.fresh(stamp.getTimestamp(),request.copySince(),System.currentTimeMillis())){
            ClipData data=clipboard.getPrimaryClip();
            if(data==null||data.getItemCount()!=1||data.getDescription().getTimestamp()!=stamp.getTimestamp()){
                complete(null);return;
            }
            ClipData.Item item=data.getItemAt(0);
            CharSequence value=item.getText();
            complete(ProductLinks.key(value!=null?value.toString():item.getUri()!=null?item.getUri().toString():null));
            return;
        }
        handler.postDelayed(this::readCopy,80);
    }

    private void complete(String key){
        Request done=request;
        request=null;
        if(current==done)current=null;
        if(done!=null)done.result().complete(key);
        finish();
    }

    @Override protected void onDestroy(){
        handler.removeCallbacksAndMessages(null);
        Request cancelled=request;
        request=null;
        if(current==cancelled)current=null;
        if(cancelled!=null)cancelled.result().complete(null);
        super.onDestroy();
    }
}
