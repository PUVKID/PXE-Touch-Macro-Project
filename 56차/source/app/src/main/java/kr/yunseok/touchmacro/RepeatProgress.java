package kr.yunseok.touchmacro;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.widget.ProgressBar;

/** Draws the confirmed progress, its transition and its state without relaying out the HUD. */
final class RepeatProgress extends ProgressBar {
    private static final long PULSE_MS=920;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int trackColor,fillColor,outlineColor,flashColor,errorFill,errorOutline,errorTrack;
    private long run=-1,lastAdvance,tweenStart,tweenDuration,pulseStart;
    private float from,target;
    private boolean paused,problem,pulsePending;

    RepeatProgress(Context context){
        super(context,null,android.R.attr.progressBarStyleHorizontal);
        boolean dark=Ui.dark(context);
        trackColor=Ui.line(context);
        fillColor=dark?0xff8fa8ff:0xff526acb;
        outlineColor=dark?0xff8294b8:0xff9aadd1;
        flashColor=dark?0xffffefac:0xff9c6400;
        errorFill=dark?0xffff697b:0xffc92843;
        errorOutline=dark?0xffff93a0:0xffac1730;
        errorTrack=dark?0xff562b39:0xffffdce1;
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
        if(problem){
            paint.setColor(errorTrack);
            canvas.drawRoundRect(inset,inset,getWidth()-inset,getHeight()-inset,radius-inset,radius-inset,paint);
        }
        if(amount>0){
            paint.setColor(problem?errorFill:fillColor);
            canvas.drawRoundRect(inset,inset,inset+(getWidth()-2*inset)*amount,getHeight()-inset,
                    radius-inset,radius-inset,paint);
        }
        if(!problem){
            float intensity=pulseStart==0?0f:(float)Math.pow(Math.sin(pulse*Math.PI*2),2);
            paint.setColor(blend(outlineColor,flashColor,intensity));
            paint.setStrokeWidth(inset);
            paint.setStyle(Paint.Style.STROKE);
            float half=inset/2;
            canvas.drawRoundRect(half,half,getWidth()-half,getHeight()-half,radius-half,radius-half,paint);
        }
        if(tweenDuration>0||pulseStart!=0)postInvalidateOnAnimation();
    }

    private static int blend(int from,int to,float fraction){
        return android.graphics.Color.rgb(channel(from,to,16,fraction),channel(from,to,8,fraction),channel(from,to,0,fraction));
    }

    private static int channel(int from,int to,int shift,float fraction){
        int start=(from>>shift)&255,end=(to>>shift)&255;
        return Math.round(start+(end-start)*fraction);
    }
}
