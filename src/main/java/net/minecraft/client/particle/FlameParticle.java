package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FlameParticle extends Particle {
    private float prevScale;

    public FlameParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.velocityX = this.velocityX * 0.01F + var8;
        this.velocityY = this.velocityY * 0.01F + var10;
        this.velocityZ = this.velocityZ * 0.01F + var12;
        var2 += (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        var4 += (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        var6 += (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
        this.prevScale = this.scale;
        this.red = this.green = this.blue = 1.0F;
        this.maxAge = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
        this.noClip = true;
        this.setMiscTexture(48);
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.age + var2) / this.maxAge;
        this.scale = this.prevScale * (1.0F - var8 * var8 * 0.5F);
        super.method_1283(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        float var2 = (this.age + var1) / this.maxAge;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        int var3 = super.getLightmapCoordinates(var1);
        int var4 = var3 & 0xFF;
        int var5 = var3 >> 16 & 0xFF;
        var4 += (int)(var2 * 15.0F * 16.0F);
        if (var4 > 240) {
            var4 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        float var2 = (this.age + var1) / this.maxAge;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        float var3 = super.getBrightnessAtEyes(var1);
        return var3 * var2 + (1.0F - var2);
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.96F;
        this.velocityY *= 0.96F;
        this.velocityZ *= 0.96F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

