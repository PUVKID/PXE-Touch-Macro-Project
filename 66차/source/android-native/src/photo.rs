//! Matches a registered thumbnail against the visible product grid.
#[derive(Clone,Copy)]
pub(super) struct Image<'a>{
    pub pixels:&'a [u32],
    pub width:usize,
    pub height:usize,
    pub stride:usize,
}

#[derive(Clone,Copy)]
pub(super) struct Box {
    pub x:usize,
    pub y:usize,
    pub width:usize,
    pub height:usize,
}

const POINTS:usize=45;
const MAX_COARSE:u32=POINTS as u32*3*24;
const MAX_FINAL:u32=POINTS as u32*3*14;
const GRID:[usize;7]=[2,5,9,12,16,20,22];

fn sample_position(index:usize)->(usize,usize){
    // Avoid the upper-right corner where the wishlist icon can change.
    let (column,row)=if index<10{(index%5,index/5)}else{((index-10)%7,2+(index-10)/7)};
    (GRID[column],GRID[row])
}

fn reference_samples(image:Image,width:usize,height:usize)->[u32;POINTS]{
    let crop_width=image.width.min(image.height*width/height).max(1);
    let crop_height=image.height.min(image.width*height/width).max(1);
    let left=(image.width-crop_width)/2;
    let top=(image.height-crop_height)/2;
    std::array::from_fn(|i|{
        let (u,v)=sample_position(i);
        let x=left+crop_width*u/24;
        let y=top+crop_height*v/24;
        image.pixels[y*image.stride+x]
    })
}

fn distinct(samples:&[u32;POINTS])->bool{
    let mut low=[255;3];
    let mut high=[0;3];
    for &sample in samples{
        for (i,shift) in [0,8,16].into_iter().enumerate(){
            let component=(sample>>shift)&255;
            low[i]=low[i].min(component);
            high[i]=high[i].max(component);
        }
    }
    (0..3).filter(|&i|high[i]-low[i]>=36).count()>=2
}

#[derive(Clone,Copy)]
struct Probe {x:usize,y:usize,color:u32}

fn probes(image:Image,width:usize,height:usize)->[Probe;POINTS]{
    let expected=reference_samples(image,width,height);
    std::array::from_fn(|i|{
        let (u,v)=sample_position(i);
        Probe{x:width*u/24,y:height*v/24,color:expected[i]}
    })
}

fn score_patch(screen:Image,x:usize,y:usize,probes:&[Probe;POINTS],limit:u32)->u32{
    let mut error=0;
    let base=y*screen.stride+x;
    for probe in probes{
        let pixel=screen.pixels[base+probe.y*screen.stride+probe.x];
        error+=(pixel&255).abs_diff(probe.color&255)
            +((pixel>>8)&255).abs_diff((probe.color>>8)&255)
            +((pixel>>16)&255).abs_diff((probe.color>>16)&255);
        if error>limit{break;}
    }
    error
}

fn inside_area(candidate:Box,area:Box,page_width:usize)->bool{
    let area_center=area.x+area.width/2;
    let center_y=candidate.y+candidate.height/2;
    let title_y=candidate.y+candidate.height+page_width*25/1000;
    let tolerance=page_width*9/1000;
    let y_end=area.y+area.height;
    let center_x=candidate.x+candidate.width/2;
    let within_column=(candidate.x<=area_center&&area_center<candidate.x+candidate.width)
        ||(center_x>=area.x&&center_x<area.x+area.width);
    within_column&&((center_y>=area.y&&center_y<y_end)
        ||(title_y+tolerance>=area.y&&title_y<y_end+tolerance))
}

fn same_tile(a:Box,b:Box)->bool{
    (a.x+a.width/2).abs_diff(b.x+b.width/2)<a.width.min(b.width)/2
        &&(a.y+a.height/2).abs_diff(b.y+b.height/2)<a.height.min(b.height)/2
}

fn record_candidate(groups:&mut Vec<(Box,u32)>, bounds:Box, score:u32){
    if score>MAX_COARSE{return;}
    if let Some(existing)=groups.iter_mut().find(|entry|same_tile(entry.0,bounds)){
        if score<existing.1{*existing=(bounds,score);}
    }else if groups.len()<24{groups.push((bounds,score));}
}

fn compact_candidates(screen:Image,reference:Image,area:Box,step:usize,groups:&mut Vec<(Box,u32)>){
    if area.width>screen.width*45/100||area.height>screen.height*55/100{return;}
    let aspect=(reference.width*100/reference.height).clamp(47,180);
    let mut widths:Vec<_>=[4,6,8,10,12,15,18,21,23].into_iter()
        .map(|percent|screen.width*percent/100)
        .chain([area.width,area.width*4/5,area.height*aspect/100])
        .filter(|&w|w>=20&&w<=screen.width*24/100&&w<=area.width*3/2)
        .collect();
    widths.sort_unstable();
    widths.dedup();
    for w in widths{
        for ratio in [aspect,70,85,100]{
            let h=w*100/ratio;
            if h<16||h>screen.height||h>area.height*3/2{continue;}
            let samples=probes(reference,w,h);
            let step=step.min((w/20).max(2));
            let x_start=area.x.saturating_sub(w/2);
            let x_end=(area.x+area.width-w/2).min(screen.width-w);
            let y_start=area.y.saturating_sub(h/2);
            let y_end=(area.y+area.height-h/2).min(screen.height-h);
            for y in (y_start..=y_end).step_by(step){
                for x in (x_start..=x_end).step_by(step){
                    let bounds=Box{x,y,width:w,height:h};
                    if !inside_area(bounds,area,screen.width){continue;}
                    record_candidate(groups,bounds,score_patch(screen,x,y,&samples,MAX_COARSE));
                }
            }
        }
    }
}

pub(super) fn locate(screen:Image,reference:Image,area:Box,occurrence:usize)->Option<Box>{
    let width=screen.width;
    let height=screen.height;
    if width<180||height<180||height<width||reference.width<20||reference.height<20{return None;}
    if !distinct(&reference_samples(reference,reference.width,reference.height)){return None;}
    let step=(width/155).max(3);
    let mut groups:Vec<(Box,u32)>=Vec::new();
    let source_ratio=(reference.width*100/reference.height).clamp(52,150);
    for (columns,widths) in [(3,&[26,28,29,30,32][..]),(2,&[43,46,48][..])]{
        for &fraction in widths{
            let w=width*fraction/100;
            for aspect in [70,80,93,108,source_ratio]{
                let h=w*100/aspect;
                if h>=height{continue;}
                let samples=probes(reference,w,h);
                let y_start=area.y.saturating_sub(h+width/18);
                let y_end=(area.y+area.height).min(height-h);
                for col in 0..columns{
                    let nominal=(2*col+1)*width/(2*columns);
                    let start=nominal.saturating_sub(w/2+width/17);
                    let end=(nominal+width/17).saturating_sub(w/2).min(width-w);
                    for x in (start..=end).step_by(step){
                        for y in (y_start..=y_end).step_by(step){
                            let bounds=Box{x,y,width:w,height:h};
                            if !inside_area(bounds,area,width){continue;}
                            let score=score_patch(screen,x,y,&samples,MAX_COARSE);
                            record_candidate(&mut groups,bounds,score);
                        }
                    }
                }
            }
        }
    }
    compact_candidates(screen,reference,area,step,&mut groups);
    let mut confirmed=Vec::new();
    for (coarse,_) in groups{
        let mut best=None;
        let mut limit=MAX_FINAL;
        for dw in [-4,-2,0,2,4]{
            let w=coarse.width.saturating_add_signed(dw*step as isize/2);
            if w==0||w>width{continue;}
            for dh in [-4,0,4]{
                let h=coarse.height.saturating_add_signed(dh*step as isize/2);
                if h==0||h>height{continue;}
                let samples=probes(reference,w,h);
                for y in coarse.y.saturating_sub(step*2)..=(coarse.y+step*2).min(height-h){
                    for x in coarse.x.saturating_sub(step*2)..=(coarse.x+step*2).min(width-w){
                        let bounds=Box{x,y,width:w,height:h};
                        if !inside_area(bounds,area,width){continue;}
                        let error=score_patch(screen,x,y,&samples,limit);
                        if error<=limit{limit=error;best=Some(bounds);}
                    }
                }
            }
        }
        if let Some(bounds)=best{
            if !confirmed.iter().any(|&old|same_tile(old,bounds)){confirmed.push(bounds);}
        }
    }
    confirmed.sort_unstable_by_key(|bounds|(bounds.y/(step*4),bounds.x,bounds.y));
    confirmed.get(occurrence.checked_sub(1)?).copied()
}
