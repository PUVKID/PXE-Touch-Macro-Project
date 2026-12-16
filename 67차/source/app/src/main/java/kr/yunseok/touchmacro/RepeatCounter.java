package kr.yunseok.touchmacro;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.widget.TextView;

/** A count and total share a baseline and have the same visible spacing on either side of the slash. */
// The service overlay uses the platform Material theme, which does not provide AppCompat attributes.
@android.annotation.SuppressLint("AppCompatCustomView")
final class RepeatCounter extends TextView {
    private final Paint numberPaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Rect digitBounds=new Rect(), leftInk=new Rect(), separatorInk=new Rect(), rightInk=new Rect();
    private String label="",count="",total="";
    private float textSize,centerX,baselineY,leftX,slashX,rightX,scale;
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
        canvas.drawText(count,leftX,0,numberPaint);
        canvas.drawText("/",slashX,0,numberPaint);
        canvas.drawText(total,rightX,0,numberPaint);
        canvas.restoreToCount(saved);
    }

    private void measureLabel(){
        int slash=label.indexOf('/');
        if(slash<1||slash>=label.length()-1){scale=0;return;}
        count=label.substring(0,slash);
        total=label.substring(slash+1);
        numberPaint.setTextSize(textSize);
        numberPaint.setTextAlign(Paint.Align.LEFT);
        numberPaint.getTextBounds("0123456789",0,10,digitBounds);
        numberPaint.getTextBounds(count,0,count.length(),leftInk);
        numberPaint.getTextBounds("/",0,1,separatorInk);
        numberPaint.getTextBounds(total,0,total.length(),rightInk);
        float gap=textSize*.115f;
        float halfSlash=separatorInk.width()/2f;
        int padding=Ui.dp(getContext(),1);
        float above=Math.max(0,(digitBounds.top+digitBounds.bottom)/2f
                -Math.min(separatorInk.top,Math.min(leftInk.top,rightInk.top)));
        float below=Math.max(0,Math.max(separatorInk.bottom,Math.max(leftInk.bottom,rightInk.bottom))
                -(digitBounds.top+digitBounds.bottom)/2f);
        scale=HudViewport.counterScale(leftInk.width()+gap,separatorInk.width(),rightInk.width()+gap,
                layoutWidth-2*padding,2*Math.max(above,below),layoutHeight-2*padding);
        leftX=-halfSlash-gap-leftInk.right;
        slashX=-(separatorInk.left+separatorInk.right)/2f;
        rightX=halfSlash+gap-rightInk.left;
        centerX=layoutWidth/2f;
        baselineY=(layoutHeight-(digitBounds.top+digitBounds.bottom)*scale)/2;
    }
}
