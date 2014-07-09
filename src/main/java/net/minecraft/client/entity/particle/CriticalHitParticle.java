package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CriticalHitParticle extends Particle {
    float baseScale;

    protected CriticalHitParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6, var8, var10, var12, 1.0F);
    }

    protected CriticalHitParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += var8 * 0.4;
        this.velocityY += var10 * 0.4;
        this.velocityZ += var12 * 0.4;
        this.red = this.green = this.blue = (float)(Math.random() * 0.3F + 0.6F);
        this.size *= 0.75F;
        this.size *= var14;
        this.baseScale = this.size;
        this.lifetime = (int)(6.0 / (Math.random() * 0.8 + 0.6));
        this.lifetime = (int)(this.lifetime * var14);
        this.noClip = false;
        this.setTextureCoordinates(65);
        this.tick();
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.age + var3) / this.lifetime * 32.0F;
        var9 = MathHelper.clamp(var9, 0.0F, 1.0F);
        this.size = this.baseScale * var9;
        super.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.green = (float)(this.green * 0.96);
        this.blue = (float)(this.blue * 0.9);
        this.velocityX *= 0.7F;
        this.velocityY *= 0.7F;
        this.velocityZ *= 0.7F;
        this.velocityY -= 0.02F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

