package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FireworksParticles__Starter extends Particle {
    private int life = 0;
    private final ParticleManager manager;
    private NbtList explosions;

    public FireworksParticles__Starter(
        World var1, double var2, double var4, double var6, double var8, double var10, double var12, ParticleManager var14, NbtCompound var15
    ) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.manager = var14;
        this.lifetime = 8;
        if (var15 != null) {
            this.explosions = var15.getList("Explosions");
            if (this.explosions.size() == 0) {
                this.explosions = null;
            } else {
                this.lifetime = this.explosions.size() * 2 - 1;
            }
        }
    }

    @Override
    public void render(Tesselator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    @Override
    public void tick() {
        if (this.life == 0) {
            boolean var1 = true;
            Minecraft var2 = Minecraft.getInstance();
            if (var2 != null && var2.camera != null && var2.camera.squaredDistanceTo(this.x, this.y, this.z) < 900.0) {
                var1 = false;
            }

            boolean var3 = false;
            if (this.explosions != null) {
                if (this.explosions.size() >= 3) {
                    var3 = true;
                } else {
                    for (int var4 = 0; var4 < this.explosions.size(); var4++) {
                        NbtCompound var5 = (NbtCompound)this.explosions.get(var4);
                        if (var5.getByte("Type") == 1) {
                            var3 = true;
                            break;
                        }
                    }
                }
            }

            String var11 = "fireworks." + (var3 ? "largeBlast" : "blast") + (var1 ? "_far" : "");
            this.world.playSound(this.x, this.y, this.z, var11, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
        }

        if (this.life % 2 == 0 && this.explosions != null) {
            int var8 = this.life / 2;
            NbtCompound var9 = (NbtCompound)this.explosions.get(var8);
            byte var10 = var9.getByte("Type");
            boolean var12 = var9.getBoolean("Trail");
            boolean var13 = var9.getBoolean("Flicker");
            int[] var6 = var9.getIntArray("Colors");
            int[] var7 = var9.getIntArray("FadeColors");
            if (var10 == 1) {
                this.createBall(0.5, 4, var6, var7, var12, var13);
            } else if (var10 == 2) {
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
                    var6,
                    var7,
                    var12,
                    var13,
                    false
                );
            } else if (var10 == 3) {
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
                    var6,
                    var7,
                    var12,
                    var13,
                    true
                );
            } else if (var10 == 4) {
                this.createBurst(var6, var7, var12, var13);
            } else {
                this.createBall(0.25, 2, var6, var7, var12, var13);
            }
        }

        this.life++;
        if (this.life > this.lifetime) {
            this.remove();
        }
    }

    private void create(double var1, double var3, double var5, double var7, double var9, double var11, int[] var13, int[] var14, boolean var15, boolean var16) {
        FireworksParticles__Spark var17 = new FireworksParticles__Spark(this.world, var1, var3, var5, var7, var9, var11, this.manager);
        var17.setTrail(var15);
        var17.setFlicker(var16);
        int var18 = this.random.nextInt(var13.length);
        var17.setColor(var13[var18]);
        if (var14 != null && var14.length > 0) {
            var17.setFade(var14[this.random.nextInt(var14.length)]);
        }

        this.manager.add(var17);
    }

    private void createBall(double var1, int var3, int[] var4, int[] var5, boolean var6, boolean var7) {
        double var8 = this.x;
        double var10 = this.y;
        double var12 = this.z;

        for (int var14 = -var3; var14 <= var3; var14++) {
            for (int var15 = -var3; var15 <= var3; var15++) {
                for (int var16 = -var3; var16 <= var3; var16++) {
                    double var17 = var15 + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                    double var19 = var14 + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                    double var21 = var16 + (this.random.nextDouble() - this.random.nextDouble()) * 0.5;
                    double var23 = MathHelper.sqrt(var17 * var17 + var19 * var19 + var21 * var21) / var1 + this.random.nextGaussian() * 0.05;
                    this.create(var8, var10, var12, var17 / var23, var19 / var23, var21 / var23, var4, var5, var6, var7);
                    if (var14 != -var3 && var14 != var3 && var15 != -var3 && var15 != var3) {
                        var16 += var3 * 2 - 1;
                    }
                }
            }
        }
    }

    private void createShape(double var1, double[][] var3, int[] var4, int[] var5, boolean var6, boolean var7, boolean var8) {
        double var9 = var3[0][0];
        double var11 = var3[0][1];
        this.create(this.x, this.y, this.z, var9 * var1, var11 * var1, 0.0, var4, var5, var6, var7);
        float var13 = this.random.nextFloat() * (float) Math.PI;
        double var14 = var8 ? 0.034 : 0.34;

        for (int var16 = 0; var16 < 3; var16++) {
            double var17 = var13 + var16 * (float) Math.PI * var14;
            double var19 = var9;
            double var21 = var11;

            for (int var23 = 1; var23 < var3.length; var23++) {
                double var24 = var3[var23][0];
                double var26 = var3[var23][1];

                for (double var28 = 0.25; var28 <= 1.0; var28 += 0.25) {
                    double var30 = (var19 + (var24 - var19) * var28) * var1;
                    double var32 = (var21 + (var26 - var21) * var28) * var1;
                    double var34 = var30 * Math.sin(var17);
                    var30 *= Math.cos(var17);

                    for (double var36 = -1.0; var36 <= 1.0; var36 += 2.0) {
                        this.create(this.x, this.y, this.z, var30 * var36, var32, var34 * var36, var4, var5, var6, var7);
                    }
                }

                var19 = var24;
                var21 = var26;
            }
        }
    }

    private void createBurst(int[] var1, int[] var2, boolean var3, boolean var4) {
        double var5 = this.random.nextGaussian() * 0.05;
        double var7 = this.random.nextGaussian() * 0.05;

        for (int var9 = 0; var9 < 70; var9++) {
            double var10 = this.velocityX * 0.5 + this.random.nextGaussian() * 0.15 + var5;
            double var12 = this.velocityZ * 0.5 + this.random.nextGaussian() * 0.15 + var7;
            double var14 = this.velocityY * 0.5 + this.random.nextDouble() * 0.5;
            this.create(this.x, this.y, this.z, var10, var14, var12, var1, var2, var3, var4);
        }
    }

    @Override
    public int getAtlasType() {
        return 0;
    }
}

