package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class AnimatedParticle extends Particle {
    private final int velocityX;
    private final int velocityY;
    private final float velocityZ;
    private float fadeRed;
    private float fadeGreen;
    private float fadeBlue;
    private boolean fade;

    public AnimatedParticle(World world, double d, double e, double f, int i, int j, float g) {
        super(world, d, e, f);
        this.velocityX = i;
        this.velocityY = j;
        this.velocityZ = g;
    }

    public void setColor(int i) {
        float f = ((i & 0xFF0000) >> 16) / 255.0F;
        float g = ((i & 0xFF00) >> 8) / 255.0F;
        float h = ((i & 0xFF) >> 0) / 255.0F;
        float j = 1.0F;
        this.setColor(f * j, g * j, h * j);
    }

    public void setFadeColor(int i) {
        this.fadeRed = ((i & 0xFF0000) >> 16) / 255.0F;
        this.fadeGreen = ((i & 0xFF00) >> 8) / 255.0F;
        this.fadeBlue = ((i & 0xFF) >> 0) / 255.0F;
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

        this.setTextureCoordinates(this.velocityX + (this.velocityY - 1 - this.age * this.velocityY / this.lifetime));
        this.velocityY = this.velocityY + this.velocityZ;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.91F;
        this.velocityY *= 0.91F;
        this.velocityZ *= 0.91F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    @Override
    public int getLightLevel(float f) {
        return 15728880;
    }

    @Override
    public float getBrightness(float f) {
        return 1.0F;
    }
}

