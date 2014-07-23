package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EmitterParticle extends Particle {
    private Entity target;
    private int age;
    private int lifetime;
    private ParticleType type;

    public EmitterParticle(World var1, Entity var2, ParticleType var3) {
        super(var1, var2.x, var2.getShape().minY + var2.height / 2.0F, var2.z, var2.velocityX, var2.velocityY, var2.velocityZ);
        this.target = var2;
        this.lifetime = 3;
        this.type = var3;
        this.tick();
    }

    @Override
    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
    }

    @Override
    public void tick() {
        for (int var1 = 0; var1 < 16; var1++) {
            double var2 = this.random.nextFloat() * 2.0F - 1.0F;
            double var4 = this.random.nextFloat() * 2.0F - 1.0F;
            double var6 = this.random.nextFloat() * 2.0F - 1.0F;
            if (!(var2 * var2 + var4 * var4 + var6 * var6 > 1.0)) {
                double var8 = this.target.x + var2 * this.target.width / 4.0;
                double var10 = this.target.getShape().minY + this.target.height / 2.0F + var4 * this.target.height / 4.0;
                double var12 = this.target.z + var6 * this.target.width / 4.0;
                this.world.addParticle(this.type, false, var8, var10, var12, var2, var4 + 0.2, var6);
            }
        }

        this.age++;
        if (this.age >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    public int getAtlasType() {
        return 3;
    }
}

