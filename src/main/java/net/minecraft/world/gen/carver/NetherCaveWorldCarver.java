package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class NetherCaveWorldCarver extends CaveWorldCarver {
    public NetherCaveWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function, 128);
        this.replaceable = ImmutableSet.of(
            Blocks.STONE,
            Blocks.GRANITE,
            Blocks.DIORITE,
            Blocks.ANDESITE,
            Blocks.DIRT,
            Blocks.COARSE_DIRT,
            Blocks.PODZOL,
            Blocks.GRASS_BLOCK,
            Blocks.NETHERRACK
        );
        this.liquids = ImmutableSet.of(Fluids.LAVA, Fluids.WATER);
    }

    @Override
    protected int m_37456234() {
        return 10;
    }

    @Override
    protected float m_41072564(Random random) {
        return (random.nextFloat() * 2.0F + random.nextFloat()) * 2.0F;
    }

    @Override
    protected double m_20883929() {
        return 5.0;
    }

    @Override
    protected int m_83811379(Random random) {
        return random.nextInt(this.f_27918697);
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
        int q = n | p << 4 | o << 8;
        if (bitSet.get(q)) {
            return false;
        }

        bitSet.set(q);
        mutable.set(l, o, m);
        if (this.canReplace(chunkAccess.getBlockState(mutable))) {
            BlockState blockState;
            if (o <= 31) {
                blockState = LAVA.getLegacyBlockState();
            } else {
                blockState = CAVE_AIR;
            }

            chunkAccess.setBlockState(mutable, blockState, false);
            return true;
        } else {
            return false;
        }
    }
}

