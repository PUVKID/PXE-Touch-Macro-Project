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
                &&glyphsEqual(patch,screen,0,0,region.left,region.top,region.width(),region.height(),2);
    }

    static boolean sameRankedGlyph(Bitmap previous,Bitmap fresh,android.graphics.Rect glyph,
                                   android.graphics.Rect above,android.graphics.Rect before){
        return supported(previous)&&supported(fresh)
                &&rankedGlyphEqual(previous,fresh,glyph.left,glyph.top,glyph.right,glyph.bottom,
                    above.left,above.top,above.right,above.bottom,before.left,before.top,before.right,before.bottom);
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
                &&glyphsEqual(previous,current,from.left,from.top,to.left,to.top,from.width(),from.height(),exact?1:0);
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

    static Bitmap cardColors(Bitmap image){
        ColorSpace space=image.getColorSpace();
        if(space!=null&&space.isSrgb())return image;
        Bitmap srgb=Bitmap.createBitmap(image.getWidth(),image.getHeight(),Bitmap.Config.ARGB_8888);
        new android.graphics.Canvas(srgb).drawBitmap(image,0,0,null);
        return srgb;
    }

    static android.graphics.Rect listCardLocation(Bitmap patch,Bitmap image){
        if(!supported(patch)||!supported(image))return null;
        long result=locateListCard(patch,image);
        if(result==0)return null;
        result--;
        int x=(int)(result>>>32),y=(int)result;
        return new android.graphics.Rect(x,y,x+patch.getWidth(),y+patch.getHeight());
    }

    static android.graphics.Rect productPhoto(Bitmap screen,Bitmap reference,android.graphics.Rect area,int occurrence){
        if(!supported(screen)||!supported(reference))return null;
        long result=matchProductPhoto(screen,reference,area.left,area.top,area.right,area.bottom,occurrence);
        if(result==0)return null;
        return new android.graphics.Rect((int)(result>>>48),(int)(result>>>32&65535),
            (int)(result>>>16&65535),(int)(result&65535));
    }

    static long atlasLayout(java.util.List<android.graphics.Rect> regions,double[] limits,double scale,int gap,long maxPixels){
        if(!Library.LOADED||regions.size()<2||regions.size()>6)return 0;
        long[] tiles=new long[6];
        for(int i=0;i<regions.size();i++){
            android.graphics.Rect region=regions.get(i);
            int width=region.width(),height=region.height();
            double scaledLimit=limits[i]*1024;
            if(width<=0||width>65535||height<=0||height>65535
                    ||scaledLimit<1024||scaledLimit>65535||scaledLimit!=(int)scaledLimit)return 0;
            tiles[i]=(long)width<<32|(long)height<<16|(int)scaledLimit;
        }
        return chooseAtlas(tiles[0],tiles[1],tiles[2],tiles[3],tiles[4],tiles[5],scale,gap,maxPixels);
    }

    private static native long chooseAtlas(long a,long b,long c,long d,long e,long f,double scale,int gap,long maxPixels);

    private static native long matchProductPhoto(Bitmap screen,Bitmap reference,int left,int top,int right,int bottom,int occurrence);

    private static native long locateListCard(Bitmap patch,Bitmap image);
    static native long cardIdentityKey(Bitmap patch);
    private static native boolean rankedGlyphEqual(Bitmap previous,Bitmap fresh,
        int gx,int gy,int gr,int gb,int ax,int ay,int ar,int ab,int bx,int by,int br,int bb);
    private static native long classifyListCard(Bitmap image,int left,int top,int right,int bottom,int diameter);
    private static native long classifyWishlist(Bitmap image,int left,int top,int right,int bottom,int minSize,int maxSize,boolean round);
    private static native boolean glyphsEqual(Bitmap source,Bitmap screen,int fromX,int fromY,int toX,int toY,int width,int height,int mode);
    private static native boolean regionEqual(Bitmap patch,Bitmap screen,int left,int top);
    private static native boolean pixelsEqual(Bitmap left,Bitmap right);
    private static native long uniformRows(Bitmap image);
    private static native int isDark(Bitmap image,int left,int top,int right,int bottom);
}
