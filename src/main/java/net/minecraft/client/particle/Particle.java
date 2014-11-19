package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.texture.Sprite;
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
    protected int age;
    protected int maxAge;
    protected float scale;
    protected float gravityStrength;
    protected float red;
    protected float green;
    protected float blue;
    protected float alpha = 1.0F;
    protected Sprite sprite;
    public static double field_1722;
    public static double field_1723;
    public static double field_1724;

    protected Particle(World var1, double var2, double var4, double var6) {
        super(var1);
        this.setBounds(0.2F, 0.2F);
        this.updatePosition(var2, var4, var6);
        this.prevTickX = this.prevX = var2;
        this.prevTickY = this.prevY = var4;
        this.prevTickZ = this.prevZ = var6;
        this.red = this.green = this.blue = 1.0F;
        this.field_1725 = this.random.nextFloat() * 3.0F;
        this.field_1726 = this.random.nextFloat() * 3.0F;
        this.scale = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.maxAge = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
        this.age = 0;
    }

    public Particle(World var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6);
        this.velocityX = var8 + (Math.random() * 2.0 - 1.0) * 0.4F;
        this.velocityY = var10 + (Math.random() * 2.0 - 1.0) * 0.4F;
        this.velocityZ = var12 + (Math.random() * 2.0 - 1.0) * 0.4F;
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
        if (this.alpha == 1.0F && var1 < 1.0F) {
            MinecraftClient.getInstance().particleManager.moveToAlphaLayer(this);
        } else if (this.alpha < 1.0F && var1 == 1.0F) {
            MinecraftClient.getInstance().particleManager.moveToNoAlphaLayer(this);
        }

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

    public float getAlpha() {
        return this.alpha;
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

    public void draw(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = this.field_5935 / 16.0F;
        float var10 = var9 + 0.0624375F;
        float var11 = this.field_5936 / 16.0F;
        float var12 = var11 + 0.0624375F;
        float var13 = 0.1F * this.scale;
        if (this.sprite != null) {
            var9 = this.sprite.getMinU();
            var10 = this.sprite.getMaxU();
            var11 = this.sprite.getMinV();
            var12 = this.sprite.getMaxV();
        }

        float var14 = (float)(this.prevX + (this.x - this.prevX) * var3 - field_1722);
        float var15 = (float)(this.prevY + (this.y - this.prevY) * var3 - field_1723);
        float var16 = (float)(this.prevZ + (this.z - this.prevZ) * var3 - field_1724);
        var1.method_9731(this.red, this.green, this.blue, this.alpha);
        var1.method_9728(var14 - var4 * var13 - var7 * var13, var15 - var5 * var13, var16 - var6 * var13 - var8 * var13, var10, var12);
        var1.method_9728(var14 - var4 * var13 + var7 * var13, var15 + var5 * var13, var16 - var6 * var13 + var8 * var13, var10, var11);
        var1.method_9728(var14 + var4 * var13 + var7 * var13, var15 + var5 * var13, var16 + var6 * var13 + var8 * var13, var9, var11);
        var1.method_9728(var14 + var4 * var13 - var7 * var13, var15 - var5 * var13, var16 + var6 * var13 - var8 * var13, var9, var12);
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

    public void setTexture(Sprite var1) {
        int var2 = this.getLayer();
        if (var2 == 1) {
            this.sprite = var1;
        } else {
            throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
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

