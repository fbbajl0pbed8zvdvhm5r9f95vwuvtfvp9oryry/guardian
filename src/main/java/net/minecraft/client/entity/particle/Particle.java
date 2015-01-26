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

    protected Particle(World world, double d, double e, double f) {
        super(world);
        this.setSize(0.2F, 0.2F);
        this.setPosition(d, e, f);
        this.prevX = this.lastX = d;
        this.prevY = this.lastY = e;
        this.prevZ = this.lastZ = f;
        this.red = this.green = this.blue = 1.0F;
        this.offsetU = this.random.nextFloat() * 3.0F;
        this.offsetV = this.random.nextFloat() * 3.0F;
        this.size = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.lifetime = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
        this.age = 0;
    }

    public Particle(World world, double d, double e, double f, double g, double h, double i) {
        this(world, d, e, f);
        this.velocityX = g + (Math.random() * 2.0 - 1.0) * 0.4F;
        this.velocityY = h + (Math.random() * 2.0 - 1.0) * 0.4F;
        this.velocityZ = i + (Math.random() * 2.0 - 1.0) * 0.4F;
        float j = (float)(Math.random() + Math.random() + 1.0) * 0.15F;
        float k = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ);
        this.velocityX = this.velocityX / k * j * 0.4F;
        this.velocityY = this.velocityY / k * j * 0.4F + 0.1F;
        this.velocityZ = this.velocityZ / k * j * 0.4F;
    }

    public Particle multiplyVelocity(float f) {
        this.velocityX *= f;
        this.velocityY = (this.velocityY - 0.1F) * f + 0.1F;
        this.velocityZ *= f;
        return this;
    }

    public Particle multiplySize(float f) {
        this.setSize(0.2F * f, 0.2F * f);
        this.size *= f;
        return this;
    }

    public void setColor(float f, float g, float h) {
        this.red = f;
        this.green = g;
        this.blue = h;
    }

    public void setAlpha(float f) {
        if (this.alpha == 1.0F && f < 1.0F) {
            Minecraft.getInstance().particleManager.setTranslucent(this);
        } else if (this.alpha < 1.0F && f == 1.0F) {
            Minecraft.getInstance().particleManager.setOpaque(this);
        }

        this.alpha = f;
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

    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = this.spriteRow / 16.0F;
        float m = l + 0.0624375F;
        float n = this.spriteColumn / 16.0F;
        float o = n + 0.0624375F;
        float p = 0.1F * this.size;
        if (this.sprite != null) {
            l = this.sprite.getUMin();
            m = this.sprite.getUMax();
            n = this.sprite.getVMin();
            o = this.sprite.getVMax();
        }

        float q = (float)(this.lastX + (this.x - this.lastX) * f - lerpCameraX);
        float r = (float)(this.lastY + (this.y - this.lastY) * f - lerpCameraY);
        float s = (float)(this.lastZ + (this.z - this.lastZ) * f - lerpCameraZ);
        int t = this.getLightLevel(f);
        int u = t >> 16 & 65535;
        int v = t & 65535;
        bufferBuilder.vertex(q - g * p - j * p, r - h * p, s - i * p - k * p)
            .texture(m, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q - g * p + j * p, r + h * p, s - i * p + k * p)
            .texture(m, n)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + g * p + j * p, r + h * p, s + i * p + k * p)
            .texture(l, n)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + g * p - j * p, r - h * p, s + i * p - k * p)
            .texture(l, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
    }

    public int getAtlasType() {
        return 0;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
    }

    public void setTexture(TextureAtlasSprite textureAtlasSprite) {
        int i = this.getAtlasType();
        if (i == 1) {
            this.sprite = textureAtlasSprite;
        } else {
            throw new RuntimeException("Invalid call to Particle.setTex, use coordinate methods");
        }
    }

    public void setTextureCoordinates(int i) {
        if (this.getAtlasType() != 0) {
            throw new RuntimeException("Invalid call to Particle.setMiscTex");
        }

        this.spriteRow = i % 16;
        this.spriteColumn = i / 16;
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

