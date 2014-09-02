package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.item.DyeItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class class_1341 extends Particle {
    private int field_5160;
    private final ParticleManager field_5161;
    private NbtList field_5162;
    boolean field_5159;

    public class_1341(World var1, double var2, double var4, double var6, double var8, double var10, double var12, ParticleManager var14, NbtCompound var15) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.velocityX = var8;
        this.velocityY = var10;
        this.velocityZ = var12;
        this.field_5161 = var14;
        this.maxAge = 8;
        if (var15 != null) {
            this.field_5162 = var15.getList("Explosions", 10);
            if (this.field_5162.size() == 0) {
                this.field_5162 = null;
            } else {
                this.maxAge = this.field_5162.size() * 2 - 1;

                for (int var16 = 0; var16 < this.field_5162.size(); var16++) {
                    NbtCompound var17 = this.field_5162.getCompound(var16);
                    if (var17.getBoolean("Flicker")) {
                        this.field_5159 = true;
                        this.maxAge += 15;
                        break;
                    }
                }
            }
        }
    }

    @Override
    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
    }

    @Override
    public void tick() {
        if (this.field_5160 == 0 && this.field_5162 != null) {
            boolean var1 = this.method_4295();
            boolean var2 = false;
            if (this.field_5162.size() >= 3) {
                var2 = true;
            } else {
                for (int var3 = 0; var3 < this.field_5162.size(); var3++) {
                    NbtCompound var4 = this.field_5162.getCompound(var3);
                    if (var4.getByte("Type") == 1) {
                        var2 = true;
                        break;
                    }
                }
            }

            String var17 = "fireworks." + (var2 ? "largeBlast" : "blast") + (var1 ? "_far" : "");
            this.world.playSound(this.x, this.y, this.z, var17, 20.0F, 0.95F + this.random.nextFloat() * 0.1F, true);
        }

        if (this.field_5160 % 2 == 0 && this.field_5162 != null && this.field_5160 / 2 < this.field_5162.size()) {
            int var13 = this.field_5160 / 2;
            NbtCompound var15 = this.field_5162.getCompound(var13);
            byte var18 = var15.getByte("Type");
            boolean var19 = var15.getBoolean("Trail");
            boolean var5 = var15.getBoolean("Flicker");
            int[] var6 = var15.getIntArray("Colors");
            int[] var7 = var15.getIntArray("FadeColors");
            if (var6.length == 0) {
                var6 = new int[]{DyeItem.COLORS[0]};
            }

            if (var18 == 1) {
                this.method_4292(0.5, 4, var6, var7, var19, var5);
            } else if (var18 == 2) {
                this.method_4293(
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
                    var19,
                    var5,
                    false
                );
            } else if (var18 == 3) {
                this.method_4293(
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
                    var19,
                    var5,
                    true
                );
            } else if (var18 == 4) {
                this.method_4294(var6, var7, var19, var5);
            } else {
                this.method_4292(0.25, 2, var6, var7, var19, var5);
            }

            int var8 = var6[0];
            float var9 = ((var8 & 0xFF0000) >> 16) / 255.0F;
            float var10 = ((var8 & 0xFF00) >> 8) / 255.0F;
            float var11 = ((var8 & 0xFF) >> 0) / 255.0F;
            class_1339 var12 = new class_1339(this.world, this.x, this.y, this.z);
            var12.setColor(var9, var10, var11);
            this.field_5161.addParticle(var12);
        }

        this.field_5160++;
        if (this.field_5160 > this.maxAge) {
            if (this.field_5159) {
                boolean var14 = this.method_4295();
                String var16 = "fireworks." + (var14 ? "twinkle_far" : "twinkle");
                this.world.playSound(this.x, this.y, this.z, var16, 20.0F, 0.9F + this.random.nextFloat() * 0.15F, true);
            }

            this.remove();
        }
    }

    private boolean method_4295() {
        MinecraftClient var1 = MinecraftClient.getInstance();
        return var1 == null || var1.getCameraEntity() == null || !(var1.getCameraEntity().squaredDistanceTo(this.x, this.y, this.z) < 256.0);
    }

    private void method_4291(
        double var1, double var3, double var5, double var7, double var9, double var11, int[] var13, int[] var14, boolean var15, boolean var16
    ) {
        class_1340 var17 = new class_1340(this.world, var1, var3, var5, var7, var9, var11, this.field_5161);
        var17.setColorAlpha(0.99F);
        var17.method_4288(var15);
        var17.method_4289(var16);
        int var18 = this.random.nextInt(var13.length);
        var17.method_4287(var13[var18]);
        if (var14 != null && var14.length > 0) {
            var17.method_4290(var14[this.random.nextInt(var14.length)]);
        }

        this.field_5161.addParticle(var17);
    }

    private void method_4292(double var1, int var3, int[] var4, int[] var5, boolean var6, boolean var7) {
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
                    this.method_4291(var8, var10, var12, var17 / var23, var19 / var23, var21 / var23, var4, var5, var6, var7);
                    if (var14 != -var3 && var14 != var3 && var15 != -var3 && var15 != var3) {
                        var16 += var3 * 2 - 1;
                    }
                }
            }
        }
    }

    private void method_4293(double var1, double[][] var3, int[] var4, int[] var5, boolean var6, boolean var7, boolean var8) {
        double var9 = var3[0][0];
        double var11 = var3[0][1];
        this.method_4291(this.x, this.y, this.z, var9 * var1, var11 * var1, 0.0, var4, var5, var6, var7);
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
                        this.method_4291(this.x, this.y, this.z, var30 * var36, var32, var34 * var36, var4, var5, var6, var7);
                    }
                }

                var19 = var24;
                var21 = var26;
            }
        }
    }

    private void method_4294(int[] var1, int[] var2, boolean var3, boolean var4) {
        double var5 = this.random.nextGaussian() * 0.05;
        double var7 = this.random.nextGaussian() * 0.05;

        for (int var9 = 0; var9 < 70; var9++) {
            double var10 = this.velocityX * 0.5 + this.random.nextGaussian() * 0.15 + var5;
            double var12 = this.velocityZ * 0.5 + this.random.nextGaussian() * 0.15 + var7;
            double var14 = this.velocityY * 0.5 + this.random.nextDouble() * 0.5;
            this.method_4291(this.x, this.y, this.z, var10, var14, var12, var1, var2, var3, var4);
        }
    }

    @Override
    public int getLayer() {
        return 0;
    }
}

