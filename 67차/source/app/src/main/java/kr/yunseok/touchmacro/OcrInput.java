package kr.yunseok.touchmacro;

import android.graphics.*;

/** 한 캡처를 요청 영역의 문맥과 함께 확대합니다. 좌표만 역변환하며 원문은 바꾸지 않습니다. */
final class OcrInput {
    static final long MAX_PIXELS=4_000_000;
    static final int SMALL_TEXT_RETRIES=4;
    interface Allocator {Bitmap create(int width,int height);}
    final Bitmap bitmap;
    final Rect source;
    final int screenWidth,screenHeight,inputWidth,inputHeight;
    final double scaleX,scaleY;
    final boolean inverted;
    private final Tile[] tiles;private Rect coverage;
    private static final int TILE_GAP=32;
    private static final double COMPACT_ATLAS_SCALE=4;
    private static final class Tile {
        final Rect source,input,priority;final double sx,sy;
        Tile(Rect source,Rect input,Rect priority){
            this.source=new Rect(source);this.input=new Rect(input);this.priority=new Rect(priority);
            sx=input.width()/(double)source.width();sy=input.height()/(double)source.height();
        }
    }
    private OcrInput(Bitmap bitmap,Rect source,int width,int height){
        this(bitmap,source,width,height,false);
    }
    private OcrInput(Bitmap bitmap,Rect source,int width,int height,boolean inverted){
        this.bitmap=bitmap;this.source=new Rect(source);coverage=new Rect(source);screenWidth=width;screenHeight=height;
        this.inverted=inverted;
        tiles=null;
        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=inputWidth/(double)source.width();scaleY=inputHeight/(double)source.height();
    }
    /** atlas의 source는 원본 합집합, 공개 배율은 첫 타일 대표값이며 실제 변환은 타일별로 합니다. */
    private OcrInput(Bitmap bitmap,Rect source,int width,int height,boolean inverted,Tile[] tiles){
        this.bitmap=bitmap;this.source=new Rect(source);coverage=new Rect(source);screenWidth=width;screenHeight=height;this.inverted=inverted;this.tiles=tiles;
        inputWidth=bitmap.getWidth();inputHeight=bitmap.getHeight();scaleX=tiles[0].sx;scaleY=tiles[0].sy;
    }
    static Rect region(Step s,int width,int height){
        int l=(int)Math.floor(Math.max(0,Math.min(100,s.left))*width/100.0),t=(int)Math.floor(Math.max(0,Math.min(100,s.top))*height/100.0);
        int r=(int)Math.ceil(Math.max(0,Math.min(100,s.right))*width/100.0),b=(int)Math.ceil(Math.max(0,Math.min(100,s.bottom))*height/100.0);
        return new Rect(Math.min(l,width-1),Math.min(t,height-1),Math.max(Math.min(width,r),Math.min(l,width-1)+1),Math.max(Math.min(height,b),Math.min(t,height-1)+1));
    }
    private static boolean compact(Rect box){
        return box.width()<=320&&box.height()<=112;
    }
    private static double compactLimit(Rect box,boolean dark){
        return android.os.Build.VERSION.SDK_INT<=30&&!dark&&box.height()<=22?3.25:COMPACT_ATLAS_SCALE;
    }
    private static Rect context(Rect box,int width,int height){
        Rect crop=new Rect(box);
        if(compact(box))crop.inset(-Math.max(20,(128-box.width()+1)/2),-Math.max(16,(64-box.height()+1)/2));
        else crop.inset(-Math.max(64,(256-box.width()+1)/2),-Math.max(48,(96-box.height()+1)/2));
        if(!crop.intersect(0,0,width,height))throw new IllegalArgumentException("탐지 영역이 화면 밖입니다");
        return crop;
    }
    /** 원본의 소유권을 넘겨받으며 성공/실패 모두 더 이상 필요 없는 원본을 해제합니다. */
    static OcrInput prepare(Bitmap original,Step scope){return prepare(original,scope,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
    static OcrInput prepare(Bitmap original,Step scope,Allocator allocator){
        return prepare(original,scope,allocator,0,true,0);
    }
    private static OcrInput prepare(Bitmap original,Step scope,Allocator allocator,double retryScale,boolean filtered,int tone){
        Bitmap output=null;
        try{
            int width=original.getWidth(),height=original.getHeight();
            Rect box=region(scope,width,height),r=context(box,width,height);
            Rect covered=new Rect(r);if(r.left==0&&r.top==0&&r.right==width&&r.bottom==height)r=trimUniformRows(original,r);
            boolean invert=darkBackground(original,r);
            double ceiling=compact(box)?(retryScale>0?retryScale:compactLimit(box,invert)):3;
            double factor=Math.max(1,Math.min(ceiling,
                Math.sqrt(MAX_PIXELS/(double)((long)r.width()*r.height()))));
            int ow=Math.max(1,(int)Math.floor(r.width()*factor)),oh=Math.max(1,(int)Math.floor(r.height()*factor));
            if(!invert&&r.left==0&&r.top==0&&r.right==width&&r.bottom==height&&ow==width&&oh==height)return new OcrInput(original,r,width,height);
            output=allocator.create(ow,oh);
            Paint paint=resamplingPaint(invert,filtered,tone);
            new Canvas(output).drawBitmap(original,r,new Rect(0,0,ow,oh),paint);
            OcrInput result=new OcrInput(output,r,width,height,invert);result.coverage=covered;original.recycle();return result;
        }catch(OutOfMemoryError memory){
            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();
            if(original.isRecycled())throw memory;
            android.util.Log.w("PXE_OCR","확대 메모리 부족 · 같은 원본 1회 인식으로 전환");
            return new OcrInput(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
    }
    static OcrInput prepareRegions(Bitmap original,Step[] scopes){return prepareRegions(original,scopes,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888));}
    /** 중복 검색어는 같은 타일을 공유하며, 출력 예산이 부족하면 영역을 누락하지 않고 합집합을 사용합니다. */
    static OcrInput prepareRegions(Bitmap original,Step[] scopes,Allocator allocator){
        return prepareRegions(original,scopes,allocator,COMPACT_ATLAS_SCALE,true,true,0);
    }
    static OcrInput prepareRegions(Bitmap original,Step[] scopes,Allocator allocator,double compactScale){
        return prepareRegions(original,scopes,allocator,compactScale,false,true,0);
    }
    static OcrInput prepareSmallTextRetry(Bitmap original,Step[] scopes,int pass){
        return prepareRegions(original,scopes,(w,h)->Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888),
            pass==2?6:5.25,false,pass!=2,pass<3?0:pass==3?1:-1);
    }
    static boolean hasCompactScope(Step[] scopes,int width,int height){
        for(Step scope:scopes)if(compact(region(scope,width,height)))return true;
        return false;
    }
    private static Paint resamplingPaint(boolean inverted,boolean filtered,int tone){
        Paint paint=new Paint(filtered?Paint.FILTER_BITMAP_FLAG:0);
        if(!inverted&&tone==0)return paint;
        float gain=tone==0?1:1.55f;
        float contrast=inverted?-gain:gain;
        float offset=(inverted?255*gain:0)+(tone>0?-140:tone<0?-25:0);
        paint.setColorFilter(new ColorMatrixColorFilter(new float[]{
            contrast,0,0,0,offset,0,contrast,0,0,offset,0,0,contrast,0,offset,0,0,0,1,0
        }));
        return paint;
    }
    private static OcrInput prepareRegions(Bitmap original,Step[] scopes,Allocator allocator,double compactScale,
            boolean adaptive,boolean filtered,int tone){
        Bitmap output=null;
        try{
            int width=original.getWidth(),height=original.getHeight();
            if(scopes==null||scopes.length==0)return prepare(original,new Step(),allocator);
            java.util.ArrayList<Rect> priorities=new java.util.ArrayList<>(),regions=new java.util.ArrayList<>();
            for(Step s:scopes){
                Rect box=region(s,width,height);
                if(priorities.contains(box))continue;
                priorities.add(box);
                regions.add(context(box,width,height));
            }
            if(regions.size()>6||regions.size()==1){
                return prepare(original,union(scopes),allocator,adaptive?0:compactScale,filtered,tone);
            }
            boolean[] invertTile=new boolean[regions.size()];
            double[] limits=new double[regions.size()];
            boolean mixed=priorities.stream().anyMatch(OcrInput::compact);
            for(int i=0;i<regions.size();i++){
                Rect priority=priorities.get(i);
                invertTile[i]=darkBackground(original,regions.get(i));
                limits[i]=compact(priority)?(adaptive?compactLimit(priority,invertTile[i]):compactScale):
                    mixed&&(long)priority.width()*priority.height()>320_000?1:3;
            }
            AtlasLayout layout = chooseAtlasLayout(regions,limits,compactScale);
            if(layout==null)return prepare(original,union(scopes),allocator,adaptive?0:compactScale,filtered,tone);
            output=allocator.create((int)layout.width,(int)layout.height);output.eraseColor(Color.WHITE);Canvas canvas=new Canvas(output);Tile[] tiles=new Tile[regions.size()];Rect bounds=new Rect();boolean inverted=false;
            for(int i=0;i<regions.size();i++){
                Rect r=regions.get(i);
                Rect target=layout.target(i,r);tiles[i]=new Tile(r,target,priorities.get(i));bounds.union(r);boolean invert=invertTile[i];inverted|=invert;
                Paint paint=resamplingPaint(invert,filtered,tone);
                canvas.drawBitmap(original,r,target,paint);
            }
            OcrInput result=new OcrInput(output,bounds,width,height,inverted,tiles);original.recycle();return result;
        }catch(OutOfMemoryError memory){
            if(output!=null&&output!=original&&!output.isRecycled())output.recycle();if(original.isRecycled())throw memory;
            android.util.Log.w("PXE_OCR","atlas 메모리 부족 · 같은 원본 1회 인식으로 전환");
            return new OcrInput(original,new Rect(0,0,original.getWidth(),original.getHeight()),original.getWidth(),original.getHeight());
        }catch(RuntimeException error){if(output!=null&&!output.isRecycled())output.recycle();if(!original.isRecycled())original.recycle();throw error;}
    }
    /** 배율을 우선하고 같은 배율이면 출력의 긴 변이 짧은 배치를 사용합니다. */
    private static AtlasLayout chooseAtlasLayout(java.util.List<Rect> regions,double[] limits,double compactScale) {
        long nativeChoice=OcrNative.atlasLayout(regions,limits,compactScale,TILE_GAP,MAX_PIXELS);
        if(nativeChoice>0){
            int columns=(int)(nativeChoice>>>56);
            double factor=Double.longBitsToDouble((nativeChoice&0x00ff_ffff_ffff_ffffL)+Double.doubleToRawLongBits(1));
            AtlasLayout layout=new AtlasLayout(columns,limits);
            layout.measure(regions,factor);
            if(layout.fits())return layout;
        }
        return chooseAtlasLayoutJava(regions,limits,compactScale);
    }

    private static AtlasLayout chooseAtlasLayoutJava(java.util.List<Rect> regions,double[] limits,double compactScale) {
        AtlasLayout best = null;
        for (int columns = 1; columns <= Math.min(3, regions.size()); columns++) {
            AtlasLayout candidate = new AtlasLayout(columns,limits);
            candidate.measure(regions, 1);
            if (!candidate.fits()) continue;
            candidate.measure(regions, compactScale);
            if (!candidate.fits()) {
                double low = 1, high = compactScale;
                for (int i = 0; i < 40; i++) {
                    double mid = (low + high) / 2;
                    candidate.measure(regions, mid);
                    if (candidate.fits()) low = mid;
                    else high = mid;
                }
                candidate.measure(regions, low);
            }
            if (best == null || candidate.factor > best.factor
                    || (candidate.factor == best.factor && candidate.longestSide() < best.longestSide())) {
                best = candidate;
            }
        }
        return best;
    }

    private static final class AtlasLayout {
        private final int[] columnWidths, rowHeights;
        private final double[] limits;
        private long width, height;
        private double factor;

        AtlasLayout(int columns,double[] limits) {
            int count=limits.length;
            columnWidths = new int[columns];
            rowHeights = new int[(count + columns - 1) / columns];
            this.limits=limits;
        }

        void measure(java.util.List<Rect> regions, double factor) {
            this.factor = factor;
            java.util.Arrays.fill(columnWidths, 0);
            java.util.Arrays.fill(rowHeights, 0);
            for (int i = 0; i < regions.size(); i++) {
                Rect region = regions.get(i);
                int column = i % columnWidths.length, row = i / columnWidths.length;
                columnWidths[column] = Math.max(columnWidths[column], scaledSize(i,region.width()));
                rowHeights[row] = Math.max(rowHeights[row], scaledSize(i,region.height()));
            }
            width = TILE_GAP * (columnWidths.length - 1L);
            for (int size : columnWidths) width += size;
            height = TILE_GAP * (rowHeights.length - 1L);
            for (int size : rowHeights) height += size;
        }

        boolean fits() {
            return width <= MAX_PIXELS / height;
        }

        long longestSide() {
            return Math.max(width, height);
        }

        Rect target(int index, Rect region) {
            int x = 0, y = 0;
            int column = index % columnWidths.length, row = index / columnWidths.length;
            for (int i = 0; i < column; i++) x += columnWidths[i] + TILE_GAP;
            for (int i = 0; i < row; i++) y += rowHeights[i] + TILE_GAP;
            return new Rect(x,y,x+scaledSize(index,region.width()),y+scaledSize(index,region.height()));
        }

        private int scaledSize(int index,int size) {
            return Math.max(1,(int)Math.floor(size*Math.min(factor,limits[index])));
        }
    }
    /** 색 차이가 단 한 픽셀이라도 있으면 보존합니다. 임계값이나 글자 추정은 사용하지 않습니다. */
    static Rect trimUniformRows(Bitmap image,Rect original){
        if(original.left==0&&original.top==0&&original.right==image.getWidth()&&original.bottom==image.getHeight()){
            long bounds=OcrNative.edgeRows(image);
            if(bounds>=0)return paddedRows(original,(int)(bounds>>>32),(int)bounds);
        }
        return trimUniformRowsJava(image,original);
    }
    static Rect trimUniformRowsJava(Bitmap image,Rect original){
        int[] row=new int[original.width()];int top=original.top,bottom=original.bottom;
        int base=image.getPixel(original.left,bottom-1);
        while(bottom>top){image.getPixels(row,0,row.length,original.left,bottom-1,row.length,1);boolean same=true;for(int color:row)if(color!=base){same=false;break;}if(!same)break;bottom--;}
        if(bottom==top)return original;
        base=image.getPixel(original.left,top);
        while(top<bottom){image.getPixels(row,0,row.length,original.left,top,row.length,1);boolean same=true;for(int color:row)if(color!=base){same=false;break;}if(!same)break;top++;}
        return paddedRows(original,top,bottom);
    }
    private static Rect paddedRows(Rect original,int top,int bottom){
        Rect trimmed=new Rect(original.left,Math.max(original.top,top-96),original.right,Math.min(original.bottom,bottom+96));
        return trimmed.height()<original.height()*.75?trimmed:original;
    }
    static boolean darkBackground(Bitmap original,Rect r){
        int nativeResult=OcrNative.sampleBackground(original,r);
        return nativeResult>=0?nativeResult==1:darkBackgroundJava(original,r);
    }
    static boolean darkBackgroundJava(Bitmap original,Rect r){
        int[] light=new int[64];int i=0;
        for(int y=0;y<8;y++)for(int x=0;x<8;x++){
            int pixel=original.getPixel(r.left+(int)((x+.5)*r.width()/8),r.top+(int)((y+.5)*r.height()/8));
            light[i++]=(Color.red(pixel)*299+Color.green(pixel)*587+Color.blue(pixel)*114)/1000;
        }
        java.util.Arrays.sort(light);return light[32]<96;
    }
    private Tile containingTile(Rect r){if(r.isEmpty())return null;for(Tile t:tiles)if(t.input.contains(r))return t;return null;}
    Rect pixelRegion(Rect screen){
        if(tiles!=null||!source.contains(screen))return null;
        int left=(int)Math.floor((screen.left-source.left)*scaleX);
        int top=(int)Math.floor((screen.top-source.top)*scaleY);
        int right=Math.min(inputWidth,(int)Math.ceil((screen.right-source.left)*scaleX));
        int bottom=Math.min(inputHeight,(int)Math.ceil((screen.bottom-source.top)*scaleY));
        return new Rect(left,top,right,bottom);
    }
    Rect screen(Rect r){
        if(tiles!=null){Tile t=containingTile(r);if(t==null)return new Rect();Rect mapped=new Rect(t.source.left+(int)Math.floor((r.left-t.input.left)/t.sx),t.source.top+(int)Math.floor((r.top-t.input.top)/t.sy),t.source.left+(int)Math.ceil((r.right-t.input.left)/t.sx),t.source.top+(int)Math.ceil((r.bottom-t.input.top)/t.sy));if(!mapped.intersect(t.source))mapped.setEmpty();return mapped;}
        Rect mapped=new Rect(source.left+(int)Math.floor(r.left/scaleX),source.top+(int)Math.floor(r.top/scaleY),source.left+(int)Math.ceil(r.right/scaleX),source.top+(int)Math.ceil(r.bottom/scaleY));if(!mapped.intersect(source))mapped.setEmpty();return mapped;
    }
    boolean covers(Step s){Rect r=region(s,screenWidth,screenHeight);if(tiles==null)return coverage.contains(r);for(Tile t:tiles)if(t.priority.equals(r))return true;return false;}
    boolean accepts(Step step,Rect result){
        if(tiles==null)return true;
        Tile tile=containingTile(result);
        return tile!=null&&tile.priority.equals(region(step,screenWidth,screenHeight));
    }
    boolean joinsInsideCompactArea(Rect above,Rect below){
        if(tiles==null)return compact(source)&&!clippedWord(above)&&!clippedWord(below);
        Tile tile=containingTile(above);
        if(tile==null||tile!=containingTile(below)||!compact(tile.priority))return false;
        Rect first=screen(above),second=screen(below);
        return tile.priority.contains(first.centerX(),first.centerY())
            &&tile.priority.contains(second.centerX(),second.centerY());
    }
    boolean fullScreen(){return tiles==null&&coverage.left==0&&coverage.top==0&&coverage.right==screenWidth&&coverage.bottom==screenHeight;}
    boolean clippedWord(Rect r){
        if(tiles!=null){Tile t=containingTile(r);if(t==null)return true;double margin=3*Math.max(t.sx,t.sy);return t.source.left>0&&r.left<=t.input.left+margin||t.source.right<screenWidth&&r.right>=t.input.right-margin||t.source.top>0&&r.top<=t.input.top+margin||t.source.bottom<screenHeight&&r.bottom>=t.input.bottom-margin;}
        double margin=3*Math.max(scaleX,scaleY);
        return source.left>0&&r.left<=margin||source.right<screenWidth&&r.right>=inputWidth-margin;
    }
    static Step union(Step[] rules){
        Step scope=new Step("TEXT_WAIT");scope.left=100;scope.top=100;scope.right=0;scope.bottom=0;
        for(Step s:rules){scope.left=Math.min(scope.left,s.left);scope.top=Math.min(scope.top,s.top);scope.right=Math.max(scope.right,s.right);scope.bottom=Math.max(scope.bottom,s.bottom);}return scope;
    }
}
