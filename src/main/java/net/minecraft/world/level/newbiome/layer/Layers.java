package net.minecraft.world.level.newbiome.layer;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.function.LongFunction;
import net.minecraft.Util;
import net.minecraft.world.level.newbiome.area.Area;
import net.minecraft.world.level.newbiome.area.AreaFactory;
import net.minecraft.world.level.newbiome.area.LazyArea;
import net.minecraft.world.level.newbiome.context.BigContext;
import net.minecraft.world.level.newbiome.context.LazyAreaContext;
import net.minecraft.world.level.newbiome.layer.traits.AreaTransformer1;

public class Layers implements LayerBiomes {
    protected static final int WARM_ID = 1;
    protected static final int MEDIUM_ID = 2;
    protected static final int COLD_ID = 3;
    protected static final int ICE_ID = 4;
    protected static final int SPECIAL_MASK = 3840;
    protected static final int SPECIAL_SHIFT = 8;
    private static final Int2IntMap CATEGORIES = Util.make(new Int2IntOpenHashMap(), categories -> {
        register(categories, Layers.Category.BEACH, 16);
        register(categories, Layers.Category.BEACH, 26);
        register(categories, Layers.Category.DESERT, 2);
        register(categories, Layers.Category.DESERT, 17);
        register(categories, Layers.Category.DESERT, 130);
        register(categories, Layers.Category.EXTREME_HILLS, 131);
        register(categories, Layers.Category.EXTREME_HILLS, 162);
        register(categories, Layers.Category.EXTREME_HILLS, 20);
        register(categories, Layers.Category.EXTREME_HILLS, 3);
        register(categories, Layers.Category.EXTREME_HILLS, 34);
        register(categories, Layers.Category.FOREST, 27);
        register(categories, Layers.Category.FOREST, 28);
        register(categories, Layers.Category.FOREST, 29);
        register(categories, Layers.Category.FOREST, 157);
        register(categories, Layers.Category.FOREST, 132);
        register(categories, Layers.Category.FOREST, 4);
        register(categories, Layers.Category.FOREST, 155);
        register(categories, Layers.Category.FOREST, 156);
        register(categories, Layers.Category.FOREST, 18);
        register(categories, Layers.Category.ICY, 140);
        register(categories, Layers.Category.ICY, 13);
        register(categories, Layers.Category.ICY, 12);
        register(categories, Layers.Category.JUNGLE, 168);
        register(categories, Layers.Category.JUNGLE, 169);
        register(categories, Layers.Category.JUNGLE, 21);
        register(categories, Layers.Category.JUNGLE, 23);
        register(categories, Layers.Category.JUNGLE, 22);
        register(categories, Layers.Category.JUNGLE, 149);
        register(categories, Layers.Category.JUNGLE, 151);
        register(categories, Layers.Category.MESA, 37);
        register(categories, Layers.Category.MESA, 165);
        register(categories, Layers.Category.MESA, 167);
        register(categories, Layers.Category.MESA, 166);
        register(categories, Layers.Category.BADLANDS_PLATEAU, 39);
        register(categories, Layers.Category.BADLANDS_PLATEAU, 38);
        register(categories, Layers.Category.MUSHROOM, 14);
        register(categories, Layers.Category.MUSHROOM, 15);
        register(categories, Layers.Category.NONE, 25);
        register(categories, Layers.Category.OCEAN, 46);
        register(categories, Layers.Category.OCEAN, 49);
        register(categories, Layers.Category.OCEAN, 50);
        register(categories, Layers.Category.OCEAN, 48);
        register(categories, Layers.Category.OCEAN, 24);
        register(categories, Layers.Category.OCEAN, 47);
        register(categories, Layers.Category.OCEAN, 10);
        register(categories, Layers.Category.OCEAN, 45);
        register(categories, Layers.Category.OCEAN, 0);
        register(categories, Layers.Category.OCEAN, 44);
        register(categories, Layers.Category.PLAINS, 1);
        register(categories, Layers.Category.PLAINS, 129);
        register(categories, Layers.Category.RIVER, 11);
        register(categories, Layers.Category.RIVER, 7);
        register(categories, Layers.Category.SAVANNA, 35);
        register(categories, Layers.Category.SAVANNA, 36);
        register(categories, Layers.Category.SAVANNA, 163);
        register(categories, Layers.Category.SAVANNA, 164);
        register(categories, Layers.Category.SWAMP, 6);
        register(categories, Layers.Category.SWAMP, 134);
        register(categories, Layers.Category.TAIGA, 160);
        register(categories, Layers.Category.TAIGA, 161);
        register(categories, Layers.Category.TAIGA, 32);
        register(categories, Layers.Category.TAIGA, 33);
        register(categories, Layers.Category.TAIGA, 30);
        register(categories, Layers.Category.TAIGA, 31);
        register(categories, Layers.Category.TAIGA, 158);
        register(categories, Layers.Category.TAIGA, 5);
        register(categories, Layers.Category.TAIGA, 19);
        register(categories, Layers.Category.TAIGA, 133);
    });

    private static <T extends Area, C extends BigContext<T>> AreaFactory<T> zoom(
        long seed, AreaTransformer1 parent, AreaFactory<T> area, int count, LongFunction<C> contextFactory
    ) {
        AreaFactory<T> areaFactory = area;

        for (int i = 0; i < count; i++) {
            areaFactory = parent.run(contextFactory.apply(seed + i), areaFactory);
        }

        return areaFactory;
    }

    private static <T extends Area, C extends BigContext<T>> AreaFactory<T> getDefaultLayer(
        boolean legacyBiomes, int biomeSize, int riverSize, LongFunction<C> contextFactory
    ) {
        AreaFactory<T> areaFactory = IslandLayer.INSTANCE.run(contextFactory.apply(1L));
        areaFactory = ZoomLayer.FUZZY.run(contextFactory.apply(2000L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(contextFactory.apply(1L), areaFactory);
        areaFactory = ZoomLayer.NORMAL.run(contextFactory.apply(2001L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(contextFactory.apply(2L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(contextFactory.apply(50L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(contextFactory.apply(70L), areaFactory);
        areaFactory = RemoveTooMuchOceanLayer.INSTANCE.run(contextFactory.apply(2L), areaFactory);
        AreaFactory<T> areaFactory2 = OceanLayer.INSTANCE.run(contextFactory.apply(2L));
        areaFactory2 = zoom(2001L, ZoomLayer.NORMAL, areaFactory2, 6, contextFactory);
        areaFactory = AddSnowLayer.INSTANCE.run(contextFactory.apply(2L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(contextFactory.apply(3L), areaFactory);
        areaFactory = AddEdgeLayer.CoolWarm.INSTANCE.run(contextFactory.apply(2L), areaFactory);
        areaFactory = AddEdgeLayer.HeatIce.INSTANCE.run(contextFactory.apply(2L), areaFactory);
        areaFactory = AddEdgeLayer.IntroduceSpecial.INSTANCE.run(contextFactory.apply(3L), areaFactory);
        areaFactory = ZoomLayer.NORMAL.run(contextFactory.apply(2002L), areaFactory);
        areaFactory = ZoomLayer.NORMAL.run(contextFactory.apply(2003L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(contextFactory.apply(4L), areaFactory);
        areaFactory = AddMushroomIslandLayer.INSTANCE.run(contextFactory.apply(5L), areaFactory);
        areaFactory = AddDeepOceanLayer.INSTANCE.run(contextFactory.apply(4L), areaFactory);
        areaFactory = zoom(1000L, ZoomLayer.NORMAL, areaFactory, 0, contextFactory);
        AreaFactory<T> areaFactory3 = areaFactory;
        areaFactory3 = zoom(1000L, ZoomLayer.NORMAL, areaFactory3, 0, contextFactory);
        areaFactory3 = RiverInitLayer.INSTANCE.run(contextFactory.apply(100L), areaFactory3);
        AreaFactory<T> areaFactory4 = areaFactory;
        areaFactory4 = new BiomeInitLayer(legacyBiomes).run(contextFactory.apply(200L), areaFactory4);
        areaFactory4 = RareBiomeLargeLayer.INSTANCE.run(contextFactory.apply(1001L), areaFactory4);
        areaFactory4 = zoom(1000L, ZoomLayer.NORMAL, areaFactory4, 2, contextFactory);
        areaFactory4 = BiomeEdgeLayer.INSTANCE.run(contextFactory.apply(1000L), areaFactory4);
        AreaFactory<T> areaFactory5 = areaFactory3;
        areaFactory5 = zoom(1000L, ZoomLayer.NORMAL, areaFactory5, 2, contextFactory);
        areaFactory4 = RegionHillsLayer.INSTANCE.run(contextFactory.apply(1000L), areaFactory4, areaFactory5);
        areaFactory3 = zoom(1000L, ZoomLayer.NORMAL, areaFactory3, 2, contextFactory);
        areaFactory3 = zoom(1000L, ZoomLayer.NORMAL, areaFactory3, riverSize, contextFactory);
        areaFactory3 = RiverLayer.INSTANCE.run(contextFactory.apply(1L), areaFactory3);
        areaFactory3 = SmoothLayer.INSTANCE.run(contextFactory.apply(1000L), areaFactory3);
        areaFactory4 = RareBiomeSpotLayer.INSTANCE.run(contextFactory.apply(1001L), areaFactory4);

        for (int i = 0; i < biomeSize; i++) {
            areaFactory4 = ZoomLayer.NORMAL.run(contextFactory.apply(1000 + i), areaFactory4);
            if (i == 0) {
                areaFactory4 = AddIslandLayer.INSTANCE.run(contextFactory.apply(3L), areaFactory4);
            }

            if (i == 1 || biomeSize == 1) {
                areaFactory4 = ShoreLayer.INSTANCE.run(contextFactory.apply(1000L), areaFactory4);
            }
        }

        areaFactory4 = SmoothLayer.INSTANCE.run(contextFactory.apply(1000L), areaFactory4);
        areaFactory4 = RiverMixerLayer.INSTANCE.run(contextFactory.apply(100L), areaFactory4, areaFactory3);
        return OceanMixerLayer.INSTANCE.run(contextFactory.apply(100L), areaFactory4, areaFactory2);
    }

    public static Layer getDefaultLayer(long seed, boolean legacyBiomes, int biomeSize, int riverSize) {
        int i = 25;
        AreaFactory<LazyArea> areaFactory = getDefaultLayer(legacyBiomes, biomeSize, riverSize, seedModifier -> new LazyAreaContext(25, seed, seedModifier));
        return new Layer(areaFactory);
    }

    /**
     * @return {@code true} if biomes are reported as the same biome or category.
     */
    public static boolean isSame(int left, int right) {
        return left == right ? true : CATEGORIES.get(left) == CATEGORIES.get(right);
    }

    private static void register(Int2IntOpenHashMap categories, Layers.Category category, int id) {
        categories.put(id, category.ordinal());
    }

    protected static boolean isOcean(int biome) {
        return biome == 44
            || biome == 45
            || biome == 0
            || biome == 46
            || biome == 10
            || biome == 47
            || biome == 48
            || biome == 24
            || biome == 49
            || biome == 50;
    }

    protected static boolean isShallowOcean(int biome) {
        return biome == 44 || biome == 45 || biome == 0 || biome == 46 || biome == 10;
    }

    enum Category {
        NONE,
        TAIGA,
        EXTREME_HILLS,
        JUNGLE,
        MESA,
        BADLANDS_PLATEAU,
        PLAINS,
        SAVANNA,
        ICY,
        BEACH,
        FOREST,
        OCEAN,
        DESERT,
        RIVER,
        SWAMP,
        MUSHROOM;
    }
}

