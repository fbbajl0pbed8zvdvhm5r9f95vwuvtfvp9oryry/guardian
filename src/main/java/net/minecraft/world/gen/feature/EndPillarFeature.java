package net.minecraft.world.gen.feature;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class EndPillarFeature extends Feature {
    private boolean crystalInvulnerable = false;
    private EndPillarFeature.Instance instance = null;
    private BlockPos crystalBeamTarget;

    public void prime(EndPillarFeature.Instance instance) {
        this.instance = instance;
    }

    public void setCrystalInvulnerable(boolean bl) {
        this.crystalInvulnerable = bl;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        if (this.instance == null) {
            throw new IllegalStateException("Decoration requires priming with a spike");
        }

        int i = this.instance.getRadius();

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
            new BlockPos(blockPos.getX() - i, 0, blockPos.getZ() - i), new BlockPos(blockPos.getX() + i, this.instance.getHeight() + 10, blockPos.getZ() + i)
        )) {
            if (mutable.squaredDistanceTo(blockPos.getX(), mutable.getY(), blockPos.getZ()) <= i * i + 1 && mutable.getY() < this.instance.getHeight()) {
                this.setBlockState(world, mutable, Blocks.OBSIDIAN.defaultState());
            } else if (mutable.getY() > 65) {
                this.setBlockState(world, mutable, Blocks.AIR.defaultState());
            }
        }

        if (this.instance.isCrystalEncased()) {
            for (int j = -2; j <= 2; j++) {
                for (int k = -2; k <= 2; k++) {
                    if (MathHelper.abs(j) == 2 || MathHelper.abs(k) == 2) {
                        this.setBlockState(
                            world, new BlockPos(blockPos.getX() + j, this.instance.getHeight(), blockPos.getZ() + k), Blocks.IRON_BARS.defaultState()
                        );
                        this.setBlockState(
                            world, new BlockPos(blockPos.getX() + j, this.instance.getHeight() + 1, blockPos.getZ() + k), Blocks.IRON_BARS.defaultState()
                        );
                        this.setBlockState(
                            world, new BlockPos(blockPos.getX() + j, this.instance.getHeight() + 2, blockPos.getZ() + k), Blocks.IRON_BARS.defaultState()
                        );
                    }

                    this.setBlockState(
                        world, new BlockPos(blockPos.getX() + j, this.instance.getHeight() + 3, blockPos.getZ() + k), Blocks.IRON_BARS.defaultState()
                    );
                }
            }
        }

        EnderCrystalEntity enderCrystalEntity = new EnderCrystalEntity(world);
        enderCrystalEntity.setBeamTarget(this.crystalBeamTarget);
        enderCrystalEntity.setInvulnerable(this.crystalInvulnerable);
        enderCrystalEntity.setPositionAndAngles(
            blockPos.getX() + 0.5F, this.instance.getHeight() + 1, blockPos.getZ() + 0.5F, random.nextFloat() * 360.0F, 0.0F
        );
        world.addEntity(enderCrystalEntity);
        this.setBlockState(world, new BlockPos(blockPos.getX(), this.instance.getHeight(), blockPos.getZ()), Blocks.BEDROCK.defaultState());
        return true;
    }

    public void setCrystalBeamTarget(@Nullable BlockPos blockPos) {
        this.crystalBeamTarget = blockPos;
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

