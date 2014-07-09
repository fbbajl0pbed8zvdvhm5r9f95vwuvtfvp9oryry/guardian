package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CloudParticle extends Particle {
    float baseScale;

    protected CloudParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        float var14 = 2.5F;
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += var8;
        this.velocityY += var10;
        this.velocityZ += var12;
        this.red = this.green = this.blue = 1.0F - (float)(Math.random() * 0.3F);
        this.size *= 0.75F;
        this.size *= var14;
        this.baseScale = this.size;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.3));
        this.lifetime = (int)(this.lifetime * var14);
        this.noClip = false;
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

        this.setTextureCoordinates(7 - this.age * 8 / this.lifetime);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.96F;
        this.velocityY *= 0.96F;
        this.velocityZ *= 0.96F;
        PlayerEntity var1 = this.world.getNearestPlayer(this, 2.0);
        if (var1 != null && this.y > var1.getShape().minY) {
            this.y = this.y + (var1.getShape().minY - this.y) * 0.2;
            this.velocityY = this.velocityY + (var1.velocityY - this.velocityY) * 0.2;
            this.setPosition(this.x, this.y, this.z);
        }

        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

