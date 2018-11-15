package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_3152949;
import net.minecraft.unmapped.C_7604176;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.EmeraldOreDecorator;

public abstract class FeatureDecorator<DC extends DecoratorConfiguration> {
    public static final FeatureDecorator<CountDecoratorConfiguration> f_0340796 = m_2586098(
        "count_heightmap", new CountHeightMapDecorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_9797737 = m_2586098(
        "count_top_solid", new CountTopSolidDecorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_1116800 = m_2586098(
        "count_heightmap_32", new CountHeightMap32Decorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_0467156 = m_2586098(
        "count_heightmap_double", new CountHeightMapDoubleDecorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_2043174 = m_2586098(
        "count_height_64", new CountHeight64Decorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<NoiseDecoratorConfiguration> f_0087368 = m_2586098(
        "noise_heightmap_32", new NoiseHeightMap32Decorator(NoiseDecoratorConfiguration::m_1998728)
    );
    public static final FeatureDecorator<NoiseDecoratorConfiguration> f_7751086 = m_2586098(
        "noise_heightmap_double", new NoiseHeightMapDoubleDecorator(NoiseDecoratorConfiguration::m_1998728)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_7270920 = m_2586098("nope", new NopeDecorator(NoneDecoratorConfiguration::m_1343128));
    public static final FeatureDecorator<ChanceDecoratorConfiguration> f_7298459 = m_2586098(
        "chance_heightmap", new ChanceHeightMapDecorator(ChanceDecoratorConfiguration::m_7322830)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> f_1582764 = m_2586098(
        "chance_heightmap_double", new ChanceHeightMapDoubleDecorator(ChanceDecoratorConfiguration::m_7322830)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> f_7132911 = m_2586098(
        "chance_passthrough", new ChancePassthroughDecorator(ChanceDecoratorConfiguration::m_7322830)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> f_7799764 = m_2586098(
        "chance_top_solid_heightmap", new ChanceTopSolidHeightMapDecorator(ChanceDecoratorConfiguration::m_7322830)
    );
    public static final FeatureDecorator<CountWithExtraChanceDecoratorConfiguration> f_1181768 = m_2586098(
        "count_extra_heightmap", new CountExtraHeightMapDecorator(CountWithExtraChanceDecoratorConfiguration::m_1189192)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> f_2263920 = m_2586098(
        "count_range", new CountRangeDecorator(CountRangeDecoratorConfiguration::m_8141887)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> f_4792853 = m_2586098(
        "count_biased_range", new CountBiasedRangeDecorator(CountRangeDecoratorConfiguration::m_8141887)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> f_5659889 = m_2586098(
        "count_very_biased_range", new CountVeryBiasedRangeDecorator(CountRangeDecoratorConfiguration::m_8141887)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> f_6184945 = m_2586098(
        "random_count_range", new RandomCountRangeDecorator(CountRangeDecoratorConfiguration::m_8141887)
    );
    public static final FeatureDecorator<ChanceRangeDecoratorConfiguration> f_2501323 = m_2586098(
        "chance_range", new ChanceRangeDecorator(ChanceRangeDecoratorConfiguration::m_4989581)
    );
    public static final FeatureDecorator<CountChanceDecoratorConfiguration> f_6342200 = m_2586098(
        "count_chance_heightmap", new CountChanceHeightMapDecorator(CountChanceDecoratorConfiguration::m_2485294)
    );
    public static final FeatureDecorator<CountChanceDecoratorConfiguration> f_7235401 = m_2586098(
        "count_chance_heightmap_double", new CountChanceHeightMapDoubleDecorator(CountChanceDecoratorConfiguration::m_2485294)
    );
    public static final FeatureDecorator<CountDepthDecoratorConfiguration> f_3609193 = m_2586098(
        "count_depth_average", new CountDepthAverageDecorator(CountDepthDecoratorConfiguration::m_7025407)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_4720087 = m_2586098(
        "top_solid_heightmap", new TopSolidHeightMapDecorator(NoneDecoratorConfiguration::m_1343128)
    );
    public static final FeatureDecorator<RangeDecoratorConfiguration> f_6304867 = m_2586098(
        "top_solid_heightmap_range", new TopSolidHeightMapRangeDecorator(RangeDecoratorConfiguration::m_3192576)
    );
    public static final FeatureDecorator<C_7604176> f_8862290 = m_2586098(
        "top_solid_heightmap_noise_biased", new TopSolidHeightMapNoiseBiasedDecorator(C_7604176::m_6226255)
    );
    public static final FeatureDecorator<CarvingMaskDecoratorConfiguration> f_5599137 = m_2586098(
        "carving_mask", new CarvingMaskDecorator(CarvingMaskDecoratorConfiguration::m_1009688)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_5249749 = m_2586098(
        "forest_rock", new ForestRockDecorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_8689479 = m_2586098(
        "hell_fire", new NetherFireDecorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_0284211 = m_2586098("magma", new MagmaDecorator(CountDecoratorConfiguration::m_2916695));
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_6404862 = m_2586098(
        "emerald_ore", new EmeraldOreDecorator(NoneDecoratorConfiguration::m_1343128)
    );
    public static final FeatureDecorator<LakeChanceDecoratorConfiguration> f_9202305 = m_2586098(
        "lava_lake", new LavaLakeDecorator(LakeChanceDecoratorConfiguration::m_3771526)
    );
    public static final FeatureDecorator<LakeChanceDecoratorConfiguration> f_8273670 = m_2586098(
        "water_lake", new WaterLakeDecorator(LakeChanceDecoratorConfiguration::m_3771526)
    );
    public static final FeatureDecorator<DungeonsDecoratorConfiguration> f_3524014 = m_2586098(
        "dungeons", new DungeonsDecorator(DungeonsDecoratorConfiguration::m_6981886)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_3976701 = m_2586098(
        "dark_oak_tree", new DarkOakTreeDecorator(NoneDecoratorConfiguration::m_1343128)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> f_8790824 = m_2586098(
        "iceberg", new IcebergDecorator(ChanceDecoratorConfiguration::m_7322830)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> f_5756107 = m_2586098(
        "light_gem_chance", new LightGemChanceDecorator(CountDecoratorConfiguration::m_2916695)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_7033990 = m_2586098(
        "end_island", new SmallEndIslandDecorator(NoneDecoratorConfiguration::m_1343128)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_4561208 = m_2586098(
        "chorus_plant", new ChorusPlantDecorator(NoneDecoratorConfiguration::m_1343128)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> f_2945433 = m_2586098(
        "end_gateway", new EndGatewayDecorator(NoneDecoratorConfiguration::m_1343128)
    );
    private final Function<Dynamic<?>, ? extends DC> f_4447086;

    private static <T extends DecoratorConfiguration, G extends FeatureDecorator<T>> G m_2586098(String string, G featureDecorator) {
        return Registry.register(Registry.f_0365020, string, featureDecorator);
    }

    public FeatureDecorator(Function<Dynamic<?>, ? extends DC> function) {
        this.f_4447086 = function;
    }

    public DC m_4166604(Dynamic<?> dynamic) {
        return (DC)this.f_4447086.apply(dynamic);
    }

    protected <FC extends Configuration> boolean m_7484339(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        DC decoratorConfiguration,
        C_3152949<FC> c_3152949
    ) {
        AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        this.place(worldAccess, abstractChunkGenerator, random, decoratorConfiguration, blockPos).forEach(blockPosx -> {
            boolean bl = c_3152949.m_4136252(worldAccess, abstractChunkGenerator, random, blockPosx);
            atomicBoolean.set(atomicBoolean.get() || bl);
        });
        return atomicBoolean.get();
    }

    public abstract Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        DC decoratorConfiguration,
        BlockPos blockPos
    );

    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "@" + Integer.toHexString(this.hashCode());
    }
}

