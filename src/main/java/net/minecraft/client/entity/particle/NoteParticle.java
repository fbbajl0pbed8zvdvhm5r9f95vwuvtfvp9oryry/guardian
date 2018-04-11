package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class NoteParticle extends Particle {
    private final float initialSize;

    protected NoteParticle(World world, double d, double e, double f, double g, double h, double i) {
        this(world, d, e, f, g, h, i, 2.0F);
    }

    protected NoteParticle(World world, double d, double e, double f, double g, double h, double i, float j) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.velocityX *= 0.01F;
        this.velocityY *= 0.01F;
        this.velocityZ *= 0.01F;
        this.velocityY += 0.2;
        this.red = MathHelper.sin(((float)g + 0.0F) * (float) (Math.PI * 2)) * 0.65F + 0.35F;
        this.green = MathHelper.sin(((float)g + 0.33333334F) * (float) (Math.PI * 2)) * 0.65F + 0.35F;
        this.blue = MathHelper.sin(((float)g + 0.6666667F) * (float) (Math.PI * 2)) * 0.65F + 0.35F;
        this.size *= 0.75F;
        this.size *= j;
        this.initialSize = this.size;
        this.lifetime = 6;
        this.setTextureCoordinates(64);
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime * 32.0F;
        l = MathHelper.clamp(l, 0.0F, 1.0F);
        this.size = this.initialSize * l;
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

        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.y == this.lastY) {
            this.velocityX *= 1.1;
            this.velocityZ *= 1.1;
        }

        this.velocityX *= 0.66F;
        this.velocityY *= 0.66F;
        this.velocityZ *= 0.66F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new NoteParticle(world, d, e, f, g, h, i);
        }
    }
}

