package net.minecraft.world.biome.layer;

import com.google.common.collect.ImmutableList;
import java.util.function.LongFunction;
import net.minecraft.unmapped.C_13340635;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.area.Area;
import net.minecraft.world.biome.area.AreaFactory;
import net.minecraft.world.biome.area.LazyArea;
import net.minecraft.world.biome.context.BigContext;
import net.minecraft.world.biome.context.LazyAreaContext;
import net.minecraft.world.biome.layer.traits.AreaTransformer1;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;

public class Layers {
    protected static final int WARM_OCEAN = Biome.getId(Biomes.WARM_OCEAN);
    protected static final int LUKEWARM_OCEAN = Biome.getId(Biomes.LUKEWARM_OCEAN);
    protected static final int OCEAN = Biome.getId(Biomes.OCEAN);
    protected static final int COLD_OCEAN = Biome.getId(Biomes.COLD_OCEAN);
    protected static final int FROZEN_OCEAN = Biome.getId(Biomes.FROZEN_OCEAN);
    protected static final int DEEP_WARM_OCEAN = Biome.getId(Biomes.DEEP_WARM_OCEAN);
    protected static final int DEEP_LUKEWARM_OCEAN = Biome.getId(Biomes.DEEP_LUKEWARM_OCEAN);
    protected static final int DEEP_OCEAN = Biome.getId(Biomes.DEEP_OCEAN);
    protected static final int DEEP_COLD_OCEAN = Biome.getId(Biomes.DEEP_COLD_OCEAN);
    protected static final int DEEP_FROZEN_OCEAN = Biome.getId(Biomes.DEEP_FROZEN_OCEAN);

    private static <T extends Area, C extends BigContext<T>> AreaFactory<T> zoom(
        long l, AreaTransformer1 areaTransformer1, AreaFactory<T> areaFactory, int i, LongFunction<C> longFunction
    ) {
        AreaFactory<T> areaFactory2 = areaFactory;

        for (int j = 0; j < i; j++) {
            areaFactory2 = areaTransformer1.run(longFunction.apply(l + j), areaFactory2);
        }

        return areaFactory2;
    }

    public static <T extends Area, C extends BigContext<T>> ImmutableList<AreaFactory<T>> init(
        WorldGeneratorType worldGeneratorType, OverworldGeneratorSettings overworldGeneratorSettings, LongFunction<C> longFunction
    ) {
        AreaFactory<T> areaFactory = IslandLayer.INSTANCE.run(longFunction.apply(1L));
        areaFactory = ZoomLayer.FUZZY.run(longFunction.apply(2000L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(longFunction.apply(1L), areaFactory);
        areaFactory = ZoomLayer.NORMAL.run(longFunction.apply(2001L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(longFunction.apply(2L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(longFunction.apply(50L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(longFunction.apply(70L), areaFactory);
        areaFactory = RemoveTooMuchOceanLayer.INSTANCE.run(longFunction.apply(2L), areaFactory);
        AreaFactory<T> areaFactory2 = areaFactory;
        areaFactory2 = OceanLayer.INSTANCE.run(longFunction.apply(2L), areaFactory2);
        areaFactory2 = zoom(2001L, ZoomLayer.NORMAL, areaFactory2, 2, longFunction);
        areaFactory2 = C_13340635.C_94738835.INSTANCE.run(longFunction.apply(2L), areaFactory2);
        areaFactory2 = C_13340635.C_66401127.INSTANCE.run(longFunction.apply(2L), areaFactory2);
        areaFactory2 = zoom(2001L, ZoomLayer.NORMAL, areaFactory2, 2, longFunction);
        areaFactory2 = C_13340635.C_29184711.INSTANCE.run(longFunction.apply(2L), areaFactory2);
        areaFactory2 = zoom(2001L, ZoomLayer.NORMAL, areaFactory2, 5, longFunction);
        areaFactory = AddSnowLayer.INSTANCE.run(longFunction.apply(2L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(longFunction.apply(3L), areaFactory);
        areaFactory = AddEdgeLayer.CoolWarm.INSTANCE.run(longFunction.apply(2L), areaFactory);
        areaFactory = AddEdgeLayer.HeatIce.INSTANCE.run(longFunction.apply(2L), areaFactory);
        areaFactory = AddEdgeLayer.IntroduceSpecial.INSTANCE.run(longFunction.apply(3L), areaFactory);
        areaFactory = ZoomLayer.NORMAL.run(longFunction.apply(2002L), areaFactory);
        areaFactory = ZoomLayer.NORMAL.run(longFunction.apply(2003L), areaFactory);
        areaFactory = AddIslandLayer.INSTANCE.run(longFunction.apply(4L), areaFactory);
        areaFactory = AddMushroomIslandLayer.INSTANCE.run(longFunction.apply(5L), areaFactory);
        areaFactory = AddDeepOceanLayer.INSTANCE.run(longFunction.apply(4L), areaFactory);
        areaFactory = zoom(1000L, ZoomLayer.NORMAL, areaFactory, 0, longFunction);
        int i = 4;
        int j = i;
        if (overworldGeneratorSettings != null) {
            i = overworldGeneratorSettings.getBiomeSize();
            j = overworldGeneratorSettings.getRiverSize();
        }

        if (worldGeneratorType == WorldGeneratorType.LARGE_BIOMES) {
            i = 6;
        }

        AreaFactory<T> areaFactory3 = areaFactory;
        areaFactory3 = zoom(1000L, ZoomLayer.NORMAL, areaFactory3, 0, longFunction);
        areaFactory3 = RiverInitLayer.INSTANCE.run(longFunction.apply(100L), areaFactory3);
        AreaFactory<T> areaFactory4 = areaFactory;
        areaFactory4 = new BiomeInitLayer(worldGeneratorType, overworldGeneratorSettings).run(longFunction.apply(200L), areaFactory4);
        areaFactory4 = zoom(1000L, ZoomLayer.NORMAL, areaFactory4, 2, longFunction);
        areaFactory4 = BiomeEdgeLayer.INSTANCE.run(longFunction.apply(1000L), areaFactory4);
        AreaFactory<T> areaFactory5 = areaFactory3;
        areaFactory5 = zoom(1000L, ZoomLayer.NORMAL, areaFactory5, 2, longFunction);
        areaFactory4 = RegionHillsLayer.INSTANCE.run(longFunction.apply(1000L), areaFactory4, areaFactory5);
        areaFactory3 = zoom(1000L, ZoomLayer.NORMAL, areaFactory3, 2, longFunction);
        areaFactory3 = zoom(1000L, ZoomLayer.NORMAL, areaFactory3, j, longFunction);
        areaFactory3 = RiverLayer.INSTANCE.run(longFunction.apply(1L), areaFactory3);
        areaFactory3 = SmoothLayer.INSTANCE.run(longFunction.apply(1000L), areaFactory3);
        areaFactory4 = AddSunflowerPlainsLayer.INSTANCE.run(longFunction.apply(1001L), areaFactory4);

        for (int k = 0; k < i; k++) {
            areaFactory4 = ZoomLayer.NORMAL.run(longFunction.apply(1000 + k), areaFactory4);
            if (k == 0) {
                areaFactory4 = AddIslandLayer.INSTANCE.run(longFunction.apply(3L), areaFactory4);
            }

            if (k == 1 || i == 1) {
                areaFactory4 = ShoreLayer.INSTANCE.run(longFunction.apply(1000L), areaFactory4);
            }
        }

        areaFactory4 = SmoothLayer.INSTANCE.run(longFunction.apply(1000L), areaFactory4);
        areaFactory4 = RiverMixerLayer.INSTANCE.run(longFunction.apply(100L), areaFactory4, areaFactory3);
        areaFactory4 = OceanMixerLayer.INSTANCE.run(longFunction.apply(100L), areaFactory4, areaFactory2);
        AreaFactory<T> areaFactory6 = areaFactory4;
        AreaFactory<T> areaFactory7 = VoronoiZoomLayer.INSTANCE.run(longFunction.apply(10L), areaFactory4);
        return ImmutableList.of(areaFactory4, areaFactory7, areaFactory6);
    }

    public static Layer[] init(long l, WorldGeneratorType worldGeneratorType, OverworldGeneratorSettings overworldGeneratorSettings) {
        int i = 1;
        int[] is = new int[1];
        ImmutableList<AreaFactory<LazyArea>> immutableList = init(worldGeneratorType, overworldGeneratorSettings, m -> {
            is[0]++;
            return new LazyAreaContext(1, is[0], l, m);
        });
        Layer layer = new Layer(immutableList.get(0));
        Layer layer2 = new Layer(immutableList.get(1));
        Layer layer3 = new Layer(immutableList.get(2));
        return new Layer[]{layer, layer2, layer3};
    }

    public static boolean isSame(int i, int j) {
        if (i == j) {
            return true;
        } else {
            Biome biome = Biome.byId(i);
            Biome biome2 = Biome.byId(j);
            if (biome == null || biome2 == null) {
                return false;
            } else if (biome != Biomes.MESA_ROCK && biome != Biomes.MESA_CLEAR_ROCK) {
                return biome.getBiomeCategory() != Biome.BiomeCategory.NONE
                        && biome2.getBiomeCategory() != Biome.BiomeCategory.NONE
                        && biome.getBiomeCategory() == biome2.getBiomeCategory()
                    ? true
                    : biome == biome2;
            } else {
                return biome2 == Biomes.MESA_ROCK || biome2 == Biomes.MESA_CLEAR_ROCK;
            }
        }
    }

    protected static boolean isOcean(int i) {
        return i == WARM_OCEAN
            || i == LUKEWARM_OCEAN
            || i == OCEAN
            || i == COLD_OCEAN
            || i == FROZEN_OCEAN
            || i == DEEP_WARM_OCEAN
            || i == DEEP_LUKEWARM_OCEAN
            || i == DEEP_OCEAN
            || i == DEEP_COLD_OCEAN
            || i == DEEP_FROZEN_OCEAN;
    }

    protected static boolean isShallowOcean(int i) {
        return i == WARM_OCEAN || i == LUKEWARM_OCEAN || i == OCEAN || i == COLD_OCEAN || i == FROZEN_OCEAN;
    }
}

