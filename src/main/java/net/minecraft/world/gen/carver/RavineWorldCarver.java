package net.minecraft.world.gen.carver;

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

public class RavineWorldCarver extends AbstractWorldCarver<ProbabilityFeatureConfiguration> {
    private final float[] buffer = new float[1024];

    public RavineWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function);
    }

    public boolean m_25853576(BlockView blockView, Random random, int i, int j, ProbabilityFeatureConfiguration probabilityFeatureConfiguration) {
        return random.nextFloat() <= probabilityFeatureConfiguration.probability;
    }

    public boolean m_64488216(
        WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet, ProbabilityFeatureConfiguration probabilityFeatureConfiguration
    ) {
        int m = (this.getRange() * 2 - 1) * 16;
        double d = i * 16 + random.nextInt(16);
        double e = random.nextInt(random.nextInt(40) + 8) + 20;
        double f = j * 16 + random.nextInt(16);
        float g = random.nextFloat() * (float) (Math.PI * 2);
        float h = (random.nextFloat() - 0.5F) * 2.0F / 8.0F;
        double n = 3.0;
        float o = (random.nextFloat() * 2.0F + random.nextFloat()) * 2.0F;
        int p = m - random.nextInt(m / 4);
        int q = 0;
        this.carveRavine(worldAccess, random.nextLong(), k, l, d, e, f, o, g, h, 0, p, 3.0, bitSet);
        return true;
    }

    private void carveRavine(
        WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, float g, float h, float k, int m, int n, double o, BitSet bitSet
    ) {
        Random random = new Random(l);
        float p = 1.0F;

        for (int q = 0; q < 256; q++) {
            if (q == 0 || random.nextInt(3) == 0) {
                p = 1.0F + random.nextFloat() * random.nextFloat();
            }

            this.buffer[q] = p * p;
        }

        float r = 0.0F;
        float s = 0.0F;

        for (int t = m; t < n; t++) {
            double u = 1.5 + MathHelper.sin(t * (float) Math.PI / n) * g;
            double v = u * o;
            u *= random.nextFloat() * 0.25 + 0.75;
            v *= random.nextFloat() * 0.25 + 0.75;
            float w = MathHelper.cos(k);
            float x = MathHelper.sin(k);
            d += MathHelper.cos(h) * w;
            e += x;
            f += MathHelper.sin(h) * w;
            k *= 0.7F;
            k += s * 0.05F;
            h += r * 0.05F;
            s *= 0.8F;
            r *= 0.5F;
            s += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            r += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (random.nextInt(4) != 0) {
                if (!this.canReach(i, j, d, f, t, n, g)) {
                    return;
                }

                this.carve(worldAccess, l, i, j, d, e, f, u, v, bitSet);
            }
        }
    }

    @Override
    protected boolean carve(WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, double g, double h, BitSet bitSet) {
        double k = i * 16 + 8;
        double m = j * 16 + 8;
        if (!(d < k - 16.0 - g * 2.0) && !(f < m - 16.0 - g * 2.0) && !(d > k + 16.0 + g * 2.0) && !(f > m + 16.0 + g * 2.0)) {
            int n = Math.max(MathHelper.floor(d - g) - i * 16 - 1, 0);
            int o = Math.min(MathHelper.floor(d + g) - i * 16 + 1, 16);
            int p = Math.max(MathHelper.floor(e - h) - 1, 1);
            int q = Math.min(MathHelper.floor(e + h) + 1, 248);
            int r = Math.max(MathHelper.floor(f - g) - j * 16 - 1, 0);
            int s = Math.min(MathHelper.floor(f + g) - j * 16 + 1, 16);
            if (this.hasLiquid(worldAccess, i, j, n, o, p, q, r, s)) {
                return false;
            }

            if (n <= o && p <= q && r <= s) {
                boolean bl = false;
                BlockPos.Mutable mutable = new BlockPos.Mutable();
                BlockPos.Mutable mutable2 = new BlockPos.Mutable();
                BlockPos.Mutable mutable3 = new BlockPos.Mutable();

                for (int t = n; t < o; t++) {
                    int u = t + i * 16;
                    double v = (u + 0.5 - d) / g;

                    for (int w = r; w < s; w++) {
                        int x = w + j * 16;
                        double y = (x + 0.5 - f) / g;
                        if (v * v + y * y < 1.0) {
                            boolean bl2 = false;

                            for (int z = q; z > p; z--) {
                                double ab = (z - 1 + 0.5 - e) / h;
                                if ((v * v + y * y) * this.buffer[z - 1] + ab * ab / 6.0 < 1.0) {
                                    int bb = t | w << 4 | z << 8;
                                    if (!bitSet.get(bb)) {
                                        bitSet.set(bb);
                                        mutable.set(u, z, x);
                                        BlockState blockState = worldAccess.getBlockState(mutable);
                                        mutable2.set(mutable).move(Direction.UP);
                                        mutable3.set(mutable).move(Direction.DOWN);
                                        BlockState blockState2 = worldAccess.getBlockState(mutable2);
                                        if (blockState.getBlock() == Blocks.GRASS_BLOCK || blockState.getBlock() == Blocks.MYCELIUM) {
                                            bl2 = true;
                                        }

                                        if (this.canReplace(blockState, blockState2)) {
                                            if (z - 1 < 10) {
                                                worldAccess.setBlockState(mutable, LAVA.getLegacyBlockState(), 2);
                                            } else {
                                                worldAccess.setBlockState(mutable, CAVE_AIR, 2);
                                                if (bl2 && worldAccess.getBlockState(mutable3).getBlock() == Blocks.DIRT) {
                                                    worldAccess.setBlockState(
                                                        mutable3, worldAccess.getBiome(mutable).getSurfaceBuilderConfig().getTopMaterial(), 2
                                                    );
                                                }
                                            }

                                            bl = true;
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

