package kr.yunseok.touchmacro;

final class HudViewport {
    private static final boolean NATIVE_AVAILABLE=load();

    private HudViewport(){}

    private static boolean load(){
        try{
            System.loadLibrary("pxe_ocr");
            return true;
        }catch(UnsatisfiedLinkError unavailable){
            return false;
        }
    }

    static int detailHeight(int screen,int fixed,int minimum,boolean running){
        if(NATIVE_AVAILABLE)return measure(screen,fixed,minimum,running);
        int remaining=Math.max(0,screen-fixed);
        int preferred=running?screen/3-fixed:remaining;
        return Math.min(remaining,Math.max(minimum,preferred));
    }

    static float counterScale(float left,float separator,float right,float width,float glyphHeight,float height){
        if(NATIVE_AVAILABLE)return scaleCounter(left,separator,right,width,glyphHeight,height);
        float natural=2*Math.max(left,right)+separator;
        if(natural<=0||glyphHeight<=0)return 0;
        return Math.max(0,Math.min(1,Math.min(width/natural,height/glyphHeight)));
    }

    static float progressCurve(float fraction){
        if(NATIVE_AVAILABLE)return easeProgress(fraction);
        float t=Math.max(0,Math.min(1,fraction));
        return t*t*(3-2*t);
    }

    static int blendProgress(int from,int to,float amount){
        if(NATIVE_AVAILABLE)return blendProgressColor(from,to,amount);
        int result=0xff000000;
        for(int shift=0;shift<=16;shift+=8){
            int a=(from>>shift)&255,b=(to>>shift)&255;
            result|=Math.round(a+(b-a)*amount)<<shift;
        }
        return result;
    }

    private static native int blendProgressColor(int from,int to,float amount);
    private static native float easeProgress(float fraction);
    private static native float scaleCounter(float left,float separator,float right,float width,float glyphHeight,float height);
    private static native int measure(int screen,int fixed,int minimum,boolean running);
}
