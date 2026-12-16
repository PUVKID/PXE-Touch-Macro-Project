#[derive(Clone, Copy)]
struct Tile {
    width: usize,
    height: usize,
    limit: f64,
}

fn measure(tiles: &[Tile], columns: usize, gap: usize, scale: f64) -> (usize, usize) {
    let mut widths = [0; 3];
    let mut heights = [0; 6];
    let rows = tiles.len().div_ceil(columns);
    for (index, tile) in tiles.iter().enumerate() {
        let factor = scale.min(tile.limit);
        let width = ((tile.width as f64 * factor) as usize).max(1);
        let height = ((tile.height as f64 * factor) as usize).max(1);
        widths[index % columns] = widths[index % columns].max(width);
        heights[index / columns] = heights[index / columns].max(height);
    }
    (widths[..columns].iter().sum::<usize>() + gap * (columns - 1),
     heights[..rows].iter().sum::<usize>() + gap * (rows - 1))
}

pub fn packed_choice(encoded: [i64; 6], limit: f64, gap: i32, budget: i64) -> i64 {
    if !(1.0..=16.0).contains(&limit) || !(0..=1024).contains(&gap) || budget <= 0 {
        return 0;
    }
    let count = encoded.iter().take_while(|&&value| value != 0).count();
    if count < 2 {
        return 0;
    }
    let tiles = encoded.map(|value| Tile {
        width: (value >> 32 & 0xffff) as usize,
        height: (value >> 16 & 0xffff) as usize,
        limit: (value & 0xffff) as f64 / 1024.0,
    });
    let tiles = &tiles[..count];
    let gap = gap as usize;
    let fits = |(width, height): (usize, usize)| width as u64 <= budget as u64 / height as u64;
    let mut best = None::<(f64, usize, usize)>;
    for columns in 1..=3.min(count) {
        if !fits(measure(tiles, columns, gap, 1.0)) {
            continue;
        }
        let mut factor = limit;
        if !fits(measure(tiles, columns, gap, factor)) {
            let (mut low, mut high) = (1.0, limit);
            for _ in 0..40 {
                let middle = (low + high) / 2.0;
                if fits(measure(tiles, columns, gap, middle)) {
                    low = middle;
                } else {
                    high = middle;
                }
            }
            factor = low;
        }
        let (width, height) = measure(tiles, columns, gap, factor);
        let longest = width.max(height);
        if best.map_or(true, |(scale, side, _)| factor > scale || factor == scale && longest < side) {
            best = Some((factor, longest, columns));
        }
    }
    // The factor is at least 1.0 and at most 16.0. Its exact bits fit alongside the column count.
    best.map_or(0, |(factor, _, columns)| {
        ((columns as u64) << 56 | (factor.to_bits() - 1.0f64.to_bits())) as i64
    })
}
