package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_94348168;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public abstract class AbstractWorldCarver<C extends C_94348168> {
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> CAVE = m_32815244(
        "cave", new CaveWorldCarver(ProbabilityFeatureConfiguration::m_03790762, 256)
    );
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> HELL_CAVE = m_32815244(
        "hell_cave", new NetherCaveWorldCarver(ProbabilityFeatureConfiguration::m_03790762)
    );
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> CANYON = m_32815244(
        "canyon", new RavineWorldCarver(ProbabilityFeatureConfiguration::m_03790762)
    );
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> UNDERWATER_CANYON = m_32815244(
        "underwater_canyon", new UnderwaterRavineWorldCarver(ProbabilityFeatureConfiguration::m_03790762)
    );
    public static final AbstractWorldCarver<ProbabilityFeatureConfiguration> UNDERWATER_CAVE = m_32815244(
        "underwater_cave", new UnderwaterCaveWorldCarver(ProbabilityFeatureConfiguration::m_03790762)
    );
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultState();
    protected static final FluidState WATER = Fluids.WATER.defaultState();
    protected static final FluidState LAVA = Fluids.LAVA.defaultState();
    protected Set<Block> replaceable = ImmutableSet.of(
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
        Blocks.PACKED_ICE
    );
    protected Set<Fluid> liquids = ImmutableSet.of(Fluids.WATER);
    private final Function<Dynamic<?>, ? extends C> f_21693815;
    protected final int f_27918697;

    private static <C extends C_94348168, F extends AbstractWorldCarver<C>> F m_32815244(String string, F abstractWorldCarver) {
        return Registry.register(Registry.CARVER, string, abstractWorldCarver);
    }

    public AbstractWorldCarver(Function<Dynamic<?>, ? extends C> function, int i) {
        this.f_21693815 = function;
        this.f_27918697 = i;
    }

    public int getRange() {
        return 4;
    }

    protected boolean m_40578188(ChunkAccess chunkAccess, long l, int i, int j, int k, double d, double e, double f, double g, double h, BitSet bitSet) {
        Random random = new Random(l + j + k);
        double m = j * 16 + 8;
        double n = k * 16 + 8;
        if (!(d < m - 16.0 - g * 2.0) && !(f < n - 16.0 - g * 2.0) && !(d > m + 16.0 + g * 2.0) && !(f > n + 16.0 + g * 2.0)) {
            int o = Math.max(MathHelper.floor(d - g) - j * 16 - 1, 0);
            int p = Math.min(MathHelper.floor(d + g) - j * 16 + 1, 16);
            int q = Math.max(MathHelper.floor(e - h) - 1, 1);
            int r = Math.min(MathHelper.floor(e + h) + 1, this.f_27918697 - 8);
            int s = Math.max(MathHelper.floor(f - g) - k * 16 - 1, 0);
            int t = Math.min(MathHelper.floor(f + g) - k * 16 + 1, 16);
            if (this.hasLiquid(chunkAccess, j, k, o, p, q, r, s, t)) {
                return false;
            }

            boolean bl = false;
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            BlockPos.Mutable mutable2 = new BlockPos.Mutable();
            BlockPos.Mutable mutable3 = new BlockPos.Mutable();

            for (int u = o; u < p; u++) {
                int v = u + j * 16;
                double w = (v + 0.5 - d) / g;

                for (int x = s; x < t; x++) {
                    int y = x + k * 16;
                    double z = (y + 0.5 - f) / g;
                    if (!(w * w + z * z >= 1.0)) {
                        AtomicBoolean atomicBoolean = new AtomicBoolean(false);

                        for (int ab = r; ab > q; ab--) {
                            double bb = (ab - 0.5 - e) / h;
                            if (!this.m_07522172(w, bb, z, ab)) {
                                bl |= this.m_61024140(chunkAccess, bitSet, random, mutable, mutable2, mutable3, i, j, k, v, y, u, ab, x, atomicBoolean);
                            }
                        }
                    }
                }
            }

            return bl;
        } else {
            return false;
        }
    }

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
        BlockState blockState = chunkAccess.getBlockState(mutable);
        BlockState blockState2 = chunkAccess.getBlockState(mutable2.set(mutable).move(Direction.UP));
        if (blockState.getBlock() == Blocks.GRASS_BLOCK || blockState.getBlock() == Blocks.MYCELIUM) {
            atomicBoolean.set(true);
        }

        if (!this.canReplace(blockState, blockState2)) {
            return false;
        }

        if (o < 11) {
            chunkAccess.setBlockState(mutable, LAVA.getLegacyBlockState(), false);
        } else {
            chunkAccess.setBlockState(mutable, CAVE_AIR, false);
            if (atomicBoolean.get()) {
                mutable3.set(mutable).move(Direction.DOWN);
                if (chunkAccess.getBlockState(mutable3).getBlock() == Blocks.DIRT) {
                    chunkAccess.setBlockState(mutable3, chunkAccess.m_60829861(mutable).getSurfaceBuilderConfig().getTopMaterial(), false);
                }
            }
        }

        return true;
    }

    public abstract boolean m_54961021(ChunkAccess chunkAccess, Random random, int i, int j, int k, int l, int m, BitSet bitSet, C c_94348168);

    public abstract boolean m_01875942(Random random, int i, int j, C c_94348168);

    protected boolean canReplace(BlockState blockState) {
        return this.replaceable.contains(blockState.getBlock());
    }

    protected boolean canReplace(BlockState blockState, BlockState blockState2) {
        Block block = blockState.getBlock();
        return this.canReplace(blockState) || (block == Blocks.SAND || block == Blocks.GRAVEL) && !blockState2.getFluidState().is(FluidTags.WATER);
    }

    protected boolean hasLiquid(ChunkAccess chunkAccess, int i, int j, int k, int l, int m, int n, int o, int p) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int q = k; q < l; q++) {
            for (int r = o; r < p; r++) {
                for (int s = m - 1; s <= n + 1; s++) {
                    if (this.liquids.contains(chunkAccess.getFluidState(mutable.set(q + i * 16, s, r + j * 16)).getFluid())) {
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
        return m * m + n * n - o * o <= p * p;
    }

    protected abstract boolean m_07522172(double d, double e, double f, int i);
}

