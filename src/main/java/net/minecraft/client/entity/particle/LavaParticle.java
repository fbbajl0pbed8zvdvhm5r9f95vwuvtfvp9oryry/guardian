package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LavaParticle extends Particle {
    private float initialSize;

    protected LavaParticle(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX *= 0.8F;
        this.velocityY *= 0.8F;
        this.velocityZ *= 0.8F;
        this.velocityY = this.random.nextFloat() * 0.4F + 0.05F;
        this.red = this.green = this.blue = 1.0F;
        this.size = this.size * (this.random.nextFloat() * 2.0F + 0.2F);
        this.initialSize = this.size;
        this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        this.noClip = false;
        this.setTextureCoordinates(49);
    }

    @Override
    public int getLightLevel(float var1) {
        float var2 = (this.age + var1) / this.lifetime;
        var2 = MathHelper.clamp(var2, 0.0F, 1.0F);
        int var3 = super.getLightLevel(var1);
        short var4 = 240;
        int var5 = var3 >> 16 & 0xFF;
        return var4 | var5 << 16;
    }

    @Override
    public float getBrightness(float var1) {
        return 1.0F;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = (this.age + var3) / this.lifetime;
        this.size = this.initialSize * (1.0F - var9 * var9);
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

        float var1 = (float)this.age / this.lifetime;
        if (this.random.nextFloat() > var1) {
            this.world.addParticle(ParticleType.SMOKE_NORMAL, this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ);
        }

        this.velocityY -= 0.03;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.999F;
        this.velocityY *= 0.999F;
        this.velocityZ *= 0.999F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

