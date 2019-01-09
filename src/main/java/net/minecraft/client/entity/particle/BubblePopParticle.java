package net.minecraft.client.entity.particle;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.unmapped.C_49686641;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BubblePopParticle extends C_49686641 {
    protected BubblePopParticle(World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.setTextureCoordinates(256);
        this.lifetime = 4;
        this.gravity = 0.008F;
        this.velocityX = g;
        this.velocityY = h;
        this.velocityZ = i;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.velocityY = this.velocityY - this.gravity;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            int i = this.age * 5 / this.lifetime;
            if (i <= 4) {
                this.setTextureCoordinates(256 + i);
            }
        }
    }

    @Override
    public void setTextureCoordinates(int i) {
        if (this.getAtlasType() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }

        this.spriteRow = 2 * i % 16;
        this.spriteColumn = i / 16;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        @Nullable
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new BubblePopParticle(world, d, e, f, g, h, i);
        }
    }
}

