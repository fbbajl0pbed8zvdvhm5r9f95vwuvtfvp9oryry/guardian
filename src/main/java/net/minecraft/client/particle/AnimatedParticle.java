package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
public class AnimatedParticle extends SpriteBillboardParticle {
    protected final SpriteProvider spriteProvider;
    private float targetColorRed;
    private float targetColorGreen;
    private float targetColorBlue;
    private boolean changesColor;

    protected AnimatedParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider, float upwardsAcceleration) {
        super(world, x, y, z);
        this.velocityMultiplier = 0.91F;
        this.gravityStrength = upwardsAcceleration;
        this.spriteProvider = spriteProvider;
    }

    public void setColor(int rgbHex) {
        float f = ((rgbHex & 0xFF0000) >> 16) / 255.0F;
        float g = ((rgbHex & 0xFF00) >> 8) / 255.0F;
        float h = ((rgbHex & 0xFF) >> 0) / 255.0F;
        float i = 1.0F;
        this.setColor(f * 1.0F, g * 1.0F, h * 1.0F);
    }

    public void setTargetColor(int rgbHex) {
        this.targetColorRed = ((rgbHex & 0xFF0000) >> 16) / 255.0F;
        this.targetColorGreen = ((rgbHex & 0xFF00) >> 8) / 255.0F;
        this.targetColorBlue = ((rgbHex & 0xFF) >> 0) / 255.0F;
        this.changesColor = true;
    }

    @Override
    public ParticleTextureSheet getType() {
        return ParticleTextureSheet.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        this.setSpriteForAge(this.spriteProvider);
        if (this.age > this.maxAge / 2) {
            this.setColorAlpha(1.0F - ((float)this.age - this.maxAge / 2) / this.maxAge);
            if (this.changesColor) {
                this.colorRed = this.colorRed + (this.targetColorRed - this.colorRed) * 0.2F;
                this.colorGreen = this.colorGreen + (this.targetColorGreen - this.colorGreen) * 0.2F;
                this.colorBlue = this.colorBlue + (this.targetColorBlue - this.colorBlue) * 0.2F;
            }
        }
    }

    @Override
    public int getBrightness(float tint) {
        return 15728880;
    }
}

