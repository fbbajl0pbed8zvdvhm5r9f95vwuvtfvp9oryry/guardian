package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class UnderwaterCaveWorldCarver extends CaveWorldCarver {
    public UnderwaterCaveWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function, 256);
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
            Blocks.CAVE_AIR,
            Blocks.PACKED_ICE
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
        return m_77296065(this, chunkAccess, bitSet, random, mutable, i, j, k, l, m, n, o, p);
    }

    protected static boolean m_77296065(
        AbstractWorldCarver<?> abstractWorldCarver,
        ChunkAccess chunkAccess,
        BitSet bitSet,
        Random random,
        BlockPos.Mutable mutable,
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        int o,
        int p
    ) {
        if (o >= i) {
            return false;
        }

        int q = n | p << 4 | o << 8;
        if (bitSet.get(q)) {
            return false;
        }

        bitSet.set(q);
        mutable.set(l, o, m);
        BlockState blockState = chunkAccess.getBlockState(mutable);
        if (!abstractWorldCarver.canReplace(blockState)) {
            return false;
        }

        if (o == 10) {
            float f = random.nextFloat();
            if (f < 0.25) {
                chunkAccess.setBlockState(mutable, Blocks.MAGMA.defaultState(), false);
                chunkAccess.getBlockTicks().scheduleTick(mutable, Blocks.MAGMA, 0);
            } else {
                chunkAccess.setBlockState(mutable, Blocks.OBSIDIAN.defaultState(), false);
            }

            return true;
        } else {
            if (o < 10) {
                chunkAccess.setBlockState(mutable, Blocks.LAVA.defaultState(), false);
                return false;
            }

            boolean bl = false;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int r = l + direction.getOffsetX();
                int s = m + direction.getOffsetZ();
                if (r >> 4 != j || s >> 4 != k || chunkAccess.getBlockState(mutable.set(r, o, s)).isAir()) {
                    chunkAccess.setBlockState(mutable, WATER.getLegacyBlockState(), false);
                    chunkAccess.getFluidTicks().scheduleTick(mutable, WATER.getFluid(), 0);
                    bl = true;
                    break;
                }
            }

            mutable.set(l, o, m);
            if (!bl) {
                chunkAccess.setBlockState(mutable, WATER.getLegacyBlockState(), false);
                return true;
            } else {
                return true;
            }
        }
    }
}

