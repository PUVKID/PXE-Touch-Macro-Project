package kr.yunseok.touchmacro;

import android.graphics.Rect;
import java.util.List;
import java.util.TreeSet;

final class DetectionPlacement {
    private DetectionPlacement() {}

    static boolean intersects(Rect bounds, List<Rect> areas) {
        for (Rect area : areas) if (Rect.intersects(bounds, area)) return true;
        return false;
    }

    static Rect nearest(Rect preferred, Rect screen, List<Rect> reserved) {
        int width = preferred.width(), height = preferred.height();
        if (width <= 0 || height <= 0 || width > screen.width() || height > screen.height()) return null;
        if (screen.contains(preferred) && !intersects(preferred, reserved)) return new Rect(preferred);

        TreeSet<Integer> xs = new TreeSet<>(), ys = new TreeSet<>();
        xs.add(screen.left); xs.add(screen.right - width);
        ys.add(screen.top); ys.add(screen.bottom - height);
        xs.add(Math.max(screen.left, Math.min(preferred.left, screen.right - width)));
        ys.add(Math.max(screen.top, Math.min(preferred.top, screen.bottom - height)));
        for (Rect area : reserved) {
            xs.add(area.left - width); xs.add(area.right);
            ys.add(area.top - height); ys.add(area.bottom);
        }
        Rect best = null;
        long bestDistance = Long.MAX_VALUE;
        for (int x : xs) for (int y : ys) {
            Rect candidate = new Rect(x, y, x + width, y + height);
            if (!screen.contains(candidate) || intersects(candidate, reserved)) continue;
            long dx = x - (long) preferred.left, dy = y - (long) preferred.top;
            long distance = dx * dx + dy * dy;
            if (distance < bestDistance) {
                best = candidate;
                bestDistance = distance;
            }
        }
        return best;
    }
    static Rect leastCoveredCorner(int width, int height, Rect screen, List<Rect> reserved) {
        if (width > screen.width() || height > screen.height()) return null;
        Rect best = null;
        long lowest = Long.MAX_VALUE;
        for (int y : new int[]{screen.bottom-height,screen.top}) {
            for (int x : new int[]{screen.right-width,screen.left}) {
                Rect candidate = new Rect(x,y,x+width,y+height);
                long overlap = 0;
                for (Rect area : reserved) {
                    Rect intersection = new Rect(candidate);
                    if (intersection.intersect(area)) overlap += (long) intersection.width()*intersection.height();
                }
                if (overlap<lowest) {lowest=overlap;best=candidate;}
            }
        }
        return best;
    }

}
