package kr.yunseok.touchmacro;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** App-private thumbnails. No access to the original document is needed after import. */
final class ProductPhotos implements AutoCloseable {
    static final int MAX_PHOTOS=6;
    record Photo(String id,Bitmap pixels){}
    final List<Photo> entries=new ArrayList<>();

    ProductPhotos(Context context){
        try{
            for(File file:files(context)){
                Bitmap bitmap=BitmapFactory.decodeFile(file.getPath());
                if(bitmap==null)throw new IllegalStateException("등록 사진을 다시 추가하세요");
                entries.add(new Photo(file.getName(),bitmap));
            }
        }catch(RuntimeException failure){close();throw failure;}
    }

    static File[] files(Context context){
        File[] files=directory(context).listFiles((dir,name)->name.matches("[0-9a-f-]{36}\\.png"));
        if(files==null)return new File[0];
        Arrays.sort(files,Comparator.comparingLong(File::lastModified).thenComparing(File::getName));
        return files;
    }

    private static File directory(Context context){return new File(context.getFilesDir(),"product-photos");}

    static void importPhoto(Context context,Uri uri)throws IOException{
        Bitmap image=ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.getContentResolver(),uri),(decoder,info,source)->{
            int width=info.getSize().getWidth(),height=info.getSize().getHeight();
            double scale=Math.min(1,320.0/Math.max(width,height));
            decoder.setTargetSize(Math.max(1,(int)(width*scale)),Math.max(1,(int)(height*scale)));
            decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            decoder.setTargetColorSpace(android.graphics.ColorSpace.get(android.graphics.ColorSpace.Named.SRGB));
        });
        try{
            if(Math.min(image.getWidth(),image.getHeight())<20)throw new IOException("상품 사진의 짧은 변은 20픽셀 이상이어야 합니다");
            save(context,image);
        }finally{image.recycle();}
    }

    static synchronized void save(Context context,Bitmap image)throws IOException{
        if(files(context).length>=MAX_PHOTOS)throw new IOException("상품 사진은 최대 6장까지 등록할 수 있습니다");
        File directory=directory(context);
        if(!directory.isDirectory()&&!directory.mkdirs())throw new IOException("상품 사진 폴더를 열지 못했습니다");
        AtomicFile file=new AtomicFile(new File(directory,UUID.randomUUID()+".png"));
        FileOutputStream stream=file.startWrite();
        try{
            if(!image.compress(Bitmap.CompressFormat.PNG,100,stream))throw new IOException("상품 사진을 저장하지 못했습니다");
            file.finishWrite(stream);
        }catch(IOException|RuntimeException failure){file.failWrite(stream);throw failure;}
    }

    static void remove(Context context,String id)throws IOException{
        for(File file:files(context)){
            if(!file.getName().equals(id))continue;
            if(!file.delete())throw new IOException("등록 사진을 삭제하지 못했습니다");
            return;
        }
    }

    @Override public void close(){
        for(Photo photo:entries)photo.pixels.recycle();
        entries.clear();
    }
}
