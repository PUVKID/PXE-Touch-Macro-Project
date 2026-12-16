use std::ffi::c_void;
use std::slice;

#[repr(C)]
#[derive(Default)]
struct BitmapInfo {
    width: u32,
    height: u32,
    stride: u32,
    format: i32,
    flags: u32,
}

#[link(name = "jnigraphics")]
extern "C" {
    fn AndroidBitmap_getInfo(env: *mut c_void, bitmap: *mut c_void, info: *mut BitmapInfo) -> i32;
    fn AndroidBitmap_lockPixels(env: *mut c_void, bitmap: *mut c_void, pixels: *mut *mut c_void) -> i32;
    fn AndroidBitmap_unlockPixels(env: *mut c_void, bitmap: *mut c_void) -> i32;
}

const RGBA_8888: i32 = 1;
const OPAQUE_ALPHA: u32 = 0xff00_0000;
const JAVA_FALLBACK: i64 = -1;

enum Row {
    Same,
    Different,
    NonOpaque,
}

fn compare_row(row: &[u32], color: u32) -> Row {
    if row.iter().all(|&pixel| pixel == color) {
        return Row::Same;
    }
    for &pixel in row {
        if pixel & OPAQUE_ALPHA != OPAQUE_ALPHA {
            return Row::NonOpaque;
        }
        if pixel != color {
            return Row::Different;
        }
    }
    Row::Different
}

fn scan_edges(pixels: &[u32], width: usize, height: usize, stride: usize) -> Option<(usize, usize)> {
    let row = |y: usize| &pixels[y * stride..y * stride + width];
    let mut top = 0;
    let mut bottom = height;
    let last_color = row(bottom - 1)[0];
    if last_color & OPAQUE_ALPHA != OPAQUE_ALPHA {
        return None;
    }
    while bottom > top {
        match compare_row(row(bottom - 1), last_color) {
            Row::Same => bottom -= 1,
            Row::Different => break,
            Row::NonOpaque => return None,
        }
    }
    if bottom == top {
        return Some((0, height));
    }
    let first_color = row(top)[0];
    if first_color & OPAQUE_ALPHA != OPAQUE_ALPHA {
        return None;
    }
    while top < bottom {
        match compare_row(row(top), first_color) {
            Row::Same => top += 1,
            Row::Different => break,
            Row::NonOpaque => return None,
        }
    }
    Some((top, bottom))
}

fn read_bitmap<T>(
    env:*mut c_void,
    bitmap:*mut c_void,
    read:impl FnOnce(&[u32],usize,usize,usize)->Option<T>,
)->Option<T>{
    let mut info=BitmapInfo::default();
    if unsafe { AndroidBitmap_getInfo(env,bitmap,&mut info) }!=0
        ||info.format!=RGBA_8888||info.width==0||info.height==0
        ||info.stride%4!=0||info.stride/4<info.width{
        return None;
    }
    let width=info.width as usize;
    let height=info.height as usize;
    let stride=info.stride as usize/4;
    let count=(height-1).checked_mul(stride)?.checked_add(width)?;
    if count>isize::MAX as usize/4{return None;}
    let mut address=std::ptr::null_mut();
    if unsafe{AndroidBitmap_lockPixels(env,bitmap,&mut address)}!=0{return None;}
    // The Android pixel buffer stays live during the closure.
    let result=if !address.is_null()&&address.cast::<u32>().is_aligned(){
        read(unsafe{slice::from_raw_parts(address.cast::<u32>(),count)},width,height,stride)
    }else{None};
    if unsafe{AndroidBitmap_unlockPixels(env,bitmap)}!=0{return None;}
    result
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_uniformRows(
    env:*mut c_void,_class:*mut c_void,bitmap:*mut c_void,
)->i64{
    read_bitmap(env,bitmap,scan_edges)
        .map_or(JAVA_FALLBACK,|(top,bottom)|((top as i64)<<32)|bottom as i64)
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_isDark(
    env:*mut c_void,_class:*mut c_void,bitmap:*mut c_void,
    left:i32,top:i32,right:i32,bottom:i32,
)->i32{
    if left<0||top<0||right<=left||bottom<=top{return -1;}
    let (left,top,right,bottom)=(left as usize,top as usize,right as usize,bottom as usize);
    read_bitmap(env,bitmap,|pixels,width,height,stride|{
        if right>width||bottom>height{return None;}
        let mut dark=0;
        for y in 0..8{
            let row=(top+((2*y+1)*(bottom-top))/16)*stride;
            for x in 0..8{
                let column=left+((2*x+1)*(right-left))/16;
                let [r,g,b,a]=pixels[row+column].to_le_bytes();
                if a!=255{return None;}
                let brightness=u32::from(r)*299+u32::from(g)*587+u32::from(b)*114;
                if brightness<96000{dark+=1;}
            }
        }
        Some(i32::from(dark>=33))
    }).unwrap_or(-1)
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_pixelsEqual(
    env: *mut c_void,
    _class: *mut c_void,
    left: *mut c_void,
    right: *mut c_void,
) -> u8 {
    let equal = read_bitmap(env, left, |a, width, height, stride_a| {
        read_bitmap(env, right, |b, other_width, other_height, stride_b| {
            if width != other_width || height != other_height {
                return Some(false);
            }
            Some((0..height).all(|y| {
                let row_a = y * stride_a;
                let row_b = y * stride_b;
                a[row_a..row_a + width] == b[row_b..row_b + width]
            }))
        })
    });
    u8::from(equal.unwrap_or(false))
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_regionEqual(
    env: *mut c_void,
    _class: *mut c_void,
    patch: *mut c_void,
    screen: *mut c_void,
    left: i32,
    top: i32,
) -> u8 {
    if left < 0 || top < 0 {
        return 0;
    }
    let (left, top) = (left as usize, top as usize);
    let equal = read_bitmap(env, patch, |a, width, height, stride_a| {
        read_bitmap(env, screen, |b, screen_width, screen_height, stride_b| {
            if left > screen_width || top > screen_height
                || width > screen_width - left || height > screen_height - top {
                return Some(false);
            }
            Some((0..height).all(|y| {
                let row_a = y * stride_a;
                let row_b = (top + y) * stride_b + left;
                a[row_a..row_a + width] == b[row_b..row_b + width]
            }))
        })
    });
    u8::from(equal.unwrap_or(false))
}

fn luma(pixel: u32) -> u32 {
    let r = pixel & 255;
    let g = (pixel >> 8) & 255;
    let b = (pixel >> 16) & 255;
    (54 * r + 183 * g + 19 * b) >> 8
}

fn ink_bounds(pixels: impl Iterator<Item = u32>) -> Option<(u32, u32)> {
    let (mut ink, mut peak) = (0xffffffff, 0);
    for value in pixels {
        if value >> 24 != 255 {
            return None;
        }
        let level = luma(value);
        if level < luma(ink) {
            ink = value;
        }
        peak = peak.max(level);
    }
    (peak >= luma(ink) + 120).then_some((ink, peak))
}

/// Exact high-contrast ink masks on an opaque background.
fn same_text_ink(
    a: impl Iterator<Item = u32> + Clone,
    b: impl Iterator<Item = u32> + Clone,
) -> bool {
    let (Some((ink_a, peak_a)), Some((ink_b, peak_b))) = (ink_bounds(a.clone()), ink_bounds(b.clone())) else {
        return false;
    };
    if ink_a != ink_b || peak_a.abs_diff(peak_b) > 48 {
        return false;
    }
    let dark = luma(ink_a);
    let mut solid = 0;
    for (p, q) in a.zip(b) {
        if (p == ink_a) != (q == ink_b) {
            return false;
        }
        if p == ink_a {
            solid += 1;
        }
        for numerator in [1, 2, 3] {
            let cut_a = dark + (peak_a - dark) * numerator / 4;
            let cut_b = dark + (peak_b - dark) * numerator / 4;
            if (luma(p) < cut_a) != (luma(q) < cut_b) {
                return false;
            }
        }
    }
    solid >= 16
}

/// This comparison is only used after OCR independently returns a ranked hit
/// from the current frame. Keep the solid foreground color and shape identical.
fn same_ocr_ink(
    a: impl Iterator<Item = u32> + Clone,
    b: impl Iterator<Item = u32> + Clone,
) -> bool {
    let (Some((ink_a, peak_a)), Some((ink_b, peak_b)))=(ink_bounds(a.clone()),ink_bounds(b.clone())) else {
        return false;
    };
    if ink_a!=ink_b||peak_a.abs_diff(peak_b)>48{return false;}
    let dark=luma(ink_a);
    let mut solid=0;
    for (p,q) in a.zip(b){
        if (p==ink_a)!=(q==ink_b){return false;}
        if p==ink_a{solid+=1;}
        for level in [16,32,56]{
            if (luma(p)<dark+level)!=(luma(q)<dark+level){return false;}
        }
    }
    solid>=24
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_glyphsEqual(
    env: *mut c_void, _class: *mut c_void, source: *mut c_void, screen: *mut c_void,
    from_x: i32, from_y: i32, to_x: i32, to_y: i32, width: i32, height: i32, mode: i32,
) -> u8 {
    if from_x < 0 || from_y < 0 || to_x < 0 || to_y < 0 || width <= 0 || height <= 0 {
        return 0;
    }
    let (ax, ay, bx, by, width, height) = (
        from_x as usize, from_y as usize, to_x as usize, to_y as usize,
        width as usize, height as usize,
    );
    let equal = read_bitmap(env, source, |a, aw, ah, stride_a| {
        if ax + width > aw || ay + height > ah { return None; }
        read_bitmap(env, screen, |b, bw, bh, stride_b| {
            if bx + width > bw || by + height > bh { return None; }
            if mode == 1 {
                return Some((0..height).all(|row| {
                    let offset_a = (ay + row) * stride_a + ax;
                    let offset_b = (by + row) * stride_b + bx;
                    a[offset_a..offset_a + width] == b[offset_b..offset_b + width]
                }));
            }
            let old = (0..height).flat_map(|y| {
                let row = (ay + y) * stride_a + ax;
                a[row..row + width].iter().copied()
            });
            let current = (0..height).flat_map(|y| {
                let row = (by + y) * stride_b + bx;
                b[row..row + width].iter().copied()
            });
            Some(old.clone().eq(current.clone()) || if mode==2 {
                same_ocr_ink(old,current)
            } else {
                same_text_ink(old,current)
            })
        })
    });
    u8::from(equal.unwrap_or(false))
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_rankedGlyphEqual(
    env:*mut c_void,_class:*mut c_void,source:*mut c_void,screen:*mut c_void,
    gx:i32,gy:i32,gr:i32,gb:i32,ax:i32,ay:i32,ar:i32,ab:i32,
    bx:i32,by:i32,br:i32,bb:i32,
)->u8 {
    let glyph=[gx,gy,gr,gb];
    let earlier=[[ax,ay,ar,ab],[bx,by,br,bb]];
    if gr<=gx||gb<=gy{return 0;}
    let equal=read_bitmap(env,source,|old,width,height,old_stride|{
        read_bitmap(env,screen,|fresh,w,h,fresh_stride|{
            if width!=w||height!=h{return None;}
            let valid=|[x,y,r,b]:[i32;4]| x>=0&&y>=0&&x<=r&&y<=b&&r as usize<=w&&b as usize<=h;
            if !valid(glyph)||!earlier.iter().all(|&region|valid(region)){return None;}
            let exact=|[x,y,r,b]:[i32;4]|(y as usize..b as usize).all(|line|{
                old[line*old_stride+x as usize..line*old_stride+r as usize]
                    ==fresh[line*fresh_stride+x as usize..line*fresh_stride+r as usize]
            });
            if !earlier.into_iter().all(exact){return Some(false);}
            if exact(glyph){return Some(true);}
            let old_ink=(gy as usize..gb as usize).flat_map(|line|{
                old[line*old_stride+gx as usize..line*old_stride+gr as usize].iter().copied()
            });
            let fresh_ink=(gy as usize..gb as usize).flat_map(|line|{
                fresh[line*fresh_stride+gx as usize..line*fresh_stride+gr as usize].iter().copied()
            });
            Some(same_text_ink(old_ink,fresh_ink))
        })
    });
    u8::from(equal.unwrap_or(false))
}

// Budget the body against the safe display after reserving both control strips.
fn detail_height(screen: i32, fixed: i32, minimum: i32, running: bool) -> i32 {
    let available = (screen - fixed).max(0);
    let preferred = if running { screen / 3 - fixed } else { available };
    preferred.max(minimum).min(available)
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_HudViewport_measure(
    _env: *mut c_void,
    _class: *mut c_void,
    screen: i32,
    fixed: i32,
    minimum: i32,
    running: u8,
) -> i32 {
    detail_height(screen, fixed, minimum, running != 0)
}

/// Fit both digit columns around the centered separator, without stretching the font.
#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_HudViewport_scaleCounter(
    _env: *mut c_void,
    _class: *mut c_void,
    left: f32,
    separator: f32,
    right: f32,
    width: f32,
    glyph_height: f32,
    height: f32,
) -> f32 {
    let natural_width = 2.0 * left.max(right) + separator;
    if natural_width <= 0.0 || glyph_height <= 0.0 {
        return 0.0;
    }
    (width / natural_width).min(height / glyph_height).clamp(0.0, 1.0)
}

/// Ease confirmed progress without overshooting a completed macro count.
#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_HudViewport_easeProgress(
    _env: *mut c_void, _class: *mut c_void, fraction: f32,
) -> f32 {
    let t = fraction.clamp(0.0, 1.0);
    t * t * (3.0 - 2.0 * t)
}

// Blend the visible outline only. The fill gradient is resolved by Android's render thread.
#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_HudViewport_blendProgressColor(
    _env: *mut c_void, _class: *mut c_void, from: u32, to: u32, amount: f32,
) -> u32 {
    let mut result = 0xff00_0000;
    let t = amount.clamp(0.0, 1.0);
    for shift in [0, 8, 16] {
        let a = ((from >> shift) & 255) as f32;
        let b = ((to >> shift) & 255) as f32;
        result |= ((a + (b - a) * t).round() as u32) << shift;
    }
    result
}

// Zero marks an inherited count in storage; zero must not become an unlimited watch run.
#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_WatchRepetitions_choose(
    _env: *mut c_void, _class: *mut c_void, common: i32, override_count: i32,
) -> i32 {
    const MAX: i32 = 100_000;
    if !(1..=MAX).contains(&common) || !(0..=MAX).contains(&override_count) {
        return 0;
    }
    if override_count == 0 { common } else { override_count }
}

fn heart_tone(pixel: u32) -> u8 {
    let r = (pixel & 255) as i32;
    let g = ((pixel >> 8) & 255) as i32;
    let b = ((pixel >> 16) & 255) as i32;
    ((3 * r + 6 * g + b) / 10) as u8
}

fn heart_red(pixel: u32) -> bool {
    let r = (pixel & 255) as i32;
    let g = ((pixel >> 8) & 255) as i32;
    let b = ((pixel >> 16) & 255) as i32;
    r >= 123 && r - g >= 46 && r - b >= 33
}

fn has_button_ring(
    sample: impl Fn(usize, usize) -> u32, size: (usize, usize),
    center: (usize, usize), icon_width: usize, background: u8,
) -> bool {
    const DIRECTION: [(isize, isize); 8] = [
        (10, 0), (7, 7), (0, 10), (-7, 7), (-10, 0), (-7, -7), (0, -10), (7, -7),
    ];
    let (width, height) = size;
    let (cx, cy) = (center.0 as isize, center.1 as isize);
    let icon = icon_width as isize;
    let min_radius = (icon * 4 / 5).max(5);
    let max_radius = icon * 5 / 4;
    (min_radius..=max_radius).any(|radius| {
        DIRECTION.iter().filter(|&&(dx, dy)| {
            (-2..=2).any(|offset| {
                let distance = radius + offset;
                let x = cx + (dx * distance).div_euclid(10);
                let y = cy + (dy * distance).div_euclid(10);
                if x < 0 || y < 0 || x >= width as isize || y >= height as isize {
                    return false;
                }
                let tone = heart_tone(sample(x as usize, y as usize));
                let strength = tone.abs_diff(background);
                (12..=155).contains(&strength)
            })
        }).count() >= 7
    })
}

/// Returns a single icon or no decision. A filled shape must be red throughout
/// its center, and an outline must have little interior ink.
fn classify_heart(
    pixels: &[u32], stride: usize, width: usize, height: usize, min: usize, max: usize, round: bool,
    right_anchored: bool,
) -> Option<(u8, usize, usize)> {
    if width < min + 2 || height < min + 2 || width.checked_mul(height)? > if round { 180_000 } else { 65_536 } {
        return None;
    }
    let sample = |x: usize, y: usize| pixels[y * stride + x];
    let mut edge = Vec::with_capacity(2 * width + 2 * height);
    for x in 0..width {
        edge.extend([heart_tone(sample(x, 0)), heart_tone(sample(x, height - 1))]);
    }
    for y in 0..height {
        edge.extend([heart_tone(sample(0, y)), heart_tone(sample(width - 1, y))]);
    }
    edge.sort_unstable();
    let background = edge[edge.len() / 2];
    let mut marks = Vec::with_capacity(width * height);
    for y in 0..height {
        for x in 0..width {
            let pixel = sample(x, y);
            let red = heart_red(pixel);
            let ink = pixel & OPAQUE_ALPHA == OPAQUE_ALPHA
                && (red || heart_tone(pixel).abs_diff(background) >= 34);
            marks.push(u8::from(ink) | (u8::from(red) << 1));
        }
    }
    let mut component = Vec::new();
    let mut result = None;
    for y in 0..height {
        for x in 0..width {
            if marks[y * width + x] & 5 != 1 {
                continue;
            }
            component.clear();
            marks[y * width + x] |= 4;
            component.push((x, y));
            let (mut left, mut right, mut top, mut bottom) = (x, x, y, y);
            let mut next = 0;
            while let Some(&(cx, cy)) = component.get(next) {
                next += 1;
                left = left.min(cx);
                right = right.max(cx);
                top = top.min(cy);
                bottom = bottom.max(cy);
                for ny in cy.saturating_sub(1)..=(cy + 1).min(height - 1) {
                    for nx in cx.saturating_sub(1)..=(cx + 1).min(width - 1) {
                        let i = ny * width + nx;
                        if marks[i] & 5 == 1 {
                            marks[i] |= 4;
                            component.push((nx, ny));
                        }
                    }
                }
            }
            let w = right - left + 1;
            let h = bottom - top + 1;
            let center_y = (top + bottom) / 2;
            if w < min || h < min || w > max || h > max
                || w * 4 < h * 3 || w > h * 2
                || left == 0 || top == 0 || bottom + 1 == height
                || right + 1 >= width
                || right_anchored && width - right > w + 4
                || !round && center_y.abs_diff(height / 2) > h / 3 + 2
            {
                continue;
            }
            let mut shoulder_left = false;
            let mut shoulder_right = false;
            let mut center_top = h;
            let mut tip = false;
            let mut wide_tip = false;
            for &(px, py) in &component {
                let dx = px - left;
                let dy = py - top;
                if dy < h.div_ceil(5) {
                    shoulder_left |= dx * 3 < w;
                    shoulder_right |= dx * 3 >= w * 2;
                    if dx.abs_diff(w / 2) <= 1 { center_top = center_top.min(dy); }
                }
                if dy * 5 >= h * 4 {
                    tip |= dx * 3 >= w && dx * 3 <= w * 2;
                    wide_tip |= dx * 5 < w || dx * 5 >= w * 4;
                }
            }
            if !shoulder_left || !shoulder_right || center_top == 0 || !tip || wide_tip {
                continue;
            }
            let (mut ink, mut red, mut count) = (0, 0, 0);
            for py in top + h / 3..top + h * 3 / 5 {
                for px in left + w / 3..left + w * 2 / 3 {
                    count += 1;
                    let mark = marks[py * width + px];
                    ink += (mark & 1) as usize;
                    red += ((mark >> 1) & 1) as usize;
                }
            }
            let state = if red * 5 >= count * 4 {
                2
            } else if ink * 5 <= count && red == 0 {
                1
            } else {
                continue;
            };
            let center = ((left + right) / 2, center_y);
            if round && !has_button_ring(sample, (width, height), center, w, background) {
                continue;
            }
            if result.is_some() {
                return None;
            }
            result = Some((state, center.0, center.1));
        }
    }
    result
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_classifyWishlist(
    env: *mut c_void, _class: *mut c_void, bitmap: *mut c_void,
    left: i32, top: i32, right: i32, bottom: i32, min: i32, max: i32, round: u8,
) -> i64 {
    if left < 0 || top < 0 || right <= left || bottom <= top || min < 7 || max < min
        || right > 65535 || bottom > 65535 {
        return 0;
    }
    let (x, y, right, bottom) = (left as usize, top as usize, right as usize, bottom as usize);
    read_bitmap(env, bitmap, |pixels, width, height, stride| {
        if right > width || bottom > height {
            return None;
        }
        classify_heart(&pixels[y * stride + x..], stride, right - x, bottom - y,
            min as usize, max as usize, round != 0, round == 0)
    }).map_or(0, |(state, dx, dy)| {
        ((state as i64) << 32) | (((x + dx) as i64) << 16) | (y + dy) as i64
    })
}
use std::cmp::Ordering;
mod photo;

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_matchProductPhoto(
    env:*mut c_void,_class:*mut c_void,screen:*mut c_void,template:*mut c_void,
    left:i32,top:i32,right:i32,bottom:i32,occurrence:i32,
)->i64{
    if left<0||top<0||right<=left||bottom<=top||right>65535||bottom>65535||occurrence<=0{return 0;}
    let area=photo::Box{x:left as usize,y:top as usize,width:(right-left) as usize,height:(bottom-top) as usize};
    read_bitmap(env,template,|pixels,width,height,stride|{
        let reference=photo::Image{pixels,width,height,stride};
        read_bitmap(env,screen,|pixels,width,height,stride|{
            if width>65535||height>65535||area.x+area.width>width||area.y+area.height>height{return None;}
            photo::locate(photo::Image{pixels,width,height,stride},reference,area,occurrence as usize)
        })
    }).map_or(0,|b|((b.x as i64)<<48)|((b.y as i64)<<32)
        |(((b.x+b.width) as i64)<<16)|(b.y+b.height) as i64)
}

const HEART_STROKE: [(i32, i32); 20] = [
    (-8,-10),(7,-10),(-11,-8),(11,-8),(-12,-5),(11,-5),(-12,-2),(11,-2),
    (-10,1),(10,1),(-8,3),(8,3),(-6,5),(6,5),(-4,7),(4,7),(-2,9),(2,9),(0,10),(0,-7),
];

fn saved_ink(pixel:u32)->bool{
    let r=(pixel&255) as i32;
    let g=((pixel>>8)&255) as i32;
    let b=((pixel>>16)&255) as i32;
    r>=116&&r-g>=26&&r-b>=20
}

// Close red ink in the heart interior is a veto even when compression, glow
// or a cropped animation keeps the full filled-heart detector from matching.
fn card_interior(pixels:&[u32],stride:usize,center:(usize,usize),diameter:usize)->u8{
    let (x,y)=center;
    let radius=(diameter/4).max(2);
    let threshold=((radius*2+1)*(radius*2+1)/9).max(3);
    let red=(y-radius..=y+radius)
        .flat_map(|row|&pixels[row*stride+x-radius..=row*stride+x+radius])
        .filter(|&&pixel|saved_ink(pixel)).take(threshold).count();
    match red{
        0=>1,
        _ if red>=threshold=>2,
        _=>0,
    }
}

fn card_heart_row(
    pixels: &[u32], stride: usize, width: usize, height: usize, diameter: usize
) -> Option<usize> {
    if width < 12 || height < 10 {return None;}
    let end=width/2;
    let left=(diameter/2).min(end-2);
    let span=end-left;
    let picture=|row:usize| (left..end).filter(|&column|{
        let color=pixels[row*stride+column];
        let rgb=[color&255,(color>>8)&255,(color>>16)&255];
        let low=*rgb.iter().min().unwrap();
        let high=*rgb.iter().max().unwrap();
        (low<236&&high-low>=14)||rgb.iter().sum::<u32>()<540
    }).count();
    let center=height/2;
    let predicted=center.saturating_sub(diameter);
    let radius=diameter*4/5;
    let start=predicted.saturating_sub(radius).max(3);
    let stop=(predicted+radius).min(height-4);
    (start..=stop).find(|&row|{
        (row-3..row).all(|prior|picture(prior)*5<=span)
        &&picture(row)*5>=span*2
        &&picture(row+1)*3>=span
        &&picture(row+2)*3>=span
    }).map(|top|(top+diameter).min(height-1))
}

fn outline_card(
    pixels: &[u32], stride: usize, width: usize, height: usize, diameter: usize,
    surface: Option<usize>,
) -> Option<(usize,usize)> {
    let brightness: Vec<i32> = (0..height).flat_map(|y| {
        (0..width).map(move |x| {
            let pixel=pixels[y*stride+x];
            ((pixel&255).min((pixel>>8)&255).min((pixel>>16)&255)) as i32
        })
    }).collect();
    let w=width as i32;
    let h=height as i32;
    let diameter=diameter as i32;
    let sample=|x:i32,y:i32| brightness[(y*w+x) as usize];
    let motion=(diameter*3/4).max(3);
    let y_anchor=surface.map_or(h/2,|row|row as i32);
    let y_motion=if surface.is_some(){(diameter/3).max(4)}else{diameter/2};
    let score_floor=if surface.is_some(){14}else{17};
    let radius=(diameter/25).max(1);
    let outer=(diameter*3/25).max(2);
    let mut horizontal=vec![0;brightness.len()];
    let mut peaks=vec![0;brightness.len()];
    for y in 0..h {
        for x in radius..w-radius {
            horizontal[(y*w+x) as usize]=(x-radius..=x+radius)
                .map(|col|sample(col,y)).max().unwrap();
        }
    }
    for y in radius..h-radius {
        for x in radius..w-radius {
            peaks[(y*w+x) as usize]=(y-radius..=y+radius)
                .map(|row|horizontal[(row*w+x) as usize]).max().unwrap();
        }
    }
    let mut matches=Vec::new();
    for s in [76,82,88,92,96,100,104,110,118] {
        let template: Vec<_>=HEART_STROKE.iter().map(|&(dx,dy)|{
            let gx=((dx*diameter*s) as f64/2500.0).round() as i32;
            let gy=((dy*diameter*s) as f64/2500.0).round() as i32;
            let length=dx.abs().max(dy.abs()).max(5);
            let vx=((dx*outer) as f64/length as f64).round() as i32;
            let vy=((dy*outer) as f64/length as f64).round() as i32;
            (gx,gy,vx,vy)
        }).collect();
        let border=diameter*6/10+radius+outer+1;
        for y in (y_anchor-y_motion).max(border)..(y_anchor+y_motion+1).min(h-border) {
            for x in (w/2-motion).max(border)..(w/2+motion+1).min(w-border) {
                let mut hits=0;
                let mut misses=0;
                for &(dx,dy,vx,vy) in &template{
                    let px=x+dx;
                    let py=y+dy;
                    let bright=peaks[(py*w+px) as usize];
                    if bright>=224&&bright-sample(px+vx,py+vy).min(sample(px-vx,py-vy))>=27{
                        hits+=1;
                    }else{
                        misses+=1;
                        if misses>template.len()-score_floor{break;}
                    }
                }
                if hits>=score_floor{matches.push((hits,x,y));}
            }
        }
    }
    matches.sort_unstable_by(|a,b|match b.0.cmp(&a.0){
        Ordering::Equal=>((a.1-w/2).abs()+(a.2-y_anchor).abs())
            .cmp(&((b.1-w/2).abs()+(b.2-y_anchor).abs())),
        order=>order,
    });
    let &(score,x,y)=matches.first()?;
    if matches.iter().skip(1).any(|&(other,ox,oy)|other+1>=score
            &&((x-ox).abs()>diameter/2||(y-oy).abs()>diameter/2)){
        return None;
    }
    Some((x as usize,y as usize))
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_classifyListCard(
    env:*mut c_void,_class:*mut c_void,bitmap:*mut c_void,
    left:i32,top:i32,right:i32,bottom:i32,diameter:i32,
)->i64 {
    if left<0||top<0||right<=left||bottom<=top||right>65535||bottom>65535||diameter<8||diameter>144{return 0;}
    let (x,y,w,h,d)=(left as usize,top as usize,(right-left) as usize,(bottom-top) as usize,diameter as usize);
    if w<h/4||w*h>90_000{return 0;}
    read_bitmap(env,bitmap,|pixels,width,height,stride|{
        if x+w>width||y+h>height{return None;}
        let roi=&pixels[y*stride+x..];
        let surface=card_heart_row(roi,stride,w,h,d);
        let row=surface.unwrap_or(h/2);
        let top=row.saturating_sub(d);
        let bottom=(row+d+1).min(h);
        let heart_pixels=(top..bottom).flat_map(|line|{
            roi[line*stride..line*stride+w].iter().copied()
        });
        let found=if heart_pixels.clone().any(heart_red){
            let mask:Vec<_>=heart_pixels.map(|pixel|if heart_red(pixel){0xff3027e0}else{0xffffffff}).collect();
            classify_heart(&mask,w,w,bottom-top,(d/2).max(7),d*3/2,false,false)
                .filter(|&(state,cx,cy)|state==2&&cx.abs_diff(w/2)<=d*3/4&&(top+cy).abs_diff(row)<=d*2/3)
                .map(|(state,cx,cy)|(state,cx,top+cy))
        }else{None};
        found.or_else(||outline_card(roi,stride,w,h,d,surface).and_then(|(cx,cy)|{
            let state=card_interior(roi,stride,(cx,cy),d);
            (state!=0).then_some((state,cx,cy))
        }))
    }).map_or(0,|(state,cx,cy)|((state as i64)<<32)|(((x+cx) as i64)<<16)|(y+cy) as i64)
}

fn close_card_color(a:u32,b:u32)->bool{
    a==b||[0,8,16].iter().all(|shift|((a>>shift)&255).abs_diff((b>>shift)&255)<=5)
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_cardIdentityKey(
    env:*mut c_void,_class:*mut c_void,bitmap:*mut c_void,
)->i64{
    read_bitmap(env,bitmap,|pixels,width,height,stride|{
        let mut key=((width as u64)<<32)|(height as u64);
        for y in 1..33{
            for x in 1..33{
                let value=pixels[(y*height/33)*stride+(x*width/33)]&0x00ff_ffff;
                key=(key^value as u64).wrapping_mul(0x100000001b3);
            }
        }
        Some(key.max(1) as i64)
    }).unwrap_or(0)
}

fn locate_card(
    patch:&[u32],pw:usize,ph:usize,ps:usize,screen:&[u32],sw:usize,sh:usize,ss:usize,
)->Option<(usize,usize)>{
    if pw<12||ph<12||pw>sw||ph>sh{return None;}
    let row=|stride:usize,x:usize,y:usize|y*stride+x..y*stride+x+pw;
    let probes:Vec<_>=(1..8).rev().flat_map(|ry|(1..7).map(move |rx|{
        let (x,y)=(pw*rx/7,ph*ry/8);
        (x,y,patch[y*ps+x])
    })).collect();
    let &(anchor_x,anchor_y,anchor)=probes.iter().min_by_key(|&(_,_,color)|{
        probes.iter().filter(|&&(_,_,other)|close_card_color(*color,other)).count()
    })?;
    let matches=|x,y| {
        probes.iter().all(|&(col,line,expected)|
            close_card_color(expected,screen[(y+line)*ss+x+col]))
        &&(0..ph).all(|line|{
            let expected=&patch[row(ps,0,line)];
            let actual=&screen[row(ss,x,y+line)];
            expected==actual||expected.iter().zip(actual).all(|(&a,&b)|close_card_color(a,b))
        })
    };
    let mut best=None;
    let mut origin=None;
    let mut exact=false;
    for y in 0..=sh-ph{
        let scan=&screen[(y+anchor_y)*ss+anchor_x..=(y+anchor_y)*ss+anchor_x+sw-pw];
        for (x,&pixel) in scan.iter().enumerate(){
            if !close_card_color(anchor,pixel)||!matches(x,y){continue;}
            if let Some((bx,by))=origin{
                if x.abs_diff(bx)>2||y.abs_diff(by)>2{return None;}
                if !exact&&(0..ph).all(|line|patch[row(ps,0,line)]==screen[row(ss,x,y+line)]){
                    best=Some((x,y));
                    exact=true;
                }
                continue;
            }
            origin=Some((x,y));
            best=Some((x,y));
            exact=(0..ph).all(|line|patch[row(ps,0,line)]==screen[row(ss,x,y+line)]);
        }
    }
    best
}

#[no_mangle]
extern "system" fn Java_kr_yunseok_touchmacro_OcrNative_locateListCard(
    env:*mut c_void,_class:*mut c_void,patch:*mut c_void,screen:*mut c_void,
)->i64{
    read_bitmap(env,patch,|a,pw,ph,ps|{
        read_bitmap(env,screen,|b,sw,sh,ss|locate_card(a,pw,ph,ps,b,sw,sh,ss))
    }).map_or(0,|(x,y)|1+((x as i64)<<32)+y as i64)
}
