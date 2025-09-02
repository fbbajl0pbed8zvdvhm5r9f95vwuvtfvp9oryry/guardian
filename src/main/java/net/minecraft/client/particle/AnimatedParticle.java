package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
public abstract class AnimatedParticle extends BillboardParticle {
    protected final SpriteProvider spriteProvider;
    private float targetRed;
    private float targetGreen;
    private float targetBlue;
    private boolean changesColor;

    protected AnimatedParticle(ClientWorld world, double x, double y, double z, SpriteProvider spriteProvider, float upwardsAcceleration) {
        super(world, x, y, z, spriteProvider.method_74304());
        this.velocityMultiplier = 0.91F;
        this.gravityStrength = upwardsAcceleration;
        this.spriteProvider = spriteProvider;
    }

    public void setColor(int rgbHex) {
        float f = ((rgbHex & 0xFF0000) >> 16) / 255.0F;
        float g = ((rgbHex & 0xFF00) >> 8) / 255.0F;
        float h = ((rgbHex & 0xFF) >> 0) / 255.0F;
        float i = 1.0F;
        this.method_74305(f * 1.0F, g * 1.0F, h * 1.0F);
    }

    public void setTargetColor(int rgbHex) {
        this.targetRed = ((rgbHex & 0xFF0000) >> 16) / 255.0F;
        this.targetGreen = ((rgbHex & 0xFF00) >> 8) / 255.0F;
        this.targetBlue = ((rgbHex & 0xFF) >> 0) / 255.0F;
        this.changesColor = true;
    }

    @Override
    public BillboardParticle.class_11941 method_74255() {
        return BillboardParticle.class_11941.TRANSLUCENT;
    }

    @Override
    public void tick() {
        super.tick();
        this.method_74306(this.spriteProvider);
        if (this.age > this.maxAge / 2) {
            this.method_74308(1.0F - ((float)this.age - this.maxAge / 2) / this.maxAge);
            if (this.changesColor) {
                this.field_62633 = this.field_62633 + (this.targetRed - this.field_62633) * 0.2F;
                this.field_62634 = this.field_62634 + (this.targetGreen - this.field_62634) * 0.2F;
                this.field_62635 = this.field_62635 + (this.targetBlue - this.field_62635) * 0.2F;
            }
        }
    }

    @Override
    public int getBrightness(float tint) {
        return 15728880;
    }
}

