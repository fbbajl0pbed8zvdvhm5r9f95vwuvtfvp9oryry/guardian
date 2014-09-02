package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockLeakParticle extends Particle {
    private Material material;
    private int ticks;

    protected BlockLeakParticle(World var1, double var2, double var4, double var6, Material var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
        if (var8 == Material.WATER) {
            this.red = 0.0F;
            this.green = 0.0F;
            this.blue = 1.0F;
        } else {
            this.red = 1.0F;
            this.green = 0.0F;
            this.blue = 0.0F;
        }

        this.setMiscTexture(113);
        this.setBounds(0.01F, 0.01F);
        this.gravityStrength = 0.06F;
        this.material = var8;
        this.ticks = 40;
        this.maxAge = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        this.velocityX = this.velocityY = this.velocityZ = 0.0;
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        return this.material == Material.WATER ? super.getLightmapCoordinates(var1) : 257;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return this.material == Material.WATER ? super.getBrightnessAtEyes(var1) : 1.0F;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.material == Material.WATER) {
            this.red = 0.2F;
            this.green = 0.3F;
            this.blue = 1.0F;
        } else {
            this.red = 1.0F;
            this.green = 16.0F / (40 - this.ticks + 16);
            this.blue = 4.0F / (40 - this.ticks + 8);
        }

        this.velocityY = this.velocityY - this.gravityStrength;
        if (this.ticks-- > 0) {
            this.velocityX *= 0.02;
            this.velocityY *= 0.02;
            this.velocityZ *= 0.02;
            this.setMiscTexture(113);
        } else {
            this.setMiscTexture(112);
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.maxAge-- <= 0) {
            this.remove();
        }

        if (this.onGround) {
            if (this.material == Material.WATER) {
                this.remove();
                this.world.addParticle(ParticleType.WATER, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            } else {
                this.setMiscTexture(114);
            }

            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        BlockPos var1 = new BlockPos(this);
        BlockState var2 = this.world.getBlockState(var1);
        Material var3 = var2.getBlock().getMaterial();
        if (var3.isFluid() || var3.isSolid()) {
            double var4 = 0.0;
            if (var2.getBlock() instanceof AbstractFluidBlock) {
                var4 = AbstractFluidBlock.getHeightPercent((Integer)var2.get(AbstractFluidBlock.LEVEL));
            }

            double var6 = MathHelper.floor(this.y) + 1 - var4;
            if (this.y < var6) {
                this.remove();
            }
        }
    }
}

