package kr.yunseok.touchmacro;

/** 실패와 늦은 콜백을 포함한 실제 응답 시점부터 캡처 간격을 지킵니다. */
final class CapturePacer {
    private static final long ANDROID_11_INTERVAL=1100;
    private static final long ANDROID_12_INTERVAL=348;
    static long minimumForSdk(int sdk){
        if(sdk<=30)return ANDROID_11_INTERVAL;
        // Android 12 AOSP accepts requests separated by more than 333 ms.
        // Keep additional slack and preserve automatic backoff on vendor variants.
        return sdk<=32?ANDROID_12_INTERVAL:500;
    }
    private final long minimum;
    private long lastResponse,interval,successCredit;
    CapturePacer(long now){this(now,500);}
    CapturePacer(long now,long minimum){
        if(minimum<=0||minimum>12000)throw new IllegalArgumentException("캡처 기본 간격을 확인하세요");
        this.minimum=minimum;lastResponse=now;interval=minimum;
    }
    synchronized long remaining(long now){return Math.max(0,lastResponse+interval-successCredit-now);}
    synchronized void responded(long now){responded(now,now);}
    synchronized void responded(long requestedAt,long now){
        if(now<lastResponse)return;
        boolean normal=interval==minimum;
        failed(now);
        interval=Math.max(minimum,interval/2);
        if(!normal)return;
        // Reuse elapsed time only after an ordinary success. Keep at least
        // 1,020 ms after an Android 11 callback and retain full error backoff.
        long cap=minimum==ANDROID_11_INTERVAL?80:minimum==ANDROID_12_INTERVAL?190:0;
        successCredit=Math.min(cap,Math.max(0,now-requestedAt));
    }
    synchronized void failed(long now){
        lastResponse=Math.max(lastResponse,now);
        successCredit=0;
    }
    synchronized void rejected(long now){failed(now);interval=Math.min(12000,interval*2);}
}
