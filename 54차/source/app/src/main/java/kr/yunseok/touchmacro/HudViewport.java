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

    private static native int measure(int screen,int fixed,int minimum,boolean running);
}
