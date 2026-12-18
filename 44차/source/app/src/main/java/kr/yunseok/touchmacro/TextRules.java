package kr.yunseok.touchmacro;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;
public final class TextRules {
    private TextRules() {}
    public static String normalize(String value, boolean spaces, boolean ignoreCase) {
        String normalized=Normalizer.normalize(value==null?"":value,Normalizer.Form.NFKC);
        if(spaces){
            StringBuilder compact=new StringBuilder(normalized.length());
            normalized.codePoints().filter(c->!Character.isWhitespace(c)&&!Character.isSpaceChar(c)&&c!=0x200B&&c!=0xFEFF).forEach(compact::appendCodePoint);
            normalized=compact.toString();
        }
        return ignoreCase?normalized.toLowerCase(Locale.ROOT):normalized;
    }
    /** 탐지 한 번에서 같은 검색어의 정규화와 정규식 컴파일을 반복하지 않습니다. */
    public static Prepared prepare(String wanted,String mode,boolean spaces,boolean ignoreCase){
        return new Prepared(wanted,mode,spaces,ignoreCase);
    }
    /** 실행 시 저장된 구형 비교 옵션보다 원문 완전 일치를 우선합니다. */
    public static Prepared prepareExact(String wanted){return new Prepared(wanted,"LITERAL",false,false);}
    /** 32차: 화면 문구 안에서 찾는다. 배치 공백·대소문자만 정규화하며 번역/유사 철자 치환은 하지 않는다. */
    public static Prepared prepareSearch(String wanted){return new Prepared(wanted,"SEARCH",true,true);}
    static String searchKey(String value){return searchText(value);}
    private static String searchText(String value){
        String stable=normalize(value,true,false);StringBuilder folded=new StringBuilder(stable.length());
        stable.codePoints().forEach(cp->folded.appendCodePoint(Character.toLowerCase(Character.toUpperCase(cp))));return folded.toString();
    }
    public static boolean matches(String actual,String wanted,String mode,boolean spaces,boolean ignoreCase){
        return prepare(wanted,mode,spaces,ignoreCase).matches(actual);
    }
    /** OCR 요소를 원문에 순서대로 대응합니다. 생략/치환된 문자가 있으면 추정하지 않습니다. */
    public static int[] elementStarts(String line,java.util.List<String> elements){
        if(line==null||elements==null||elements.isEmpty())return null;
        int[] starts=new int[elements.size()];int cursor=0;
        for(int i=0;i<elements.size();i++){
            String part=elements.get(i);if(part==null||part.isEmpty())return null;
            int start=line.indexOf(part,cursor);if(start<0||!onlyWhitespace(line,cursor,start))return null;
            starts[i]=start;cursor=start+part.length();
        }
        return onlyWhitespace(line,cursor,line.length())?starts:null;
    }
    private static boolean onlyWhitespace(String text,int from,int to){for(int i=from;i<to;){int cp=text.codePointAt(i);if(!Character.isWhitespace(cp)&&!Character.isSpaceChar(cp))return false;i+=Character.charCount(cp);}return true;}
    /** 원문의 요소 경계에 맞는 단어/문구만 반환합니다. 공백도 원문 그대로 비교합니다. */
    public static java.util.List<int[]> elementSpans(String line,java.util.List<String> elements,String wanted){
        java.util.ArrayList<int[]> spans=new java.util.ArrayList<>();int[] starts=elementStarts(line,elements);
        if(starts==null||wanted==null||wanted.isEmpty())return spans;
        int j=0;for(int i=0;i<starts.length;i++){
            int end=starts[i]+wanted.length();j=Math.max(i,j);
            while(j<starts.length&&starts[j]+elements.get(j).length()<end)j++;
            if(j<starts.length&&starts[j]+elements.get(j).length()==end&&line.startsWith(wanted,starts[i])&&completeElement(line,starts[i],end))spans.add(new int[]{i,j});
        }
        return spans;
    }
    private static boolean wordPart(int cp){int type=Character.getType(cp);return Character.isLetterOrDigit(cp)||type==Character.NON_SPACING_MARK||type==Character.COMBINING_SPACING_MARK||type==Character.ENCLOSING_MARK||type==Character.CONNECTOR_PUNCTUATION||type==Character.FORMAT;}
    /** 독립 단어만 허용합니다. AdobePro/Adobe15/밑줄/결합문자 안의 일부는 제외합니다. */
    public static boolean completeElement(String line,int from,int to){
        if(line==null||from<0||to<=from||to>line.length())return false;
        if(from>0&&wordPart(line.codePointAt(from))&&wordPart(line.codePointBefore(from)))return false;
        return to>=line.length()||!wordPart(line.codePointBefore(to))||!wordPart(line.codePointAt(to));
    }
    /** 한 캡처의 원문 정규화와 UTF-16 대응표를 검색어 수와 무관하게 한 번 만듭니다. */
    public static final class SearchSource {
        final String value;final int[] starts,ends;
        private SearchSource(String raw){
            raw=raw==null?"":raw;StringBuilder decomposed=new StringBuilder();java.util.ArrayList<Integer> originalStart=new java.util.ArrayList<>(),originalEnd=new java.util.ArrayList<>();
            // 호환 자모도 먼저 분해한 뒤 경계를 나눠 ㄱ+ㅏ가 하나의 가로 결합되게 합니다.
            for(int at=0;at<raw.length();){int end=at+Character.charCount(raw.codePointAt(at));String part=Normalizer.normalize(raw.substring(at,end),Normalizer.Form.NFKD);decomposed.append(part);for(int i=0;i<part.length();i++){originalStart.add(at);originalEnd.add(end);}at=end;}
            String expanded=decomposed.toString();java.text.BreakIterator boundaries=java.text.BreakIterator.getCharacterInstance(Locale.ROOT);boundaries.setText(expanded);
            StringBuilder normalized=new StringBuilder();java.util.ArrayList<Integer> begin=new java.util.ArrayList<>(),finish=new java.util.ArrayList<>();
            int from=boundaries.first();for(int to=boundaries.next();to!=java.text.BreakIterator.DONE;from=to,to=boundaries.next()){
                String cluster=searchText(expanded.substring(from,to));normalized.append(cluster);int left=Integer.MAX_VALUE,right=0;for(int i=from;i<to;i++){left=Math.min(left,originalStart.get(i));right=Math.max(right,originalEnd.get(i));}for(int i=0;i<cluster.length();i++){begin.add(left);finish.add(right);}
            }
            value=normalized.toString();starts=new int[begin.size()];ends=new int[finish.size()];for(int i=0;i<starts.length;i++){starts[i]=begin.get(i);ends[i]=finish.get(i);}
        }
    }

    public static SearchSource searchSource(String actual){return new SearchSource(actual);}
    public static final class Prepared {
        private final String wanted,mode;
        private final boolean spaces,ignoreCase,valid;
        private final Pattern expression;
        private Prepared(String raw,String mode,boolean spaces,boolean ignoreCase){
            this.mode=mode;this.spaces=spaces;this.ignoreCase=ignoreCase;
            boolean supplied=raw!=null&&!raw.trim().isEmpty();
            expression=supplied&&"REGEX".equals(mode)?Pattern.compile(raw,ignoreCase?Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE:0):null;
            wanted=supplied&&! "REGEX".equals(mode)?("LITERAL".equals(mode)?raw:"SEARCH".equals(mode)?searchText(raw):normalize(raw,spaces,ignoreCase)):"";
            valid=supplied&&("REGEX".equals(mode)||!wanted.isEmpty());
        }
        /** 정규화한 검색 위치를 원문 UTF-16 구간으로 되돌린다. 이모지/결합 문자를 중간에서 자르지 않는다. */
        public java.util.List<int[]> spans(String actual){
            if("SEARCH".equals(mode))return spans(searchSource(actual));
            java.util.ArrayList<int[]> result=new java.util.ArrayList<>();if(!valid||actual==null||actual.isEmpty())return result;
            java.text.BreakIterator boundaries=java.text.BreakIterator.getCharacterInstance(Locale.ROOT);boundaries.setText(actual);
            StringBuilder displayed=new StringBuilder();java.util.ArrayList<Integer> starts=new java.util.ArrayList<>(),ends=new java.util.ArrayList<>();
            int from=boundaries.first();for(int to=boundaries.next();to!=java.text.BreakIterator.DONE;from=to,to=boundaries.next()){
                String cluster="SEARCH".equals(mode)?searchText(actual.substring(from,to)):normalize(actual.substring(from,to),spaces,ignoreCase);displayed.append(cluster);for(int i=0;i<cluster.length();i++){starts.add(from);ends.add(to);}
            }
            String value=displayed.toString();for(int at=value.indexOf(wanted);at>=0;at=value.indexOf(wanted,at+wanted.length()))result.add(new int[]{starts.get(at),ends.get(at+wanted.length()-1)});
            return result;
        }
        public java.util.List<int[]> spans(SearchSource source){
            java.util.ArrayList<int[]> result=new java.util.ArrayList<>();if(!valid||source==null||!"SEARCH".equals(mode))return result;
            for(int at=source.value.indexOf(wanted);at>=0;at=source.value.indexOf(wanted,at+wanted.length()))result.add(new int[]{source.starts[at],source.ends[at+wanted.length()-1]});return result;
        }
        public boolean matches(String actual){
            if(!valid)return false;
            if("LITERAL".equals(mode))return wanted.equals(actual);
            String displayed="SEARCH".equals(mode)?searchText(actual):normalize(actual,spaces,ignoreCase);
            if(expression!=null)return expression.matcher(displayed).find();
            return "EXACT".equals(mode)?displayed.equals(wanted):displayed.contains(wanted);
        }
    }
}
