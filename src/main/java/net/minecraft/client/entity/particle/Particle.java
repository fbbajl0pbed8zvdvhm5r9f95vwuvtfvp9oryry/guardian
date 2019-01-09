package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_70593968;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class Particle {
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
    protected boolean hasPhysics;
    protected boolean removed;
    protected float shapeWidth = 0.6F;
    protected float shapeHeight = 1.8F;
    protected final Random random = new Random();
    protected int spriteRow;
    protected int spriteColumn;
    protected final float offsetU;
    protected final float offsetV;
    protected int age;
    protected int lifetime;
    protected float size;
    protected float gravity;
    protected float red;
    protected float green;
    protected float blue;
    protected float alpha = 1.0F;
    protected TextureAtlasSprite sprite;
    protected float roll;
    protected float lastRoll;
    public static double lerpCameraX;
    public static double lerpCameraY;
    public static double lerpCameraZ;
    public static Vec3d cameraPos;

    protected Particle(World world, double d, double e, double f) {
        this.world = world;
        this.setShape(0.2F, 0.2F);
        this.setPos(d, e, f);
        this.lastX = d;
        this.lastY = e;
        this.lastZ = f;
        this.red = 1.0F;
        this.green = 1.0F;
        this.blue = 1.0F;
        this.offsetU = this.random.nextFloat() * 3.0F;
        this.offsetV = this.random.nextFloat() * 3.0F;
        this.size = (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.lifetime = (int)(4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
        this.age = 0;
        this.hasPhysics = true;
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
        this.size *= f;
        return this;
    }

    public void setColor(float f, float g, float h) {
        this.red = f;
        this.green = g;
        this.blue = h;
    }

    public void setAlpha(float f) {
        this.alpha = f;
    }

    public boolean hasNoDepth() {
        return false;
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
        float l = this.spriteRow / 32.0F;
        float m = l + 0.03121875F;
        float n = this.spriteColumn / 32.0F;
        float o = n + 0.03121875F;
        float p = 0.1F * this.size;
        if (this.sprite != null) {
            l = this.sprite.getUMin();
            m = this.sprite.getUMax();
            n = this.sprite.getVMin();
            o = this.sprite.getVMax();
        }

        float q = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
        float r = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
        float s = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
        int t = this.getLightColor(f);
        int u = t >> 16 & 65535;
        int v = t & 65535;
        Vec3d[] vec3ds = new Vec3d[]{
            new Vec3d(-g * p - j * p, -h * p, -i * p - k * p),
            new Vec3d(-g * p + j * p, h * p, -i * p + k * p),
            new Vec3d(g * p + j * p, h * p, i * p + k * p),
            new Vec3d(g * p - j * p, -h * p, i * p - k * p)
        };
        if (this.roll != 0.0F) {
            float w = MathHelper.m_59757993(f, this.lastRoll, this.roll);
            float x = MathHelper.cos(w * 0.5F);
            float y = MathHelper.sin(w * 0.5F) * (float)cameraPos.x;
            float z = MathHelper.sin(w * 0.5F) * (float)cameraPos.y;
            float ab = MathHelper.sin(w * 0.5F) * (float)cameraPos.z;
            Vec3d vec3d = new Vec3d(y, z, ab);

            for (int bb = 0; bb < 4; bb++) {
                vec3ds[bb] = vec3d.scale(2.0 * vec3ds[bb].dot(vec3d))
                    .add(vec3ds[bb].scale(x * x - vec3d.dot(vec3d)))
                    .add(vec3d.cross(vec3ds[bb]).scale(2.0F * x));
            }
        }

        bufferBuilder.vertex(q + vec3ds[0].x, r + vec3ds[0].y, s + vec3ds[0].z)
            .texture(m, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[1].x, r + vec3ds[1].y, s + vec3ds[1].z)
            .texture(m, n)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[2].x, r + vec3ds[2].y, s + vec3ds[2].z)
            .texture(l, n)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
        bufferBuilder.vertex(q + vec3ds[3].x, r + vec3ds[3].y, s + vec3ds[3].z)
            .texture(l, o)
            .color(this.red, this.green, this.blue, this.alpha)
            .texture(u, v)
            .nextVertex();
    }

    public int getAtlasType() {
        return 0;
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
            C_70593968<VoxelShape> c_70593968 = new C_70593968<>(this.world.getCollisions(null, this.getShape(), d, e, f));
            e = VoxelShapes.calculateMaxOffset(Direction.Axis.Y, this.getShape(), c_70593968.m_11038035(), e);
            this.setShape(this.getShape().moved(0.0, e, 0.0));
            d = VoxelShapes.calculateMaxOffset(Direction.Axis.X, this.getShape(), c_70593968.m_11038035(), d);
            if (d != 0.0) {
                this.setShape(this.getShape().moved(d, 0.0, 0.0));
            }

            f = VoxelShapes.calculateMaxOffset(Direction.Axis.Z, this.getShape(), c_70593968.m_11038035(), f);
            if (f != 0.0) {
                this.setShape(this.getShape().moved(0.0, 0.0, f));
            }
        } else {
            this.setShape(this.getShape().moved(d, e, f));
        }

        this.setPosFromShape();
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

    public int getLightColor(float f) {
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

