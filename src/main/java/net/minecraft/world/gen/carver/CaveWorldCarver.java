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

public class CaveWorldCarver extends AbstractWorldCarver<ProbabilityFeatureConfiguration> {
    public CaveWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function);
    }

    public boolean m_14921591(BlockView blockView, Random random, int i, int j, ProbabilityFeatureConfiguration probabilityFeatureConfiguration) {
        return random.nextFloat() <= probabilityFeatureConfiguration.probability;
    }

    public boolean m_51978137(
        WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet, ProbabilityFeatureConfiguration probabilityFeatureConfiguration
    ) {
        int m = (this.getRange() * 2 - 1) * 16;
        int n = random.nextInt(random.nextInt(random.nextInt(15) + 1) + 1);

        for (int o = 0; o < n; o++) {
            double d = i * 16 + random.nextInt(16);
            double e = random.nextInt(random.nextInt(120) + 8);
            double f = j * 16 + random.nextInt(16);
            int p = 1;
            if (random.nextInt(4) == 0) {
                double g = 0.5;
                float h = 1.0F + random.nextFloat() * 6.0F;
                this.carveRoom(worldAccess, random.nextLong(), k, l, d, e, f, h, 0.5, bitSet);
                p += random.nextInt(4);
            }

            for (int q = 0; q < p; q++) {
                float r = random.nextFloat() * (float) (Math.PI * 2);
                float s = (random.nextFloat() - 0.5F) / 4.0F;
                double t = 1.0;
                float u = random.nextFloat() * 2.0F + random.nextFloat();
                if (random.nextInt(10) == 0) {
                    u *= random.nextFloat() * random.nextFloat() * 3.0F + 1.0F;
                }

                int v = m - random.nextInt(m / 4);
                int w = 0;
                this.carveTunnel(worldAccess, random.nextLong(), k, l, d, e, f, u, r, s, 0, v, 1.0, bitSet);
            }
        }

        return true;
    }

    protected void carveRoom(WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, float g, double h, BitSet bitSet) {
        double k = 1.5 + MathHelper.sin((float) (Math.PI / 2)) * g;
        double m = k * h;
        this.carve(worldAccess, l, i, j, d + 1.0, e, f, k, m, bitSet);
    }

    protected void carveTunnel(
        WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, float g, float h, float k, int m, int n, double o, BitSet bitSet
    ) {
        Random random = new Random(l);
        int p = random.nextInt(n / 2) + n / 4;
        boolean bl = random.nextInt(6) == 0;
        float q = 0.0F;
        float r = 0.0F;

        for (int s = m; s < n; s++) {
            double t = 1.5 + MathHelper.sin((float) Math.PI * s / n) * g;
            double u = t * o;
            float v = MathHelper.cos(k);
            d += MathHelper.cos(h) * v;
            e += MathHelper.sin(k);
            f += MathHelper.sin(h) * v;
            k *= bl ? 0.92F : 0.7F;
            k += r * 0.1F;
            h += q * 0.1F;
            r *= 0.9F;
            q *= 0.75F;
            r += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            q += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (s == p && g > 1.0F) {
                this.carveTunnel(
                    worldAccess, random.nextLong(), i, j, d, e, f, random.nextFloat() * 0.5F + 0.5F, h - (float) (Math.PI / 2), k / 3.0F, s, n, 1.0, bitSet
                );
                this.carveTunnel(
                    worldAccess, random.nextLong(), i, j, d, e, f, random.nextFloat() * 0.5F + 0.5F, h + (float) (Math.PI / 2), k / 3.0F, s, n, 1.0, bitSet
                );
                return;
            }

            if (random.nextInt(4) != 0) {
                if (!this.canReach(i, j, d, f, s, n, g)) {
                    return;
                }

                this.carve(worldAccess, l, i, j, d, e, f, t, u, bitSet);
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
                    if (!(v * v + y * y >= 1.0)) {
                        boolean bl2 = false;

                        for (int z = q; z > p; z--) {
                            double ab = (z - 0.5 - e) / h;
                            if (!(ab <= -0.7) && !(v * v + ab * ab + y * y >= 1.0)) {
                                int bb = t | w << 4 | z << 8;
                                if (!bitSet.get(bb)) {
                                    bitSet.set(bb);
                                    mutable.set(u, z, x);
                                    BlockState blockState = worldAccess.getBlockState(mutable);
                                    BlockState blockState2 = worldAccess.getBlockState(mutable2.set(mutable).move(Direction.UP));
                                    if (blockState.getBlock() == Blocks.GRASS_BLOCK || blockState.getBlock() == Blocks.MYCELIUM) {
                                        bl2 = true;
                                    }

                                    if (this.canReplace(blockState, blockState2)) {
                                        if (z < 11) {
                                            worldAccess.setBlockState(mutable, LAVA.getLegacyBlockState(), 2);
                                        } else {
                                            worldAccess.setBlockState(mutable, CAVE_AIR, 2);
                                            if (bl2) {
                                                mutable3.set(mutable).move(Direction.DOWN);
                                                if (worldAccess.getBlockState(mutable3).getBlock() == Blocks.DIRT) {
                                                    BlockState blockState3 = worldAccess.getBiome(mutable).getSurfaceBuilderConfig().getTopMaterial();
                                                    worldAccess.setBlockState(mutable3, blockState3, 2);
                                                }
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
    }
}

