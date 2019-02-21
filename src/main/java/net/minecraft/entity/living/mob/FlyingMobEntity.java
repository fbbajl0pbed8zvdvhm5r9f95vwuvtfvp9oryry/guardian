package net.minecraft.entity.living.mob;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public abstract class FlyingMobEntity extends MobEntity {
    protected FlyingMobEntity(EntityType<? extends FlyingMobEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public void takeFallDamage(float f, float g) {
    }

    @Override
    protected void checkFallDamage(double d, boolean bl, BlockState blockState, BlockPos blockPos) {
    }

    @Override
    public void moveRelative(Vec3d vec3d) {
        if (this.isInWater()) {
            this.updateVelocity(0.02F, vec3d);
            this.move(MoverType.SELF, this.m_94091929());
            this.m_28162558(this.m_94091929().scale(0.8F));
        } else if (this.isInLava()) {
            this.updateVelocity(0.02F, vec3d);
            this.move(MoverType.SELF, this.m_94091929());
            this.m_28162558(this.m_94091929().scale(0.5));
        } else {
            float f = 0.91F;
            if (this.onGround) {
                f = this.world.getBlockState(new BlockPos(this.x, this.getShape().minY - 1.0, this.z)).getBlock().getSlipperiness() * 0.91F;
            }

            float g = 0.16277137F / (f * f * f);
            f = 0.91F;
            if (this.onGround) {
                f = this.world.getBlockState(new BlockPos(this.x, this.getShape().minY - 1.0, this.z)).getBlock().getSlipperiness() * 0.91F;
            }

            this.updateVelocity(this.onGround ? 0.1F * g : 0.02F, vec3d);
            this.move(MoverType.SELF, this.m_94091929());
            this.m_28162558(this.m_94091929().scale(f));
        }

        this.lastWalkAnimationSpeed = this.walkAnimationSpeed;
        double d = this.x - this.lastX;
        double e = this.z - this.lastZ;
        float h = MathHelper.sqrt(d * d + e * e) * 4.0F;
        if (h > 1.0F) {
            h = 1.0F;
        }

        this.walkAnimationSpeed = this.walkAnimationSpeed + (h - this.walkAnimationSpeed) * 0.4F;
        this.walkAnimationProgress = this.walkAnimationProgress + this.walkAnimationSpeed;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }
}

