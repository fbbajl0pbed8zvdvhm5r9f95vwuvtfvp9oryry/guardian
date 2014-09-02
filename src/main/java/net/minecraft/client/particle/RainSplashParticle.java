package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RainSplashParticle extends Particle {
    protected RainSplashParticle(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX *= 0.3F;
        this.velocityY = Math.random() * 0.2F + 0.1F;
        this.velocityZ *= 0.3F;
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setMiscTexture(19 + this.random.nextInt(4));
        this.setBounds(0.01F, 0.01F);
        this.gravityStrength = 0.06F;
        this.maxAge = (int)(8.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.velocityY = this.velocityY - this.gravityStrength;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.maxAge-- <= 0) {
            this.remove();
        }

        if (this.onGround) {
            if (Math.random() < 0.5) {
                this.remove();
            }

            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        BlockPos var1 = new BlockPos(this);
        BlockState var2 = this.world.getBlockState(var1);
        Block var3 = var2.getBlock();
        var3.setBoundingBox(this.world, var1);
        Material var4 = var2.getBlock().getMaterial();
        if (var4.isFluid() || var4.isSolid()) {
            double var5 = 0.0;
            if (var2.getBlock() instanceof AbstractFluidBlock) {
                var5 = 1.0F - AbstractFluidBlock.getHeightPercent((Integer)var2.get(AbstractFluidBlock.LEVEL));
            } else {
                var5 = var3.getMaxY();
            }

            double var7 = MathHelper.floor(this.y) + var5;
            if (this.y < var7) {
                this.remove();
            }
        }
    }
}

