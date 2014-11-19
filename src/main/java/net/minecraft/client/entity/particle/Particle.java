package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class Particle extends Entity {
    protected int spriteRow;
    protected int spriteColumn;
    protected float offsetU;
    protected float offsetV;
    protected int age;
    protected int lifetime;
    protected float size;
    protected float gravity;
    protected float red;
    protected float green;
    protected float blue;
    protected float alpha = 1.0F;
    protected TextureAtlasSprite sprite;
    public static double lerpCameraX;
    public static double lerpCameraY;
    public static double lerpCameraZ;

    protected Particle(World var1, double var2, double var4, double var6) {
        super(var1);
        this.setSize(0.2F, 0.2F);
        this.setPosition(var2, var4, var6);
        this.prevX = this.lastX = var2;
        this.prevY = this.lastY = var4;
        this.prevZ = this.lastZ = var6;
        this.red = this.green = this.blue = 1.0F;
        this.offsetU = this.random.nextFloat() * 3.0F;
        this.offsetV = this.random.nextFloat() * 3.0F;
        this.size = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.lifetime = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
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

    public Particle multiplyVelocity(float var1) {
        this.velocityX *= var1;
        this.velocityY = (this.velocityY - 0.1F) * var1 + 0.1F;
        this.velocityZ *= var1;
        return this;
    }

    public Particle multiplySize(float var1) {
        this.setSize(0.2F * var1, 0.2F * var1);
        this.size *= var1;
        return this;
    }

    public void setColor(float var1, float var2, float var3) {
        this.red = var1;
        this.green = var2;
        this.blue = var3;
    }

    public void setAlpha(float var1) {
        if (this.alpha == 1.0F && var1 < 1.0F) {
            Minecraft.getInstance().particleManager.setTranslucent(this);
        } else if (this.alpha < 1.0F && var1 == 1.0F) {
            Minecraft.getInstance().particleManager.setOpaque(this);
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
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        }

        this.velocityY = this.velocityY - 0.04 * this.gravity;
        this.move(this.velocityX, this.velocityY, this.velocityZ);
        this.velocityX *= 0.98F;
        this.velocityY *= 0.98F;
        this.velocityZ *= 0.98F;
        if (this.onGround) {
            this.velocityX *= 0.7F;
            this.velocityZ *= 0.7F;
        }
    }

    public void render(BufferBuilder var1, Entity var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = this.spriteRow / 16.0F;
        float var10 = var9 + 0.0624375F;
        float var11 = this.spriteColumn / 16.0F;
        float var12 = var11 + 0.0624375F;
        float var13 = 0.1F * this.size;
        if (this.sprite != null) {
            var9 = this.sprite.getUMin();
            var10 = this.sprite.getUMax();
            var11 = this.sprite.getVMin();
            var12 = this.sprite.getVMax();
        }

        float var14 = (float)(this.lastX + (this.x - this.lastX) * var3 - lerpCameraX);
        float var15 = (float)(this.lastY + (this.y - this.lastY) * var3 - lerpCameraY);
        float var16 = (float)(this.lastZ + (this.z - this.lastZ) * var3 - lerpCameraZ);
        var1.color(this.red, this.green, this.blue, this.alpha);
        var1.vertex(var14 - var4 * var13 - var7 * var13, var15 - var5 * var13, var16 - var6 * var13 - var8 * var13, var10, var12);
        var1.vertex(var14 - var4 * var13 + var7 * var13, var15 + var5 * var13, var16 - var6 * var13 + var8 * var13, var10, var11);
        var1.vertex(var14 + var4 * var13 + var7 * var13, var15 + var5 * var13, var16 + var6 * var13 + var8 * var13, var9, var11);
        var1.vertex(var14 + var4 * var13 - var7 * var13, var15 - var5 * var13, var16 + var6 * var13 - var8 * var13, var9, var12);
    }

    public int getAtlasType() {
        return 0;
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
    }

    public void setTexture(TextureAtlasSprite var1) {
        int var2 = this.getAtlasType();
        if (var2 == 1) {
            this.sprite = var1;
        } else {
            throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
        }
    }

    public void setTextureCoordinates(int var1) {
        if (this.getAtlasType() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }

        this.spriteRow = var1 % 16;
        this.spriteColumn = var1 / 16;
    }

    public void incrementSpriteRow() {
        this.spriteRow++;
    }

    @Override
    public boolean canBePunched() {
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

