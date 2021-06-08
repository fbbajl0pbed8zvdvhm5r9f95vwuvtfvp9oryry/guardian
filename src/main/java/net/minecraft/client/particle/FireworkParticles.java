package net.minecraft.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.FireworkRocketItem;

@Environment(EnvType.CLIENT)
public class FireworkParticles {
    @Environment(EnvType.CLIENT)
    public static class FlashProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprite;

        public FlashProvider(SpriteSet spriteSet) {
            this.sprite = spriteSet;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            FireworkParticles.OverlayParticle overlayParticle = new FireworkParticles.OverlayParticle(level, x, y, z);
            overlayParticle.pickSprite(this.sprite);
            return overlayParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class OverlayParticle extends TextureSheetParticle {
        OverlayParticle(ClientLevel clientLevel, double d, double e, double f) {
            super(clientLevel, d, e, f);
            this.lifetime = 4;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }

        @Override
        public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
            this.setAlpha(0.6F - (this.age + partialTicks - 1.0F) * 0.25F * 0.5F);
            super.render(buffer, renderInfo, partialTicks);
        }

        @Override
        public float getQuadSize(float scaleFactor) {
            return 7.1F * Mth.sin((this.age + scaleFactor - 1.0F) * 0.25F * (float) Math.PI);
        }
    }

    @Environment(EnvType.CLIENT)
    static class SparkParticle extends SimpleAnimatedParticle {
        private boolean trail;
        private boolean flicker;
        private final ParticleEngine engine;
        private float fadeR;
        private float fadeG;
        private float fadeB;
        private boolean hasFade;

        SparkParticle(ClientLevel clientLevel, double d, double e, double f, double g, double h, double i, ParticleEngine particleEngine, SpriteSet spriteSet) {
            super(clientLevel, d, e, f, spriteSet, 0.1F);
            this.xd = g;
            this.yd = h;
            this.zd = i;
            this.engine = particleEngine;
            this.quadSize *= 0.75F;
            this.lifetime = 48 + this.random.nextInt(12);
            this.setSpriteFromAge(spriteSet);
        }

        public void setTrail(boolean trail) {
            this.trail = trail;
        }

        public void setFlicker(boolean twinkle) {
            this.flicker = twinkle;
        }

        @Override
        public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
            if (!this.flicker || this.age < this.lifetime / 3 || (this.age + this.lifetime) / 3 % 2 == 0) {
                super.render(buffer, renderInfo, partialTicks);
            }
        }

        @Override
        public void tick() {
            super.tick();
            if (this.trail && this.age < this.lifetime / 2 && (this.age + this.lifetime) % 2 == 0) {
                FireworkParticles.SparkParticle sparkParticle = new FireworkParticles.SparkParticle(
                    this.level, this.x, this.y, this.z, 0.0, 0.0, 0.0, this.engine, this.sprites
                );
                sparkParticle.setAlpha(0.99F);
                sparkParticle.setColor(this.rCol, this.gCol, this.bCol);
                sparkParticle.age = sparkParticle.lifetime / 2;
                if (this.hasFade) {
                    sparkParticle.hasFade = true;
                    sparkParticle.fadeR = this.fadeR;
                    sparkParticle.fadeG = this.fadeG;
                    sparkParticle.fadeB = this.fadeB;
                }

                sparkParticle.flicker = this.flicker;
                this.engine.add(sparkParticle);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SparkProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SparkProvider(SpriteSet spriteSet) {
            this.sprites = spriteSet;
        }

        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            FireworkParticles.SparkParticle sparkParticle = new FireworkParticles.SparkParticle(
                level, x, y, z, xSpeed, ySpeed, zSpeed, Minecraft.getInstance().particleEngine, this.sprites
            );
            sparkParticle.setAlpha(0.99F);
            return sparkParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Starter extends NoRenderParticle {
        private int life;
        private final ParticleEngine engine;
        private ListTag explosions;
        private boolean twinkleDelay;

        public Starter(
            ClientLevel clientLevel,
            double d,
            double e,
            double f,
            double g,
            double h,
            double i,
            ParticleEngine particleEngine,
            @Nullable CompoundTag compoundTag
        ) {
            super(clientLevel, d, e, f);
            this.xd = g;
            this.yd = h;
            this.zd = i;
            this.engine = particleEngine;
            this.lifetime = 8;
            if (compoundTag != null) {
                this.explosions = compoundTag.getList("Explosions", 10);
                if (this.explosions.isEmpty()) {
                    this.explosions = null;
                } else {
                    this.lifetime = this.explosions.size() * 2 - 1;

                    for (int j = 0; j < this.explosions.size(); j++) {
                        CompoundTag compoundTag2 = this.explosions.getCompound(j);
                        if (compoundTag2.getBoolean("Flicker")) {
                            this.twinkleDelay = true;
                            this.lifetime += 15;
                            break;
                        }
                    }
                }
            }
        }

        @Override
        public void tick() {
            if (this.life == 0 && this.explosions != null) {
                boolean bl = this.isFarAwayFromCamera();
                boolean bl2 = false;
                if (this.explosions.size() >= 3) {
                    bl2 = true;
                } else {
                    for (int i = 0; i < this.explosions.size(); i++) {
                        CompoundTag compoundTag = this.explosions.getCompound(i);
                        if (FireworkRocketItem.Shape.byId(compoundTag.getByte("Type")) == FireworkRocketItem.Shape.LARGE_BALL) {
                            bl2 = true;
                            break;
                        }
                    }
                }

                SoundEvent soundEvent;
                if (bl2) {
                    soundEvent = bl ? SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_LARGE_BLAST;
                } else {
                    soundEvent = bl ? SoundEvents.FIREWORK_ROCKET_BLAST_FAR : SoundEvents.FIREWORK_ROCKET_BLAST;
                }

                this.level.playLocalSound(this.x, this.y, this.z, soundEvent, SoundSource.AMBIENT, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
            }

            if (this.life % 2 == 0 && this.explosions != null && this.life / 2 < this.explosions.size()) {
                int j = this.life / 2;
                CompoundTag compoundTag2 = this.explosions.getCompound(j);
                FireworkRocketItem.Shape shape = FireworkRocketItem.Shape.byId(compoundTag2.getByte("Type"));
                boolean bl3 = compoundTag2.getBoolean("Trail");
                boolean bl4 = compoundTag2.getBoolean("Flicker");
                int[] is = compoundTag2.getIntArray("Colors");
                int[] js = compoundTag2.getIntArray("FadeColors");
                if (is.length == 0) {
                    is = new int[]{DyeColor.BLACK.getFireworkColor()};
                }

                switch (shape) {
                    case SMALL_BALL:
                    default:
                        this.createParticleBall(0.25, 2, is, js, bl3, bl4);
                        break;
                    case LARGE_BALL:
                        this.createParticleBall(0.5, 4, is, js, bl3, bl4);
                        break;
                    case STAR:
                        this.createParticleShape(
                            0.5,
                            new double[][]{
                                {0.0, 1.0},
                                {0.3455, 0.309},
                                {0.9511, 0.309},
                                {0.3795918367346939, -0.12653061224489795},
                                {0.6122448979591837, -0.8040816326530612},
                                {0.0, -0.35918367346938773}
                            },
                            is,
                            js,
                            bl3,
                            bl4,
                            false
                        );
                        break;
                    case CREEPER:
                        this.createParticleShape(
                            0.5,
                            new double[][]{
                                {0.0, 0.2},
                                {0.2, 0.2},
                                {0.2, 0.6},
                                {0.6, 0.6},
                                {0.6, 0.2},
                                {0.2, 0.2},
                                {0.2, 0.0},
                                {0.4, 0.0},
                                {0.4, -0.6},
                                {0.2, -0.6},
                                {0.2, -0.4},
                                {0.0, -0.4}
                            },
                            is,
                            js,
                            bl3,
                            bl4,
                            true
                        );
                        break;
                    case BURST:
                        this.createParticleBurst(is, js, bl3, bl4);
                }

                int k = is[0];
                float f = ((k & 0xFF0000) >> 16) / 255.0F;
                float g = ((k & 0xFF00) >> 8) / 255.0F;
                float h = ((k & 0xFF) >> 0) / 255.0F;
                Particle particle = this.engine.createParticle(ParticleTypes.FLASH, this.x, this.y, this.z, 0.0, 0.0, 0.0);
                particle.setColor(f, g, h);
            }

            this.life++;
            if (this.life > this.lifetime) {
                if (this.twinkleDelay) {
                    boolean bl5 = this.isFarAwayFromCamera();
                    SoundEvent soundEvent3 = bl5 ? SoundEvents.FIREWORK_ROCKET_TWINKLE_FAR : SoundEvents.FIREWORK_ROCKET_TWINKLE;
                    this.level.playLocalSound(this.x, this.y, this.z, soundEvent3, SoundSource.AMBIENT, 20.0F, 0.9F + this.random.nextFloat() * 0.15F, true);
                }

                this.remove();
            }
        }

        private boolean isFarAwayFromCamera() {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.gameRenderer.getMainCamera().getPosition().distanceToSqr(this.x, this.y, this.z) >= 256.0;
        }

        /**
         * Creates a single particle.
         */
        private void createParticle(
            double x,
            double y,
            double z,
            double motionX,
            double motionY,
            double motionZ,
            int[] sparkColors,
            int[] sparkColorFades,
            boolean hasTrail,
            boolean hasTwinkle
        ) {
            FireworkParticles.SparkParticle sparkParticle = (FireworkParticles.SparkParticle)this.engine
                .createParticle(ParticleTypes.FIREWORK, x, y, z, motionX, motionY, motionZ);
            sparkParticle.setTrail(hasTrail);
            sparkParticle.setFlicker(hasTwinkle);
            sparkParticle.setAlpha(0.99F);
            int i = this.random.nextInt(sparkColors.length);
            sparkParticle.setColor(sparkColors[i]);
            if (sparkColorFades.length > 0) {
                sparkParticle.setFadeColor(Util.getRandom(sparkColorFades, this.random));
            }
        }

        /**
         * Creates a small ball or large ball type explosion effect.
         */
        private void createParticleBall(double speed, int size, int[] colours, int[] fadeColours, boolean trail, boolean twinkle) {
            double d = this.x;
            double e = this.y;
            double f = this.z;

            for (int i = -size; i <= size; i++) {
                for (int j = -size; j <= size; j++) {
                    for (int k = -size; k <= size; k++) {
                        double g = j + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                        double h = i + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                        double l = k + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                        double m = Math.sqrt(g * g + h * h + l * l) / speed + this.random.nextGaussian() * 0.05;
                        this.createParticle(d, e, f, g / m, h / m, l / m, colours, fadeColours, trail, twinkle);
                        if (i != -size && i != size && j != -size && j != size) {
                            k += size * 2 - 1;
                        }
                    }
                }
            }
        }

        /**
         * Creates a creeper-shaped or star-shaped explosion.
         */
        private void createParticleShape(double speed, double[][] shape, int[] colours, int[] fadeColours, boolean trail, boolean twinkle, boolean bl) {
            double d = shape[0][0];
            double e = shape[0][1];
            this.createParticle(this.x, this.y, this.z, d * speed, e * speed, 0.0, colours, fadeColours, trail, twinkle);
            float f = this.random.nextFloat() * (float) Math.PI;
            double g = bl ? 0.034 : 0.34;

            for (int i = 0; i < 3; i++) {
                double h = f + i * (float) Math.PI * g;
                double j = d;
                double k = e;

                for (int l = 1; l < shape.length; l++) {
                    double m = shape[l][0];
                    double n = shape[l][1];

                    for (double o = 0.25; o <= 1.0; o += 0.25) {
                        double p = Mth.lerp(o, j, m) * speed;
                        double q = Mth.lerp(o, k, n) * speed;
                        double r = p * Math.sin(h);
                        p *= Math.cos(h);

                        for (double s = -1.0; s <= 1.0; s += 2.0) {
                            this.createParticle(this.x, this.y, this.z, p * s, q, r * s, colours, fadeColours, trail, twinkle);
                        }
                    }

                    j = m;
                    k = n;
                }
            }
        }

        /**
         * Creates a burst type explosion effect.
         */
        private void createParticleBurst(int[] colours, int[] fadeColours, boolean trail, boolean twinkle) {
            double d = this.random.nextGaussian() * 0.05;
            double e = this.random.nextGaussian() * 0.05;

            for (int i = 0; i < 70; i++) {
                double f = this.xd * 0.5 + this.random.nextGaussian() * 0.15 + d;
                double g = this.zd * 0.5 + this.random.nextGaussian() * 0.15 + e;
                double h = this.yd * 0.5 + this.random.nextDouble() * 0.5;
                this.createParticle(this.x, this.y, this.z, f, h, g, colours, fadeColours, trail, twinkle);
            }
        }
    }
}

