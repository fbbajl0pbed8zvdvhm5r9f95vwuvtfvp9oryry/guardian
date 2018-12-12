package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EnderDragonDeathLayer;
import net.minecraft.client.render.entity.layer.EnderDragonEyesLayer;
import net.minecraft.client.render.model.entity.EnderDragonModel;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderDragonRenderer extends MobRenderer<EnderDragonEntity, EnderDragonModel> {
    public static final Identifier ENDER_CRYSTAL_BEAM_LOCATION = new Identifier("textures/entity/end_crystal/end_crystal_beam.png");
    private static final Identifier DRAGON_EXPLODING_LOCATION = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_LOCATION = new Identifier("textures/entity/enderdragon/dragon.png");

    public EnderDragonRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new EnderDragonModel(0.0F), 0.5F);
        this.addLayer(new EnderDragonEyesLayer(this));
        this.addLayer(new EnderDragonDeathLayer(this));
    }

    protected void applyRotation(EnderDragonEntity enderDragonEntity, float f, float g, float h) {
        float i = (float)enderDragonEntity.getSegmentProperties(7, h)[0];
        float j = (float)(enderDragonEntity.getSegmentProperties(5, h)[1] - enderDragonEntity.getSegmentProperties(10, h)[1]);
        GlStateManager.rotate(-i, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(j * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.0F, 1.0F);
        if (enderDragonEntity.deathTicks > 0) {
            float k = (enderDragonEntity.deathTicks + h - 1.0F) / 20.0F * 1.6F;
            k = MathHelper.sqrt(k);
            if (k > 1.0F) {
                k = 1.0F;
            }

            GlStateManager.rotate(k * this.getDeathYaw(enderDragonEntity), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void renderModel(EnderDragonEntity enderDragonEntity, float f, float g, float h, float i, float j, float k) {
        if (enderDragonEntity.ticksSinceDeath > 0) {
            float l = enderDragonEntity.ticksSinceDeath / 200.0F;
            GlStateManager.depthFunc(515);
            GlStateManager.enableAlphaFunc();
            GlStateManager.alphaFunc(516, l);
            this.bindTexture(DRAGON_EXPLODING_LOCATION);
            this.model.render(enderDragonEntity, f, g, h, i, j, k);
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.depthFunc(514);
        }

        this.bindTexture(enderDragonEntity);
        this.model.render(enderDragonEntity, f, g, h, i, j, k);
        if (enderDragonEntity.damagedTimer > 0) {
            GlStateManager.depthFunc(514);
            GlStateManager.disableBoundTexture();
            GlStateManager.enableBlend();
            GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.color(1.0F, 0.0F, 0.0F, 0.5F);
            this.model.render(enderDragonEntity, f, g, h, i, j, k);
            GlStateManager.enableBoundTexture();
            GlStateManager.disableBlend();
            GlStateManager.depthFunc(515);
        }
    }

    public void render(EnderDragonEntity enderDragonEntity, double d, double e, double f, float g, float h) {
        super.render(enderDragonEntity, d, e, f, g, h);
        if (enderDragonEntity.connectedCrystal != null) {
            this.bindTexture(ENDER_CRYSTAL_BEAM_LOCATION);
            float i = MathHelper.sin((enderDragonEntity.connectedCrystal.ticks + h) * 0.2F) / 2.0F + 0.5F;
            i = (i * i + i) * 0.2F;
            renderCrystalBeam(
                d,
                e,
                f,
                h,
                MathHelper.m_23874002(1.0F - h, enderDragonEntity.x, enderDragonEntity.lastX),
                MathHelper.m_23874002(1.0F - h, enderDragonEntity.y, enderDragonEntity.lastY),
                MathHelper.m_23874002(1.0F - h, enderDragonEntity.z, enderDragonEntity.lastZ),
                enderDragonEntity.ticks,
                enderDragonEntity.connectedCrystal.x,
                i + enderDragonEntity.connectedCrystal.y,
                enderDragonEntity.connectedCrystal.z
            );
        }
    }

    public static void renderCrystalBeam(double d, double e, double f, float g, double h, double i, double j, int k, double l, double m, double n) {
        float o = (float)(l - h);
        float p = (float)(m - 1.0 - i);
        float q = (float)(n - j);
        float r = MathHelper.sqrt(o * o + q * q);
        float s = MathHelper.sqrt(o * o + p * p + q * q);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)e + 2.0F, (float)f);
        GlStateManager.rotate((float)(-Math.atan2(q, o)) * (180.0F / (float)Math.PI) - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((float)(-Math.atan2(r, p)) * (180.0F / (float)Math.PI) - 90.0F, 1.0F, 0.0F, 0.0F);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        Lighting.turnOff();
        GlStateManager.disableCull();
        GlStateManager.shadeModel(7425);
        float t = 0.0F - (k + g) * 0.01F;
        float u = MathHelper.sqrt(o * o + p * p + q * q) / 32.0F - (k + g) * 0.01F;
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_TEX_COLOR);
        int v = 8;

        for (int w = 0; w <= 8; w++) {
            float x = MathHelper.sin(w % 8 * (float) (Math.PI * 2) / 8.0F) * 0.75F;
            float y = MathHelper.cos(w % 8 * (float) (Math.PI * 2) / 8.0F) * 0.75F;
            float z = w % 8 / 8.0F;
            bufferBuilder.vertex(x * 0.2F, y * 0.2F, 0.0).texture(z, t).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(x, y, s).texture(z, u).color(255, 255, 255, 255).nextVertex();
        }

        tessellator.end();
        GlStateManager.enableCull();
        GlStateManager.shadeModel(7424);
        Lighting.turnOn();
        GlStateManager.popMatrix();
    }

    protected Identifier getTextureLocation(EnderDragonEntity enderDragonEntity) {
        return DRAGON_LOCATION;
    }
}

