package kr.yunseok.touchmacro;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Pattern;

final class ProductLinks extends SQLiteOpenHelper {
    private static final Pattern URL=Pattern.compile("https?://[^\\s<>]+",Pattern.CASE_INSENSITIVE);
    private static final boolean NATIVE=loadNative();

    ProductLinks(Context context){super(context,"completed_products.db",null,1);}
    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE completed (app TEXT NOT NULL, digest TEXT NOT NULL, PRIMARY KEY(app,digest)) WITHOUT ROWID");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int first,int last){
        throw new IllegalStateException("상품 완료 이력 버전을 확인하세요");
    }

    boolean completed(String app,String digest){
        try(var cursor=getReadableDatabase().rawQuery("SELECT 1 FROM completed WHERE app=? AND digest=?",new String[]{app,digest})){
            return cursor.moveToFirst();
        }
    }
    void markCompleted(String app,String digest){
        getWritableDatabase().execSQL("INSERT OR IGNORE INTO completed(app,digest) VALUES(?,?)",new Object[]{app,digest});
    }

    static String key(String clipboard){
        if(clipboard==null||clipboard.length()>8192)return null;
        var matches=URL.matcher(clipboard);
        String identity=null;
        while(matches.find()){
            String candidate=canonical(matches.group());
            if(candidate==null)continue;
            if(identity!=null&&!identity.equals(candidate))return null;
            identity=candidate;
        }
        if(identity==null)return null;
        try{
            byte[] hash=MessageDigest.getInstance("SHA-256").digest(identity.getBytes(StandardCharsets.UTF_8));
            StringBuilder out=new StringBuilder(64);
            for(byte value:hash){out.append(Character.forDigit((value>>>4)&15,16));out.append(Character.forDigit(value&15,16));}
            return out.toString();
        }catch(NoSuchAlgorithmException unavailable){throw new IllegalStateException(unavailable);}
    }
    private static String canonical(String value){
        try{
            URI uri=new URI(value).normalize();
            String host=uri.getHost();
            if(host==null||uri.getUserInfo()!=null||uri.getRawPath()==null)return null;
            String scheme=uri.getScheme().toLowerCase(Locale.ROOT);
            var kept=new ArrayList<String>();
            String query=uri.getRawQuery();
            if(query!=null)for(String item:query.split("&",-1)){
                int eq=item.indexOf('=');
                String name=(eq<0?item:item.substring(0,eq)).toLowerCase(Locale.ROOT);
                if(!name.startsWith("utm_")&&!name.equals("gclid")&&!name.equals("fbclid"))kept.add(item);
            }
            String path=uri.getRawPath();
            if((path.isEmpty()||path.equals("/"))&&kept.isEmpty()&&uri.getRawFragment()==null)return null;
            int port=uri.getPort();
            return scheme+"://"+host.toLowerCase(Locale.ROOT)
                +((port==-1||(port==443&&scheme.equals("https"))||(port==80&&scheme.equals("http")))?"":":"+port)
                +path+(kept.isEmpty()?"":"?"+String.join("&",kept))
                +(uri.getRawFragment()==null?"":"#"+uri.getRawFragment());
        }catch(java.net.URISyntaxException malformed){return null;}
    }

    static boolean fresh(long copied,long requested,long now){
        if(NATIVE)return freshCopy(copied,requested,now);
        return requested>0&&copied>=requested&&copied<=now&&now-requested<=6000;
    }
    static int nextOccurrence(int current){
        if(NATIVE)return advanceOccurrence(current);
        return Math.min(101,current+1);
    }
    private static boolean loadNative(){
        try{System.loadLibrary("pxe_ocr");return true;}
        catch(UnsatisfiedLinkError unavailable){return false;}
    }
    private static native boolean freshCopy(long copied,long requested,long now);
    private static native int advanceOccurrence(int current);
}
