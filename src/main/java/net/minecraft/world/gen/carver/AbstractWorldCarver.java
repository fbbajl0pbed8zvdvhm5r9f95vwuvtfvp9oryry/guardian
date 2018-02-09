package net.minecraft.world.gen.carver;

import com.google.common.collect.Sets;
import java.util.BitSet;
import java.util.Collections;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.Configuration;

public abstract class AbstractWorldCarver<C extends Configuration> {
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultState();
    protected static final BlockState WATER = Blocks.WATER.defaultState();
    protected static final BlockState FLOWING_WATER = Blocks.FLOWING_WATER.defaultState();
    protected static final BlockState LAVA = Blocks.LAVA.defaultState();
    protected static final BlockState FLOWING_LAVA = Blocks.FLOWING_LAVA.defaultState();
    protected Set<Block> replaceable = Sets.newIdentityHashSet();
    protected Set<Block> liquids = Sets.newIdentityHashSet();

    public AbstractWorldCarver() {
        Collections.addAll(
            this.replaceable,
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
            Blocks.SNOW_LAYER
        );
    }

    public int getRange() {
        return 4;
    }

    public boolean m_50809553(WorldAccess worldAccess, Random random, int i, int j) {
        return random.nextFloat() <= this.m_64395731();
    }

    protected abstract float m_64395731();

    protected abstract boolean carve(WorldAccess worldAccess, int i, int j, double d, double e, double f, double g, double h, BitSet bitSet);

    public abstract boolean m_51978137(WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet);

    protected boolean m_67518163(BlockState blockState) {
        return this.liquids.contains(blockState.getBlock());
    }

    protected boolean canReplace(BlockState blockState) {
        return this.replaceable.contains(blockState.getBlock());
    }

    protected boolean canReplace(BlockState blockState, BlockState blockState2) {
        Block block = blockState.getBlock();
        return this.canReplace(blockState) || (block == Blocks.SAND || block == Blocks.GRAVEL) && blockState2.getMaterial() != Material.WATER;
    }

    protected boolean hasLiquid(WorldAccess worldAccess, int i, int j, int k, int l, int m, int n, int o, int p) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int q = k; q < l; q++) {
            for (int r = o; r < p; r++) {
                for (int s = m - 1; s <= n + 1; s++) {
                    if (this.m_67518163(worldAccess.getBlockState(mutable.set(q + i * 16, s, r + j * 16)))) {
                        return true;
                    }

                    if (s != n + 1 && !this.isEdge(k, l, o, p, q, r)) {
                        s = n;
                    }
                }
            }
        }

        return false;
    }

    private boolean isEdge(int i, int j, int k, int l, int m, int n) {
        return m == i || m == j - 1 || n == k || n == l - 1;
    }

    protected boolean canReach(int i, int j, double d, double e, int k, int l, float f) {
        double g = i * 16 + 8;
        double h = j * 16 + 8;
        double m = d - g;
        double n = e - h;
        double o = l - k;
        double p = f + 2.0F + 16.0F;
        return !(m * m + n * n - o * o > p * p);
    }
}

