package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureManager;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class Particle extends Entity {
    protected int field_5935;
    protected int field_5936;
    protected float field_1725;
    protected float field_1726;
    protected int age = 0;
    protected int maxAge = 0;
    protected float scale;
    protected float gravityStrength;
    protected float red;
    protected float green;
    protected float blue;
    protected float alpha = 1.0F;
    protected Texture field_5934 = null;
    public static double field_1722;
    public static double field_1723;
    public static double field_1724;

    protected Particle(World var1, double var2, double var4, double var6) {
        super(var1);
        this.setBounds(0.2F, 0.2F);
        this.heightOffset = this.height / 2.0F;
        this.updatePosition(var2, var4, var6);
        this.prevTickX = var2;
        this.prevTickY = var4;
        this.prevTickZ = var6;
        this.red = this.green = this.blue = 1.0F;
        this.field_1725 = this.random.nextFloat() * 3.0F;
        this.field_1726 = this.random.nextFloat() * 3.0F;
        this.scale = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.maxAge = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
        this.age = 0;
    }

    public Particle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6);
        this.velocityX = var8 + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
        this.velocityY = var10 + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
        this.velocityZ = var12 + (float)(Math.random() * 2.0 - 1.0) * 0.4F;
        float var14 = (float)(Math.random() + Math.random() + 1.0) * 0.15F;
        float var15 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
        this.velocityX = this.velocityX / var15 * var14 * 0.4F;
        this.velocityY = this.velocityY / var15 * var14 * 0.4F + 0.1F;
        this.velocityZ = this.velocityZ / var15 * var14 * 0.4F;
    }

    public Particle move(float var1) {
        this.velocityX *= var1;
        this.velocityY = (this.velocityY - 0.1F) * var1 + 0.1F;
        this.velocityZ *= var1;
        return this;
    }

    public Particle scale(float var1) {
        this.setBounds(0.2F * var1, 0.2F * var1);
        this.scale *= var1;
        return this;
    }

    public void setColor(float var1, float var2, float var3) {
        this.red = var1;
        this.green = var2;
        this.blue = var3;
    }

    public void setColorAlpha(float var1) {
        this.alpha = var1;
    }

    public float getRed() {
        return this.red;
    }

    public float getGreen() {
        return this.green;
    }

    public float getBlue() {
        return this.blue;
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        this.prevX = this.x;
        this.prevY = this.y;
        this.prevZ = this.z;
        if (this.age++ >= this.maxAge) {
            this.remove();
        }

        this.velocityY = this.velocityY - 0.04 * this.gravityStrength;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    public void method_1283(Tessellator var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = this.field_5935 / 16.0F;
        float var9 = var8 + 0.0624375F;
        float var10 = this.field_5936 / 16.0F;
        float var11 = var10 + 0.0624375F;
        float var12 = 0.1F * this.scale;
        if (this.field_5934 != null) {
            var8 = this.field_5934.getMinU();
            var9 = this.field_5934.getMaxU();
            var10 = this.field_5934.getMinV();
            var11 = this.field_5934.getMaxV();
        }

        float var13 = (float)(this.prevX + (this.x - this.prevX) * var2 - field_1722);
        float var14 = (float)(this.prevY + (this.y - this.prevY) * var2 - field_1723);
        float var15 = (float)(this.prevZ + (this.z - this.prevZ) * var2 - field_1724);
        float var16 = 1.0F;
        var1.color(this.red * var16, this.green * var16, this.blue * var16, this.alpha);
        var1.vertex(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var9, var11);
        var1.vertex(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var9, var10);
        var1.vertex(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var8, var10);
        var1.vertex(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var8, var11);
    }

    public int getLayer() {
        return 0;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
    }

    public void method_5132(TextureManager var1, Texture var2) {
        if (this.getLayer() == 1) {
            this.field_5934 = var2;
        } else {
            if (this.getLayer() != 2) {
                throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
            }

            this.field_5934 = var2;
        }
    }

    public void setMiscTexture(int var1) {
        if (this.getLayer() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }

        this.field_5935 = var1 % 16;
        this.field_5936 = var1 / 16;
    }

    public void method_5133() {
        this.field_5935++;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName()
            + ", Pos ("
            + this.x
            + ","
            + this.y
            + ","
            + this.z
            + "), RGBA ("
            + this.red
            + ","
            + this.green
            + ","
            + this.blue
            + ","
            + this.alpha
            + "), Age "
            + this.age;
    }
}

