package net.minecraft.world.gen.carver;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.Configuration;

public interface WorldCarver<C extends Configuration> {
    boolean isStartChunk(BlockView blockView, Random random, int i, int j, C configuration);

    boolean carve(WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet, C configuration);
}

