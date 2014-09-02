package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EmitterParticle extends Particle {
    private Entity entity;
    private int emitterAge;
    private int maxEmitterAge;
    private ParticleType types;

    public EmitterParticle(World var1, Entity var2, ParticleType var3) {
        super(var1, var2.x, var2.getBoundingBox().minY + var2.height / 2.0F, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.entity = var2;
        this.maxEmitterAge = 3;
        this.types = var3;
        this.tick();
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 16; var1++) {
            double var2 = this.random.nextFloat() * 2.0F - 1.0F;
            double var4 = this.random.nextFloat() * 2.0F - 1.0F;
            double var6 = this.random.nextFloat() * 2.0F - 1.0F;
            if (!(var2 * var2 + var4 * var4 + var6 * var6 > 1.0)) {
                double var8 = this.entity.x + var2 * this.entity.width / 4.0;
                double var10 = this.entity.getBoundingBox().minY + this.entity.height / 2.0F + var4 * this.entity.height / 4.0;
                double var12 = this.entity.z + var6 * this.entity.width / 4.0;
                this.world.addParticle(this.types, false, var8, var10, var12, var2, var4 + 0.2, var6);
            }
        }

        this.emitterAge++;
        if (this.emitterAge >= this.maxEmitterAge) {
            this.remove();
        }
    }

    @Override
    public int getLayer() {
        return 3;
    }
}

