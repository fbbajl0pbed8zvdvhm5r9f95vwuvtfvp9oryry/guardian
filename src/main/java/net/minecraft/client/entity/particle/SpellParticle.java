package net.minecraft.client.entity.particle;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SpellParticle extends Particle {
    private static final Random RANDOM = new Random();
    private int miscTexOffset = 128;

    protected SpellParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.5 - RANDOM.nextDouble(), h, 0.5 - RANDOM.nextDouble());
        this.velocityY *= 0.2F;
        if (g == 0.0 && i == 0.0) {
            this.velocityX *= 0.1F;
            this.velocityZ *= 0.1F;
        }

        this.size *= 0.75F;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public boolean hasNoDepth() {
        return true;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime * 32.0F;
        l = MathHelper.clamp(l, 0.0F, 1.0F);
        super.render(bufferBuilder, entity, f, g, h, i, j, k);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.setTextureCoordinates(this.miscTexOffset + (7 - this.age * 8 / this.lifetime));
        this.velocityY += 0.004;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.y == this.lastY) {
            this.velocityX *= 1.1;
            this.velocityZ *= 1.1;
        }

        this.velocityX *= 0.96F;
        this.velocityY *= 0.96F;
        this.velocityZ *= 0.96F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    public void setMiscTexOffset(int i) {
        this.miscTexOffset = i;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            return new SpellParticle(world, d, e, f, g, h, j);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class InstantFactory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, j);
            ((SpellParticle)particle).setMiscTexOffset(144);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MobAmbientFactory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, j);
            particle.setAlpha(0.15F);
            particle.setColor((float)g, (float)h, (float)j);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class MobFactory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, j);
            particle.setColor((float)g, (float)h, (float)j);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WitchFactory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            Particle particle = new SpellParticle(world, d, e, f, g, h, j);
            ((SpellParticle)particle).setMiscTexOffset(144);
            float k = world.random.nextFloat() * 0.5F + 0.35F;
            particle.setColor(1.0F * k, 0.0F * k, 1.0F * k);
            return particle;
        }
    }
}

