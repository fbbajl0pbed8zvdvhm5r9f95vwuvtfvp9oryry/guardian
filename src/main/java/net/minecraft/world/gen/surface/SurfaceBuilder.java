package net.minecraft.world.gen.surface;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.ErodedBadlandsSurfaceBuilder;

public abstract class SurfaceBuilder<C extends SurfaceBuilderConfiguration> {
    public static final BlockState f_9856852 = Blocks.AIR.defaultState();
    public static final BlockState f_5466984 = Blocks.DIRT.defaultState();
    public static final BlockState f_2628786 = Blocks.GRASS_BLOCK.defaultState();
    public static final BlockState f_3486028 = Blocks.PODZOL.defaultState();
    public static final BlockState f_4974765 = Blocks.GRAVEL.defaultState();
    public static final BlockState f_5573588 = Blocks.STONE.defaultState();
    public static final BlockState f_1441788 = Blocks.COARSE_DIRT.defaultState();
    public static final BlockState f_7925149 = Blocks.SAND.defaultState();
    public static final BlockState f_5010357 = Blocks.RED_SAND.defaultState();
    public static final BlockState f_7245383 = Blocks.WHITE_TERRACOTTA.defaultState();
    public static final BlockState f_2924730 = Blocks.MYCELIUM.defaultState();
    public static final BlockState f_3353952 = Blocks.NETHERRACK.defaultState();
    public static final BlockState f_9600249 = Blocks.END_STONE.defaultState();
    public static final BaseSurfaceBuilderConfiguration f_4165784 = new BaseSurfaceBuilderConfiguration(f_9856852, f_9856852, f_9856852);
    public static final BaseSurfaceBuilderConfiguration f_4516208 = new BaseSurfaceBuilderConfiguration(f_3486028, f_5466984, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_2238697 = new BaseSurfaceBuilderConfiguration(f_4974765, f_4974765, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_9995706 = new BaseSurfaceBuilderConfiguration(f_2628786, f_5466984, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_7623201 = new BaseSurfaceBuilderConfiguration(f_5466984, f_5466984, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_1943709 = new BaseSurfaceBuilderConfiguration(f_5573588, f_5573588, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_4666412 = new BaseSurfaceBuilderConfiguration(f_1441788, f_5466984, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_0798409 = new BaseSurfaceBuilderConfiguration(f_7925149, f_7925149, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_9529570 = new BaseSurfaceBuilderConfiguration(f_2628786, f_5466984, f_7925149);
    public static final BaseSurfaceBuilderConfiguration f_3364652 = new BaseSurfaceBuilderConfiguration(f_7925149, f_7925149, f_7925149);
    public static final BaseSurfaceBuilderConfiguration f_9790035 = new BaseSurfaceBuilderConfiguration(f_5010357, f_7245383, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_8460401 = new BaseSurfaceBuilderConfiguration(f_2924730, f_5466984, f_4974765);
    public static final BaseSurfaceBuilderConfiguration f_0045717 = new BaseSurfaceBuilderConfiguration(f_3353952, f_3353952, f_3353952);
    public static final BaseSurfaceBuilderConfiguration f_3536978 = new BaseSurfaceBuilderConfiguration(f_9600249, f_9600249, f_9600249);
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_1836921 = m_8200702(
        "default", new DefaultSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_8201093 = m_8200702(
        "mountain", new MountainSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_6700325 = m_8200702(
        "shattered_savanna", new ShatteredSavannaSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_8902424 = m_8200702(
        "gravelly_mountain", new GravellyMountainSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_6852827 = m_8200702(
        "giant_tree_taiga", new GiantTreeTaigaSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_3355288 = m_8200702(
        "swamp", new SwampSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_2216886 = m_8200702(
        "badlands", new BadlandsSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_1900311 = m_8200702(
        "wooded_badlands", new WoodedBadlandsSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_4794587 = m_8200702(
        "eroded_badlands", new ErodedBadlandsSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_5502787 = m_8200702(
        "frozen_ocean", new FrozenOceanSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_8718852 = m_8200702(
        "nether", new NetherSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> f_6288549 = m_8200702(
        "nope", new NopeSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_5279126)
    );
    private final Function<Dynamic<?>, ? extends C> f_2628626;

    private static <C extends SurfaceBuilderConfiguration, F extends SurfaceBuilder<C>> F m_8200702(String string, F surfaceBuilder) {
        return Registry.register(Registry.f_3889603, string, surfaceBuilder);
    }

    public SurfaceBuilder(Function<Dynamic<?>, ? extends C> function) {
        this.f_2628626 = function;
    }

    public abstract void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        C surfaceBuilderConfiguration
    );

    public void prepare(long l) {
    }
}

