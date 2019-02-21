package net.minecraft.entity.ai.goal;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_75188721;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class DolphinJumpGoal extends C_75188721 {
    private static final int[] STEPS_TO_CHECK = new int[]{0, 1, 4, 5, 6, 7};
    private final DolphinEntity dolphin;
    private final int interval;
    private boolean breached;

    public DolphinJumpGoal(DolphinEntity dolphinEntity, int i) {
        this.dolphin = dolphinEntity;
        this.interval = i;
    }

    @Override
    public boolean canStart() {
        if (this.dolphin.getRandom().nextInt(this.interval) != 0) {
            return false;
        }

        Direction direction = this.dolphin.getMovementDirection();
        int i = direction.getOffsetX();
        int j = direction.getOffsetZ();
        BlockPos blockPos = new BlockPos(this.dolphin);

        for (int k : STEPS_TO_CHECK) {
            if (!this.isWaterClear(blockPos, i, j, k) || !this.isSurfaceClear(blockPos, i, j, k)) {
                return false;
            }
        }

        return true;
    }

    private boolean isWaterClear(BlockPos blockPos, int i, int j, int k) {
        BlockPos blockPos2 = blockPos.add(i * k, 0, j * k);
        return this.dolphin.world.getFluidState(blockPos2).is(FluidTags.WATER) && !this.dolphin.world.getBlockState(blockPos2).getMaterial().blocksMovement();
    }

    private boolean isSurfaceClear(BlockPos blockPos, int i, int j, int k) {
        return this.dolphin.world.getBlockState(blockPos.add(i * k, 1, j * k)).isAir()
            && this.dolphin.world.getBlockState(blockPos.add(i * k, 2, j * k)).isAir();
    }

    @Override
    public boolean shouldContinue() {
        double d = this.dolphin.m_94091929().y;
        return (!(d * d < 0.03F) || this.dolphin.pitch == 0.0F || !(Math.abs(this.dolphin.pitch) < 10.0F) || !this.dolphin.isInWater())
            && !this.dolphin.onGround;
    }

    @Override
    public boolean canStop() {
        return false;
    }

    @Override
    public void start() {
        Direction direction = this.dolphin.getMovementDirection();
        this.dolphin.m_28162558(this.dolphin.m_94091929().add(direction.getOffsetX() * 0.6, 0.7, direction.getOffsetZ() * 0.6));
        this.dolphin.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.dolphin.pitch = 0.0F;
    }

    @Override
    public void tick() {
        boolean bl = this.breached;
        if (!bl) {
            FluidState fluidState = this.dolphin.world.getFluidState(new BlockPos(this.dolphin));
            this.breached = fluidState.is(FluidTags.WATER);
        }

        if (this.breached && !bl) {
            this.dolphin.playSound(SoundEvents.ENTITY_DOLPHIN_JUMP, 1.0F, 1.0F);
        }

        Vec3d vec3d = this.dolphin.m_94091929();
        if (vec3d.y * vec3d.y < 0.03F && this.dolphin.pitch != 0.0F) {
            this.dolphin.pitch = this.m_94109508(this.dolphin.pitch, 0.0F, 0.2F);
        } else {
            double d = Math.sqrt(Entity.m_23572928(vec3d));
            double e = Math.signum(-vec3d.y) * Math.acos(d / vec3d.length()) * 180.0F / (float)Math.PI;
            this.dolphin.pitch = (float)e;
        }
    }
}

