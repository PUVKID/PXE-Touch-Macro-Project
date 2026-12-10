package kr.yunseok.touchmacro;

import android.graphics.Bitmap;
import android.graphics.Rect;
import com.google.mlkit.vision.text.Text;
import java.util.*;

/** 한 번 읽은 원본의 실제 여백을 보존합니다. 글자 자체를 바꾸거나 OCR을 다시 부르지 않습니다. */
final class OcrWordGeometry {
    private static final int MAX_PIXELS=2500000,MAX_LINE_PIXELS=150000;
    private final List<Line> lines;
    private OcrWordGeometry(List<Line> lines){this.lines=Collections.unmodifiableList(lines);}
    static OcrWordGeometry read(Text text,Bitmap bitmap){
        ArrayList<Line> out=new ArrayList<>();int remaining=MAX_PIXELS;
        for(Text.TextBlock block:text.getTextBlocks())for(Text.Line source:block.getLines()){
            Rect box=source.getBoundingBox();if(box==null||box.isEmpty())continue;
            Rect clipped=new Rect(box);if(!clipped.intersect(0,0,bitmap.getWidth(),bitmap.getHeight()))continue;
            long area=(long)clipped.width()*clipped.height();
            if(area>MAX_LINE_PIXELS||area>remaining||clipped.height()>160){out.add(new Line(source));continue;}
            remaining-=(int)area;Line line=new Line(source);line.measure(bitmap,clipped);out.add(line);
        }
        return new OcrWordGeometry(out);
    }
    boolean appendMeasured(Text.Line source,String wanted,List<MacroService.Hit> result){
        Line found=lookup(source);if(found==null||found.spaces==null)return false;
        found.find(wanted,result);return true;
    }
    boolean measured(Text.TextBlock block){
        for(Text.Line source:block.getLines()){Line line=lookup(source);if(line!=null&&line.spaces!=null)return true;}
        return false;
    }
    private Line lookup(Text.Line source){
        Line found=null;
        for(Line line:lines)if(line.text.equals(source.getText())&&line.box.equals(source.getBoundingBox())){
            if(found!=null)return null;found=line;
        }
        return found;
    }
    String diagnostic(Text text){
        StringBuilder out=new StringBuilder();
        for(Text.TextBlock block:text.getTextBlocks())for(Text.Line source:block.getLines()){
            Line line=lookup(source);out.append(source.getText()).append(": ");
            if(line==null){out.append("lookup=none\n");continue;}
            out.append("identity=").append(line.source==source).append(" mapped=").append(line.mapped)
                .append(" gaps=").append(Arrays.toString(line.gaps)).append(" typical=").append(line.typical)
                .append(" spaces=").append(Arrays.toString(line.spaces)).append('\n');
        }
        return out.toString();
    }
    private static boolean hangul(int cp){return cp>=0xAC00&&cp<=0xD7A3;}
    private static boolean word(int cp){int type=Character.getType(cp);return Character.isLetterOrDigit(cp)||type==Character.NON_SPACING_MARK||type==Character.COMBINING_SPACING_MARK||type==Character.ENCLOSING_MARK||type==Character.CONNECTOR_PUNCTUATION||type==Character.FORMAT;}
    private static boolean blank(String value,int from,int to){for(int i=from;i<to;){int cp=value.codePointAt(i);if(!Character.isWhitespace(cp)&&!Character.isSpaceChar(cp))return false;i+=Character.charCount(cp);}return true;}
    private static final class Glyph {
        final int start,end;final Rect box;
        Glyph(int start,int end,Rect box){this.start=start;this.end=end;this.box=new Rect(box);}
    }
    private static final class Line {
        final Text.Line source;final String text;final Rect box;final ArrayList<Glyph> glyphs=new ArrayList<>();
        boolean mapped;boolean[] spaces;int[] gaps;int typical=-1;
        Line(Text.Line source){
            this.source=source;text=source.getText();box=new Rect(source.getBoundingBox());
            ArrayList<String> parts=new ArrayList<>();for(Text.Element e:source.getElements())parts.add(e.getText());
            int[] starts=TextRules.elementStarts(text,parts);if(starts==null)return;
            for(int i=0;i<starts.length;i++){
                Text.Element element=source.getElements().get(i);int offset=0;
                for(Text.Symbol symbol:element.getSymbols()){
                    String value=symbol.getText();Rect bounds=symbol.getBoundingBox();
                    if(value.isEmpty()||bounds==null||bounds.isEmpty()||!element.getText().startsWith(value,offset))return;
                    glyphs.add(new Glyph(starts[i]+offset,starts[i]+offset+value.length(),bounds));offset+=value.length();
                }
                if(offset!=element.getText().length())return;
            }
            mapped=!glyphs.isEmpty();
        }
        void measure(Bitmap bitmap,Rect region){
            if(!mapped||glyphs.size()<2)return;
            int w=region.width(),h=region.height();int[] pixels=new int[w*h],histogram=new int[32];
            bitmap.getPixels(pixels,0,w,region.left,region.top,w,h);int low=255,high=0;
            for(int pixel:pixels){int l=light(pixel);histogram[l/8]++;low=Math.min(low,l);high=Math.max(high,l);}
            if(high-low<32)return;
            int bucket=0;for(int i=1;i<histogram.length;i++)if(histogram[i]>histogram[bucket])bucket=i;
            int background=bucket*8+4,contrast=Math.max(20,(high-low)/5);boolean[] ink=new boolean[w];
            for(int x=0;x<w;x++){int count=0;for(int y=0;y<h;y++)if(Math.abs(light(pixels[y*w+x])-background)>contrast)count++;ink[x]=count>=2;}
            gaps=new int[glyphs.size()-1];ArrayList<Integer> ordinary=new ArrayList<>();
            for(int i=0;i<gaps.length;i++){
                Glyph a=glyphs.get(i),b=glyphs.get(i+1);
                if(a.box.centerX()>=b.box.centerX()||Math.min(a.box.bottom,b.box.bottom)<=Math.max(a.box.top,b.box.top))return;
                int from=Math.max(0,a.box.centerX()-region.left),to=Math.min(w,b.box.centerX()-region.left),run=0,best=0;
                for(int x=from;x<to;x++){run=ink[x]?0:run+1;best=Math.max(best,run);}gaps[i]=best;
                if(a.end==b.start&&word(text.codePointBefore(a.end))&&word(text.codePointAt(b.start)))ordinary.add(best);
            }
            // 같은 줄 안의 실제 글자 자간을 기준으로 합니다. 비교할 자간이 부족하면 새 경계를 만들지 않습니다.
            if(ordinary.size()<2)return;Collections.sort(ordinary);typical=ordinary.get((ordinary.size()-1)/2);
            spaces=new boolean[gaps.length];for(int i=0;i<gaps.length;i++)spaces[i]=gaps[i]>=Math.max(2,typical+2)&&gaps[i]>=typical*1.6;
        }
        static int light(int color){return (((color>>16)&255)*299+((color>>8)&255)*587+(color&255)*114)/1000;}
        boolean separated(int left){
            if(spaces==null||left<0||left>=spaces.length)return false;
            Glyph a=glyphs.get(left),b=glyphs.get(left+1);
            boolean rawSpace=a.end<b.start&&blank(text,a.end,b.start);
            int before=text.codePointBefore(a.end),after=text.codePointAt(b.start);
            // 기존 원문 공백은 보존합니다. 영문/숫자 사이는 실제 자간과 구별되는지만 좁게 확인합니다.
            if(rawSpace&&!(asciiWord(before)&&asciiWord(after)))return true;
            if(!rawSpace&&(!hangul(before)||!hangul(after)||!spaces[left]))return false;
            int largest=0,samples=0;
            for(int i=0;i<gaps.length;i++)if(i!=left){
                Glyph x=glyphs.get(i),y=glyphs.get(i+1);
                if(x.end==y.start&&word(text.codePointBefore(x.end))&&word(text.codePointAt(y.start))){largest=Math.max(largest,gaps[i]);samples++;}
            }
            return samples>=2&&gaps[left]>largest;
        }
        static boolean asciiWord(int cp){return cp>='A'&&cp<='Z'||cp>='a'&&cp<='z'||cp>='0'&&cp<='9';}
        void find(String wanted,List<MacroService.Hit> result){
            if(!mapped){if(text.equals(wanted))result.add(new MacroService.Hit(box,wanted));return;}
            for(int first=0;first<glyphs.size();first++){
                Glyph begin=glyphs.get(first);int end=begin.start+wanted.length();if(!text.startsWith(wanted,begin.start))continue;
                int last=first;while(last<glyphs.size()&&glyphs.get(last).end<end)last++;
                if(last>=glyphs.size()||glyphs.get(last).end!=end)continue;
                // 후보 밖의 문자도 함께 확인하여 영역이나 요소 경계로 접두사/접미사를 잘라내지 않습니다.
                if(first>0&&word(text.codePointAt(begin.start))&&word(text.codePointBefore(glyphs.get(first-1).end))&&!separated(first-1))continue;
                if(last+1<glyphs.size()&&word(text.codePointBefore(end))&&word(text.codePointAt(glyphs.get(last+1).start))&&!separated(last))continue;
                // 후보 내부는 원문 완전일치를 유지합니다. 글자 획 사이 여백을 공백으로 추정하지 않습니다.
                Rect found=new Rect(begin.box);for(int i=first+1;i<=last;i++)found.union(glyphs.get(i).box);
                result.add(new MacroService.Hit(found,wanted));
            }
        }
    }
}