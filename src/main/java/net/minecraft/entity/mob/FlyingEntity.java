package net.minecraft.entity.mob;

import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public abstract class FlyingEntity extends MobEntity {
    public FlyingEntity(World var1) {
        super(var1);
    }

    @Override
    protected void method_2490(float var1) {
    }

    @Override
    protected void method_2489(double var1, boolean var3) {
    }

    @Override
    public void method_2657(float var1, float var2) {
        if (this.isTouchingWater()) {
            this.updateVelocity(var1, var2, 0.02F);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.8F;
            this.velocityY *= 0.8F;
            this.velocityZ *= 0.8F;
        } else if (this.method_2469()) {
            this.updateVelocity(var1, var2, 0.02F);
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.5;
            this.velocityY *= 0.5;
            this.velocityZ *= 0.5;
        } else {
            float var3 = 0.91F;
            if (this.onGround) {
                var3 = 0.54600006F;
                int var4 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.boundingBox.minY) - 1, MathHelper.floor(this.z));
                if (var4 > 0) {
                    var3 = Block.BLOCKS[var4].slipperiness * 0.91F;
                }
            }

            float var10 = 0.16277136F / (var3 * var3 * var3);
            this.updateVelocity(var1, var2, this.onGround ? 0.1F * var10 : 0.02F);
            var3 = 0.91F;
            if (this.onGround) {
                var3 = 0.54600006F;
                int var5 = this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.boundingBox.minY) - 1, MathHelper.floor(this.z));
                if (var5 > 0) {
                    var3 = Block.BLOCKS[var5].slipperiness * 0.91F;
                }
            }

            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= var3;
            this.velocityY *= var3;
            this.velocityZ *= var3;
        }

        this.field_3308 = this.field_3309;
        double var9 = this.x - this.prevX;
        double var11 = this.z - this.prevZ;
        float var7 = MathHelper.sqrt(var9 * var9 + var11 * var11) * 4.0F;
        if (var7 > 1.0F) {
            var7 = 1.0F;
        }

        this.field_3309 = this.field_3309 + (var7 - this.field_3309) * 0.4F;
        this.field_3330 = this.field_3330 + this.field_3309;
    }

    @Override
    public boolean method_2660() {
        return false;
    }
}

