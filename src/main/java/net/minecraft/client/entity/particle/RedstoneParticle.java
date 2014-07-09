package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class RedstoneParticle extends Particle {
    float initialSize;

    protected RedstoneParticle(World var1, double var2, double var4, double var6, float var8, float var9, float var10) {
        this(var1, var2, var4, var6, 1.0F, var8, var9, var10);
    }

    protected RedstoneParticle(World var1, double var2, double var4, double var6, float var8, float var9, float var10, float var11) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        if (var9 == 0.0F) {
            var9 = 1.0F;
        }

        float var12 = (float)Math.random() * 0.4F + 0.6F;
        this.red = ((float)(Math.random() * 0.2F) + 0.8F) * var9 * var12;
        this.green = ((float)(Math.random() * 0.2F) + 0.8F) * var10 * var12;
        this.blue = ((float)(Math.random() * 0.2F) + 0.8F) * var11 * var12;
        this.size *= 0.75F;
        this.size *= var8;
        this.initialSize = this.size;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.lifetime = (int)(this.lifetime * var8);
        this.noClip = false;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.age + var3) / this.lifetime * 32.0F;
        var9 = MathHelper.clamp(var9, 0.0F, 1.0F);
        this.size = this.initialSize * var9;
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
        if (this.y == this.lastY) {
            this.velocityX *= 1.1;
            this.velocityZ *= 1.1;
        }

        this.velocityX *= 0.96F;
        this.velocityY *= 0.96F;
        this.velocityZ *= 0.96F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

