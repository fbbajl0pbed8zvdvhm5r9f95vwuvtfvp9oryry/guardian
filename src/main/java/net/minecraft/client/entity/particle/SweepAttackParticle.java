package net.minecraft.client.entity.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SweepAttackParticle extends Particle {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/sweep.png");
    private static final VertexFormat VERTEX_FORMAT = new VertexFormat()
        .addElement(DefaultVertexFormat.POSITION_ELEMENT)
        .addElement(DefaultVertexFormat.UV0_ELEMENT)
        .addElement(DefaultVertexFormat.COLOR_ELEMENT)
        .addElement(DefaultVertexFormat.UV1_ELEMENT)
        .addElement(DefaultVertexFormat.NORMAL_ELEMENT)
        .addElement(DefaultVertexFormat.PADDING_ELEMENT);
    private int age;
    private final int lifetime;
    private final TextureManager textureMaanger;
    private final float size;

    protected SweepAttackParticle(TextureManager textureManager, World world, double d, double e, double f, double g, double h, double i) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.textureMaanger = textureManager;
        this.lifetime = 4;
        float j = this.random.nextFloat() * 0.6F + 0.4F;
        this.red = j;
        this.green = j;
        this.blue = j;
        this.size = 1.0F - (float)g * 0.5F;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        int l = (int)((this.age + f) * 3.0F / this.lifetime);
        if (l <= 7) {
            this.textureMaanger.bind(TEXTURE_LOCATION);
            float m = l % 4 / 4.0F;
            float n = m + 0.24975F;
            float o = l / 2 / 2.0F;
            float p = o + 0.4995F;
            float q = 1.0F * this.size;
            float r = (float)(MathHelper.m_23874002(f, this.lastX, this.x) - lerpCameraX);
            float s = (float)(MathHelper.m_23874002(f, this.lastY, this.y) - lerpCameraY);
            float t = (float)(MathHelper.m_23874002(f, this.lastZ, this.z) - lerpCameraZ);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            Lighting.turnOff();
            bufferBuilder.begin(7, VERTEX_FORMAT);
            bufferBuilder.vertex(r - g * q - j * q, s - h * q * 0.5F, t - i * q - k * q)
                .texture(n, p)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            bufferBuilder.vertex(r - g * q + j * q, s + h * q * 0.5F, t - i * q + k * q)
                .texture(n, o)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            bufferBuilder.vertex(r + g * q + j * q, s + h * q * 0.5F, t + i * q + k * q)
                .texture(m, o)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            bufferBuilder.vertex(r + g * q - j * q, s - h * q * 0.5F, t + i * q - k * q)
                .texture(m, p)
                .color(this.red, this.green, this.blue, 1.0F)
                .texture(0, 240)
                .normal(0.0F, 1.0F, 0.0F)
                .nextVertex();
            Tessellator.getInstance().end();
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
        if (this.age == this.lifetime) {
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
            return new SweepAttackParticle(Minecraft.getInstance().getTextureManager(), world, d, e, f, g, h, i);
        }
    }
}

