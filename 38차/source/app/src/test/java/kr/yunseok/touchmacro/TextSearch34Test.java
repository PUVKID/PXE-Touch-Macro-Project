package kr.yunseok.touchmacro;
import org.junit.Test;import java.util.*;import static org.junit.Assert.*;
public class TextSearch34Test {
 void span(String actual,String word,int from,int to){List<int[]> result=TextRules.prepareSearch(word).spans(TextRules.searchSource(actual));assertEquals(actual+" / "+word,1,result.size());assertArrayEquals(new int[]{from,to},result.get(0));}
 @Test public void compatibilityJamoComposeAcrossOriginalClusters(){span("ㄱㅏ","가",0,2);span("ㄱㅏ","ㄱㅏ",0,2);}
 @Test public void modernHangulAndAccentsKeepOriginalRange(){span("가","가",0,2);span("a\u0301\u0323","ạ́",0,3);}
 @Test public void ligaturesAndFullWidthPreserveSourceCoordinates(){span("xﬃy","ffi",1,2);span("ＡＢＣ","abc",0,3);}
 @Test public void emojiIsNotSplitInsideSurrogates(){span("배 🍐","🍐",2,4);span("👩‍💻","👩‍💻",0,5);}
 @Test public void englishNeverTransliteratesKorean(){assertTrue(TextRules.prepareSearch("Adobe").spans(TextRules.searchSource("어도비")).isEmpty());}
 @Test public void unicodeCaseUsesSameKey(){span("Σςσ","σσσ",0,3);span("Iı","ii",0,2);}
 @Test public void sharedSourceDoesNotRetainPreviousQuery(){TextRules.SearchSource source=TextRules.searchSource("교육용 번들 Adobe 12345");for(int i=0;i<100;i++){assertEquals(1,TextRules.prepareSearch(i%2==0?"교육용번들":"12345").spans(source).size());assertTrue(TextRules.prepareSearch("없음").spans(source).isEmpty());}}
 @Test public void emptyAndInvisibleOnlyWordsNeverMatch(){TextRules.SearchSource s=TextRules.searchSource("Adobe");assertTrue(TextRules.prepareSearch(" ").spans(s).isEmpty());assertTrue(TextRules.prepareSearch("\u200B").spans(s).isEmpty());}
}
