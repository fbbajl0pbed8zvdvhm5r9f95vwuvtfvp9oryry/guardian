package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_62232938;
import net.minecraft.unmapped.C_80862044;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.EmeraldOreDecorator;

public abstract class FeatureDecorator<DC extends DecoratorConfiguration> {
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHTMAP = m_28015774(
        "count_heightmap", new CountHeightMapDecorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_TOP_SOLID = m_28015774(
        "count_top_solid", new CountTopSolidDecorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHTMAP_32 = m_28015774(
        "count_heightmap_32", new CountHeightMap32Decorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHTMAP_DOUBLE = m_28015774(
        "count_heightmap_double", new CountHeightMapDoubleDecorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> COUNT_HEIGHT_64 = m_28015774(
        "count_height_64", new CountHeight64Decorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<NoiseDecoratorConfiguration> NOISE_HEIGHTMAP_32 = m_28015774(
        "noise_heightmap_32", new NoiseHeightMap32Decorator(NoiseDecoratorConfiguration::m_71119109)
    );
    public static final FeatureDecorator<NoiseDecoratorConfiguration> NOISE_HEIGHTMAP_DOUBLE = m_28015774(
        "noise_heightmap_double", new NoiseHeightMapDoubleDecorator(NoiseDecoratorConfiguration::m_71119109)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> NOPE = m_28015774("nope", new NopeDecorator(NoneDecoratorConfiguration::m_55733027));
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_HEIGHTMAP = m_28015774(
        "chance_heightmap", new ChanceHeightMapDecorator(ChanceDecoratorConfiguration::m_38536520)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_HEIGHTMAP_DOUBLE = m_28015774(
        "chance_heightmap_double", new ChanceHeightMapDoubleDecorator(ChanceDecoratorConfiguration::m_38536520)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_PASSTHROUGH = m_28015774(
        "chance_passthrough", new ChancePassthroughDecorator(ChanceDecoratorConfiguration::m_38536520)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> CHANCE_TOP_SOLID_HEIGHTMAP = m_28015774(
        "chance_top_solid_heightmap", new ChanceTopSolidHeightMapDecorator(ChanceDecoratorConfiguration::m_38536520)
    );
    public static final FeatureDecorator<CountWithExtraChanceDecoratorConfiguration> COUNT_EXTRA_HEIGHTMAP = m_28015774(
        "count_extra_heightmap", new CountExtraHeightMapDecorator(CountWithExtraChanceDecoratorConfiguration::m_27633549)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> COUNT_RANGE = m_28015774(
        "count_range", new CountRangeDecorator(CountRangeDecoratorConfiguration::m_93315959)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> COUNT_BIASED_RANGE = m_28015774(
        "count_biased_range", new CountBiasedRangeDecorator(CountRangeDecoratorConfiguration::m_93315959)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> COUNT_VERY_BIASED_RANGE = m_28015774(
        "count_very_biased_range", new CountVeryBiasedRangeDecorator(CountRangeDecoratorConfiguration::m_93315959)
    );
    public static final FeatureDecorator<CountRangeDecoratorConfiguration> RANDOM_COUNT_RANGE = m_28015774(
        "random_count_range", new RandomCountRangeDecorator(CountRangeDecoratorConfiguration::m_93315959)
    );
    public static final FeatureDecorator<ChanceRangeDecoratorConfiguration> CHANCE_RANGE = m_28015774(
        "chance_range", new ChanceRangeDecorator(ChanceRangeDecoratorConfiguration::m_76807395)
    );
    public static final FeatureDecorator<CountChanceDecoratorConfiguration> COUNT_CHANCE_HEIGHTMAP = m_28015774(
        "count_chance_heightmap", new CountChanceHeightMapDecorator(CountChanceDecoratorConfiguration::m_38139748)
    );
    public static final FeatureDecorator<CountChanceDecoratorConfiguration> COUNT_CHANCE_HEIGHTMAP_DOUBLE = m_28015774(
        "count_chance_heightmap_double", new CountChanceHeightMapDoubleDecorator(CountChanceDecoratorConfiguration::m_38139748)
    );
    public static final FeatureDecorator<CountDepthDecoratorConfiguration> COUNT_DEPTH_AVERAGE = m_28015774(
        "count_depth_average", new CountDepthAverageDecorator(CountDepthDecoratorConfiguration::m_75208497)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> TOP_SOLID_HEIGHTMAP = m_28015774(
        "top_solid_heightmap", new TopSolidHeightMapDecorator(NoneDecoratorConfiguration::m_55733027)
    );
    public static final FeatureDecorator<RangeDecoratorConfiguration> TOP_SOLID_HEIGHTMAP_RANGE = m_28015774(
        "top_solid_heightmap_range", new TopSolidHeightMapRangeDecorator(RangeDecoratorConfiguration::m_66704339)
    );
    public static final FeatureDecorator<C_80862044> TOP_SOLID_HEIGHTMAP_NOISE_BIASED = m_28015774(
        "top_solid_heightmap_noise_biased", new TopSolidHeightMapNoiseBiasedDecorator(C_80862044::m_88410630)
    );
    public static final FeatureDecorator<CarvingMaskDecoratorConfiguration> CARVING_MASK = m_28015774(
        "carving_mask", new CarvingMaskDecorator(CarvingMaskDecoratorConfiguration::m_87139900)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> FOREST_ROCK = m_28015774(
        "forest_rock", new ForestRockDecorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> HELL_FIRE = m_28015774(
        "hell_fire", new NetherFireDecorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> MAGMA = m_28015774("magma", new MagmaDecorator(CountDecoratorConfiguration::m_89037210));
    public static final FeatureDecorator<NoneDecoratorConfiguration> EMERALD_ORE = m_28015774(
        "emerald_ore", new EmeraldOreDecorator(NoneDecoratorConfiguration::m_55733027)
    );
    public static final FeatureDecorator<LakeChanceDecoratorConfiguration> LAVA_LAKE = m_28015774(
        "lava_lake", new LavaLakeDecorator(LakeChanceDecoratorConfiguration::m_91621581)
    );
    public static final FeatureDecorator<LakeChanceDecoratorConfiguration> WATER_LAKE = m_28015774(
        "water_lake", new WaterLakeDecorator(LakeChanceDecoratorConfiguration::m_91621581)
    );
    public static final FeatureDecorator<DungeonsDecoratorConfiguration> DUNGEONS = m_28015774(
        "dungeons", new DungeonsDecorator(DungeonsDecoratorConfiguration::m_99542895)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> DARK_OAK_TREE = m_28015774(
        "dark_oak_tree", new DarkOakTreeDecorator(NoneDecoratorConfiguration::m_55733027)
    );
    public static final FeatureDecorator<ChanceDecoratorConfiguration> ICEBERG = m_28015774(
        "iceberg", new IcebergDecorator(ChanceDecoratorConfiguration::m_38536520)
    );
    public static final FeatureDecorator<CountDecoratorConfiguration> LIGHT_GEM_CHANCE = m_28015774(
        "light_gem_chance", new LightGemChanceDecorator(CountDecoratorConfiguration::m_89037210)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> END_ISLAND = m_28015774(
        "end_island", new SmallEndIslandDecorator(NoneDecoratorConfiguration::m_55733027)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> CHORUS_PLANT = m_28015774(
        "chorus_plant", new ChorusPlantDecorator(NoneDecoratorConfiguration::m_55733027)
    );
    public static final FeatureDecorator<NoneDecoratorConfiguration> END_GATEWAY = m_28015774(
        "end_gateway", new EndGatewayDecorator(NoneDecoratorConfiguration::m_55733027)
    );
    private final Function<Dynamic<?>, ? extends DC> f_12344386;

    private static <T extends DecoratorConfiguration, G extends FeatureDecorator<T>> G m_28015774(String string, G featureDecorator) {
        return Registry.register(Registry.DECORATOR, string, featureDecorator);
    }

    public FeatureDecorator(Function<Dynamic<?>, ? extends DC> function) {
        this.f_12344386 = function;
    }

    public DC m_60590349(Dynamic<?> dynamic) {
        return (DC)this.f_12344386.apply(dynamic);
    }

    protected <FC extends Configuration> boolean m_85131041(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        DC decoratorConfiguration,
        C_62232938<FC> c_62232938
    ) {
        AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        this.place(worldAccess, abstractChunkGenerator, random, decoratorConfiguration, blockPos).forEach(blockPosx -> {
            boolean bl = c_62232938.m_81244591(worldAccess, abstractChunkGenerator, random, blockPosx);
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

