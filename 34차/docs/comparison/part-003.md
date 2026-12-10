# 33차 → 34차 · 3

```diff
ViewLayout(view,params);}return true;
+            case MotionEvent.ACTION_MOVE:float dx=event.getRawX()-x,dy=event.getRawY()-y;if(Math.hypot(dx,dy)>ViewConfiguration.get(owner).getScaledTouchSlop())moved=true;if(moved){owner.controller().overlayChanged();params.x=left+Math.round(dx);params.y=top+Math.round(dy);clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}return true;
             case MotionEvent.ACTION_UP:if(moved)savePosition();else target.performClick();return true;
             case MotionEvent.ACTION_CANCEL:return true;
             default:return false;
@@ -65,10 +66,19 @@
     private void refreshTargets(){if(shortcuts==null)return;android.content.SharedPreferences p=Ui.prefs(owner);shortcutState=p.getString("target_words","[]");watchState=p.getString("watch_config","");wordState=p.getString("word","");activeState=owner.activeTargetWord();Ui.textIfChanged(target,"글자 변경 · "+TargetWords.current(owner));TargetWords.fillShortcuts(shortcuts.getContext(),shortcuts,this::refreshTargets);if(view!=null&&params!=null)view.post(()->{if(view!=null){clamp();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);savePosition();}});}
     private void refreshState(){if(view==null)return;Ui.textIfChanged(counter,owner.compactCounter());String description="매크로 반복 "+owner.compactCounter()+" · 끌어서 이동";if(!android.text.TextUtils.equals(counter.getContentDescription(),description))counter.setContentDescription(description);counter.setTextColor(owner.paused?Ui.muted(owner):Ui.ink(owner));android.content.SharedPreferences p=Ui.prefs(owner);if(!shortcutState.equals(p.getString("target_words","[]"))||!watchState.equals(p.getString("watch_config",""))||!wordState.equals(p.getString("word",""))||!activeState.equals(owner.activeTargetWord()))refreshTargets();}
     public void update(String line,String timing,boolean visible){
-        if(view!=null&&darkTheme!=Ui.dark(owner))close();if(view==null)build(visible);if(view==null)return;fitScreen();refreshState();Ui.textIfChanged(progress,line);Ui.textIfChanged(times,timing);float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha)view.setAlpha(alpha);visible(visible);
+        if(view!=null&&darkTheme!=Ui.dark(owner))close();if(view==null)build(visible);if(view==null)return;fitScreen();refreshState();Ui.textIfChanged(progress,line);Ui.textIfChanged(times,timing);float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}visible(visible);
     }
     void gesturePassThrough(boolean enabled){gesturePassThrough=enabled;}
     View gestureView(){return view;}
-    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target)view.setVisibility(target);view.setAlpha(visible&&gesturePassThrough?0f:Ui.prefs(owner).getInt("hud_opacity",95)/100f);}}
-    public void close(){if(view!=null){try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
+    public void visible(boolean visible){if(view!=null){int flags=visible&&!gesturePassThrough?params.flags&~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE:params.flags|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;if(params.flags!=flags){params.flags=flags;if(view.isAttachedToWindow())wm.updateViewLayout(view,params);}int target=visible?View.VISIBLE:View.GONE;if(view.getVisibility()!=target){owner.controller().overlayChanged();view.setVisibility(target);}float alpha=Ui.prefs(owner).getInt("hud_opacity",95)/100f;if(view.getAlpha()!=alpha){owner.controller().overlayChanged();view.setAlpha(alpha);}}}
+    /** 자리를 비울 수 있을 때만 한 번 옮기며, 사용자가 저장한 끌기 위치는 바꾸지 않습니다. */
+    boolean avoid(Rect[] avoid){
+        if(view==null||params==null||view.getVisibility()!=View.VISIBLE||view.getWidth()==0||view.getHeight()==0)return false;
+        int padding=dp(10),w=view.getWidth(),h=view.getHeight();Rect current=new Rect(params.x-padding,params.y-padding,params.x+w+padding,params.y+h+padding);boolean overlap=false;for(Rect r:avoid)overlap|=Rect.intersects(current,r);if(!overlap)return false;
+        int[] size=owner.size();java.util.TreeSet<Integer> xs=new java.util.TreeSet<>(),ys=new java.util.TreeSet<>();xs.add(padding);xs.add(size[0]-w-padding);ys.add(dp(20)+padding);ys.add(size[1]-h-dp(20)-padding);
+        for(Rect r:avoid){xs.add(r.left-w-padding);xs.add(r.right+padding);ys.add(r.top-h-padding);ys.add(r.bottom+padding);}int bestX=params.x,bestY=params.y;long best=Long.MAX_VALUE;
+        for(int x:xs)for(int y:ys){Rect candidate=new Rect(x-padding,y-padding,x+w+padding,y+h+padding);if(candidate.left<0||candidate.top<dp(20)||candidate.right>size[0]||candidate.bottom>size[1]-dp(20))continue;boolean free=true;for(Rect r:avoid)if(Rect.intersects(candidate,r)){free=false;break;}if(!free)continue;long distance=(long)(x-params.x)*(x-params.x)+(long)(y-params.y)*(y-params.y);if(distance<best){best=distance;bestX=x;bestY=y;}}
+        if(best==Long.MAX_VALUE)return false;params.x=bestX;params.y=bestY;owner.controller().overlayChanged();if(view.isAttachedToWindow())wm.updateViewLayout(view,params);return true;
+    }
+    public void close(){if(view!=null){owner.controller().overlayChanged();try{wm.removeViewImmediate(view);}catch(IllegalArgumentException ignored){}view=null;}}
 }
--- 33차/source/app/src/main/java/kr/yunseok/touchmacro/TextRules.java
+++ 34차/source/app/src/main/java/kr/yunseok/touchmacro/TextRules.java
@@ -59,6 +59,23 @@
         if(from>0&&wordPart(line.codePointAt(from))&&wordPart(line.codePointBefore(from)))return false;
         return to>=line.length()||!wordPart(line.codePointBefore(to))||!wordPart(line.codePointAt(to));
     }
+    /** 한 캡처의 원문 정규화와 UTF-16 대응표를 검색어 수와 무관하게 한 번 만듭니다. */
+    public static final class SearchSource {
+        final String value;final int[] starts,ends;
+        private SearchSource(String raw){
+            raw=raw==null?"":raw;StringBuilder decomposed=new StringBuilder();java.util.ArrayList<Integer> originalStart=new java.util.ArrayList<>(),originalEnd=new java.util.ArrayList<>();
+            // 호환 자모도 먼저 분해한 뒤 경계를 나눠 ㄱ+ㅏ가 하나의 가로 결합되게 합니다.
+            for(int at=0;at<raw.length();){int end=at+Character.charCount(raw.codePointAt(at));String part=Normalizer.normalize(raw.substring(at,end),Normalizer.Form.NFKD);decomposed.append(part);for(int i=0;i<part.length();i++){originalStart.add(at);originalEnd.add(end);}at=end;}
+            String expanded=decomposed.toString();java.text.BreakIterator boundaries=java.text.BreakIterator.getCharacterInstance(Locale.ROOT);boundaries.setText(expanded);
+            StringBuilder normalized=new StringBuilder();java.util.ArrayList<Integer> begin=new java.util.ArrayList<>(),finish=new java.util.ArrayList<>();
+            int from=boundaries.first();for(int to=boundaries.next();to!=java.text.BreakIterator.DONE;from=to,to=boundaries.next()){
+                String cluster=searchText(expanded.substring(from,to));normalized.append(cluster);int left=Integer.MAX_VALUE,right=0;for(int i=from;i<to;i++){left=Math.min(left,originalStart.get(i));right=Math.max(right,originalEnd.get(i));}for(int i=0;i<cluster.length();i++){begin.add(left);finish.add(right);}
+            }
+            value=normalized.toString();starts=new int[begin.size()];ends=new int[finish.size()];for(int i=0;i<starts.length;i++){starts[i]=begin.get(i);ends[i]=finish.get(i);}
+        }
+    }
+
+    public static SearchSource searchSource(String actual){return new SearchSource(actual);}
     public static final class Prepared {
         private final String wanted,mode;
         private final boolean spaces,ignoreCase,valid;
@@ -72,6 +89,7 @@
         }
         /** 정규화한 검색 위치를 원문 UTF-16 구간으로 되돌린다. 이모지/결합 문자를 중간에서 자르지 않는다. */
         public java.util.List<int[]> spans(String actual){
+            if("SEARCH".equals(mode))return spans(searchSource(actual));
             java.util.ArrayList<int[]> result=new java.util.ArrayList<>();if(!valid||actual==null||actual.isEmpty())return result;
             java.text.BreakIterator boundaries=java.text.BreakIterator.getCharacterInstance(Locale.ROOT);boundaries.setText(actual);
             StringBuilder displayed=new StringBuilder();java.util.ArrayList<Integer> starts=new java.util.ArrayList<>(),ends=new java.util.ArrayList<>();
@@ -80,6 +98,10 @@
             }
             String value=displayed.toString();for(int at=value.indexOf(wanted);at>=0;at=value.indexOf(wanted,at+wanted.length()))result.add(new int[]{starts.get(at),ends.get(at+wanted.length()-1)});
             return result;
+        }
+        public java.util.List<int[]> spans(SearchSource source){
+            java.util.ArrayList<int[]> result=new java.util.ArrayList<>();if(!valid||source==null||!"SEARCH".equals(mode))return result;
+            for(int at=source.value.indexOf(wanted);at>=0;at=source.value.indexOf(wanted,at+wanted.length()))result.add(new int[]{source.starts[at],source.ends[at+wanted.length()-1]});return result;
         }
         public boolean matches(String actual){
             if(!valid)return false;
--- 33차/source/app/src/main/res/xml/accessibility.xml
+++ 34차/source/app/src/main/res/xml/accessibility.xml
@@ -1,2 +1,2 @@
-<?xml version="1.0" encoding="utf-8"?>
-<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android" android:description="@string/service_description" android:accessibilityEventTypes="typeWindowStateChanged|typeWindowContentChanged|typeWindowsChanged" android:accessibilityFeedbackType="feedbackGeneric" android:notificationTimeout="100" android:canRetrieveWindowContent="true" android:canPerformGestures="true" android:canTakeScreenshot="true" android:accessibilityFlags="flagRetrieveInteractiveWindows|flagReportViewIds" android:settingsActivity="kr.yunseok.touchmacro.MainActivity"/>
+<?xml version="1.0" encoding="utf-8"?>
+<accessibility-service xmlns:android="http://schemas.android.com/apk/res/android" android:description="@string/service_description" android:accessibilityEventTypes="typeWindowStateChanged|typeWindowContentChanged|typeWindowsChanged" android:accessibilityFeedbackType="feedbackGeneric" android:notificationTimeout="30" android:canRetrieveWindowContent="true" android:canPerformGestures="true" android:canTakeScreenshot="true" android:accessibilityFlags="flagRetrieveInteractiveWindows|flagReportViewIds" android:settingsActivity="kr.yunseok.touchmacro.MainActivity"/>
--- /dev/null
+++ 34차/source/app/src/test/java/kr/yunseok/touchmacro/TextSearch34Test.java
@@ -0,0 +1,13 @@
+package kr.yunseok.touchmacro;
+import org.junit.Test;import java.util.*;import static org.junit.Assert.*;
+public class TextSearch34Test {
+ void span(String actual,String word,int from,int to){List<int[]> result=TextRules.prepareSearch(word).spans(TextRules.searchSource(actual));assertEquals(actual+" / "+word,1,result.size());assertArrayEquals(new int[]{from,to},result.get(0));}
+ @Test public void compatibilityJamoComposeAcrossOriginalClusters(){span("ㄱㅏ","가",0,2);span("ㄱㅏ","ㄱㅏ",0,2);}
+ @Test public void modernHangulAndAccentsKeepOriginalRange(){span("가","가",0,2);span("a\u0301\u0323","ạ́",0,3);}
+ @Test public void ligaturesAndFullWidthPreserveSourceCoordinates(){span("xﬃy","ffi",1,2);span("ＡＢＣ","abc",0,3);}
+ @Test public void emojiIsNotSplitInsideSurrogates(){span("배 🍐","🍐",2,4);span("👩‍💻","👩‍💻",0,5);}
+ @Test public void englishNeverTransliteratesKorean(){assertTrue(TextRules.prepareSearch("Adobe").spans(TextRules.searchSource("어도비")).isEmpty());}
+ @Test public void unicodeCaseUsesSameKey(){span("Σςσ","σσσ",0,3);span("Iı","ii",0,2);}
+ @Test public void sharedSourceDoesNotRetainPreviousQuery(){TextRules.SearchSource source=TextRules.searchSource("교육용 번들 Adobe 12345");for(int i=0;i<100;i++){assertEquals(1,TextRules.prepareSearch(i%2==0?"교육용번들":"12345").spans(source).size());assertTrue(TextRules.prepareSearch("없음").spans(source).isEmpty());}}
+ @Test public void emptyAndInvisibleOnlyWordsNeverMatch(){TextRules.SearchSource s=TextRules.searchSource("Adobe");assertTrue(TextRules.prepareSearch(" ").spans(s).isEmpty());assertTrue(TextRules.prepareSearch("\u200B").spans(s).isEmpty());}
+}
--- 33차/source/tools/project_paths.py
+++ 34차/source/tools/project_paths.py
@@ -1,17 +1,17 @@
-"""33차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
+"""34차의 실제 기준 소스·빌드 사본·도구 경로를 한곳에 둡니다."""
 from pathlib import Path
 import os
 
 _source = Path(__file__).resolve().parents[1]
-if _source.parent.name == '33차':
+if _source.parent.name == '34차':
     PROJECT = _source.parent.parent
-elif (_source.parent.name == 'build33' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
+elif (_source.parent.name == 'build34' or _source == Path(os.environ.get('PXE_BUILD_DIR','__unset__')).resolve()) and _source.parents[1].name == 'work':
     PROJECT = _source.parents[2]
 else:
-    raise RuntimeError('33차 기준 소스 또는 실제 build33 폴더에서 실행하세요.')
-CANONICAL = PROJECT / '33차/source'
-BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build33/source')))
-DELIVERY = PROJECT / '33차'
+    raise RuntimeError('34차 기준 소스 또는 실제 build34 폴더에서 실행하세요.')
+CANONICAL = PROJECT / '34차/source'
+BUILD = Path(os.environ.get('PXE_BUILD_DIR', str(PROJECT / 'work/build34/source')))
+DELIVERY = PROJECT / '34차'
 def runtime(relative, variable):
     explicit = os.environ.get(variable)
     if explicit:

```
