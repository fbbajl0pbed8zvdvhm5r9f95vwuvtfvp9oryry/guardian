package net.minecraft.entity.living.mob;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.MoverType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class FlyingMobEntity extends MobEntity {
    public FlyingMobEntity(World world) {
        super(world);
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
    }

    @Override
    public void moveRelative(float f, float g) {
        if (this.isInWater()) {
            this.updateVelocity(f, g, 0.02F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.8F;
            this.velocityY *= 0.8F;
            this.velocityZ *= 0.8F;
        } else if (this.isInLava()) {
            this.updateVelocity(f, g, 0.02F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.5;
            this.velocityY *= 0.5;
            this.velocityZ *= 0.5;
        } else {
            float h = 0.91F;
            if (this.onGround) {
                h = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .slipperiness
                    * 0.91F;
            }

            float i = 0.16277136F / (h * h * h);
            this.updateVelocity(f, g, this.onGround ? 0.1F * i : 0.02F);
            h = 0.91F;
            if (this.onGround) {
                h = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .slipperiness
                    * 0.91F;
            }

            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= h;
            this.velocityY *= h;
            this.velocityZ *= h;
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double d = this.x - this.lastX;
        double e = this.z - this.lastZ;
        float j = MathHelper.sqrt(d * d + e * e) * 4.0F;
        if (j > 1.0F) {
            j = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (j - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }
}

