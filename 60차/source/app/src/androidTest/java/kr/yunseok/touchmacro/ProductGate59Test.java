package kr.yunseok.touchmacro;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class ProductGate59Test {
    @Test public void productKeysIgnoreKnownTrackingAndKeepDistinctItems() throws Exception {
        String link=ProductLinks.key("https://EXAMPLE.org/product/17?utm_source=share&item=34");
        assertNotNull(link);
        assertEquals(link,ProductLinks.key("제품 링크 https://example.org/product/17?item=34&fbclid=sample"));
        assertNotEquals(link,ProductLinks.key("https://example.org/product/18?item=34"));
        assertNotEquals(link,ProductLinks.key("https://example.org/product/17?item=35"));
        assertNull(ProductLinks.key("https://foo.example/p/1 https://foo.example/p/2"));
        assertNull(ProductLinks.key("https://foo.example"));
        var loaded=ProductLinks.class.getDeclaredField("NATIVE");
        loaded.setAccessible(true);
        assertTrue(loaded.getBoolean(null));
        assertFalse(ProductLinks.fresh(290,300,305));
        assertTrue(ProductLinks.fresh(302,300,305));
        assertFalse(ProductLinks.fresh(302,300,8000));
        assertEquals(2,ProductLinks.nextOccurrence(1));
        assertEquals(101,ProductLinks.nextOccurrence(101));
    }

    @Test public void repeatedLabelUsesCopiedLinkAndKeepsCompletedItemsAcrossRestart() throws Exception {
        GuidedFlowTest h=new GuidedFlowTest();
        h.boot();
        h.fixture();
        var actions=new AtomicInteger();
        var openings=new AtomicInteger();
        var scrolledShares=new AtomicInteger();
        String marker=Long.toString(System.currentTimeMillis());
        String first="https://fixture.example/product/"+marker+"-1";
        String second="https://fixture.example/product/"+marker+"-2";
        WatchConfig watch=new WatchConfig();
        watch.productLinks=true;
        watch.preventDuplicate=true;
        watch.targetPackage=h.a.getPackageName();
        watch.rule.text="같은 검색어";
        watch.rule.source="ACCESS";
        watch.rule.immediate=true;
        watch.repetitions=1;
        watch.startMs=0;watch.entryMs=300;watch.returnMs=300;
        watch.waitForRefresh=false;watch.intervalSeconds=300;
        Macro macro=new Macro();
        macro.name="상품 링크 검사 "+marker;
        Step tap=new Step("TEXT_TAP");
        tap.text="실행 확인";tap.source="ACCESS";tap.immediate=true;tap.after=0;tap.timeout=3000;
        macro.steps.add(tap);watch.macroName=macro.name;
        try{
            h.main(()->{
                Store.put(h.a,macro);
                h.entry.setText("같은 검색어");
                h.entry.setOnClickListener(v->detail(h,first,actions,openings,scrolledShares,false));
                Button another=new Button(h.a);
                another.setText("같은 검색어");
                ((LinearLayout)h.entry.getParent()).addView(another,
                        new LinearLayout.LayoutParams(-1,Ui.dp(h.a,70)));
                another.setOnClickListener(v->detail(h,second,actions,openings,scrolledShares,true));
                h.svc.startWatch(watch);
                h.svc.controller().setVisible(true);
            });
            h.waitFor(()->h.svc.watchCompleted==2,45000,"Two same-label items with distinct links");
            assertEquals(2,actions.get());
            assertEquals(1,scrolledShares.get());
            try(ProductLinks ledger=new ProductLinks(h.a)){
                assertTrue(ledger.completed(h.a.getPackageName(),ProductLinks.key(first)));
                assertTrue(ledger.completed(h.a.getPackageName(),ProductLinks.key(second)));
            }
            h.waitFor(()->h.svc.logText().contains("이미 완료한 상품"),8000,"Existing link returns without executing");
            h.main(h.svc::stop);
            h.main(()->{if(h.detail!=null)h.detail.dismiss();});
            int before=openings.get();
            long skipped=java.util.Arrays.stream(h.svc.logText().split("\\R")).filter(line->line.endsWith("이미 완료한 상품 · 목록 복귀")).count();
            h.main(()->h.svc.startWatch(watch));
            h.waitFor(()->openings.get()>=before+2&&java.util.Arrays.stream(h.svc.logText().split("\\R"))
                    .filter(line->line.endsWith("이미 완료한 상품 · 목록 복귀")).count()>=skipped+2,
                45000,"Both prior links are checked without rerunning");
            assertEquals(2,actions.get());
            assertEquals(0,h.svc.watchCompleted);
            h.screenshot("59_product_fixture.png");
        }finally{h.end();}
    }

    private static void detail(GuidedFlowTest h,String url,AtomicInteger actions,AtomicInteger openings,
                               AtomicInteger scrolledShares,boolean belowFold){
        openings.incrementAndGet();
        LinearLayout body=new LinearLayout(h.a);
        body.setOrientation(LinearLayout.VERTICAL);
        Button share=new Button(h.a);share.setText("공유");
        Button use=new Button(h.a);use.setText("실행 확인");
        use.setOnClickListener(v->actions.incrementAndGet());
        android.widget.ScrollView scroll=new android.widget.ScrollView(h.a);
        if(belowFold)scroll.addView(body);
        if(belowFold){
            body.addView(use);
            body.addView(new android.view.View(h.a),new LinearLayout.LayoutParams(-1,h.svc.size()[1]));
            body.addView(share);
        }else{body.addView(share);body.addView(use);}
        share.setOnClickListener(v->{
            if(belowFold&&scroll.getScrollY()>0)scrolledShares.incrementAndGet();
            AlertDialog popup=new AlertDialog.Builder(h.a).setTitle("상품 공유")
                .setItems(new String[]{"링크 복사"},(dialog,index)->
                    h.a.getSystemService(ClipboardManager.class)
                        .setPrimaryClip(ClipData.newPlainText("fixture product",url))).create();
            popup.show();
        });
        h.detail=new AlertDialog.Builder(h.a).setTitle("상품 상세").setView(belowFold?scroll:body).create();
        h.detail.show();
        if(belowFold)h.detail.getWindow().setLayout(-1,Math.round(h.svc.size()[1]*.88f));
    }
}
