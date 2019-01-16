package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EmitterParticle extends Particle {
    private final Entity target;
    private int age;
    private final int lifetime;
    private final ParticleOptions options;

    public EmitterParticle(World world, Entity entity, ParticleOptions particleOptions) {
        this(world, entity, particleOptions, 3);
    }

    public EmitterParticle(World world, Entity entity, ParticleOptions particleOptions, int i) {
        super(world, entity.x, entity.getShape().minY + entity.m_94915055() / 2.0F, entity.z, entity.velocityX, entity.velocityY, entity.velocityZ);
        this.target = entity;
        this.lifetime = i;
        this.options = particleOptions;
        this.tick();
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
    }

    @Override
    public void tick() {
        for (int i = 0; i < 16; i++) {
            double d = this.random.nextFloat() * 2.0F - 1.0F;
            double e = this.random.nextFloat() * 2.0F - 1.0F;
            double f = this.random.nextFloat() * 2.0F - 1.0F;
            if (!(d * d + e * e + f * f > 1.0)) {
                double g = this.target.x + d * this.target.m_64705399() / 4.0;
                double h = this.target.getShape().minY + this.target.m_94915055() / 2.0F + e * this.target.m_94915055() / 4.0;
                double j = this.target.z + f * this.target.m_64705399() / 4.0;
                this.world.addParticle(this.options, false, g, h, j, d, e + 0.2, f);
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

