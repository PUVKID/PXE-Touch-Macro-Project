package kr.yunseok.touchmacro;

import android.graphics.*;
import java.util.*;

/** 캡처에 함께 찍힌 자체 컨트롤은 글자가 없는 영역이 아니라 미관측 영역입니다. */
final class OverlaySnapshot {
    final int width,height;final long revision,windowRevision,observedAt;final String windowEvent;
    final java.util.List<Rect> areas;
    OverlaySnapshot(int width,int height,java.util.List<Rect> source){this(width,height,source,0,0);}
    OverlaySnapshot(int width,int height,java.util.List<Rect> source,long revision,long windowRevision){this(width,height,source,revision,windowRevision,"");}
    OverlaySnapshot(int width,int height,java.util.List<Rect> source,long revision,long windowRevision,String windowEvent){this.revision=revision;this.windowRevision=windowRevision;this.observedAt=android.os.SystemClock.uptimeMillis();this.windowEvent=windowEvent;
        this.width=width;this.height=height;ArrayList<Rect> copy=new ArrayList<>();
        for(Rect r:source){Rect box=new Rect(r);if(box.intersect(0,0,width,height))copy.add(box);}
        copy.sort(Comparator.comparingInt((Rect r)->r.left).thenComparingInt(r->r.top).thenComparingInt(r->r.right).thenComparingInt(r->r.bottom));areas=Collections.unmodifiableList(copy);
    }
    boolean intersects(Rect box){for(Rect area:areas)if(Rect.intersects(area,box))return true;return false;}
    boolean same(OverlaySnapshot other){return other!=null&&revision==other.revision&&windowRevision==other.windowRevision&&width==other.width&&height==other.height&&areas.equals(other.areas);}
    void mask(Bitmap image){Canvas canvas=new Canvas(image);Paint paint=new Paint();paint.setColor(Color.WHITE);for(Rect area:areas)canvas.drawRect(area,paint);}
}
