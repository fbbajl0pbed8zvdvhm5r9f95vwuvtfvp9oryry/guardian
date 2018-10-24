package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class CloudParticle extends Particle {
    private final float baseScale;

    protected CloudParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        float j = 2.5F;
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g;
        this.velocityY += h;
        this.velocityZ += i;
        float k = 1.0F - (float)(Math.random() * 0.3F);
        this.red = k;
        this.green = k;
        this.blue = k;
        this.size *= 0.75F;
        this.size *= 2.5F;
        this.baseScale = this.size;
        this.lifetime = (int)(8.0 / (Math.random() * 0.8 + 0.3));
        this.lifetime = (int)(this.lifetime * 2.5F);
        this.lifetime = Math.max(this.lifetime, 1);
        this.hasPhysics = false;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.lifetime * 32.0F;
        l = MathHelper.clamp(l, 0.0F, 1.0F);
        this.size = this.baseScale * l;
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

        this.setTextureCoordinates(7 - this.age * 8 / this.lifetime);
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.96F;
        this.velocityY *= 0.96F;
        this.velocityZ *= 0.96F;
        PlayerEntity playerEntity = this.world.getNearestPlayer(this.x, this.y, this.z, 2.0, false);
        if (playerEntity != null) {
            Box box = playerEntity.getShape();
            if (this.y > box.minY) {
                this.y = this.y + (box.minY - this.y) * 0.2;
                this.velocityY = this.velocityY + (playerEntity.velocityY - this.velocityY) * 0.2;
                this.setPos(this.x, this.y, this.z);
            }
        }

        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class C_76890541 implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            Particle particle = new CloudParticle(world, d, e, f, g, h, i);
            particle.setColor(200.0F, 50.0F, 120.0F);
            particle.setAlpha(0.4F);
            return particle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new CloudParticle(world, d, e, f, g, h, i);
        }
    }
}

