package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.GuiLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.feature.EnderDragonDeathFeatureRenderer;
import net.minecraft.client.render.entity.feature.EnderDragonEyesFeatureRenderer;
import net.minecraft.client.render.entity.model.DragonEntityModel;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderDragonEntityRenderer extends MobEntityRenderer<EnderDragonEntity, DragonEntityModel> {
    public static final Identifier CRYSTAL_BEAM = new Identifier("textures/entity/end_crystal/end_crystal_beam.png");
    private static final Identifier EXPLOSION_TEX = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier SKIN = new Identifier("textures/entity/enderdragon/dragon.png");

    public EnderDragonEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new DragonEntityModel(0.0F), 0.5F);
        this.method_4046(new EnderDragonEyesFeatureRenderer(this));
        this.method_4046(new EnderDragonDeathFeatureRenderer(this));
    }

    protected void method_3915(EnderDragonEntity enderDragonEntity, float f, float g, float h) {
        float i = (float)enderDragonEntity.method_6817(7, h)[0];
        float j = (float)(enderDragonEntity.method_6817(5, h)[1] - enderDragonEntity.method_6817(10, h)[1]);
        GlStateManager.rotatef(-i, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(j * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translatef(0.0F, 0.0F, 1.0F);
        if (enderDragonEntity.deathTime > 0) {
            float k = (enderDragonEntity.deathTime + h - 1.0F) / 20.0F * 1.6F;
            k = MathHelper.sqrt(k);
            if (k > 1.0F) {
                k = 1.0F;
            }

            GlStateManager.rotatef(k * this.getLyingAngle(enderDragonEntity), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void method_3916(EnderDragonEntity enderDragonEntity, float f, float g, float h, float i, float j, float k) {
        if (enderDragonEntity.field_7031 > 0) {
            float l = enderDragonEntity.field_7031 / 200.0F;
            GlStateManager.depthFunc(515);
            GlStateManager.enableAlphaTest();
            GlStateManager.alphaFunc(516, l);
            this.bindTexture(EXPLOSION_TEX);
            this.model.method_17137(enderDragonEntity, f, g, h, i, j, k);
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.depthFunc(514);
        }

        this.bindEntityTexture(enderDragonEntity);
        this.model.method_17137(enderDragonEntity, f, g, h, i, j, k);
        if (enderDragonEntity.hurtTime > 0) {
            GlStateManager.depthFunc(514);
            GlStateManager.disableTexture();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            GlStateManager.color4f(1.0F, 0.0F, 0.0F, 0.5F);
            this.model.method_17137(enderDragonEntity, f, g, h, i, j, k);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.depthFunc(515);
        }
    }

    public void method_3918(EnderDragonEntity enderDragonEntity, double d, double e, double f, float g, float h) {
        super.method_4072(enderDragonEntity, d, e, f, g, h);
        if (enderDragonEntity.connectedCrystal != null) {
            this.bindTexture(CRYSTAL_BEAM);
            float i = MathHelper.sin((enderDragonEntity.connectedCrystal.age + h) * 0.2F) / 2.0F + 0.5F;
            i = (i * i + i) * 0.2F;
            renderCrystalBeam(
                d,
                e,
                f,
                h,
                MathHelper.lerp(1.0F - h, enderDragonEntity.x, enderDragonEntity.prevX),
                MathHelper.lerp(1.0F - h, enderDragonEntity.y, enderDragonEntity.prevY),
                MathHelper.lerp(1.0F - h, enderDragonEntity.z, enderDragonEntity.prevZ),
                enderDragonEntity.age,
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
        GlStateManager.translatef((float)d, (float)e + 2.0F, (float)f);
        GlStateManager.rotatef((float)(-Math.atan2(q, o)) * (180.0F / (float)Math.PI) - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef((float)(-Math.atan2(r, p)) * (180.0F / (float)Math.PI) - 90.0F, 1.0F, 0.0F, 0.0F);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        GuiLighting.disable();
        GlStateManager.disableCull();
        GlStateManager.shadeModel(7425);
        float t = 0.0F - (k + g) * 0.01F;
        float u = MathHelper.sqrt(o * o + p * p + q * q) / 32.0F - (k + g) * 0.01F;
        bufferBuilder.method_1328(5, VertexFormats.field_1575);
        int v = 8;

        for (int w = 0; w <= 8; w++) {
            float x = MathHelper.sin(w % 8 * (float) (Math.PI * 2) / 8.0F) * 0.75F;
            float y = MathHelper.cos(w % 8 * (float) (Math.PI * 2) / 8.0F) * 0.75F;
            float z = w % 8 / 8.0F;
            bufferBuilder.vertex(x * 0.2F, y * 0.2F, 0.0).texture(z, t).color(0, 0, 0, 255).next();
            bufferBuilder.vertex(x, y, s).texture(z, u).color(255, 255, 255, 255).next();
        }

        tessellator.draw();
        GlStateManager.enableCull();
        GlStateManager.shadeModel(7424);
        GuiLighting.enable();
        GlStateManager.popMatrix();
    }

    protected Identifier method_3914(EnderDragonEntity enderDragonEntity) {
        return SKIN;
    }
}

