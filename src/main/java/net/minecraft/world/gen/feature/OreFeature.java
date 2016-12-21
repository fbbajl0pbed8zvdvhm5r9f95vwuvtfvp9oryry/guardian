package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreFeature extends Feature {
    private final BlockState blockState;
    private final int amount;
    private final Predicate<BlockState> baseBlockState;

    public OreFeature(BlockState blockState, int i) {
        this(blockState, i, new OreFeature.class_3069());
    }

    public OreFeature(BlockState blockState, int i, Predicate<BlockState> predicate) {
        this.blockState = blockState;
        this.amount = i;
        this.baseBlockState = predicate;
    }

    @Override
    public boolean generate(World world, Random random, BlockPos blockPos) {
        float f = random.nextFloat() * (float) Math.PI;
        double d = blockPos.getX() + 8 + MathHelper.sin(f) * this.amount / 8.0F;
        double e = blockPos.getX() + 8 - MathHelper.sin(f) * this.amount / 8.0F;
        double g = blockPos.getZ() + 8 + MathHelper.cos(f) * this.amount / 8.0F;
        double h = blockPos.getZ() + 8 - MathHelper.cos(f) * this.amount / 8.0F;
        double i = blockPos.getY() + random.nextInt(3) - 2;
        double j = blockPos.getY() + random.nextInt(3) - 2;

        for (int k = 0; k < this.amount; k++) {
            float l = (float)k / this.amount;
            double m = d + (e - d) * l;
            double n = i + (j - i) * l;
            double o = g + (h - g) * l;
            double p = random.nextDouble() * this.amount / 16.0;
            double q = (MathHelper.sin((float) Math.PI * l) + 1.0F) * p + 1.0;
            double r = (MathHelper.sin((float) Math.PI * l) + 1.0F) * p + 1.0;
            int s = MathHelper.floor(m - q / 2.0);
            int t = MathHelper.floor(n - r / 2.0);
            int u = MathHelper.floor(o - q / 2.0);
            int v = MathHelper.floor(m + q / 2.0);
            int w = MathHelper.floor(n + r / 2.0);
            int x = MathHelper.floor(o + q / 2.0);

            for (int y = s; y <= v; y++) {
                double z = (y + 0.5 - m) / (q / 2.0);
                if (z * z < 1.0) {
                    for (int ab = t; ab <= w; ab++) {
                        double bb = (ab + 0.5 - n) / (r / 2.0);
                        if (z * z + bb * bb < 1.0) {
                            for (int cb = u; cb <= x; cb++) {
                                double db = (cb + 0.5 - o) / (q / 2.0);
                                if (z * z + bb * bb + db * db < 1.0) {
                                    BlockPos blockPos2 = new BlockPos(y, ab, cb);
                                    if (this.baseBlockState.apply(world.getBlockState(blockPos2))) {
                                        world.setBlockState(blockPos2, this.blockState, 2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return true;
    }

    static class class_3069 implements Predicate<BlockState> {
        private class_3069() {
        }

        public boolean apply(BlockState blockState) {
            if (blockState != null && blockState.getBlock() == Blocks.STONE) {
                StoneBlock.StoneType stoneType = blockState.get(StoneBlock.VARIANT);
                return stoneType.method_13719();
            } else {
                return false;
            }
        }
    }
}

