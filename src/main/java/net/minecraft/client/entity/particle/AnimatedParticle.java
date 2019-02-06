package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_2206606;
import net.minecraft.unmapped.C_3465323;
import net.minecraft.unmapped.C_9875924;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class AnimatedParticle extends C_3465323 {
    protected final C_9875924 f_5919408;
    private final float velocityZ;
    private float friction = 0.91F;
    private float fadeRed;
    private float fadeGreen;
    private float fadeBlue;
    private boolean fade;

    protected AnimatedParticle(World world, double d, double e, double f, C_9875924 c_9875924, float g) {
        super(world, d, e, f);
        this.f_5919408 = c_9875924;
        this.velocityZ = g;
    }

    public void setColor(int i) {
        float f = ((i & 0xFF0000) >> 16) / 255.0F;
        float g = ((i & 0xFF00) >> 8) / 255.0F;
        float h = ((i & 0xFF) >> 0) / 255.0F;
        float j = 1.0F;
        this.setColor(f * 1.0F, g * 1.0F, h * 1.0F);
    }

    public void setFadeColor(int i) {
        this.fadeRed = ((i & 0xFF0000) >> 16) / 255.0F;
        this.fadeGreen = ((i & 0xFF00) >> 8) / 255.0F;
        this.fadeBlue = ((i & 0xFF) >> 0) / 255.0F;
        this.fade = true;
    }

    @Override
    public C_2206606 m_7185001() {
        return C_2206606.f_0247475;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            this.m_2443314(this.f_5919408);
            if (this.age > this.lifetime / 2) {
                this.setAlpha(1.0F - ((float)this.age - this.lifetime / 2) / this.lifetime);
                if (this.fade) {
                    this.red = this.red + (this.fadeRed - this.red) * 0.2F;
                    this.green = this.green + (this.fadeGreen - this.green) * 0.2F;
                    this.blue = this.blue + (this.fadeBlue - this.blue) * 0.2F;
                }
            }

            this.velocityY = this.velocityY + this.velocityZ;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX = this.velocityX * this.friction;
            this.velocityY = this.velocityY * this.friction;
            this.velocityZ = this.velocityZ * this.friction;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }
        }
    }

    @Override
    public int getLightColor(float f) {
        return 15728880;
    }

    protected void setFriction(float f) {
        this.friction = f;
    }
}

