package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Leaves2Block;
import net.minecraft.block.Log2Block;
import net.minecraft.block.PlanksBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class DarkOakTreeFeature extends AbstractTreeFeature {
    private static final BlockState LOG = Blocks.LOG2.defaultState().set(Log2Block.VARIANT, PlanksBlock.Variant.DARK_OAK);
    private static final BlockState LEAVES = Blocks.LEAVES2
        .defaultState()
        .set(Leaves2Block.VARIANT, PlanksBlock.Variant.DARK_OAK)
        .set(AbstractLeavesBlock.CHECK_DECAY, false);

    public DarkOakTreeFeature(boolean bl) {
        super(bl);
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        int i = random.nextInt(3) + random.nextInt(2) + 6;
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        if (k >= 1 && k + i + 1 < 256) {
            BlockPos blockPos2 = blockPos.down();
            Block block = world.getBlockState(blockPos2).getBlock();
            if (block != Blocks.GRASS && block != Blocks.DIRT) {
                return false;
            }

            if (!this.isValidHeight(world, blockPos, i)) {
                return false;
            }

            this.placeDirt(world, blockPos2);
            this.placeDirt(world, blockPos2.east());
            this.placeDirt(world, blockPos2.south());
            this.placeDirt(world, blockPos2.south().east());
            Direction direction = Direction.Plane.HORIZONTAL.pick(random);
            int m = i - random.nextInt(4);
            int n = 2 - random.nextInt(3);
            int o = j;
            int p = l;
            int q = k + i - 1;

            for (int r = 0; r < i; r++) {
                if (r >= m && n > 0) {
                    o += direction.getOffsetX();
                    p += direction.getOffsetZ();
                    n--;
                }

                int s = k + r;
                BlockPos blockPos3 = new BlockPos(o, s, p);
                Material material = world.getBlockState(blockPos3).getBlock().getMaterial();
                if (material == Material.AIR || material == Material.LEAVES) {
                    this.placeLog(world, blockPos3);
                    this.placeLog(world, blockPos3.east());
                    this.placeLog(world, blockPos3.south());
                    this.placeLog(world, blockPos3.east().south());
                }
            }

            for (int t = -2; t <= 0; t++) {
                for (int u = -2; u <= 0; u++) {
                    int v = -1;
                    this.placeLeaves(world, o + t, q + v, p + u);
                    this.placeLeaves(world, 1 + o - t, q + v, p + u);
                    this.placeLeaves(world, o + t, q + v, 1 + p - u);
                    this.placeLeaves(world, 1 + o - t, q + v, 1 + p - u);
                    if ((t > -2 || u > -1) && (t != -1 || u != -2)) {
                        int var28 = 1;
                        this.placeLeaves(world, o + t, q + var28, p + u);
                        this.placeLeaves(world, 1 + o - t, q + var28, p + u);
                        this.placeLeaves(world, o + t, q + var28, 1 + p - u);
                        this.placeLeaves(world, 1 + o - t, q + var28, 1 + p - u);
                    }
                }
            }

            if (random.nextBoolean()) {
                this.placeLeaves(world, o, q + 2, p);
                this.placeLeaves(world, o + 1, q + 2, p);
                this.placeLeaves(world, o + 1, q + 2, p + 1);
                this.placeLeaves(world, o, q + 2, p + 1);
            }

            for (int w = -3; w <= 4; w++) {
                for (int x = -3; x <= 4; x++) {
                    if ((w != -3 || x != -3) && (w != -3 || x != 4) && (w != 4 || x != -3) && (w != 4 || x != 4) && (Math.abs(w) < 3 || Math.abs(x) < 3)) {
                        this.placeLeaves(world, o + w, q, p + x);
                    }
                }
            }

            for (int y = -1; y <= 2; y++) {
                for (int z = -1; z <= 2; z++) {
                    if ((y < 0 || y > 1 || z < 0 || z > 1) && random.nextInt(3) <= 0) {
                        int ab = random.nextInt(3) + 2;

                        for (int bb = 0; bb < ab; bb++) {
                            this.placeLog(world, new BlockPos(j + y, q - bb - 1, l + z));
                        }

                        for (int cb = -1; cb <= 1; cb++) {
                            for (int db = -1; db <= 1; db++) {
                                this.placeLeaves(world, o + y + cb, q, p + z + db);
                            }
                        }

                        for (int eb = -2; eb <= 2; eb++) {
                            for (int fb = -2; fb <= 2; fb++) {
                                if (Math.abs(eb) != 2 || Math.abs(fb) != 2) {
                                    this.placeLeaves(world, o + y + eb, q - 1, p + z + fb);
                                }
                            }
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isValidHeight(World world, BlockPos blockPos, int i) {
        int j = blockPos.getX();
        int k = blockPos.getY();
        int l = blockPos.getZ();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int m = 0; m <= i + 1; m++) {
            int n = 1;
            if (m == 0) {
                n = 0;
            }

            if (m >= i - 1) {
                n = 2;
            }

            for (int o = -n; o <= n; o++) {
                for (int p = -n; p <= n; p++) {
                    if (!this.canReplace(world.getBlockState(mutable.set(j + o, k + m, l + p)).getBlock())) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private void placeLog(World world, BlockPos blockPos) {
        if (this.canReplace(world.getBlockState(blockPos).getBlock())) {
            this.setBlockState(world, blockPos, LOG);
        }
    }

    private void placeLeaves(World world, int i, int j, int k) {
        BlockPos blockPos = new BlockPos(i, j, k);
        Block block = world.getBlockState(blockPos).getBlock();
        if (block.getMaterial() == Material.AIR) {
            this.setBlockState(world, blockPos, LEAVES);
        }
    }
}

