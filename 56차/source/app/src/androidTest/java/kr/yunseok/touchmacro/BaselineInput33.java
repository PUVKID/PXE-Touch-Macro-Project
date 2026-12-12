package kr.yunseok.touchmacro;

import android.graphics.*;

/** 한 캡처를 요청 영역의 문맥과 함께 확대합니다. 좌표만 역변환하며 원문은 바꾸지 않습니다. */
final class BaselineInput33 {
    static final long MAX_PIXELS=4_000_000;
    interface Allocator {Bitmap create(int width,int height);}
    final Bitmap bitmap;
    final Rect source;
    final int screenWidth,screenHeight,inputWidth,inputHeight;
    final double scaleX,scaleY;
    final boolean inverted;
    private BaselineInput33(Bitmap bitmap,Rect source,int width,int height){
        this(bitmap,source,width,height,false);
    }
    private BaselineInput33(Bitmap bitmap,Rect source,int width,int height,boolean inverted){
        this.bitmap=bitmap;this.source=new Rect(source);screenWidth=width;screenHeight=height;
        this.inverted=inverted;
        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=inputWidth/(double)source.width();scaleY=inputHeight/(double)source.height();
    }
    static Rect region(Step s,int width,int height){
        int l=(int)Math.floor(Math.max(0,Math.min(100,s.left))*width/100.0),t=(int)Math.floor(Math.max(0,Math.min(100,s.top))*height/100.0);
        int r=(int)Math.ceil(Math.max(0,Math.min(100,s.right))*width/100.0),b=(int)Math.ceil(Math.max(0,Math.min(100,s.bottom))*height/100.0);
        return new Rect(Math.min(l,width-1),Math.min(t,height-1),Math.max(Math.min(width,r),Math.min(l,width-1)+1),Math.max(Math.min(height,b),Math.min(t,height-1)+1));
    }
    /** 원본의 소유권을 넘겨받으며 성공/실패 모두 더 이상 필요 없는 원본을 해제합니다. */
    static BaselineInput33 prepare(Bitmap original,Step scope){return prepare(original,scope,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
    static BaselineInput33 prepare(Bitmap original,Step scope,Allocator allocator){
        Bitmap output=null;
        try{
            int width=original.getWidth(),height=original.getHeight();Rect r=region(scope,width,height);
            int px=Math.max(64,(256-r.width()+1)/2),py=Math.max(48,(96-r.height()+1)/2);
            r.inset(-px,-py);if(!r.intersect(0,0,width,height))throw new IllegalArgumentException("탐지 영역이 화면 밖입니다");
            double factor=Math.max(1,Math.min(2,Math.sqrt(MAX_PIXELS/(double)((long)r.width()*r.height()))));
            int ow=Math.max(1,(int)Math.floor(r.width()*factor)),oh=Math.max(1,(int)Math.floor(r.height()*factor));
            boolean invert=darkBackground(original,r);
            if(!invert&&r.left==0&&r.top==0&&r.right==width&&r.bottom==height&&ow==width&&oh==height)return new BaselineInput33(original,r,width,height);
            output=allocator.create(ow,oh);
            Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
            if(invert)paint.setColorFilter(new ColorMatrixColorFilter(new float[]{-1,0,0,0,255,0,-1,0,0,255,0,0,-1,0,255,0,0,0,1,0}));
            new Canvas(output).drawBitmap(original,r,new Rect(0,0,ow,oh),paint);
            BaselineInput33 result=new BaselineInput33(output,r,width,height,invert);original.recycle();return result;
        }catch(OutOfMemoryError memory){
            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();
            if(original.isRecycled())throw memory;
            android.util.Log.w("PXE_OCR","확대 메모리 부족 · 같은 원본 1회 인식으로 전환");
            return new BaselineInput33(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
    }
    private static boolean darkBackground(Bitmap original,Rect r){
        int[] light=new int[64];int i=0;
        for(int y=0;y<8;y++)for(int x=0;x<8;x++){
            int pixel=original.getPixel(r.left+(int)((x+.5)*r.width()/8),r.top+(int)((y+.5)*r.height()/8));
            light[i++]=(Color.red(pixel)*299+Color.green(pixel)*587+Color.blue(pixel)*114)/1000;
        }
        java.util.Arrays.sort(light);return light[32]<96;
    }
    Rect screen(Rect r){Rect mapped=new Rect(source.left+(int)Math.floor(r.left/scaleX),source.top+(int)Math.floor(r.top/scaleY),source.left+(int)Math.ceil(r.right/scaleX),source.top+(int)Math.ceil(r.bottom/scaleY));if(!mapped.intersect(source))mapped.setEmpty();return mapped;}
    boolean covers(Step s){return source.contains(region(s,screenWidth,screenHeight));}
    boolean fullScreen(){return source.left==0&&source.top==0&&source.right==screenWidth&&source.bottom==screenHeight;}
    boolean clippedWord(Rect r){
        double margin=3*Math.max(scaleX,scaleY);
        return source.left>0&&r.left<=margin||source.right<screenWidth&&r.right>=inputWidth-margin;
    }
    static Step union(Step[] rules){
        Step scope=new Step("TEXT_WAIT");scope.left=100;scope.top=100;scope.right=0;scope.bottom=0;
        for(Step s:rules){scope.left=Math.min(scope.left,s.left);scope.top=Math.min(scope.top,s.top);scope.right=Math.max(scope.right,s.right);scope.bottom=Math.max(scope.bottom,s.bottom);}return scope;
    }
}
