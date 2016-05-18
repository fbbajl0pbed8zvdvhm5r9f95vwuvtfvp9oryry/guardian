package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import java.util.List;

public class IntCache {
    private static int num = 256;
    private static final List<int[]> tcache = Lists.newArrayList();
    private static final List<int[]> tallocated = Lists.newArrayList();
    private static final List<int[]> cache = Lists.newArrayList();
    private static final List<int[]> allocated = Lists.newArrayList();

    public static synchronized int[] push(int i) {
        if (i <= 256) {
            if (tcache.isEmpty()) {
                int[] is = new int[256];
                tallocated.add(is);
                return is;
            } else {
                int[] js = tcache.remove(tcache.size() - 1);
                tallocated.add(js);
                return js;
            }
        } else if (i > num) {
            num = i;
            cache.clear();
            allocated.clear();
            int[] ks = new int[num];
            allocated.add(ks);
            return ks;
        } else if (cache.isEmpty()) {
            int[] ls = new int[num];
            allocated.add(ls);
            return ls;
        } else {
            int[] ms = cache.remove(cache.size() - 1);
            allocated.add(ms);
            return ms;
        }
    }

    public static synchronized void pop() {
        if (!cache.isEmpty()) {
            cache.remove(cache.size() - 1);
        }

        if (!tcache.isEmpty()) {
            tcache.remove(tcache.size() - 1);
        }

        cache.addAll(allocated);
        tcache.addAll(tallocated);
        allocated.clear();
        tallocated.clear();
    }

    public static synchronized String getDebugInfo() {
        return "cache: " + cache.size() + ", tcache: " + tcache.size() + ", allocated: " + allocated.size() + ", tallocated: " + tallocated.size();
    }
}

