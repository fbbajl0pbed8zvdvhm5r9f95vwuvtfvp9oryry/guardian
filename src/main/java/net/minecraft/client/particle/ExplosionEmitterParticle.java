package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tessellator;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ExplosionEmitterParticle extends Particle {
    private int age_ = 0;
    private int maxAge_ = 0;

    public ExplosionEmitterParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.maxAge_ = 8;
    }

    @Override
    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 6; var1++) {
            double var2 = this.x + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            double var4 = this.y + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            double var6 = this.z + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            this.world.spawnParticle("largeexplode", var2, var4, var6, (float)this.age_ / this.maxAge_, 0.0, 0.0);
        }

        this.age_++;
        if (this.age_ == this.maxAge_) {
            this.remove();
        }
    }

    @Override
    public int getLayer() {
        return 1;
    }
}

