package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class DolphinJumpGoal extends Goal {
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
        BlockPos blockPos = new BlockPos(this.dolphin);
        boolean bl = true;

        for (int i = 1; i < 6; i++) {
            if (this.dolphin.world.getFluidState(blockPos.offset(direction, i)).getFluid() != Fluids.EMPTY) {
                bl = false;
            }
        }

        return this.m_92744422() || bl && this.dolphin.world.getBlockState(new BlockPos(this.dolphin).up(2)).isAir();
    }

    public boolean m_92744422() {
        Direction direction = this.dolphin.getMovementDirection();
        return this.dolphin.world.getBlockState(new BlockPos(this.dolphin).add(direction.getOffsetX() * 2, 0, direction.getOffsetZ() * 2)).blocksAmbientLight()
            && this.dolphin.world.getFluidState(new BlockPos(this.dolphin).add(direction.getOffsetX(), 0, direction.getOffsetZ())).getFluid() == Fluids.EMPTY
            && this.dolphin.world.getBlockState(new BlockPos(this.dolphin).add(direction.getOffsetX(), 1, direction.getOffsetZ())).isAir()
            && this.dolphin.world.getBlockState(new BlockPos(this.dolphin).add(direction.getOffsetX(), 2, direction.getOffsetZ())).isAir()
            && this.dolphin.world.getFluidState(new BlockPos(this.dolphin).add(direction.getOffsetX() * 4, 0, direction.getOffsetZ() * 4)).getFluid()
                == Fluids.EMPTY;
    }

    @Override
    public boolean shouldContinue() {
        return (
                !(this.dolphin.velocityY * this.dolphin.velocityY < 0.03F)
                    || this.dolphin.pitch == 0.0F
                    || !(Math.abs(this.dolphin.pitch) < 10.0F)
                    || !this.dolphin.isInWater()
            )
            && !this.dolphin.onGround;
    }

    @Override
    public boolean canStop() {
        return false;
    }

    @Override
    public void start() {
        Direction direction = this.dolphin.getMovementDirection();
        this.dolphin.velocityX = this.dolphin.velocityX + direction.getOffsetX() * 0.6;
        this.dolphin.velocityY += 0.7;
        this.dolphin.velocityZ = this.dolphin.velocityZ + direction.getOffsetZ() * 0.6;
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
            this.breached = fluidState.getFluid() == Fluids.EMPTY;
        }

        if (this.breached && !bl) {
            this.dolphin.playSound(SoundEvents.ENTITY_DOLPHIN_JUMP, 1.0F, 1.0F);
        }

        if (this.dolphin.velocityY * this.dolphin.velocityY < 0.03F && this.dolphin.pitch != 0.0F) {
            this.dolphin.pitch = this.lerpAngle(this.dolphin.pitch, 0.0F, 0.2F);
        } else {
            double d = Math.sqrt(
                this.dolphin.velocityX * this.dolphin.velocityX
                    + this.dolphin.velocityY * this.dolphin.velocityY
                    + this.dolphin.velocityZ * this.dolphin.velocityZ
            );
            double e = Math.sqrt(this.dolphin.velocityX * this.dolphin.velocityX + this.dolphin.velocityZ * this.dolphin.velocityZ);
            double f = Math.signum(-this.dolphin.velocityY) * Math.acos(e / d) * 180.0F / (float)Math.PI;
            this.dolphin.pitch = (float)f;
        }
    }

    protected float lerpAngle(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }
}

