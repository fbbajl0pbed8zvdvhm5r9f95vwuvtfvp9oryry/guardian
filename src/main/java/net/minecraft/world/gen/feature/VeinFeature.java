package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class VeinFeature extends Feature {
    private final BlockState state;
    private final int size;
    private final Predicate<BlockState> replaceable;

    public VeinFeature(BlockState blockState, int i) {
        this(blockState, i, new VeinFeature.Replacable());
    }

    public VeinFeature(BlockState blockState, int i, Predicate<BlockState> predicate) {
        this.state = blockState;
        this.size = i;
        this.replaceable = predicate;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        float f = random.nextFloat() * (float) Math.PI;
        double d = blockPos.getX() + 8 + MathHelper.sin(f) * this.size / 8.0F;
        double e = blockPos.getX() + 8 - MathHelper.sin(f) * this.size / 8.0F;
        double g = blockPos.getZ() + 8 + MathHelper.cos(f) * this.size / 8.0F;
        double h = blockPos.getZ() + 8 - MathHelper.cos(f) * this.size / 8.0F;
        double i = blockPos.getY() + random.nextInt(3) - 2;
        double j = blockPos.getY() + random.nextInt(3) - 2;

        for (int k = 0; k < this.size; k++) {
            float l = (float)k / this.size;
            double m = d + (e - d) * l;
            double n = i + (j - i) * l;
            double o = g + (h - g) * l;
            double p = random.nextDouble() * this.size / 16.0;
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
                                    if (this.replaceable.apply(world.getBlockState(blockPos2))) {
                                        world.setBlockState(blockPos2, this.state, 2);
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

    static class Replacable implements Predicate<BlockState> {
        private Replacable() {
        }

        public boolean apply(BlockState blockState) {
            if (blockState != null && blockState.getBlock() == Blocks.STONE) {
                StoneBlock.Variant variant = blockState.get(StoneBlock.VARIANT);
                return variant.isReplacable();
            } else {
                return false;
            }
        }
    }
}

