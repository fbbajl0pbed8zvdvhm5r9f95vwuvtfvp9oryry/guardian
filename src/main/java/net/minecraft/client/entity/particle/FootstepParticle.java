package net.minecraft.client.entity.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.SimpleParticleType;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class FootstepParticle extends Particle {
    private static final Identifier FOOTPRINT_LOCATION = new Identifier("textures/particle/footprint.png");
    private int age;
    private final int maxAge;
    private final TextureManager textureManager;

    protected FootstepParticle(TextureManager textureManager, World world, double d, double e, double f) {
        super(world, d, e, f, 0.0, 0.0, 0.0);
        this.textureManager = textureManager;
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.maxAge = 200;
    }

    @Override
    public void render(BufferBuilder bufferBuilder, Entity entity, float f, float g, float h, float i, float j, float k) {
        float l = (this.age + f) / this.maxAge;
        l *= l;
        float m = 2.0F - l * 2.0F;
        if (m > 1.0F) {
            m = 1.0F;
        }

        m *= 0.2F;
        GlStateManager.disableLighting();
        float n = 0.125F;
        float o = (float)(this.x - lerpCameraX);
        float p = (float)(this.y - lerpCameraY);
        float q = (float)(this.z - lerpCameraZ);
        float r = this.world.getBrightness(new BlockPos(this.x, this.y, this.z));
        this.textureManager.bind(FOOTPRINT_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(o - 0.125F, p, q + 0.125F).texture(0.0, 1.0).color(r, r, r, m).nextVertex();
        bufferBuilder.vertex(o + 0.125F, p, q + 0.125F).texture(1.0, 1.0).color(r, r, r, m).nextVertex();
        bufferBuilder.vertex(o + 0.125F, p, q - 0.125F).texture(1.0, 0.0).color(r, r, r, m).nextVertex();
        bufferBuilder.vertex(o - 0.125F, p, q - 0.125F).texture(0.0, 0.0).color(r, r, r, m).nextVertex();
        Tesselator.getInstance().end();
        GlStateManager.disableBlend();
        GlStateManager.enableLighting();
    }

    @Override
    public void tick() {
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
            return new FootstepParticle(Minecraft.getInstance().getTextureManager(), world, d, e, f);
        }
    }
}

