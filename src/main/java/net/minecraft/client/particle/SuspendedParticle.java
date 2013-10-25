package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SuspendedParticle extends Particle {
    public SuspendedParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4 - 0.125, var6, var8, var10, var12);
        this.red = 0.4F;
        this.green = 0.4F;
        this.blue = 0.7F;
        this.setMiscTexture(0);
        this.setBounds(0.01F, 0.01F);
        this.scale = this.scale * (this.random.nextFloat() * 0.6F + 0.2F);
        this.velocityX = var8 * 0.0;
        this.velocityY = var10 * 0.0;
        this.velocityZ = var12 * 0.0;
        this.maxAge = (int)(16.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.world.getBlock(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)).getMaterial() != Material.WATER) {
            this.remove();
        }

        if (this.maxAge-- <= 0) {
            this.remove();
        }
    }
}

