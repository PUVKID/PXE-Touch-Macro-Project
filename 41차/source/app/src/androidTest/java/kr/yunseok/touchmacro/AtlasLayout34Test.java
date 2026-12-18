package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AtlasLayout34Test {
    private static final int WIDTH = 1200;
    private static final int HEIGHT = 2000;

    @Test
    public void sixRegionsKeepThreeTimesScaleInACompactAtlasAndRestoreTheirCenters() {
        Step[] areas = sixAreas();
        OcrInput input = prepareMarkedAreas(areas);
        try {
            assertBudget(input);
            assertEquals(3.0, input.scaleX, 0.0);
            assertEquals(3.0, input.scaleY, 0.0);
            // 248×196 원본 타일을 3배 확대한 뒤, 두 열·세 행으로 배치한 최대 변입니다.
            assertTrue(Math.max(input.inputWidth, input.inputHeight) <= 1828);
            Rect[] markers = findMarkers(input.bitmap, areas.length);
            for (int i = 0; i < areas.length; i++) {
                assertTrue(input.covers(areas[i]));
                assertFalse(markers[i].isEmpty());
                Rect restored = input.screen(markers[i]);
                assertFalse(restored.isEmpty());
                assertEquals(centerX(i), restored.centerX());
                assertEquals(centerY(i), restored.centerY());
            }
        } finally {
            input.bitmap.recycle();
        }
    }

    @Test
    public void crossingAdjacentTilesAndTheirHorizontalGapAreRejected() {
        Step[] areas = sixAreas();
        OcrInput input = prepareMarkedAreas(areas);
        try {
            Rect[] markers = findMarkers(input.bitmap, areas.length);
            Rect first = markers[0];
            Rect second = markers[1];
            assertFalse(first.isEmpty());
            assertFalse(second.isEmpty());
            assertEquals(first.centerY(), second.centerY());
            assertTrue(first.right < second.left);
            Rect crossing = new Rect(first);
            crossing.union(second);
            int middle = (first.centerX() + second.centerX()) / 2;
            Rect gap = new Rect(middle - 8, first.top, middle + 8, first.bottom);
            assertTrue(input.screen(crossing).isEmpty());
            assertTrue(input.clippedWord(crossing));
            assertTrue(input.screen(gap).isEmpty());
            assertTrue(input.clippedWord(gap));
        } finally {
            input.bitmap.recycle();
        }
    }

    @Test
    public void pixelBudgetKeepsTheLargerScaleWhenAShorterLayoutWouldShrinkTiles() {
        Step[] areas = {area(5, 5, 22, 45), area(65, 65, 82, 67)};
        OcrInput input = OcrInput.prepareRegions(white(2000, 2000), areas);
        try {
            assertBudget(input);
            // 468×896과 468×136 타일은 한 열에서 약 2.86배가 들어가지만 두 열에서는 불가능합니다.
            assertTrue(input.scaleX >= 2.85);
            assertTrue(input.scaleX < 3.0);
            assertTrue(input.covers(areas[0]));
            assertTrue(input.covers(areas[1]));
        } finally {
            input.bitmap.recycle();
        }
    }

    private static void assertBudget(OcrInput input) {
        assertTrue((long) input.inputWidth * input.inputHeight <= OcrInput.MAX_PIXELS);
    }

    private static Step[] sixAreas() {
        Step[] areas = new Step[6];
        for (int i = 0; i < areas.length; i++) {
            int left = i % 2 == 0 ? 10 : 70;
            int top = 10 + i / 2 * 30;
            areas[i] = area(left, top, left + 10, top + 5);
        }
        return areas;
    }

    private static Step area(int left, int top, int right, int bottom) {
        Step area = new Step();
        area.left = left;
        area.top = top;
        area.right = right;
        area.bottom = bottom;
        return area;
    }

    private static Bitmap white(int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.WHITE);
        return bitmap;
    }

    private static OcrInput prepareMarkedAreas(Step[] areas) {
        Bitmap raw = white(WIDTH, HEIGHT);
        Canvas canvas = new Canvas(raw);
        Paint paint = new Paint();
        for (int i = 0; i < areas.length; i++) {
            paint.setColor(Color.rgb(30 + i * 30, 70, 120));
            canvas.drawRect(centerX(i) - 10, centerY(i) - 10, centerX(i) + 10, centerY(i) + 10, paint);
        }
        return OcrInput.prepareRegions(raw, areas);
    }

    private static int centerX(int index) {
        return index % 2 == 0 ? 180 : 900;
    }

    private static int centerY(int index) {
        return 250 + index / 2 * 600;
    }

    private static Rect[] findMarkers(Bitmap bitmap, int count) {
        Rect[] markers = new Rect[count];
        for (int i = 0; i < count; i++) markers[i] = new Rect();
        int[] row = new int[bitmap.getWidth()];
        // 내부 타일 좌표를 사용하지 않고, 출력에 남아 있는 각 색상의 경계를 찾습니다.
        for (int y = 0; y < bitmap.getHeight(); y++) {
            bitmap.getPixels(row, 0, row.length, 0, y, row.length, 1);
            for (int x = 0; x < row.length; x++) {
                int color = row[x];
                if (Color.green(color) != 70 || Color.blue(color) != 120) continue;
                int red = Color.red(color);
                int index = red / 30 - 1;
                if (red % 30 == 0 && index >= 0 && index < count) {
                    markers[index].union(x, y, x + 1, y + 1);
                }
            }
        }
        return markers;
    }
}
