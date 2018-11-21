package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class UnderwaterRavineWorldCarver extends RavineWorldCarver {
    public UnderwaterRavineWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function);
        this.replaceable = ImmutableSet.of(
            Blocks.STONE,
            Blocks.GRANITE,
            Blocks.DIORITE,
            Blocks.ANDESITE,
            Blocks.DIRT,
            Blocks.COARSE_DIRT,
            Blocks.PODZOL,
            Blocks.GRASS_BLOCK,
            Blocks.HARDENED_CLAY,
            Blocks.WHITE_TERRACOTTA,
            Blocks.ORANGE_TERRACOTTA,
            Blocks.MAGENTA_TERRACOTTA,
            Blocks.LIGHT_BLUE_TERRACOTTA,
            Blocks.YELLOW_TERRACOTTA,
            Blocks.LIME_TERRACOTTA,
            Blocks.PINK_TERRACOTTA,
            Blocks.GRAY_TERRACOTTA,
            Blocks.LIGHT_GRAY_TERRACOTTA,
            Blocks.CYAN_TERRACOTTA,
            Blocks.PURPLE_TERRACOTTA,
            Blocks.BLUE_TERRACOTTA,
            Blocks.BROWN_TERRACOTTA,
            Blocks.GREEN_TERRACOTTA,
            Blocks.RED_TERRACOTTA,
            Blocks.BLACK_TERRACOTTA,
            Blocks.SANDSTONE,
            Blocks.RED_SANDSTONE,
            Blocks.MYCELIUM,
            Blocks.SNOW_LAYER,
            Blocks.SAND,
            Blocks.GRAVEL,
            Blocks.WATER,
            Blocks.LAVA,
            Blocks.OBSIDIAN,
            Blocks.AIR,
            Blocks.CAVE_AIR
        );
    }

    @Override
    protected boolean hasLiquid(ChunkAccess chunkAccess, int i, int j, int k, int l, int m, int n, int o, int p) {
        return false;
    }

    @Override
    protected boolean m_61024140(
        ChunkAccess chunkAccess,
        BitSet bitSet,
        Random random,
        BlockPos.Mutable mutable,
        BlockPos.Mutable mutable2,
        BlockPos.Mutable mutable3,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        int o,
        int p,
        AtomicBoolean atomicBoolean
    ) {
        return UnderwaterCaveWorldCarver.m_77296065(this, chunkAccess, bitSet, random, mutable, i, j, k, l, m, n, o, p);
    }
}

