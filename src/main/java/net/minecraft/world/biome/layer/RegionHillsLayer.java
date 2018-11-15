package net.minecraft.world.biome.layer;

import net.minecraft.unmapped.C_09867131;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.context.Context;
import net.minecraft.world.biome.layer.traits.AreaTransformer2;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public enum RegionHillsLayer implements AreaTransformer2, C_09867131 {
    INSTANCE;

    private static final Logger LOGGER = LogManager.getLogger();
    private static final int BIRCH_FOREST = Registry.BIOME.getId(Biomes.BIRCH_FOREST);
    private static final int BIRCH_FOREST_HILLS = Registry.BIOME.getId(Biomes.BIRCH_FOREST_HILLS);
    private static final int DEEP_OCEAN = Registry.BIOME.getId(Biomes.DESERT);
    private static final int DESERT = Registry.BIOME.getId(Biomes.DESERT_HILLS);
    private static final int DESERT_HILLS = Registry.BIOME.getId(Biomes.EXTREME_HILLS);
    private static final int EXTREME_HILLS_WITH_TREES = Registry.BIOME.getId(Biomes.EXTREME_HILLS_WITH_TREES);
    private static final int FOREST = Registry.BIOME.getId(Biomes.FOREST);
    private static final int FOREST_HILLS = Registry.BIOME.getId(Biomes.FOREST_HILLS);
    private static final int ICE_FLATS = Registry.BIOME.getId(Biomes.ICE_FLATS);
    private static final int ICE_MOUNTAINS = Registry.BIOME.getId(Biomes.ICE_MOUNTAINS);
    private static final int JUNGLE = Registry.BIOME.getId(Biomes.JUNGLE);
    private static final int JUNGLE_HILLS = Registry.BIOME.getId(Biomes.JUNGLE_HILLS);
    private static final int f_38765803 = Registry.BIOME.getId(Biomes.BAMBOO_JUNGLE);
    private static final int f_82356065 = Registry.BIOME.getId(Biomes.BAMBOO_JUNGLE_HILLS);
    private static final int MESA = Registry.BIOME.getId(Biomes.MESA);
    private static final int MESA_ROCK = Registry.BIOME.getId(Biomes.MESA_ROCK);
    private static final int OCEAN = Registry.BIOME.getId(Biomes.PLAINS);
    private static final int PLAINS = Registry.BIOME.getId(Biomes.REDWOOD_TAIGA);
    private static final int REDWOOD_TAIGA = Registry.BIOME.getId(Biomes.REDWOOD_TAIGA_HILLS);
    private static final int REDWOOD_TAIGA_HILLS = Registry.BIOME.getId(Biomes.ROOFED_FOREST);
    private static final int SAVANNA = Registry.BIOME.getId(Biomes.SAVANNA);
    private static final int SAVANNA_ROCK = Registry.BIOME.getId(Biomes.SAVANNA_ROCK);
    private static final int TAIGA = Registry.BIOME.getId(Biomes.TAIGA);
    private static final int TAIGA_COLD = Registry.BIOME.getId(Biomes.TAIGA_COLD);
    private static final int TAIGA_COLD_HILLS = Registry.BIOME.getId(Biomes.TAIGA_COLD_HILLS);
    private static final int TAIGA_HILLS = Registry.BIOME.getId(Biomes.TAIGA_HILLS);

    @Override
    public int applyPixel(Context context, Area area, Area area2, int i, int j) {
        int k = area.get(this.m_60218338(i + 1), this.m_83533959(j + 1));
        int l = area2.get(this.m_60218338(i + 1), this.m_83533959(j + 1));
        if (k > 255) {
            LOGGER.debug("old! {}", k);
        }

        int m = (l - 2) % 29;
        if (!Layers.isShallowOcean(k) && l >= 2 && m == 1) {
            Biome biome = Registry.BIOME.get(k);
            if (biome == null || !biome.isMutated()) {
                Biome biome2 = Biome.getMutatedVariant(biome);
                return biome2 == null ? k : Registry.BIOME.getId(biome2);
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
            } else if (k == f_38765803) {
                n = f_82356065;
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
                Biome biome3 = Biome.getMutatedVariant(Registry.BIOME.get(n));
                n = biome3 == null ? k : Registry.BIOME.getId(biome3);
            }

            if (n != k) {
                int o = 0;
                if (Layers.isSame(area.get(this.m_60218338(i + 1), this.m_83533959(j + 0)), k)) {
                    o++;
                }

                if (Layers.isSame(area.get(this.m_60218338(i + 2), this.m_83533959(j + 1)), k)) {
                    o++;
                }

                if (Layers.isSame(area.get(this.m_60218338(i + 0), this.m_83533959(j + 1)), k)) {
                    o++;
                }

                if (Layers.isSame(area.get(this.m_60218338(i + 1), this.m_83533959(j + 2)), k)) {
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

