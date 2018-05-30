package net.minecraft.entity.living.mob;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class FlyingMobEntity extends MobEntity {
    protected FlyingMobEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        if (this.isInWater()) {
            this.updateVelocity(f, g, h, 0.02F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.8F;
            this.velocityY *= 0.8F;
            this.velocityZ *= 0.8F;
        } else if (this.isInLava()) {
            this.updateVelocity(f, g, h, 0.02F);
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.5;
            this.velocityY *= 0.5;
            this.velocityZ *= 0.5;
        } else {
            float i = 0.91F;
            if (this.onGround) {
                i = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .getSlipperiness()
                    * 0.91F;
            }

            float j = 0.16277137F / (i * i * i);
            this.updateVelocity(f, g, h, this.onGround ? 0.1F * j : 0.02F);
            i = 0.91F;
            if (this.onGround) {
                i = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getShape().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .getSlipperiness()
                    * 0.91F;
            }

            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= i;
            this.velocityY *= i;
            this.velocityZ *= i;
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double d = this.x - this.lastX;
        double e = this.z - this.lastZ;
        float k = MathHelper.sqrt(d * d + e * e) * 4.0F;
        if (k > 1.0F) {
            k = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (k - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }
}

