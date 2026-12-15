package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.ColorSpace;

final class OcrNative {
    private static final class Library {
        static final boolean LOADED = load();

        private static boolean load() {
            try {
                System.loadLibrary("pxe_ocr");
                return true;
            } catch (UnsatisfiedLinkError unavailable) {
                return false;
            }
        }
    }

    private OcrNative() {}

    private static boolean supported(Bitmap image){
        ColorSpace space=image.getColorSpace();
        return image.getConfig()==Bitmap.Config.ARGB_8888&&space!=null&&space.isSrgb()&&Library.LOADED;
    }

    static long edgeRows(Bitmap image){
        return supported(image)?uniformRows(image):-1;
    }
    static int sampleBackground(Bitmap image,android.graphics.Rect bounds){
        return supported(image)?isDark(image,bounds.left,bounds.top,bounds.right,bounds.bottom):-1;
    }

    static boolean samePixels(Bitmap left,Bitmap right){
        return left.getWidth()==right.getWidth()&&left.getHeight()==right.getHeight()
                &&left.isPremultiplied()==right.isPremultiplied()&&left.hasAlpha()==right.hasAlpha()
                &&supported(left)&&supported(right)&&pixelsEqual(left,right);
    }

    static boolean sameRegion(Bitmap patch,Bitmap screen,android.graphics.Rect region){
        return patch.getWidth()==region.width()&&patch.getHeight()==region.height()
                &&patch.isPremultiplied()==screen.isPremultiplied()&&patch.hasAlpha()==screen.hasAlpha()
                &&supported(patch)&&supported(screen)
                &&regionEqual(patch,screen,region.left,region.top);
    }
    static boolean sameVerifiedGlyphs(Bitmap patch,Bitmap screen,android.graphics.Rect region){
        return patch.getWidth()==region.width()&&patch.getHeight()==region.height()
                &&supported(patch)&&supported(screen)
                &&glyphsEqual(patch,screen,region.left,region.top);
    }

    static long wishlistHeart(Bitmap image,android.graphics.Rect area,int minSize,int maxSize){
        if(image.getConfig()!=Bitmap.Config.ARGB_8888||!Library.LOADED)return 0;
        Bitmap converted=null;
        if(!supported(image)){
            converted=Bitmap.createBitmap(area.width(),area.height(),Bitmap.Config.ARGB_8888,false);
            new android.graphics.Canvas(converted).drawBitmap(image,area,
                new android.graphics.Rect(0,0,area.width(),area.height()),null);
        }
        try{
            if(converted==null)return classifyWishlist(image,area.left,area.top,area.right,area.bottom,minSize,maxSize);
            long result=classifyWishlist(converted,0,0,area.width(),area.height(),minSize,maxSize);
            return result==0?0:result+((long)area.left<<16)+area.top;
        }finally{if(converted!=null)converted.recycle();}
    }

    private static native long classifyWishlist(Bitmap image,int left,int top,int right,int bottom,int minSize,int maxSize);
    private static native boolean glyphsEqual(Bitmap patch,Bitmap screen,int left,int top);
    private static native boolean regionEqual(Bitmap patch,Bitmap screen,int left,int top);
    private static native boolean pixelsEqual(Bitmap left,Bitmap right);
    private static native long uniformRows(Bitmap image);
    private static native int isDark(Bitmap image,int left,int top,int right,int bottom);
}
