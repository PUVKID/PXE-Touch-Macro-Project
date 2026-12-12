package kr.yunseok.touchmacro;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.widget.TextView;

/** A count and total share a baseline and have equal space on either side of the slash. */
// The service overlay uses the platform Material theme, which does not provide AppCompat attributes.
@android.annotation.SuppressLint("AppCompatCustomView")
final class RepeatCounter extends TextView {
    private final Paint numberPaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Rect digitBounds=new Rect();
    private String label="",count="",total="";
    private float textSize,centerX,baselineY,separatorHalf,scale;
    private int layoutWidth,layoutHeight;

    RepeatCounter(Context context){
        super(context);
        numberPaint.setTypeface(Typeface.MONOSPACE);
    }

    @Override protected void onDraw(Canvas canvas){
        String current=getText().toString();
        float currentSize=getTextSize();
        if(!current.equals(label)||getWidth()!=layoutWidth||getHeight()!=layoutHeight||textSize!=currentSize){
            label=current;
            layoutWidth=getWidth();
            layoutHeight=getHeight();
            textSize=currentSize;
            measureLabel();
        }
        if(scale<=0)return;
        numberPaint.setColor(getCurrentTextColor());
        int saved=canvas.save();
        canvas.translate(centerX,baselineY);
        canvas.scale(scale,scale);
        numberPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(count,-separatorHalf,0,numberPaint);
        numberPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("/",0,0,numberPaint);
        numberPaint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(total,separatorHalf,0,numberPaint);
        canvas.restoreToCount(saved);
    }

    private void measureLabel(){
        int slash=label.indexOf('/');
        if(slash<1||slash>=label.length()-1){scale=0;return;}
        count=label.substring(0,slash);
        total=label.substring(slash+1);
        numberPaint.setTextSize(textSize);
        numberPaint.setTextAlign(Paint.Align.LEFT);
        numberPaint.getTextBounds("0123456789/∞",0,12,digitBounds);
        float separator=numberPaint.measureText("/");
        int padding=Ui.dp(getContext(),1);
        scale=HudViewport.counterScale(numberPaint.measureText(count),separator,numberPaint.measureText(total),
                layoutWidth-2*padding,digitBounds.height(),layoutHeight-2*padding);
        separatorHalf=separator/2;
        centerX=layoutWidth/2f;
        baselineY=(layoutHeight-(digitBounds.top+digitBounds.bottom)*scale)/2;
    }
}
