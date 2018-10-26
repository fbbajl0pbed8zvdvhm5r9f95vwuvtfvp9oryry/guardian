package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.VertexFormat;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class LargeExplosionParticle extends Particle {
    private static final Identifier EXPLOSION_LOCATION = new Identifier("textures/entity/explosion.png");
    private static final VertexFormat VERTEX_FORMAT = new VertexFormat()
        .addElement(DefaultVertexFormat.POSITION_ELEMENT)
        .addElement(DefaultVertexFormat.UV0_ELEMENT)
        .addElement(DefaultVertexFormat.COLOR_ELEMENT)
        .addElement(DefaultVertexFormat.UV1_ELEMENT)
        .addElement(DefaultVertexFormat.NORMAL_ELEMENT)
        .addElement(DefaultVertexFormat.PADDING_ELEMENT);
    private int age;
    private final int maxAge;
    private final TextureManager textureManager;
    private final float scaleFactor;

    protected LargeExplosionParticle(TextureManager textureManager, World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.textureManager = textureManager;
        this.maxAge = 6 + this.random.nextInt(4);
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.scaleFactor = 1.0F - (float)g * 0.5F;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        int l = (int)((this.age + f) * 15.0F / this.maxAge);
        if (l <= 15) {
            this.textureManager.bind(EXPLOSION_LOCATION);
            float m = l % 4 / 4.0F;
            float n = m + 0.24975F;
            float o = l / 4 / 4.0F;
            float p = o + 0.24975F;
            float q = 2.0F * this.scaleFactor;
            float r = (float)(this.lastX + (this.x - this.lastX) * f - lerpCameraX);
            float s = (float)(this.lastY + (this.y - this.lastY) * f - lerpCameraY);
            float t = (float)(this.lastZ + (this.z - this.lastZ) * f - lerpCameraZ);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            Lighting.turnOff();
            bufferBuilder.begin(7, VERTEX_FORMAT);
            bufferBuilder.vertex(r - g * q - j * q, s - h * q, t - i * q - k * q)
                .texture(n, p)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            bufferBuilder.vertex(r - g * q + j * q, s + h * q, t - i * q + k * q)
                .texture(n, o)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            bufferBuilder.vertex(r + g * q + j * q, s + h * q, t + i * q + k * q)
                .texture(m, o)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            bufferBuilder.vertex(r + g * q - j * q, s - h * q, t + i * q - k * q)
                .texture(m, p)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            Tesselator.getInstance().end();
            GlStateManager.enableLighting();
        }
    }

    @Override
    public int getLightColor(float f) {
        return 61680;
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.age++;
        if (this.age == this.maxAge) {
            this.remove();
        }
    }

    @Override
    public int getAtlasType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        public Particle create(SimpleParticleType simpleParticleType, World world, double d, double e, double f, double g, double h, double i) {
            return new LargeExplosionParticle(Minecraft.getInstance().getTextureManager(), world, d, e, f, g, h, i);
        }
    }
}

