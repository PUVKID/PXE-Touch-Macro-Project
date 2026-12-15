package kr.yunseok.touchmacro;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.os.SystemClock;
import android.widget.ProgressBar;

/** Draws the confirmed progress, its transition and its state without relaying out the HUD. */
final class RepeatProgress extends ProgressBar {
    private static final long PULSE_MS=920;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int trackColor,outlineColor,flashColor,errorOutline;
    private final LinearGradient fill,errorFill,errorTrack;
    private final Matrix ramp=new Matrix();
    private long run=-1,lastAdvance,tweenStart,tweenDuration,pulseStart;
    private float from,target;
    private boolean paused,problem,pulsePending;

    RepeatProgress(Context context){
        super(context,null,android.R.attr.progressBarStyleHorizontal);
        boolean dark=Ui.dark(context);
        trackColor=Ui.line(context);
        fill=gradient(dark?0xff61dcf6:0xff168bbb,dark?0xffb5a0ff:0xff6345cb);
        outlineColor=dark?0xff8294b8:0xff9aadd1;
        flashColor=dark?0xffffefac:0xff9c6400;
        errorFill=gradient(dark?0xffff8498:0xffe74159,dark?0xffff3658:0xffab1235);
        errorOutline=dark?0xffff93a0:0xffac1730;
        errorTrack=gradient(dark?0xff65263c:0xffffa4b1,dark?0xff8e2442:0xffed5e76);
    }

    void sync(long revision,int planned,int completed,boolean pause,boolean error,boolean finish){
        long now=SystemClock.uptimeMillis();
        int limit=Math.max(1,planned);
        int count=Math.max(0,Math.min(completed,planned));
        boolean newRun=revision!=run||getMax()!=limit;
        if(getMax()!=limit)setMax(limit);
        if(getProgress()!=count)setProgress(count);
        float next=count/(float)limit;
        boolean motion=ValueAnimator.areAnimatorsEnabled();
        boolean changed=newRun||next!=target||pause!=paused||error!=problem||finish;
        if(!changed)return;

        float displayed=shown(now);
        if(newRun||next<target){
            run=revision;
            from=next;
            tweenDuration=0;
            pulseStart=0;
            pulsePending=false;
            lastAdvance=0;
        }else if(error||!motion){
            from=next;
            tweenDuration=0;
        }else if(pause){
            from=displayed;
            tweenDuration=0;
        }else if(next!=target||paused||problem){
            from=displayed;
            long interval=lastAdvance==0?630:now-lastAdvance;
            tweenDuration=Math.max(170,Math.min(540,interval*2/3));
            tweenStart=now;
            if(next>target)lastAdvance=now;
        }
        target=next;
        paused=pause;
        problem=error;
        if(error){pulseStart=0;pulsePending=false;}
        else if(finish&&target==1f&&motion)pulsePending=true;
        invalidate();
    }

    private float shown(long now){
        if(tweenDuration==0)return from;
        float fraction=(now-tweenStart)/(float)tweenDuration;
        return from+(target-from)*HudViewport.progressCurve(fraction);
    }

    @Override protected synchronized void onDraw(Canvas canvas){
        long now=SystemClock.uptimeMillis();
        float amount=shown(now);
        if(tweenDuration>0&&now-tweenStart>=tweenDuration){from=target;tweenDuration=0;amount=target;}
        if(pulsePending&&amount==1f&&!problem&&!paused){pulseStart=now;pulsePending=false;}
        float pulse=pulseStart==0?1:(now-pulseStart)/(float)PULSE_MS;
        if(pulse>=1)pulseStart=0;
        float radius=getHeight()/2f;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(problem?errorOutline:trackColor);
        canvas.drawRoundRect(0,0,getWidth(),getHeight(),radius,radius,paint);
        float inset=Math.max(1f,getHeight()*0.19f);
        if(problem)drawRamp(canvas,errorTrack,inset,getWidth()-2*inset,radius);
        if(amount>0)drawRamp(canvas,problem?errorFill:fill,inset,(getWidth()-2*inset)*amount,radius);
        if(!problem){
            float intensity=pulseStart==0?0f:(float)Math.pow(Math.sin(pulse*Math.PI*2),2);
            paint.setColor(intensity==0f?outlineColor:HudViewport.blendProgress(outlineColor,flashColor,intensity));
            paint.setStrokeWidth(inset);
            paint.setStyle(Paint.Style.STROKE);
            float half=inset/2;
            canvas.drawRoundRect(half,half,getWidth()-half,getHeight()-half,radius-half,radius-half,paint);
        }
        if(tweenDuration>0||pulseStart!=0)postInvalidateOnAnimation();
    }

    private static LinearGradient gradient(int start,int end){
        return new LinearGradient(0,0,1,0,start,end,Shader.TileMode.CLAMP);
    }

    private void drawRamp(Canvas canvas,LinearGradient gradient,float inset,float width,float radius){
        if(width<=0)return;
        ramp.setScale(width,1);
        ramp.postTranslate(inset,0);
        gradient.setLocalMatrix(ramp);
        paint.setShader(gradient);
        float corner=Math.min(radius-inset,width/2);
        canvas.drawRoundRect(inset,inset,inset+width,getHeight()-inset,corner,corner,paint);
        paint.setShader(null);
    }
}
