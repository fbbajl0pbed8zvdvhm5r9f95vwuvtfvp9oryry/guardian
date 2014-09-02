package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class ExplosionEmitterParticle extends Particle {
    private int age_;
    private int maxAge_ = 8;

    protected ExplosionEmitterParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 6; var1++) {
            double var2 = this.x + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            double var4 = this.y + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            double var6 = this.z + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            this.world.addParticle(ParticleType.LARGE_EXPLOSION, var2, var4, var6, (float)this.age_ / this.maxAge_, 0.0, 0.0);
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

