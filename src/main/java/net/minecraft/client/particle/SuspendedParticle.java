package net.minecraft.client.particle;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.SimpleParticleType;

@Environment(EnvType.CLIENT)
public class SuspendedParticle extends TextureSheetParticle {
    private SuspendedParticle(ClientLevel clientLevel, double d, double e, double f) {
        super(clientLevel, d, e - 0.125, f);
        this.rCol = 0.4F;
        this.gCol = 0.4F;
        this.bCol = 0.7F;
        this.setSize(0.01F, 0.01F);
        this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.2F);
        this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        this.hasPhysics = false;
    }

    private SuspendedParticle(ClientLevel clientLevel, double d, double e, double f, double g, double h, double i) {
        super(clientLevel, d, e - 0.125, f, g, h, i);
        this.setSize(0.01F, 0.01F);
        this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.6F);
        this.lifetime = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        this.hasPhysics = false;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
        } else {
            this.move(this.xd, this.yd, this.zd);
        }
    }

    @Environment(EnvType.CLIENT)
    public static class CrimsonSporeProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public CrimsonSporeProvider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            Random random = level.random;
            double d = random.nextGaussian() * 1.0E-6F;
            double e = random.nextGaussian() * 1.0E-4F;
            double f = random.nextGaussian() * 1.0E-6F;
            SuspendedParticle suspendedParticle = new SuspendedParticle(level, x, y, z, d, e, f);
            suspendedParticle.pickSprite(this.sprite);
            suspendedParticle.setColor(0.9F, 0.4F, 0.5F);
            return suspendedParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class UnderwaterProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public UnderwaterProvider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            SuspendedParticle suspendedParticle = new SuspendedParticle(level, x, y, z);
            suspendedParticle.pickSprite(this.sprite);
            return suspendedParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class WarpedSporeProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public WarpedSporeProvider(SpriteSet sprites) {
            this.sprite = sprites;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            double d = level.random.nextFloat() * -1.9 * level.random.nextFloat() * 0.1;
            SuspendedParticle suspendedParticle = new SuspendedParticle(level, x, y, z, 0.0, d, 0.0);
            suspendedParticle.pickSprite(this.sprite);
            suspendedParticle.setColor(0.1F, 0.1F, 0.3F);
            suspendedParticle.setSize(0.001F, 0.001F);
            return suspendedParticle;
        }
    }
}

