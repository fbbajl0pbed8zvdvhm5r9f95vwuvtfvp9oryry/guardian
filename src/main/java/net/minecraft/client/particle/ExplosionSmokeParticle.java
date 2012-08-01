package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ExplosionSmokeParticle extends Particle {
    public ExplosionSmokeParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.velocityX = var8 + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
        this.velocityY = var10 + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
        this.velocityZ = var12 + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
        this.red = this.green = this.blue = this.random.nextFloat() * 0.3F + 0.7F;
        this.scale = this.random.nextFloat() * this.random.nextFloat() * 6.0F + 1.0F;
        this.maxAge = (int)(16.0 / (this.random.nextFloat() * 0.8 + 0.2)) + 2;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }

        this.setMiscTexture(7 - this.age * 8 / this.maxAge);
        this.velocityY += 0.004;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.9F;
        this.velocityY *= 0.9F;
        this.velocityZ *= 0.9F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

