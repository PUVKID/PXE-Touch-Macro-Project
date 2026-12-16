package kr.yunseok.touchmacro;
import org.junit.Test;import static org.junit.Assert.*;import java.util.*;
public class SearchSpans32Test {
 @Test public void findsWantedTextInsideLongerPhraseWithoutTranslation(){assertTrue(TextRules.prepareSearch("Adobe").matches("AdobePro 구매"));assertTrue(TextRules.prepareSearch("Adobe").matches("adobe creative"));assertFalse(TextRules.prepareSearch("Adobe").matches("어도비"));}
 @Test public void layoutSpacesAndLineBreaksDoNotBlockKorean(){TextRules.Prepared p=TextRules.prepareSearch("교육용번들");assertTrue(p.matches("상품 교육용\n번들 15개"));assertArrayEquals(new int[]{3,9},p.spans("상품 교육용\n번들 15개").get(0));}
 @Test public void substringSpansExcludeSurroundingLabelAndSeparateOccurrences(){List<int[]> a=TextRules.prepareSearch("Adobe").spans("[AdobePro] · Adobe 15");assertEquals(2,a.size());assertArrayEquals(new int[]{1,6},a.get(0));assertArrayEquals(new int[]{13,18},a.get(1));}
 @Test public void glyphClustersAndCompatibilityFormsMapToOriginalOffsets(){assertArrayEquals(new int[]{1,3},TextRules.prepareSearch("😍").spans("A😍B").get(0));assertArrayEquals(new int[]{0,2},TextRules.prepareSearch("é").spans("e\u0301").get(0));assertArrayEquals(new int[]{0,5},TextRules.prepareSearch("adobe").spans("Ａｄｏｂｅ").get(0));}
 @Test public void emptyAndSimilarButDifferentTextAreRejected(){assertFalse(TextRules.prepareSearch("").matches("모두"));assertTrue(TextRules.prepareSearch("[확인]").matches("항목[확인]"));assertFalse(TextRules.prepareSearch("123").matches("12B"));assertFalse(TextRules.prepareSearch("교육용번들").matches("교육용번림"));}
 @Test public void contextualCaseDoesNotDisagreeBetweenMatchingAndCoordinates(){for(String wanted:new String[]{"ΟΣ","ος","οσ"})for(String actual:new String[]{"ΟΣ","ος","οσ"}){TextRules.Prepared p=TextRules.prepareSearch(wanted);assertTrue(p.matches(actual));assertArrayEquals(new int[]{0,2},p.spans(actual).get(0));}}
}
