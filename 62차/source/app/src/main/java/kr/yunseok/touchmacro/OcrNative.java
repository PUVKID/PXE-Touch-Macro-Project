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
                &&glyphsEqual(patch,screen,0,0,region.left,region.top,region.width(),region.height(),false);
    }

    static boolean sameGlyphRegion(Bitmap previous,android.graphics.Rect from,
                                   Bitmap current,android.graphics.Rect to){
        return glyphRegion(previous,from,current,to,false);
    }

    static boolean sameExactGlyphRegion(Bitmap previous,android.graphics.Rect from,
                                        Bitmap current,android.graphics.Rect to){
        return glyphRegion(previous,from,current,to,true);
    }

    private static boolean glyphRegion(Bitmap previous,android.graphics.Rect from,
                                       Bitmap current,android.graphics.Rect to,boolean exact){
        return from.width()==to.width()&&from.height()==to.height()
                &&supported(previous)&&supported(current)
                &&glyphsEqual(previous,current,from.left,from.top,to.left,to.top,from.width(),from.height(),exact);
    }

    static long wishlistHeart(Bitmap image,android.graphics.Rect area,int minSize,int maxSize){
        return wishlistHeart(image,area,minSize,maxSize,false);
    }

    static long wishlistHeart(Bitmap image,android.graphics.Rect area,int minSize,int maxSize,boolean round){
        if(image.getConfig()!=Bitmap.Config.ARGB_8888||!Library.LOADED)return 0;
        Bitmap converted=null;
        if(!supported(image)){
            converted=Bitmap.createBitmap(area.width(),area.height(),Bitmap.Config.ARGB_8888,false);
            new android.graphics.Canvas(converted).drawBitmap(image,area,
                new android.graphics.Rect(0,0,area.width(),area.height()),null);
        }
        try{
            if(converted==null)return classifyWishlist(image,area.left,area.top,area.right,area.bottom,minSize,maxSize,round);
            long result=classifyWishlist(converted,0,0,area.width(),area.height(),minSize,maxSize,round);
            return result==0?0:result+((long)area.left<<16)+area.top;
        }finally{if(converted!=null)converted.recycle();}
    }

    static long listCardHeart(Bitmap image,android.graphics.Rect area,int diameter){
        if(!Library.LOADED)return 0;
        if(supported(image))return classifyListCard(image,area.left,area.top,area.right,area.bottom,diameter);
        Bitmap cropped=Bitmap.createBitmap(area.width(),area.height(),Bitmap.Config.ARGB_8888,false);
        try{
            new android.graphics.Canvas(cropped).drawBitmap(image,area,
                new android.graphics.Rect(0,0,cropped.getWidth(),cropped.getHeight()),null);
            long packed=classifyListCard(cropped,0,0,cropped.getWidth(),cropped.getHeight(),diameter);
            return packed==0?0:packed+((long)area.left<<16)+area.top;
        }finally{cropped.recycle();}
    }

    static boolean sameCardPixels(Bitmap patch,Bitmap image,android.graphics.Rect area){
        if(patch.getWidth()!=area.width()||patch.getHeight()!=area.height()
                ||area.left<0||area.top<0||area.right>image.getWidth()||area.bottom>image.getHeight())return false;
        if(supported(patch)&&supported(image))return sameRegion(patch,image,area);
        int width=area.width(),height=area.height();
        int[] before=new int[width*height],after=new int[before.length];
        patch.getPixels(before,0,width,0,0,width,height);
        image.getPixels(after,0,width,area.left,area.top,width,height);
        return java.util.Arrays.equals(before,after);
    }

    private static native long classifyListCard(Bitmap image,int left,int top,int right,int bottom,int diameter);
    private static native long classifyWishlist(Bitmap image,int left,int top,int right,int bottom,int minSize,int maxSize,boolean round);
    private static native boolean glyphsEqual(Bitmap source,Bitmap screen,int fromX,int fromY,int toX,int toY,int width,int height,boolean exact);
    private static native boolean regionEqual(Bitmap patch,Bitmap screen,int left,int top);
    private static native boolean pixelsEqual(Bitmap left,Bitmap right);
    private static native long uniformRows(Bitmap image);
    private static native int isDark(Bitmap image,int left,int top,int right,int bottom);
}
