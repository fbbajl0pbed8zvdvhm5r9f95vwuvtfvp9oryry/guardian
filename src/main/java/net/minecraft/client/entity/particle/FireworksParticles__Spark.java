package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FireworksParticles__Spark extends Particle {
    private int texture = 160;
    private boolean trail;
    private boolean flicker;
    private final ParticleManager manager;
    private float fadeRed;
    private float fadeGreen;
    private float fadeBlue;
    private boolean fade;

    public FireworksParticles__Spark(World var1, double var2, double var4, double var6, double var8, double var10, double var12, ParticleManager var14) {
        super(var1, var2, var4, var6);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.manager = var14;
        this.size *= 0.75F;
        this.lifetime = 48 + this.random.nextInt(12);
        this.noClip = false;
    }

    public void setTrail(boolean var1) {
        this.trail = var1;
    }

    public void setFlicker(boolean var1) {
        this.flicker = var1;
    }

    public void setColor(int var1) {
        float var2 = ((var1 & 0xFF0000) >> 16) / 255.0F;
        float var3 = ((var1 & 0xFF00) >> 8) / 255.0F;
        float var4 = ((var1 & 0xFF) >> 0) / 255.0F;
        float var5 = 1.0F;
        this.setColor(var2 * var5, var3 * var5, var4 * var5);
    }

    public void setFade(int var1) {
        this.fadeRed = ((var1 & 0xFF0000) >> 16) / 255.0F;
        this.fadeGreen = ((var1 & 0xFF00) >> 8) / 255.0F;
        this.fadeBlue = ((var1 & 0xFF) >> 0) / 255.0F;
        this.fade = true;
    }

    @Override
    public Box getCollisionShape() {
        return null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!this.flicker || this.age < this.lifetime / 3 || (this.age + this.lifetime) / 3 % 2 == 0) {
            super.render(var1, var2, var3, var4, var5, var6, var7, var8);
        }
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        if (this.age > this.lifetime / 2) {
            this.setAlpha(1.0F - ((float)this.age - this.lifetime / 2) / this.lifetime);
            if (this.fade) {
                this.red = this.red + (this.fadeRed - this.red) * 0.2F;
                this.green = this.green + (this.fadeGreen - this.green) * 0.2F;
                this.blue = this.blue + (this.fadeBlue - this.blue) * 0.2F;
            }
        }

        this.setTextureCoordinates(this.texture + (7 - this.age * 8 / this.lifetime));
        this.velocityY -= 0.004;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.91F;
        this.velocityY *= 0.91F;
        this.velocityZ *= 0.91F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }

        if (this.trail && this.age < this.lifetime / 2 && (this.age + this.lifetime) % 2 == 0) {
            FireworksParticles__Spark var1 = new FireworksParticles__Spark(this.world, this.x, this.y, this.z, 0.0, 0.0, 0.0, this.manager);
            var1.setAlpha(0.99F);
            var1.setColor(this.red, this.green, this.blue);
            var1.age = var1.lifetime / 2;
            if (this.fade) {
                var1.fade = true;
                var1.fadeRed = this.fadeRed;
                var1.fadeGreen = this.fadeGreen;
                var1.fadeBlue = this.fadeBlue;
            }

            var1.flicker = this.flicker;
            this.manager.add(var1);
        }
    }

    @Override
    public int getLightLevel(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightness(float var1) {
        return 1.0F;
    }
}

