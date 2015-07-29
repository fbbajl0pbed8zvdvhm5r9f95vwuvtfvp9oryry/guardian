package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EndPillarFeature extends Feature {
    private EndPillarFeature.Instance instance = null;

    public void prime(EndPillarFeature.Instance instance) {
        this.instance = instance;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        if (this.instance == null) {
            throw new IllegalStateException("Decoration requires priming with a spike");
        }

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
            blockPos.add(-this.instance.getRadius(), -10, -this.instance.getRadius()),
            blockPos.add(this.instance.getRadius(), this.instance.getHeight() - 1, this.instance.getRadius())
        )) {
            if (mutable.squaredDistanceTo(blockPos.getX(), mutable.getY(), blockPos.getZ()) <= this.instance.getRadius() * this.instance.getRadius() + 1) {
                this.setBlockState(world, mutable, Blocks.OBSIDIAN.defaultState());
            }
        }

        if (this.instance.isCrystalEncased()) {
            for (int i = -2; i <= 2; i++) {
                for (int j = -2; j <= 2; j++) {
                    if (MathHelper.abs(i) == 2 || MathHelper.abs(j) == 2) {
                        this.setBlockState(world, blockPos.add(i, this.instance.getHeight(), j), Blocks.IRON_BARS.defaultState());
                        this.setBlockState(world, blockPos.add(i, this.instance.getHeight() + 1, j), Blocks.IRON_BARS.defaultState());
                        this.setBlockState(world, blockPos.add(i, this.instance.getHeight() + 2, j), Blocks.IRON_BARS.defaultState());
                    }

                    this.setBlockState(world, blockPos.add(i, this.instance.getHeight() + 3, j), Blocks.IRON_BARS.defaultState());
                }
            }
        }

        Entity entity = new EnderCrystalEntity(world);
        entity.setPositionAndAngles(
            blockPos.getX() + 0.5F, blockPos.getY() + this.instance.getHeight() + 1, blockPos.getZ() + 0.5F, random.nextFloat() * 360.0F, 0.0F
        );
        world.addEntity(entity);
        this.setBlockState(world, blockPos.up(this.instance.getHeight()), Blocks.BEDROCK.defaultState());
        return true;
    }

    public static class Instance {
        private final int centerX;
        private final int centerZ;
        private final int radius;
        private final int height;
        private final boolean encasedCrystal;
        private final Box crystalBox;

        public Instance(int i, int j, int k, int l, boolean bl) {
            this.centerX = i;
            this.centerZ = j;
            this.radius = k;
            this.height = l;
            this.encasedCrystal = bl;
            this.crystalBox = new Box(i - k, 0.0, j - k, i + k, 256.0, j + k);
        }

        public boolean isCenterInsideChunk(BlockPos blockPos) {
            int i = this.centerX - this.radius;
            int j = this.centerZ - this.radius;
            return blockPos.getX() == (i & -16) && blockPos.getZ() == (j & -16);
        }

        public int getCenterX() {
            return this.centerX;
        }

        public int getCenterZ() {
            return this.centerZ;
        }

        public int getRadius() {
            return this.radius;
        }

        public int getHeight() {
            return this.height;
        }

        public boolean isCrystalEncased() {
            return this.encasedCrystal;
        }

        public Box getCrystalBox() {
            return this.crystalBox;
        }
    }
}

