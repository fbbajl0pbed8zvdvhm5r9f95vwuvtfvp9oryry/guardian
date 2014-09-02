package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class PortalParticle extends Particle {
    private float prevScale;
    private double startX;
    private double startY;
    private double startZ;

    protected PortalParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.startX = this.x = var2;
        this.startY = this.y = var4;
        this.startZ = this.z = var6;
        float var14 = this.random.nextFloat() * 0.6F + 0.4F;
        this.prevScale = this.scale = this.random.nextFloat() * 0.2F + 0.5F;
        this.red = this.green = this.blue = 1.0F * var14;
        this.green *= 0.3F;
        this.red *= 0.9F;
        this.maxAge = (int)(Math.random() * 10.0) + 40;
        this.noClip = true;
        this.setMiscTexture((int)(Math.random() * 8.0));
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.age + var3) / this.maxAge;
        var9 = 1.0F - var9;
        var9 *= var9;
        var9 = 1.0F - var9;
        this.scale = this.prevScale * var9;
        super.draw(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Override
    public int getLightmapCoordinates(float var1) {
        int var2 = super.getLightmapCoordinates(var1);
        float var3 = (float)this.age / this.maxAge;
        var3 *= var3;
        var3 *= var3;
        int var4 = var2 & 0xFF;
        int var5 = var2 >> 16 & 0xFF;
        var5 += (int)(var3 * 15.0F * 16.0F);
        if (var5 > 240) {
            var5 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        float var2 = super.getBrightnessAtEyes(var1);
        float var3 = (float)this.age / this.maxAge;
        var3 = var3 * var3 * var3 * var3;
        return var2 * (1.0F - var3) + var3;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        float var1 = (float)this.age / this.maxAge;
        float var2 = var1;
        var1 = -var1 + var1 * var1 * 2.0F;
        var1 = 1.0F - var1;
        this.x = this.startX + this.velocityX * var1;
        this.y = this.startY + this.velocityY * var1 + (1.0F - var2);
        this.z = this.startZ + this.velocityZ * var1;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }
    }
}

