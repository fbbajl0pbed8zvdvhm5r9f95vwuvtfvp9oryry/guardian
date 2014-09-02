package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class VillageParticle extends Particle {
    protected VillageParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        float var14 = this.random.nextFloat() * 0.1F + 0.2F;
        this.red = var14;
        this.green = var14;
        this.blue = var14;
        this.setMiscTexture(0);
        this.setBounds(0.02F, 0.02F);
        this.scale = this.scale * (this.random.nextFloat() * 0.6F + 0.5F);
        this.velocityX *= 0.02F;
        this.velocityY *= 0.02F;
        this.velocityZ *= 0.02F;
        this.maxAge = (int)(20.0 / (Math.random() * 0.8 + 0.2));
        this.noClip = true;
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.99;
        this.velocityY *= 0.99;
        this.velocityZ *= 0.99;
        if (this.maxAge-- <= 0) {
            this.remove();
        }
    }
}

