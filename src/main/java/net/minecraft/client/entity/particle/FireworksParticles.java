package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.item.DyeColor;
import net.minecraft.item.FireworksItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FireworksParticles {
    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            FireworksParticles.Spark spark = new FireworksParticles.Spark(world, d, e, f, g, h, i, Minecraft.getInstance().particleManager);
            spark.setAlpha(0.99F);
            return spark;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Overlay extends Particle {
        protected Overlay(World world, double d, double e, double f) {
            super(world, d, e, f);
            this.lifetime = 4;
        }

        @Override
        public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
            float l = 0.25F;
            float m = 0.5F;
            float n = 0.125F;
            float o = 0.375F;
            float p = 7.1F * MathHelper.sin((this.age + f - 1.0F) * 0.25F * (float) Math.PI);
            this.setAlpha(0.6F - (this.age + f - 1.0F) * 0.25F * 0.5F);
            float q = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
            float r = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
            float s = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
            int t = this.getLightColor(f);
            int u = t >> 16 & 65535;
            int v = t & 65535;
            bufferBuilder.vertex(q - g * p - j * p, r - h * p, s - i * p - k * p)
                .texture(0.5, 0.375)
                .color(this.red, this.green, this.blue, this.alpha)
                .texture(u, v)
                .nextVertex();
            bufferBuilder.vertex(q - g * p + j * p, r + h * p, s - i * p + k * p)
                .texture(0.5, 0.125)
                .color(this.red, this.green, this.blue, this.alpha)
                .texture(u, v)
                .nextVertex();
            bufferBuilder.vertex(q + g * p + j * p, r + h * p, s + i * p + k * p)
                .texture(0.25, 0.125)
                .color(this.red, this.green, this.blue, this.alpha)
                .texture(u, v)
                .nextVertex();
            bufferBuilder.vertex(q + g * p - j * p, r - h * p, s + i * p - k * p)
                .texture(0.25, 0.375)
                .color(this.red, this.green, this.blue, this.alpha)
                .texture(u, v)
                .nextVertex();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Spark extends AnimatedParticle {
        private boolean trail;
        private boolean flicker;
        private final ParticleManager manager;
        private float fadeRed;
        private float fadeGreen;
        private float fadeBlue;
        private boolean fade;

        public Spark(World world, double d, double e, double f, double g, double h, double i, ParticleManager particleManager) {
            super(world, d, e, f, 160, 8, -0.004F);
            this.velocityX = g;
            this.velocityY = h;
            this.velocityZ = i;
            this.manager = particleManager;
            this.size *= 0.75F;
            this.lifetime = 48 + this.random.nextInt(12);
        }

        public void setTrail(boolean bl) {
            this.trail = bl;
        }

        public void setFlicker(boolean bl) {
            this.flicker = bl;
        }

        @Override
        public boolean hasNoDepth() {
            return true;
        }

        @Override
        public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
            if (!this.flicker || this.age < this.lifetime / 3 || (this.age + this.lifetime) / 3 % 2 == 0) {
                super.render(bufferBuilder, entity, f, g, h, i, j, k);
            }
        }

        @Override
        public void tick() {
            super.tick();
            if (this.trail && this.age < this.lifetime / 2 && (this.age + this.lifetime) % 2 == 0) {
                FireworksParticles.Spark spark = new FireworksParticles.Spark(this.world, this.x, this.y, this.z, 0.0, 0.0, 0.0, this.manager);
                spark.setAlpha(0.99F);
                spark.setColor(this.red, this.green, this.blue);
                spark.age = spark.lifetime / 2;
                if (this.fade) {
                    spark.fade = true;
                    spark.fadeRed = this.fadeRed;
                    spark.fadeGreen = this.fadeGreen;
                    spark.fadeBlue = this.fadeBlue;
                }

                spark.flicker = this.flicker;
                this.manager.add(spark);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Starter extends Particle {
        private int life;
        private final ParticleManager manager;
        private NbtList explosions;
        private boolean twinkleDelay;

        public Starter(
            World world, double d, double e, double f, double g, double h, double i, ParticleManager particleManager, @Nullable NbtCompound nbtCompound
        ) {
            super(world, d, e, f, 0.0, 0.0, 0.0);
            this.velocityX = g;
            this.velocityY = h;
            this.velocityZ = i;
            this.manager = particleManager;
            this.lifetime = 8;
            if (nbtCompound != null) {
                this.explosions = nbtCompound.getList("Explosions", 10);
                if (this.explosions.isEmpty()) {
                    this.explosions = null;
                } else {
                    this.lifetime = this.explosions.size() * 2 - 1;

                    for (int j = 0; j < this.explosions.size(); j++) {
                        NbtCompound nbtCompound2 = this.explosions.getCompound(j);
                        if (nbtCompound2.getBoolean("Flicker")) {
                            this.twinkleDelay = true;
                            this.lifetime += 15;
                            break;
                        }
                    }
                }
            }
        }

        @Override
        public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        }

        @Override
        public void tick() {
            if (this.life == 0 && this.explosions != null) {
                boolean bl = this.isFarAway();
                boolean bl2 = false;
                if (this.explosions.size() >= 3) {
                    bl2 = true;
                } else {
                    for (int i = 0; i < this.explosions.size(); i++) {
                        NbtCompound nbtCompound = this.explosions.getCompound(i);
                        if (FireworksItem.Shape.byIdOrDefault(nbtCompound.getByte("Type")) == FireworksItem.Shape.LARGE_BALL) {
                            bl2 = true;
                            break;
                        }
                    }
                }

                SoundEvent soundEvent;
                if (bl2) {
                    soundEvent = bl ? SoundEvents.ENTITY_FIREWORK_LARGE_BLAST_FAR : SoundEvents.ENTITY_FIREWORK_LARGE_BLAST;
                } else {
                    soundEvent = bl ? SoundEvents.ENTITY_FIREWORK_BLAST_FAR : SoundEvents.ENTITY_FIREWORK_BLAST;
                }

                this.world.playSound(this.x, this.y, this.z, soundEvent, SoundCategory.AMBIENT, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
            }

            if (this.life % 2 == 0 && this.explosions != null && this.life / 2 < this.explosions.size()) {
                int j = this.life / 2;
                NbtCompound nbtCompound2 = this.explosions.getCompound(j);
                FireworksItem.Shape shape = FireworksItem.Shape.byIdOrDefault(nbtCompound2.getByte("Type"));
                boolean bl3 = nbtCompound2.getBoolean("Trail");
                boolean bl4 = nbtCompound2.getBoolean("Flicker");
                int[] is = nbtCompound2.getIntArray("Colors");
                int[] js = nbtCompound2.getIntArray("FadeColors");
                if (is.length == 0) {
                    is = new int[]{DyeColor.BLACK.getFireworkColor()};
                }

                switch (shape) {
                    case SMALL_BALL:
                    default:
                        this.createBall(0.25, 2, is, js, bl3, bl4);
                        break;
                    case LARGE_BALL:
                        this.createBall(0.5, 4, is, js, bl3, bl4);
                        break;
                    case STAR:
                        this.createShape(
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
                        this.createShape(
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
                        this.createBurst(is, js, bl3, bl4);
                }

                int k = is[0];
                float f = ((k & 0xFF0000) >> 16) / 255.0F;
                float g = ((k & 0xFF00) >> 8) / 255.0F;
                float h = ((k & 0xFF) >> 0) / 255.0F;
                FireworksParticles.Overlay overlay = new FireworksParticles.Overlay(this.world, this.x, this.y, this.z);
                overlay.setColor(f, g, h);
                this.manager.add(overlay);
            }

            this.life++;
            if (this.life > this.lifetime) {
                if (this.twinkleDelay) {
                    boolean bl5 = this.isFarAway();
                    SoundEvent soundEvent3 = bl5 ? SoundEvents.ENTITY_FIREWORK_TWINKLE_FAR : SoundEvents.ENTITY_FIREWORK_TWINKLE;
                    this.world.playSound(this.x, this.y, this.z, soundEvent3, SoundCategory.AMBIENT, 20.0F, 0.9F + this.random.nextFloat() * 0.15F, true);
                }

                this.remove();
            }
        }

        private boolean isFarAway() {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft.getCamera() == null || !(minecraft.getCamera().squaredDistanceTo(this.x, this.y, this.z) < 256.0);
        }

        private void create(double d, double e, double f, double g, double h, double i, int[] is, int[] js, boolean bl, boolean bl2) {
            FireworksParticles.Spark spark = new FireworksParticles.Spark(this.world, d, e, f, g, h, i, this.manager);
            spark.setAlpha(0.99F);
            spark.setTrail(bl);
            spark.setFlicker(bl2);
            int j = this.random.nextInt(is.length);
            spark.setColor(is[j]);
            if (js.length > 0) {
                spark.setFadeColor(js[this.random.nextInt(js.length)]);
            }

            this.manager.add(spark);
        }

        private void createBall(double d, int i, int[] is, int[] js, boolean bl, boolean bl2) {
            double e = this.x;
            double f = this.y;
            double g = this.z;

            for (int j = -i; j <= i; j++) {
                for (int k = -i; k <= i; k++) {
                    for (int l = -i; l <= i; l++) {
                        double h = k + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                        double m = j + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                        double n = l + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                        double o = MathHelper.sqrt(h * h + m * m + n * n) / d + this.random.nextGaussian() * 0.05;
                        this.create(e, f, g, h / o, m / o, n / o, is, js, bl, bl2);
                        if (j != -i && j != i && k != -i && k != i) {
                            l += i * 2 - 1;
                        }
                    }
                }
            }
        }

        private void createShape(double d, double[][] ds, int[] is, int[] js, boolean bl, boolean bl2, boolean bl3) {
            double e = ds[0][0];
            double f = ds[0][1];
            this.create(this.x, this.y, this.z, e * d, f * d, 0.0, is, js, bl, bl2);
            float g = this.random.nextFloat() * (float) Math.PI;
            double h = bl3 ? 0.034 : 0.34;

            for (int i = 0; i < 3; i++) {
                double j = g + i * (float) Math.PI * h;
                double k = e;
                double l = f;

                for (int m = 1; m < ds.length; m++) {
                    double n = ds[m][0];
                    double o = ds[m][1];

                    for (double p = 0.25; p <= 1.0; p += 0.25) {
                        double q = MathHelper.m_23874002(p, k, n) * d;
                        double r = MathHelper.m_23874002(p, l, o) * d;
                        double s = q * Math.sin(j);
                        q *= Math.cos(j);

                        for (double t = -1.0; t <= 1.0; t += 2.0) {
                            this.create(this.x, this.y, this.z, q * t, r, s * t, is, js, bl, bl2);
                        }
                    }

                    k = n;
                    l = o;
                }
            }
        }

        private void createBurst(int[] is, int[] js, boolean bl, boolean bl2) {
            double d = this.random.nextGaussian() * 0.05;
            double e = this.random.nextGaussian() * 0.05;

            for (int i = 0; i < 70; i++) {
                double f = this.velocityX * 0.5 + this.random.nextGaussian() * 0.15 + d;
                double g = this.velocityZ * 0.5 + this.random.nextGaussian() * 0.15 + e;
                double h = this.velocityY * 0.5 + this.random.nextDouble() * 0.5;
                this.create(this.x, this.y, this.z, f, h, g, is, js, bl, bl2);
            }
        }

        @Override
        public int getAtlasType() {
            return 0;
        }
    }
}

