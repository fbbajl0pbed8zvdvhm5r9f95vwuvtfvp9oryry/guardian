package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.entity.layer.EnderDragonDeathLayer;
import net.minecraft.client.render.entity.layer.EnderDragonEyesLayer;
import net.minecraft.client.render.model.entity.EnderDragonModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderDragonRenderer extends MobRenderer<EnderDragonEntity> {
    private static final Identifier ENDER_CRYSTAL_BEAM_LOCATION = new Identifier("textures/entity/endercrystal/endercrystal_beam.png");
    private static final Identifier DRAGON_EXPLODING_LOCATION = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_LOCATION = new Identifier("textures/entity/enderdragon/dragon.png");
    protected EnderDragonModel model = (EnderDragonModel)this.model;

    public EnderDragonRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new EnderDragonModel(0.0F), 0.5F);
        this.addLayer(new EnderDragonEyesLayer(this));
        this.addLayer(new EnderDragonDeathLayer());
    }

    protected void applyRotation(EnderDragonEntity enderDragonEntity, float f, float g, float h) {
        float i = (float)enderDragonEntity.getSegmentProperties(7, h)[0];
        float j = (float)(enderDragonEntity.getSegmentProperties(5, h)[1] - enderDragonEntity.getSegmentProperties(10, h)[1]);
        GlStateManager.rotatef(-i, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(j * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translatef(0.0F, 0.0F, 1.0F);
        if (enderDragonEntity.deathTicks > 0) {
            float k = (enderDragonEntity.deathTicks + h - 1.0F) / 20.0F * 1.6F;
            k = MathHelper.sqrt(k);
            if (k > 1.0F) {
                k = 1.0F;
            }

            GlStateManager.rotatef(k * this.getDeathYaw(enderDragonEntity), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void renderModel(EnderDragonEntity enderDragonEntity, float f, float g, float h, float i, float j, float k) {
        if (enderDragonEntity.ticksSinceDeath > 0) {
            float l = enderDragonEntity.ticksSinceDeath / 200.0F;
            GlStateManager.depthFunc(515);
            GlStateManager.enableAlphaTest();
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
            GlStateManager.disableTexture();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color4f(1.0F, 0.0F, 0.0F, 0.5F);
            this.model.render(enderDragonEntity, f, g, h, i, j, k);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.depthFunc(515);
        }
    }

    public void render(EnderDragonEntity enderDragonEntity, double d, double e, double f, float g, float h) {
        BossBar.update(enderDragonEntity, false);
        super.render(enderDragonEntity, d, e, f, g, h);
        if (enderDragonEntity.connectedCrystal != null) {
            this.renderCrystalBeam(enderDragonEntity, d, e, f, h);
        }
    }

    protected void renderCrystalBeam(EnderDragonEntity enderDragonEntity, double d, double e, double f, float g) {
        float h = enderDragonEntity.connectedCrystal.renderTicks + g;
        float i = MathHelper.sin(h * 0.2F) / 2.0F + 0.5F;
        i = (i * i + i) * 0.2F;
        float j = (float)(enderDragonEntity.connectedCrystal.x - enderDragonEntity.x - (enderDragonEntity.lastX - enderDragonEntity.x) * (1.0F - g));
        float k = (float)(i + enderDragonEntity.connectedCrystal.y - 1.0 - enderDragonEntity.y - (enderDragonEntity.lastY - enderDragonEntity.y) * (1.0F - g));
        float l = (float)(enderDragonEntity.connectedCrystal.z - enderDragonEntity.z - (enderDragonEntity.lastZ - enderDragonEntity.z) * (1.0F - g));
        float m = MathHelper.sqrt(j * j + l * l);
        float n = MathHelper.sqrt(j * j + k * k + l * l);
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d, (float)e + 2.0F, (float)f);
        GlStateManager.rotatef((float)(-Math.atan2(l, j)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef((float)(-Math.atan2(m, k)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        Lighting.turnOff();
        GlStateManager.disableCull();
        this.bindTexture(ENDER_CRYSTAL_BEAM_LOCATION);
        GlStateManager.shadeModel(7425);
        float o = 0.0F - (enderDragonEntity.ticks + g) * 0.01F;
        float p = MathHelper.sqrt(j * j + k * k + l * l) / 32.0F - (enderDragonEntity.ticks + g) * 0.01F;
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_TEX_COLOR);
        int q = 8;

        for (int r = 0; r <= 8; r++) {
            float s = MathHelper.sin(r % 8 * (float) Math.PI * 2.0F / 8.0F) * 0.75F;
            float t = MathHelper.cos(r % 8 * (float) Math.PI * 2.0F / 8.0F) * 0.75F;
            float u = r % 8 * 1.0F / 8.0F;
            bufferBuilder.vertex(s * 0.2F, t * 0.2F, 0.0).texture(u, p).color(0, 0, 0, 255).nextVertex();
            bufferBuilder.vertex(s, t, n).texture(u, o).color(255, 255, 255, 255).nextVertex();
        }

        tesselator.end();
        GlStateManager.enableCull();
        GlStateManager.shadeModel(7424);
        Lighting.turnOn();
        GlStateManager.popMatrix();
    }

    protected Identifier getTextureLocation(EnderDragonEntity enderDragonEntity) {
        return DRAGON_LOCATION;
    }
}

