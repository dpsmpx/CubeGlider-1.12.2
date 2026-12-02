package com.skillful;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import net.minecraft.util.math.BlockPos;

/**
 * Remembers blocks that players placed, so breaking them again gives no XP
 * (stops "place and break the same block" farming). Server thread only.
 */
public final class PlacedBlocks {
    private static final int MAX_PER_DIMENSION = 16384;
    private static final Map<Integer, LinkedHashSet<Long>> PLACED = new HashMap<Integer, LinkedHashSet<Long>>();

    private PlacedBlocks() {
    }

    public static long key(int dimension, BlockPos pos) {
        return pos.toLong() * 31L + dimension;
    }

    public static void add(int dimension, BlockPos pos) {
        LinkedHashSet<Long> set = PLACED.get(dimension);
        if (set == null) {
            set = new LinkedHashSet<Long>();
            PLACED.put(dimension, set);
        }
        Long k = pos.toLong();
        set.remove(k);
        set.add(k);
        if (set.size() > MAX_PER_DIMENSION) {
            Iterator<Long> it = set.iterator();
            it.next();
            it.remove();
        }
    }

    /** @return true if the block was placed by a player (and forgets it) */
    public static boolean remove(int dimension, BlockPos pos) {
        LinkedHashSet<Long> set = PLACED.get(dimension);
        return set != null && set.remove(pos.toLong());
    }

    public static void clear() {
        PLACED.clear();
    }
}
