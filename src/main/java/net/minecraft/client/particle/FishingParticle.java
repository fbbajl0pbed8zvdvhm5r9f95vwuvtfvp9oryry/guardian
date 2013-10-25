package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FishingParticle extends Particle {
    public FishingParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX *= 0.3F;
        this.velocityY = (float)Math.random() * 0.2F + 0.1F;
        this.velocityZ *= 0.3F;
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setMiscTexture(19);
        this.setBounds(0.01F, 0.01F);
        this.maxAge = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.gravityStrength = 0.0F;
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.velocityY = this.velocityY - this.gravityStrength;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        int var1 = 60 - this.maxAge;
        float var2 = var1 * 0.001F;
        this.setBounds(var2, var2);
        this.setMiscTexture(19 + var1 % 4);
        if (this.maxAge-- <= 0) {
            this.remove();
        }
    }
}

