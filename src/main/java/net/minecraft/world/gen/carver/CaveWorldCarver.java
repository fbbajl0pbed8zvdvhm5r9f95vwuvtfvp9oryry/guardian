package net.minecraft.world.gen.carver;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.SandBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.gen.Generator;

public class CaveWorldCarver extends Generator {
    protected void carveRoom(long l, int i, int j, BlockStateStorage blockStateStorage, double d, double e, double f) {
        this.carveTunnel(l, i, j, blockStateStorage, d, e, f, 1.0F + this.random.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, 0.5);
    }

    protected void carveTunnel(
        long l, int i, int j, BlockStateStorage blockStateStorage, double d, double e, double f, float g, float h, float k, int m, int n, double o
    ) {
        double p = i * 16 + 8;
        double q = j * 16 + 8;
        float r = 0.0F;
        float s = 0.0F;
        Random random = new Random(l);
        if (n <= 0) {
            int t = this.range * 16 - 16;
            n = t - random.nextInt(t / 4);
        }

        boolean bl = false;
        if (m == -1) {
            m = n / 2;
            bl = true;
        }

        int u = random.nextInt(n / 2) + n / 4;
        boolean bl2 = random.nextInt(6) == 0;

        while (m < n) {
            double v = 1.5 + MathHelper.sin(m * (float) Math.PI / n) * g * 1.0F;
            double w = v * o;
            float x = MathHelper.cos(k);
            float y = MathHelper.sin(k);
            d += MathHelper.cos(h) * x;
            e += y;
            f += MathHelper.sin(h) * x;
            if (bl2) {
                k *= 0.92F;
            } else {
                k *= 0.7F;
            }

            k += s * 0.1F;
            h += r * 0.1F;
            s *= 0.9F;
            r *= 0.75F;
            s += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
            r += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
            if (!bl && m == u && g > 1.0F && n > 0) {
                this.carveTunnel(
                    random.nextLong(), i, j, blockStateStorage, d, e, f, random.nextFloat() * 0.5F + 0.5F, h - (float) (Math.PI / 2), k / 3.0F, m, n, 1.0
                );
                this.carveTunnel(
                    random.nextLong(), i, j, blockStateStorage, d, e, f, random.nextFloat() * 0.5F + 0.5F, h + (float) (Math.PI / 2), k / 3.0F, m, n, 1.0
                );
                return;
            }

            if (bl || random.nextInt(4) != 0) {
                double z = d - p;
                double ab = f - q;
                double bb = n - m;
                double cb = g + 2.0F + 16.0F;
                if (z * z + ab * ab - bb * bb > cb * cb) {
                    return;
                }

                if (!(d < p - 16.0 - v * 2.0) && !(f < q - 16.0 - v * 2.0) && !(d > p + 16.0 + v * 2.0) && !(f > q + 16.0 + v * 2.0)) {
                    int db = MathHelper.floor(d - v) - i * 16 - 1;
                    int eb = MathHelper.floor(d + v) - i * 16 + 1;
                    int fb = MathHelper.floor(e - w) - 1;
                    int gb = MathHelper.floor(e + w) + 1;
                    int hb = MathHelper.floor(f - v) - j * 16 - 1;
                    int ib = MathHelper.floor(f + v) - j * 16 + 1;
                    if (db < 0) {
                        db = 0;
                    }

                    if (eb > 16) {
                        eb = 16;
                    }

                    if (fb < 1) {
                        fb = 1;
                    }

                    if (gb > 248) {
                        gb = 248;
                    }

                    if (hb < 0) {
                        hb = 0;
                    }

                    if (ib > 16) {
                        ib = 16;
                    }

                    boolean bl3 = false;

                    for (int jb = db; !bl3 && jb < eb; jb++) {
                        for (int kb = hb; !bl3 && kb < ib; kb++) {
                            for (int lb = gb + 1; !bl3 && lb >= fb - 1; lb--) {
                                if (lb >= 0 && lb < 256) {
                                    BlockState blockState = blockStateStorage.get(jb, lb, kb);
                                    if (blockState.getBlock() == Blocks.FLOWING_WATER || blockState.getBlock() == Blocks.WATER) {
                                        bl3 = true;
                                    }

                                    if (lb != fb - 1 && jb != db && jb != eb - 1 && kb != hb && kb != ib - 1) {
                                        lb = fb;
                                    }
                                }
                            }
                        }
                    }

                    if (!bl3) {
                        BlockPos.Mutable mutable = new BlockPos.Mutable();

                        for (int mb = db; mb < eb; mb++) {
                            double nb = (mb + i * 16 + 0.5 - d) / v;

                            for (int ob = hb; ob < ib; ob++) {
                                double pb = (ob + j * 16 + 0.5 - f) / v;
                                boolean bl4 = false;
                                if (nb * nb + pb * pb < 1.0) {
                                    for (int qb = gb; qb > fb; qb--) {
                                        double rb = (qb - 1 + 0.5 - e) / w;
                                        if (rb > -0.7 && nb * nb + rb * rb + pb * pb < 1.0) {
                                            BlockState blockState2 = blockStateStorage.get(mb, qb, ob);
                                            BlockState blockState3 = (BlockState)Objects.firstNonNull(
                                                blockStateStorage.get(mb, qb + 1, ob), Blocks.AIR.defaultState()
                                            );
                                            if (blockState2.getBlock() == Blocks.GRASS || blockState2.getBlock() == Blocks.MYCELIUM) {
                                                bl4 = true;
                                            }

                                            if (this.canReplace(blockState2, blockState3)) {
                                                if (qb - 1 < 10) {
                                                    blockStateStorage.set(mb, qb, ob, Blocks.LAVA.defaultState());
                                                } else {
                                                    blockStateStorage.set(mb, qb, ob, Blocks.AIR.defaultState());
                                                    if (blockState3.getBlock() == Blocks.SAND) {
                                                        blockStateStorage.set(
                                                            mb,
                                                            qb + 1,
                                                            ob,
                                                            blockState3.get(SandBlock.VARIANT) == SandBlock.Variant.RED_SAND
                                                                ? Blocks.RED_SANDSTONE.defaultState()
                                                                : Blocks.SANDSTONE.defaultState()
                                                        );
                                                    }

                                                    if (bl4 && blockStateStorage.get(mb, qb - 1, ob).getBlock() == Blocks.DIRT) {
                                                        mutable.set(mb + i * 16, 0, ob + j * 16);
                                                        blockStateStorage.set(
                                                            mb, qb - 1, ob, this.world.getBiome(mutable).surfaceBlock.getBlock().defaultState()
                                                        );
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

            m++;
        }
    }

    protected boolean canReplace(BlockState blockState, BlockState blockState2) {
        if (blockState.getBlock() == Blocks.STONE) {
            return true;
        } else if (blockState.getBlock() == Blocks.DIRT) {
            return true;
        } else if (blockState.getBlock() == Blocks.GRASS) {
            return true;
        } else if (blockState.getBlock() == Blocks.HARDENED_CLAY) {
            return true;
        } else if (blockState.getBlock() == Blocks.STAINED_HARDENED_CLAY) {
            return true;
        } else if (blockState.getBlock() == Blocks.SANDSTONE) {
            return true;
        } else if (blockState.getBlock() == Blocks.RED_SANDSTONE) {
            return true;
        } else if (blockState.getBlock() == Blocks.MYCELIUM) {
            return true;
        } else {
            return blockState.getBlock() == Blocks.SNOW_LAYER
                ? true
                : (blockState.getBlock() == Blocks.SAND || blockState.getBlock() == Blocks.GRAVEL) && blockState2.getBlock().getMaterial() != Material.WATER;
        }
    }

    @Override
    protected void place(World world, int i, int j, int k, int l, BlockStateStorage blockStateStorage) {
        int m = this.random.nextInt(this.random.nextInt(this.random.nextInt(15) + 1) + 1);
        if (this.random.nextInt(7) != 0) {
            m = 0;
        }

        for (int n = 0; n < m; n++) {
            double d = i * 16 + this.random.nextInt(16);
            double e = this.random.nextInt(this.random.nextInt(120) + 8);
            double f = j * 16 + this.random.nextInt(16);
            int o = 1;
            if (this.random.nextInt(4) == 0) {
                this.carveRoom(this.random.nextLong(), k, l, blockStateStorage, d, e, f);
                o += this.random.nextInt(4);
            }

            for (int p = 0; p < o; p++) {
                float g = this.random.nextFloat() * (float) Math.PI * 2.0F;
                float h = (this.random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                float q = this.random.nextFloat() * 2.0F + this.random.nextFloat();
                if (this.random.nextInt(10) == 0) {
                    q *= this.random.nextFloat() * this.random.nextFloat() * 3.0F + 1.0F;
                }

                this.carveTunnel(this.random.nextLong(), k, l, blockStateStorage, d, e, f, q, g, h, 0, 0, 1.0);
            }
        }
    }
}

