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
    public static final BlockState f_26513629 = Blocks.AIR.defaultState();
    public static final BlockState f_85609256 = Blocks.DIRT.defaultState();
    public static final BlockState f_26367199 = Blocks.GRASS_BLOCK.defaultState();
    public static final BlockState f_28406798 = Blocks.PODZOL.defaultState();
    public static final BlockState f_12769369 = Blocks.GRAVEL.defaultState();
    public static final BlockState f_76553761 = Blocks.STONE.defaultState();
    public static final BlockState f_33016547 = Blocks.COARSE_DIRT.defaultState();
    public static final BlockState f_36588328 = Blocks.SAND.defaultState();
    public static final BlockState f_92906772 = Blocks.RED_SAND.defaultState();
    public static final BlockState f_65408027 = Blocks.WHITE_TERRACOTTA.defaultState();
    public static final BlockState f_49841709 = Blocks.MYCELIUM.defaultState();
    public static final BlockState f_99075773 = Blocks.NETHERRACK.defaultState();
    public static final BlockState f_34217486 = Blocks.END_STONE.defaultState();
    public static final BaseSurfaceBuilderConfiguration f_92280469 = new BaseSurfaceBuilderConfiguration(f_26513629, f_26513629, f_26513629);
    public static final BaseSurfaceBuilderConfiguration f_88276469 = new BaseSurfaceBuilderConfiguration(f_28406798, f_85609256, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_85717400 = new BaseSurfaceBuilderConfiguration(f_12769369, f_12769369, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_77141475 = new BaseSurfaceBuilderConfiguration(f_26367199, f_85609256, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_80416483 = new BaseSurfaceBuilderConfiguration(f_85609256, f_85609256, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_67926921 = new BaseSurfaceBuilderConfiguration(f_76553761, f_76553761, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_37946188 = new BaseSurfaceBuilderConfiguration(f_33016547, f_85609256, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_49771669 = new BaseSurfaceBuilderConfiguration(f_36588328, f_36588328, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_03506594 = new BaseSurfaceBuilderConfiguration(f_26367199, f_85609256, f_36588328);
    public static final BaseSurfaceBuilderConfiguration f_90422928 = new BaseSurfaceBuilderConfiguration(f_36588328, f_36588328, f_36588328);
    public static final BaseSurfaceBuilderConfiguration f_26754077 = new BaseSurfaceBuilderConfiguration(f_92906772, f_65408027, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_53243563 = new BaseSurfaceBuilderConfiguration(f_49841709, f_85609256, f_12769369);
    public static final BaseSurfaceBuilderConfiguration f_84799497 = new BaseSurfaceBuilderConfiguration(f_99075773, f_99075773, f_99075773);
    public static final BaseSurfaceBuilderConfiguration f_47003008 = new BaseSurfaceBuilderConfiguration(f_34217486, f_34217486, f_34217486);
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> DEFAULT = m_63684660(
        "default", new DefaultSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> MOUNTAIN = m_63684660(
        "mountain", new MountainSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> SHATTERED_SAVANNA = m_63684660(
        "shattered_savanna", new ShatteredSavannaSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> GRAVELLY_MOUNTAIN = m_63684660(
        "gravelly_mountain", new GravellyMountainSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> GIANT_TREE_TAIGA = m_63684660(
        "giant_tree_taiga", new GiantTreeTaigaSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> SWAMP = m_63684660(
        "swamp", new SwampSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> BADLANDS = m_63684660(
        "badlands", new BadlandsSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> WOODED_BADLANDS = m_63684660(
        "wooded_badlands", new WoodedBadlandsSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> ERODED_BADLANDS = m_63684660(
        "eroded_badlands", new ErodedBadlandsSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> FROZEN_OCEAN = m_63684660(
        "frozen_ocean", new FrozenOceanSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> NETHER = m_63684660(
        "nether", new NetherSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    public static final SurfaceBuilder<BaseSurfaceBuilderConfiguration> NOPE = m_63684660(
        "nope", new NopeSurfaceBuilder(BaseSurfaceBuilderConfiguration::m_22098899)
    );
    private final Function<Dynamic<?>, ? extends C> f_30623074;

    private static <C extends SurfaceBuilderConfiguration, F extends SurfaceBuilder<C>> F m_63684660(String string, F surfaceBuilder) {
        return Registry.register(Registry.SURFACE_BUILDER, string, surfaceBuilder);
    }

    public SurfaceBuilder(Function<Dynamic<?>, ? extends C> function) {
        this.f_30623074 = function;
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

