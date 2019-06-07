package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.Random;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_47379217;
import net.minecraft.unmapped.C_70593968;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public abstract class Particle {
    private static final Box EMPTY_SHAPE = new Box(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    protected final World world;
    protected double lastX;
    protected double lastY;
    protected double lastZ;
    protected double x;
    protected double y;
    protected double z;
    protected double velocityX;
    protected double velocityY;
    protected double velocityZ;
    private Box shape = EMPTY_SHAPE;
    protected boolean onGround;
    protected boolean hasPhysics = true;
    protected boolean removed;
    protected float shapeWidth = 0.6F;
    protected float shapeHeight = 1.8F;
    protected final Random random = new Random();
    protected int age;
    protected int lifetime;
    protected float gravity;
    protected float red = 1.0F;
    protected float green = 1.0F;
    protected float blue = 1.0F;
    protected float alpha = 1.0F;
    protected float roll;
    protected float lastRoll;
    public static double lerpCameraX;
    public static double lerpCameraY;
    public static double lerpCameraZ;

    protected Particle(World world, double d, double e, double f) {
        this.world = world;
        this.setShape(0.2F, 0.2F);
        this.setPos(d, e, f);
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
        this.lifetime = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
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
        this.setShape(0.2F * f, 0.2F * f);
        return this;
    }

    public void setColor(float f, float g, float h) {
        this.red = f;
        this.green = g;
        this.blue = h;
    }

    protected void setAlpha(float f) {
        this.alpha = f;
    }

    public void setLifetime(int i) {
        this.lifetime = i;
    }

    public int getLifetime() {
        return this.lifetime;
    }

    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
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
    }

    public abstract void render(BufferBuilder bufferBuilder, Camera camera, float f, float g, float h, float i, float j, float k);

    public abstract C_47379217 m_14529142();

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

    public void remove() {
        this.removed = true;
    }

    protected void setShape(float f, float g) {
        if (f != this.shapeWidth || g != this.shapeHeight) {
            this.shapeWidth = f;
            this.shapeHeight = g;
            Box box = this.getShape();
            double d = (box.minX + box.maxX - f) / 2.0;
            double e = (box.minZ + box.maxZ - f) / 2.0;
            this.setShape(new Box(d, box.minY, e, d + this.shapeWidth, box.minY + this.shapeHeight, e + this.shapeWidth));
        }
    }

    public void setPos(double d, double e, double f) {
        this.x = d;
        this.y = e;
        this.z = f;
        float g = this.shapeWidth / 2.0F;
        float h = this.shapeHeight;
        this.setShape(new Box(d - g, e, f - g, d + g, e + h, f + g));
    }

    public void move(double d, double e, double f) {
        double g = d;
        double h = e;
        double i = f;
        if (this.hasPhysics && (d != 0.0 || e != 0.0 || f != 0.0)) {
            Vec3d vec3d = Entity.m_64271959(null, new Vec3d(d, e, f), this.getShape(), this.world, C_76113457.m_79502571(), new C_70593968<>(Stream.empty()));
            d = vec3d.x;
            e = vec3d.y;
            f = vec3d.z;
        }

        if (d != 0.0 || e != 0.0 || f != 0.0) {
            this.setShape(this.getShape().moved(d, e, f));
            this.setPosFromShape();
        }

        this.onGround = h != e && h < 0.0;
        if (g != d) {
            this.velocityX = 0.0;
        }

        if (i != f) {
            this.velocityZ = 0.0;
        }
    }

    protected void setPosFromShape() {
        Box box = this.getShape();
        this.x = (box.minX + box.maxX) / 2.0;
        this.y = box.minY;
        this.z = (box.minZ + box.maxZ) / 2.0;
    }

    protected int getLightColor(float f) {
        BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
        return this.world.isChunkLoaded(blockPos) ? this.world.getLightColor(blockPos, 0) : 0;
    }

    public boolean isAlive() {
        return !this.removed;
    }

    public Box getShape() {
        return this.shape;
    }

    public void setShape(Box box) {
        this.shape = box;
    }
}

