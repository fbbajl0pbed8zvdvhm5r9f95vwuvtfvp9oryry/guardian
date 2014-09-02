package net.minecraft.entity.mob;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class FlyingEntity extends MobEntity {
    public FlyingEntity(World var1) {
        super(var1);
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
    }

    @Override
    protected void fall(double var1, boolean var3, Block var4, BlockPos var5) {
    }

    @Override
    public void travel(float var1, float var2) {
        if (this.isTouchingWater()) {
            this.updateVelocity(var1, var2, 0.02F);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.8F;
            this.velocityY *= 0.8F;
            this.velocityZ *= 0.8F;
        } else if (this.isTouchingLava()) {
            this.updateVelocity(var1, var2, 0.02F);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.5;
            this.velocityY *= 0.5;
            this.velocityZ *= 0.5;
        } else {
            float var3 = 0.91F;
            if (this.onGround) {
                var3 = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getBoundingBox().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .slipperiness
                    * 0.91F;
            }

            float var4 = 0.16277136F / (var3 * var3 * var3);
            this.updateVelocity(var1, var2, this.onGround ? 0.1F * var4 : 0.02F);
            var3 = 0.91F;
            if (this.onGround) {
                var3 = this.world
                        .getBlockState(new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.getBoundingBox().minY) - 1, MathHelper.floor(this.z)))
                        .getBlock()
                        .slipperiness
                    * 0.91F;
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= var3;
            this.velocityY *= var3;
            this.velocityZ *= var3;
        }

        this.field_6748 = this.field_6749;
        double var9 = this.x - this.prevX;
        double var5 = this.z - this.prevZ;
        float var7 = MathHelper.sqrt(var9 * var9 + var5 * var5) * 4.0F;
        if (var7 > 1.0F) {
            var7 = 1.0F;
        }

        this.field_6749 = this.field_6749 + (var7 - this.field_6749) * 0.4F;
        this.field_6750 = this.field_6750 + this.field_6749;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }
}

