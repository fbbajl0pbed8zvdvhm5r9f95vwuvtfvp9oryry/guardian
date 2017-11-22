package net.minecraft.world.gen.carver;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.Generator;

public class RavineWorldCarver extends Generator {
    protected static final BlockState FLOWING_LAVA = Blocks.FLOWING_LAVA.defaultState();
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    private final float[] buffer = new float[1024];

    protected void carveRavine(
        long l, int i, int j, BlockStateStorage blockStateStorage, double d, double e, double f, float g, float h, float k, int m, int n, double o
    ) {
        Random random = new Random(l);
        double p = i * 16 + 8;
        double q = j * 16 + 8;
        float r = 0.0F;
        float s = 0.0F;
        if (n <= 0) {
            int t = this.range * 16 - 16;
            n = t - random.nextInt(t / 4);
        }

        boolean bl = false;
        if (m == -1) {
            m = n / 2;
            bl = true;
        }

        float u = 1.0F;

        for (int v = 0; v < 256; v++) {
            if (v == 0 || random.nextInt(3) == 0) {
                u = 1.0F + random.nextFloat() * random.nextFloat();
            }

            this.buffer[v] = u * u;
        }

        for (; m < n; m++) {
            double w = 1.5 + MathHelper.sin(m * (float) Math.PI / n) * g;
            double x = w * o;
            w *= random.nextFloat() * 0.25 + 0.75;
            x *= random.nextFloat() * 0.25 + 0.75;
            float y = MathHelper.cos(k);
            float z = MathHelper.sin(k);
            d += MathHelper.cos(h) * y;
            e += z;
            f += MathHelper.sin(h) * y;
            k *= 0.7F;
            k += s * 0.05F;
            h += r * 0.05F;
            s *= 0.8F;
            r *= 0.5F;
            s += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            r += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (bl || random.nextInt(4) != 0) {
                double ab = d - p;
                double bb = f - q;
                double cb = n - m;
                double db = g + 2.0F + 16.0F;
                if (ab * ab + bb * bb - cb * cb > db * db) {
                    return;
                }

                if (!(d < p - 16.0 - w * 2.0) && !(f < q - 16.0 - w * 2.0) && !(d > p + 16.0 + w * 2.0) && !(f > q + 16.0 + w * 2.0)) {
                    int eb = MathHelper.floor(d - w) - i * 16 - 1;
                    int fb = MathHelper.floor(d + w) - i * 16 + 1;
                    int gb = MathHelper.floor(e - x) - 1;
                    int hb = MathHelper.floor(e + x) + 1;
                    int ib = MathHelper.floor(f - w) - j * 16 - 1;
                    int jb = MathHelper.floor(f + w) - j * 16 + 1;
                    if (eb < 0) {
                        eb = 0;
                    }

                    if (fb > 16) {
                        fb = 16;
                    }

                    if (gb < 1) {
                        gb = 1;
                    }

                    if (hb > 248) {
                        hb = 248;
                    }

                    if (ib < 0) {
                        ib = 0;
                    }

                    if (jb > 16) {
                        jb = 16;
                    }

                    boolean bl2 = false;

                    for (int kb = eb; !bl2 && kb < fb; kb++) {
                        for (int lb = ib; !bl2 && lb < jb; lb++) {
                            for (int mb = hb + 1; !bl2 && mb >= gb - 1; mb--) {
                                if (mb >= 0 && mb < 256) {
                                    BlockState blockState = blockStateStorage.get(kb, mb, lb);
                                    if (blockState.getBlock() == Blocks.FLOWING_WATER || blockState.getBlock() == Blocks.WATER) {
                                        bl2 = true;
                                    }

                                    if (mb != gb - 1 && kb != eb && kb != fb - 1 && lb != ib && lb != jb - 1) {
                                        mb = gb;
                                    }
                                }
                            }
                        }
                    }

                    if (!bl2) {
                        BlockPos.Mutable mutable = new BlockPos.Mutable();

                        for (int nb = eb; nb < fb; nb++) {
                            double ob = (nb + i * 16 + 0.5 - d) / w;

                            for (int pb = ib; pb < jb; pb++) {
                                double qb = (pb + j * 16 + 0.5 - f) / w;
                                boolean bl3 = false;
                                if (ob * ob + qb * qb < 1.0) {
                                    for (int rb = hb; rb > gb; rb--) {
                                        double sb = (rb - 1 + 0.5 - e) / x;
                                        if ((ob * ob + qb * qb) * this.buffer[rb - 1] + sb * sb / 6.0 < 1.0) {
                                            BlockState blockState2 = blockStateStorage.get(nb, rb, pb);
                                            if (blockState2.getBlock() == Blocks.GRASS_BLOCK) {
                                                bl3 = true;
                                            }

                                            if (Block.isStone(blockState2.getBlock())
                                                || Block.isDirt(blockState2.getBlock())
                                                || blockState2.getBlock() == Blocks.GRASS_BLOCK) {
                                                if (rb - 1 < 10) {
                                                    blockStateStorage.set(nb, rb, pb, FLOWING_LAVA);
                                                } else {
                                                    blockStateStorage.set(nb, rb, pb, AIR);
                                                    if (bl3 && Block.isDirt(blockStateStorage.get(nb, rb - 1, pb).getBlock())) {
                                                        mutable.set(nb + i * 16, 0, pb + j * 16);
                                                        blockStateStorage.set(nb, rb - 1, pb, this.world.getBiome(mutable).surfaceBlock);
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (bl) {
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void place(World world, int i, int j, int k, int l, BlockStateStorage blockStateStorage) {
        if (this.random.nextInt(50) == 0) {
            double d = i * 16 + this.random.nextInt(16);
            double e = this.random.nextInt(this.random.nextInt(40) + 8) + 20;
            double f = j * 16 + this.random.nextInt(16);
            int m = 1;

            for (int n = 0; n < 1; n++) {
                float g = this.random.nextFloat() * (float) (Math.PI * 2);
                float h = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float o = (this.random.nextFloat() * 2.0F + this.random.nextFloat()) * 2.0F;
                this.carveRavine(this.random.nextLong(), k, l, blockStateStorage, d, e, f, o, g, h, 0, 0, 3.0);
            }
        }
    }
}

