package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeFireSmokeParticle extends Particle {
    float field_1700;

    public LargeFireSmokeParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6, var8, var10, var12, 1.0F);
    }

    public LargeFireSmokeParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += var8 * 0.4;
        this.velocityY += var10 * 0.4;
        this.velocityZ += var12 * 0.4;
        this.red = this.green = this.blue = (float)(Math.random() * 0.3F + 0.6F);
        this.scale *= 0.75F;
        this.scale *= var14;
        this.field_1700 = this.scale;
        this.maxAge = (int)(6.0 / (Math.random() * 0.8 + 0.6));
        this.maxAge = (int)(this.maxAge * var14);
        this.noClip = false;
        this.setMiscTexture(65);
        this.tick();
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.age + var2) / this.maxAge * 32.0F;
        if (var8 < 0.0F) {
            var8 = 0.0F;
        }

        if (var8 > 1.0F) {
            var8 = 1.0F;
        }

        this.scale = this.field_1700 * var8;
        super.method_1283(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.green = (float)(this.green * 0.96);
        this.blue = (float)(this.blue * 0.9);
        this.velocityX *= 0.7F;
        this.velocityY *= 0.7F;
        this.velocityZ *= 0.7F;
        this.velocityY -= 0.02F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }
}

