package net.minecraft.world.level.newbiome.layer;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.Util;
import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.context.Context;
import net.minecraft.world.level.newbiome.layer.traits.AreaTransformer2;
import net.minecraft.world.level.newbiome.layer.traits.DimensionOffset1Transformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public enum RegionHillsLayer implements AreaTransformer2, DimensionOffset1Transformer {
    INSTANCE;

    private static final Logger LOGGER = LogManager.getLogger();
    private static final Int2IntMap MUTATIONS = Util.make(new Int2IntOpenHashMap(), mutations -> {
        mutations.put(1, 129);
        mutations.put(2, 130);
        mutations.put(3, 131);
        mutations.put(4, 132);
        mutations.put(5, 133);
        mutations.put(6, 134);
        mutations.put(12, 140);
        mutations.put(21, 149);
        mutations.put(23, 151);
        mutations.put(27, 155);
        mutations.put(28, 156);
        mutations.put(29, 157);
        mutations.put(30, 158);
        mutations.put(32, 160);
        mutations.put(33, 161);
        mutations.put(34, 162);
        mutations.put(35, 163);
        mutations.put(36, 164);
        mutations.put(37, 165);
        mutations.put(38, 166);
        mutations.put(39, 167);
    });

    @Override
    public int applyPixel(Context context, Area firstArea, Area secondArea, int x, int y) {
        int i = firstArea.get(this.getParentX(x + 1), this.getParentY(y + 1));
        int j = secondArea.get(this.getParentX(x + 1), this.getParentY(y + 1));
        if (i > 255) {
            LOGGER.debug("old! {}", i);
        }

        int k = (j - 2) % 29;
        if (!Layers.isShallowOcean(i) && j >= 2 && k == 1) {
            return MUTATIONS.getOrDefault(i, i);
        }

        if (context.nextRandom(3) == 0 || k == 0) {
            int l = i;
            if (i == 2) {
                l = 17;
            } else if (i == 4) {
                l = 18;
            } else if (i == 27) {
                l = 28;
            } else if (i == 29) {
                l = 1;
            } else if (i == 5) {
                l = 19;
            } else if (i == 32) {
                l = 33;
            } else if (i == 30) {
                l = 31;
            } else if (i == 1) {
                l = context.nextRandom(3) == 0 ? 18 : 4;
            } else if (i == 12) {
                l = 13;
            } else if (i == 21) {
                l = 22;
            } else if (i == 168) {
                l = 169;
            } else if (i == 0) {
                l = 24;
            } else if (i == 45) {
                l = 48;
            } else if (i == 46) {
                l = 49;
            } else if (i == 10) {
                l = 50;
            } else if (i == 3) {
                l = 34;
            } else if (i == 35) {
                l = 36;
            } else if (Layers.isSame(i, 38)) {
                l = 37;
            } else if ((i == 24 || i == 48 || i == 49 || i == 50) && context.nextRandom(3) == 0) {
                l = context.nextRandom(2) == 0 ? 1 : 4;
            }

            if (k == 0 && l != i) {
                l = MUTATIONS.getOrDefault(l, i);
            }

            if (l != i) {
                int m = 0;
                if (Layers.isSame(firstArea.get(this.getParentX(x + 1), this.getParentY(y + 0)), i)) {
                    m++;
                }

                if (Layers.isSame(firstArea.get(this.getParentX(x + 2), this.getParentY(y + 1)), i)) {
                    m++;
                }

                if (Layers.isSame(firstArea.get(this.getParentX(x + 0), this.getParentY(y + 1)), i)) {
                    m++;
                }

                if (Layers.isSame(firstArea.get(this.getParentX(x + 1), this.getParentY(y + 2)), i)) {
                    m++;
                }

                if (m >= 3) {
                    return l;
                }
            }
        }

        return i;
    }
}

