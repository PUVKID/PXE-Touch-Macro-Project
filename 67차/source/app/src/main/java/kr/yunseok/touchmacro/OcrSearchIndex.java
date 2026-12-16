package kr.yunseok.touchmacro;
import android.graphics.Rect;import com.google.mlkit.vision.text.Text;import java.util.*;
/** OCR 결과 한 장의 원문·기호 좌표를 공유합니다. 다음 캡처에는 재사용하지 않습니다. */
final class OcrSearchIndex {
 private final ArrayList<Row> rows=new ArrayList<>();
 private final ArrayList<BlockLine> lines=new ArrayList<>();
 private final Map<String,ArrayList<Rect>> cache=new HashMap<>();
 private final OcrInput input;
 private ArrayList<Row> joined;

 OcrSearchIndex(Text text){this(text,null);}
 OcrSearchIndex(Text text,OcrInput input){
  this.input=input;
  int blockNumber=0;
  for(Text.TextBlock block:text.getTextBlocks()){
   ArrayList<Text.Element> all=new ArrayList<>();
   for(Text.Line line:block.getLines()){
    rows.add(new Row(line.getText(),line.getElements()));
    all.addAll(line.getElements());
    if(input!=null&&line.getBoundingBox()!=null)lines.add(new BlockLine(line,blockNumber));
   }
   rows.add(new Row(block.getText(),all));
   blockNumber++;
  }
 }
 ArrayList<MacroService.Hit> find(String wanted){
  String key=TextRules.searchKey(wanted);
  ArrayList<Rect> found=cache.get(key);
  if(found==null){
   found=new ArrayList<>();
   TextRules.Prepared rule=TextRules.prepareSearch(wanted);
   for(Row row:rows)row.find(rule,found);
   if(input!=null&&key.length()>=10){
    if(joined==null)joined=adjacentRows();
    for(Row row:joined)row.find(rule,found);
   }
   cache.put(key,found);
  }
  ArrayList<MacroService.Hit> result=new ArrayList<>();
  for(Rect box:found)result.add(new MacroService.Hit(new Rect(box),wanted));
  return result;
 }
 private record BlockLine(Text.Line line,int block){}
 private ArrayList<Row> adjacentRows(){
  ArrayList<Row> result=new ArrayList<>();
  lines.sort(Comparator.comparingInt(line->line.line.getBoundingBox().top));
  for(int i=0;i<lines.size();i++){
   BlockLine first=lines.get(i);
   Rect above=first.line.getBoundingBox();
   for(int j=i+1;j<lines.size();j++){
    BlockLine second=lines.get(j);
    Rect below=second.line.getBoundingBox();
    int gap=below.top-above.bottom;
    if(gap>2*above.height())break;
    int height=Math.max(above.height(),below.height());
    int overlap=Math.min(above.right,below.right)-Math.max(above.left,below.left);
    if(first.block==second.block||gap<-height/5||gap>height*5/4
      ||Math.min(above.height(),below.height())*2<height
      ||Math.abs(above.left-below.left)>height||overlap*2<Math.min(above.width(),below.width())
      ||!input.joinsInsideCompactArea(above,below))continue;
    ArrayList<Text.Element> elements=new ArrayList<>(first.line.getElements());
    elements.addAll(second.line.getElements());
    result.add(new Row(first.line.getText()+"\n"+second.line.getText(),elements));
   }
  }
  return result;
 }
 static void add(ArrayList<Rect> output,Rect box){if(box==null||box.isEmpty())return;for(Rect old:output)if(old.equals(box))return;output.add(new Rect(box));}
 private static final class Piece {final int from,to;final Rect box;Piece(int from,int to,Rect box){this.from=from;this.to=to;this.box=box==null?null:new Rect(box);}}
 private static final class Element {
  final String text;final TextRules.SearchSource source;final Rect box;final ArrayList<Piece> symbols=new ArrayList<>();final int from,to;boolean mapped;
  Element(Text.Element element,int start){text=element.getText();source=TextRules.searchSource(text);box=element.getBoundingBox()==null?null:new Rect(element.getBoundingBox());from=start;to=start+text.length();int offset=0;mapped=!element.getSymbols().isEmpty();for(Text.Symbol symbol:element.getSymbols()){String value=symbol.getText();if(value.isEmpty()||!text.startsWith(value,offset)){mapped=false;break;}symbols.add(new Piece(start+offset,start+offset+value.length(),symbol.getBoundingBox()));offset+=value.length();}if(offset!=text.length())mapped=false;}
  Rect matching(int left,int right){if(!mapped)return box;Rect result=null;for(Piece p:symbols)if(p.from<right&&p.to>left){if(p.box==null||p.box.isEmpty())return box;if(result==null)result=new Rect(p.box);else result.union(p.box);}return result;}
 }
 private static final class Row {
  final TextRules.SearchSource source;final ArrayList<Element> elements=new ArrayList<>();final boolean mapped;
  Row(String text,List<Text.Element> input){source=TextRules.searchSource(text);ArrayList<String> parts=new ArrayList<>();for(Text.Element element:input)parts.add(element.getText());int[] starts=TextRules.elementStarts(text,parts);mapped=starts!=null;for(int i=0;i<input.size();i++)elements.add(new Element(input.get(i),mapped?starts[i]:0));}
  void find(TextRules.Prepared rule,ArrayList<Rect> output){List<int[]> matches=rule.spans(source);if(matches.isEmpty())return;if(!mapped){for(Element element:elements)if(!rule.spans(element.source).isEmpty())add(output,element.box);return;}for(int[] match:matches){Rect box=null;for(Element element:elements){if(element.from>=match[1]||element.to<=match[0])continue;Rect piece=element.matching(match[0],match[1]);if(piece!=null&&!piece.isEmpty()){if(box==null)box=new Rect(piece);else box.union(piece);}}add(output,box);}}
 }
}
