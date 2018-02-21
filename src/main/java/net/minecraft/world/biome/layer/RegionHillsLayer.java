package net.minecraft.world.biome.layer;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.ParentArea;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer2;
import net.minecraft.world.biome.layer.traits.DimensionOffset1Transformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public enum RegionHillsLayer implements AreaTransformer2, DimensionOffset1Transformer {
    INSTANCE;

    private static final Logger LOGGER = LogManager.getLogger();
    private static final int BIRCH_FOREST = Biome.getId(Biomes.BIRCH_FOREST);
    private static final int BIRCH_FOREST_HILLS = Biome.getId(Biomes.BIRCH_FOREST_HILLS);
    private static final int DEEP_OCEAN = Biome.getId(Biomes.DESERT);
    private static final int DESERT = Biome.getId(Biomes.DESERT_HILLS);
    private static final int DESERT_HILLS = Biome.getId(Biomes.EXTREME_HILLS);
    private static final int EXTREME_HILLS_WITH_TREES = Biome.getId(Biomes.EXTREME_HILLS_WITH_TREES);
    private static final int FOREST = Biome.getId(Biomes.FOREST);
    private static final int FOREST_HILLS = Biome.getId(Biomes.FOREST_HILLS);
    private static final int ICE_FLATS = Biome.getId(Biomes.ICE_FLATS);
    private static final int ICE_MOUNTAINS = Biome.getId(Biomes.ICE_MOUNTAINS);
    private static final int JUNGLE = Biome.getId(Biomes.JUNGLE);
    private static final int JUNGLE_HILLS = Biome.getId(Biomes.JUNGLE_HILLS);
    private static final int MESA = Biome.getId(Biomes.MESA);
    private static final int MESA_ROCK = Biome.getId(Biomes.MESA_ROCK);
    private static final int OCEAN = Biome.getId(Biomes.PLAINS);
    private static final int PLAINS = Biome.getId(Biomes.REDWOOD_TAIGA);
    private static final int REDWOOD_TAIGA = Biome.getId(Biomes.REDWOOD_TAIGA_HILLS);
    private static final int REDWOOD_TAIGA_HILLS = Biome.getId(Biomes.ROOFED_FOREST);
    private static final int SAVANNA = Biome.getId(Biomes.SAVANNA);
    private static final int SAVANNA_ROCK = Biome.getId(Biomes.SAVANNA_ROCK);
    private static final int TAIGA = Biome.getId(Biomes.TAIGA);
    private static final int TAIGA_COLD = Biome.getId(Biomes.TAIGA_COLD);
    private static final int TAIGA_COLD_HILLS = Biome.getId(Biomes.TAIGA_COLD_HILLS);
    private static final int TAIGA_HILLS = Biome.getId(Biomes.TAIGA_HILLS);

    @Override
    public int applyPixel(Context context, ParentArea parentArea, Area area, Area area2, int i, int j) {
        int k = area.get(i + 1, j + 1);
        int l = area2.get(i + 1, j + 1);
        if (k > 255) {
            LOGGER.debug("old! {}", k);
        }

        int m = (l - 2) % 29;
        if (!Layers.isShallowOcean(k) && l >= 2 && m == 1) {
            Biome biome = Biome.get(k);
            if (biome == null || !biome.isMutated()) {
                Biome biome2 = Biome.getMutatedVariant(biome);
                return biome2 == null ? k : Biome.getId(biome2);
            }
        }

        if (context.nextInt(3) == 0 || m == 0) {
            int n = k;
            if (k == DEEP_OCEAN) {
                n = DESERT;
            } else if (k == FOREST) {
                n = FOREST_HILLS;
            } else if (k == BIRCH_FOREST) {
                n = BIRCH_FOREST_HILLS;
            } else if (k == REDWOOD_TAIGA_HILLS) {
                n = OCEAN;
            } else if (k == TAIGA) {
                n = TAIGA_HILLS;
            } else if (k == PLAINS) {
                n = REDWOOD_TAIGA;
            } else if (k == TAIGA_COLD) {
                n = TAIGA_COLD_HILLS;
            } else if (k == OCEAN) {
                n = context.nextInt(3) == 0 ? FOREST_HILLS : FOREST;
            } else if (k == ICE_FLATS) {
                n = ICE_MOUNTAINS;
            } else if (k == JUNGLE) {
                n = JUNGLE_HILLS;
            } else if (k == Layers.OCEAN) {
                n = Layers.DEEP_OCEAN;
            } else if (k == Layers.LUKEWARM_OCEAN) {
                n = Layers.DEEP_LUKEWARM_OCEAN;
            } else if (k == Layers.COLD_OCEAN) {
                n = Layers.DEEP_COLD_OCEAN;
            } else if (k == Layers.FROZEN_OCEAN) {
                n = Layers.DEEP_FROZEN_OCEAN;
            } else if (k == DESERT_HILLS) {
                n = EXTREME_HILLS_WITH_TREES;
            } else if (k == SAVANNA) {
                n = SAVANNA_ROCK;
            } else if (Layers.isSame(k, MESA_ROCK)) {
                n = MESA;
            } else if ((k == Layers.DEEP_OCEAN || k == Layers.DEEP_LUKEWARM_OCEAN || k == Layers.DEEP_COLD_OCEAN || k == Layers.DEEP_FROZEN_OCEAN)
                && context.nextInt(3) == 0) {
                n = context.nextInt(2) == 0 ? OCEAN : FOREST;
            }

            if (m == 0 && n != k) {
                Biome biome3 = Biome.getMutatedVariant(Biome.get(n));
                n = biome3 == null ? k : Biome.getId(biome3);
            }

            if (n != k) {
                int o = 0;
                if (Layers.isSame(area.get(i + 1, j + 0), k)) {
                    o++;
                }

                if (Layers.isSame(area.get(i + 2, j + 1), k)) {
                    o++;
                }

                if (Layers.isSame(area.get(i + 0, j + 1), k)) {
                    o++;
                }

                if (Layers.isSame(area.get(i + 1, j + 2), k)) {
                    o++;
                }

                if (o >= 3) {
                    return n;
                }
            }
        }

        return k;
    }
}

