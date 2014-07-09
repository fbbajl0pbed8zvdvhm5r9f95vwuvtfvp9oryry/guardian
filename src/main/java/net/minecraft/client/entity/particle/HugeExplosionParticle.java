package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class HugeExplosionParticle extends Particle {
    private int age;
    private int maxAge = 8;

    protected HugeExplosionParticle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 6; var1++) {
            double var2 = this.x + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            double var4 = this.y + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            double var6 = this.z + (this.random.nextDouble() - this.random.nextDouble()) * 4.0;
            this.world.addParticle(ParticleType.EXPLOSION_LARGE, var2, var4, var6, (float)this.age / this.maxAge, 0.0, 0.0);
        }

        this.age++;
        if (this.age == this.maxAge) {
            this.remove();
        }
    }

    @Override
    public int getAtlasType() {
        return 1;
    }
}

