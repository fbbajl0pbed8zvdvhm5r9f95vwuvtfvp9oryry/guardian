package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.item.DyeItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FireworksParticles {
    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory {
        @Override
        public Particle create(int i, World world, double d, double e, double f, double g, double h, double j, int... is) {
            FireworksParticles.Spark spark = new FireworksParticles.Spark(world, d, e, f, g, h, j, Minecraft.getInstance().particleManager);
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
            this.alpha = 0.6F - (this.age + f - 1.0F) * 0.25F * 0.5F;
            float q = (float)(this.lastX + (this.x - this.lastX) * f - lerpCameraX);
            float r = (float)(this.lastY + (this.y - this.lastY) * f - lerpCameraY);
            float s = (float)(this.lastZ + (this.z - this.lastZ) * f - lerpCameraZ);
            int t = this.getLightLevel(f);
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
    public static class Spark extends Particle {
        private int texture = 160;
        private boolean trail;
        private boolean flicker;
        private final ParticleManager manager;
        private float fadeRed;
        private float fadeGreen;
        private float fadeBlue;
        private boolean fade;

        public Spark(World world, double d, double e, double f, double g, double h, double i, ParticleManager particleManager) {
            super(world, d, e, f);
            this.velocityX = g;
            this.velocityY = h;
            this.velocityZ = i;
            this.manager = particleManager;
            this.size *= 0.75F;
            this.lifetime = 48 + this.random.nextInt(12);
            this.noClip = false;
        }

        public void setTrail(boolean bl) {
            this.trail = bl;
        }

        public void setFlicker(boolean bl) {
            this.flicker = bl;
        }

        public void setColor(int i) {
            float f = ((i & 0xFF0000) >> 16) / 255.0F;
            float g = ((i & 0xFF00) >> 8) / 255.0F;
            float h = ((i & 0xFF) >> 0) / 255.0F;
            float j = 1.0F;
            this.setColor(f * j, g * j, h * j);
        }

        public void setFade(int i) {
            this.fadeRed = ((i & 0xFF0000) >> 16) / 255.0F;
            this.fadeGreen = ((i & 0xFF00) >> 8) / 255.0F;
            this.fadeBlue = ((i & 0xFF) >> 0) / 255.0F;
            this.fade = true;
        }

        @Override
        public Box getCollisionShape() {
            return null;
        }

        @Override
        public boolean isPushable() {
            return false;
        }

        @Override
        public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
            if (!this.flicker || this.age < this.lifetime / 3 || (this.age + this.lifetime) / 3 % 2 == 0) {
                super.render(bufferBuilder, entity, f, g, h, i, j, k);
            }
        }

        @Override
        public void tick() {
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            if (this.age++ >= this.lifetime) {
                this.remove();
            }

            if (this.age > this.lifetime / 2) {
                this.setAlpha(1.0F - ((float)this.age - this.lifetime / 2) / this.lifetime);
                if (this.fade) {
                    this.red = this.red + (this.fadeRed - this.red) * 0.2F;
                    this.green = this.green + (this.fadeGreen - this.green) * 0.2F;
                    this.blue = this.blue + (this.fadeBlue - this.blue) * 0.2F;
                }
            }

            this.setTextureCoordinates(this.texture + (7 - this.age * 8 / this.lifetime));
            this.velocityY -= 0.004;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.91F;
            this.velocityY *= 0.91F;
            this.velocityZ *= 0.91F;
            if (this.onGround) {
                this.velocityX *= 0.7F;
                this.velocityZ *= 0.7F;
            }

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

        @Override
        public int getLightLevel(float f) {
            return 15728880;
        }

        @Override
        public float getBrightness(float f) {
            return 1.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class Starter extends Particle {
        private int life;
        private final ParticleManager manager;
        private NbtList explosions;
        boolean twinkleDelay;

        public Starter(World world, double d, double e, double f, double g, double h, double i, ParticleManager particleManager, NbtCompound nbtCompound) {
            super(world, d, e, f, 0.0, 0.0, 0.0);
            this.velocityX = g;
            this.velocityY = h;
            this.velocityZ = i;
            this.manager = particleManager;
            this.lifetime = 8;
            if (nbtCompound != null) {
                this.explosions = nbtCompound.getList("Explosions", 10);
                if (this.explosions.size() == 0) {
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
                        if (nbtCompound.getByte("Type") == 1) {
                            bl2 = true;
                            break;
                        }
                    }
                }

                String string = "fireworks." + (bl2 ? "largeBlast" : "blast") + (bl ? "_far" : "");
                this.world.playSound(this.x, this.y, this.z, string, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
            }

            if (this.life % 2 == 0 && this.explosions != null && this.life / 2 < this.explosions.size()) {
                int j = this.life / 2;
                NbtCompound nbtCompound2 = this.explosions.getCompound(j);
                int k = nbtCompound2.getByte("Type");
                boolean bl3 = nbtCompound2.getBoolean("Trail");
                boolean bl4 = nbtCompound2.getBoolean("Flicker");
                int[] is = nbtCompound2.getIntArray("Colors");
                int[] js = nbtCompound2.getIntArray("FadeColors");
                if (is.length == 0) {
                    is = new int[]{DyeItem.COLORS[0]};
                }

                if (k == 1) {
                    this.createBall(0.5, 4, is, js, bl3, bl4);
                } else if (k == 2) {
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
                } else if (k == 3) {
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
                } else if (k == 4) {
                    this.createBurst(is, js, bl3, bl4);
                } else {
                    this.createBall(0.25, 2, is, js, bl3, bl4);
                }

                int l = is[0];
                float f = ((l & 0xFF0000) >> 16) / 255.0F;
                float g = ((l & 0xFF00) >> 8) / 255.0F;
                float h = ((l & 0xFF) >> 0) / 255.0F;
                FireworksParticles.Overlay overlay = new FireworksParticles.Overlay(this.world, this.x, this.y, this.z);
                overlay.setColor(f, g, h);
                this.manager.add(overlay);
            }

            this.life++;
            if (this.life > this.lifetime) {
                if (this.twinkleDelay) {
                    boolean bl5 = this.isFarAway();
                    String string2 = "fireworks." + (bl5 ? "twinkle_far" : "twinkle");
                    this.world.playSound(this.x, this.y, this.z, string2, 20.0F, 0.9F + this.random.nextFloat() * 0.15F, true);
                }

                this.remove();
            }
        }

        private boolean isFarAway() {
            Minecraft minecraft = Minecraft.getInstance();
            return minecraft == null || minecraft.getCamera() == null || !(minecraft.getCamera().squaredDistanceTo(this.x, this.y, this.z) < 256.0);
        }

        private void create(double d, double e, double f, double g, double h, double i, int[] is, int[] js, boolean bl, boolean bl2) {
            FireworksParticles.Spark spark = new FireworksParticles.Spark(this.world, d, e, f, g, h, i, this.manager);
            spark.setAlpha(0.99F);
            spark.setTrail(bl);
            spark.setFlicker(bl2);
            int j = this.random.nextInt(is.length);
            spark.setColor(is[j]);
            if (js != null && js.length > 0) {
                spark.setFade(js[this.random.nextInt(js.length)]);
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
                        double q = (k + (n - k) * p) * d;
                        double r = (l + (o - l) * p) * d;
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

