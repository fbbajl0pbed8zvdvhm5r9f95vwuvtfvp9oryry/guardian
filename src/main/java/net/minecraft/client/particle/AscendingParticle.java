package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class AscendingParticle extends BillboardParticle {
    private final SpriteProvider spriteProvider;

    protected AscendingParticle(
        ClientWorld clientWorld,
        double x,
        double y,
        double z,
        float randomVelocityXMultiplier,
        float randomVelocityYMultiplier,
        float randomVelocityZMultiplier,
        double velocityX,
        double velocityY,
        double velocityZ,
        float scaleMultiplier,
        SpriteProvider spriteProvider,
        float colorMultiplier,
        int baseMaxAge,
        float gravityStrength,
        boolean collidesWithWorld
    ) {
        super(clientWorld, x, y, z, 0.0, 0.0, 0.0, spriteProvider.method_74304());
        this.velocityMultiplier = 0.96F;
        this.gravityStrength = gravityStrength;
        this.ascending = true;
        this.spriteProvider = spriteProvider;
        this.velocityX *= randomVelocityXMultiplier;
        this.velocityY *= randomVelocityYMultiplier;
        this.velocityZ *= randomVelocityZMultiplier;
        this.velocityX += velocityX;
        this.velocityY += velocityY;
        this.velocityZ += velocityZ;
        float f = this.random.nextFloat() * colorMultiplier;
        this.field_62633 = f;
        this.field_62634 = f;
        this.field_62635 = f;
        this.scale *= 0.75F * scaleMultiplier;
        this.maxAge = (int)(baseMaxAge / (this.random.nextFloat() * 0.8 + 0.2) * scaleMultiplier);
        this.maxAge = Math.max(this.maxAge, 1);
        this.method_74306(spriteProvider);
        this.collidesWithWorld = collidesWithWorld;
    }

    @Override
    public BillboardParticle.class_11941 method_74255() {
        return BillboardParticle.class_11941.OPAQUE;
    }

    @Override
    public float getSize(float tickProgress) {
        return this.scale * MathHelper.clamp((this.age + tickProgress) / this.maxAge * 32.0F, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        this.method_74306(this.spriteProvider);
    }
}

