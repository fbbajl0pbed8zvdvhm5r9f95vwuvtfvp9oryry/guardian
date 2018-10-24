package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class UnderwaterRavineWorldCarver extends RavineWorldCarver {
    private final float[] buffer = new float[1024];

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
    public boolean m_25853576(BlockView blockView, Random random, int i, int j, ProbabilityFeatureConfiguration probabilityFeatureConfiguration) {
        return random.nextFloat() <= probabilityFeatureConfiguration.probability;
    }

    @Override
    protected boolean carve(WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, double g, double h, BitSet bitSet) {
        Random random = new Random(l + i + j);
        double k = i * 16 + 8;
        double m = j * 16 + 8;
        if (!(d < k - 16.0 - g * 2.0) && !(f < m - 16.0 - g * 2.0) && !(d > k + 16.0 + g * 2.0) && !(f > m + 16.0 + g * 2.0)) {
            int n = Math.max(MathHelper.floor(d - g) - i * 16 - 1, 0);
            int o = Math.min(MathHelper.floor(d + g) - i * 16 + 1, 16);
            int p = Math.max(MathHelper.floor(e - h) - 1, 1);
            int q = Math.min(MathHelper.floor(e + h) + 1, 248);
            int r = Math.max(MathHelper.floor(f - g) - j * 16 - 1, 0);
            int s = Math.min(MathHelper.floor(f + g) - j * 16 + 1, 16);
            if (n <= o && p <= q && r <= s) {
                boolean bl = false;
                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int t = n; t < o; t++) {
                    int u = t + i * 16;
                    double v = (u + 0.5 - d) / g;

                    for (int w = r; w < s; w++) {
                        int x = w + j * 16;
                        double y = (x + 0.5 - f) / g;
                        if (v * v + y * y < 1.0) {
                            for (int z = q; z > p; z--) {
                                double ab = (z - 1 + 0.5 - e) / h;
                                if ((v * v + y * y) * this.buffer[z - 1] + ab * ab / 6.0 < 1.0 && z < worldAccess.getSeaLevel()) {
                                    int bb = t | w << 4 | z << 8;
                                    if (!bitSet.get(bb)) {
                                        bitSet.set(bb);
                                        mutable.set(u, z, x);
                                        BlockState blockState = worldAccess.getBlockState(mutable);
                                        if (this.canReplace(blockState)) {
                                            if (z == 10) {
                                                float cb = random.nextFloat();
                                                if (cb < 0.25) {
                                                    worldAccess.setBlockState(mutable, Blocks.MAGMA.defaultState(), 2);
                                                    worldAccess.getBlockTicks().scheduleTick(mutable, Blocks.MAGMA, 0);
                                                    bl = true;
                                                } else {
                                                    worldAccess.setBlockState(mutable, Blocks.OBSIDIAN.defaultState(), 2);
                                                    bl = true;
                                                }
                                            } else if (z < 10) {
                                                worldAccess.setBlockState(mutable, Blocks.LAVA.defaultState(), 2);
                                            } else {
                                                boolean bl2 = false;

                                                for (Direction direction : Direction.Plane.HORIZONTAL) {
                                                    BlockState blockState2 = worldAccess.getBlockState(
                                                        mutable.set(u + direction.getOffsetX(), z, x + direction.getOffsetZ())
                                                    );
                                                    if (blockState2.isAir()) {
                                                        worldAccess.setBlockState(mutable, WATER.getLegacyBlockState(), 2);
                                                        worldAccess.getFluidTicks().scheduleTick(mutable, WATER.getFluid(), 0);
                                                        bl = true;
                                                        bl2 = true;
                                                        break;
                                                    }
                                                }

                                                mutable.set(u, z, x);
                                                if (!bl2) {
                                                    worldAccess.setBlockState(mutable, WATER.getLegacyBlockState(), 2);
                                                    bl = true;
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                return bl;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

