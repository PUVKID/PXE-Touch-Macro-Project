package kr.yunseok.touchmacro;

/** Resolves an optional per-word value before an execution plan enters the worker. */
final class WatchRepetitions {
    static final int MAX=100000;
    private static final boolean NATIVE_AVAILABLE=load();

    private WatchRepetitions(){}

    static int effective(int common,int override){
        if(NATIVE_AVAILABLE)return choose(common,override);
        if(common<1||common>MAX||override<0||override>MAX)return 0;
        return override==0?common:override;
    }

    private static boolean load(){
        try{
            System.loadLibrary("pxe_ocr");
            return true;
        }catch(UnsatisfiedLinkError unavailable){
            return false;
        }
    }

    private static native int choose(int common,int override);
}
