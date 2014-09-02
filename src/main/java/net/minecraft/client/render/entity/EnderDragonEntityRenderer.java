package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.feature.DragonEyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.EnderDragonDeathFeature;
import net.minecraft.client.render.entity.model.EnderDragonModel;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderDragonEntityRenderer extends MobEntityRenderer {
    private static final Identifier CRYSTAL_BEAM_TEXTURE = new Identifier("textures/entity/endercrystal/endercrystal_beam.png");
    private static final Identifier EXPLOSION_TEXTURE = new Identifier("textures/entity/enderdragon/dragon_exploding.png");
    private static final Identifier DRAGON_TEXTURE = new Identifier("textures/entity/enderdragon/dragon.png");
    protected EnderDragonModel dragonModel = (EnderDragonModel)this.model;

    public EnderDragonEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new EnderDragonModel(0.0F), 0.5F);
        this.addFeature(new DragonEyesFeatureRenderer(this));
        this.addFeature(new EnderDragonDeathFeature());
    }

    protected void method_5777(EnderDragonEntity var1, float var2, float var3, float var4) {
        float var5 = (float)var1.getSegmentProperties(7, var4)[0];
        float var6 = (float)(var1.getSegmentProperties(5, var4)[1] - var1.getSegmentProperties(10, var4)[1]);
        GlStateManager.rotate(-var5, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.0F, 1.0F);
        if (var1.deathTime > 0) {
            float var7 = (var1.deathTime + var4 - 1.0F) / 20.0F * 1.6F;
            var7 = MathHelper.sqrt(var7);
            if (var7 > 1.0F) {
                var7 = 1.0F;
            }

            GlStateManager.rotate(var7 * this.method_5771(var1), 0.0F, 0.0F, 1.0F);
        }
    }

    protected void renderModel(EnderDragonEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1.field_3746 > 0) {
            float var8 = var1.field_3746 / 200.0F;
            GlStateManager.depthFunc(515);
            GlStateManager.enableAlphaTest();
            GlStateManager.alphaFunc(516, var8);
            this.bindTexture(EXPLOSION_TEXTURE);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.depthFunc(514);
        }

        this.bindTexture(var1);
        this.model.render(var1, var2, var3, var4, var5, var6, var7);
        if (var1.hurtTime > 0) {
            GlStateManager.depthFunc(514);
            GlStateManager.disableTexture();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.color(1.0F, 0.0F, 0.0F, 0.5F);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.depthFunc(515);
        }
    }

    public void render(EnderDragonEntity var1, double var2, double var4, double var6, float var8, float var9) {
        BossBar.update(var1, false);
        super.render(var1, var2, var4, var6, var8, var9);
        if (var1.connectedCrystal != null) {
            this.method_10194(var1, var2, var4, var6, var9);
        }
    }

    protected void method_10194(EnderDragonEntity var1, double var2, double var4, double var6, float var8) {
        float var9 = var1.connectedCrystal.endCrystalAge + var8;
        float var10 = MathHelper.sin(var9 * 0.2F) / 2.0F + 0.5F;
        var10 = (var10 * var10 + var10) * 0.2F;
        float var11 = (float)(var1.connectedCrystal.x - var1.x - (var1.prevX - var1.x) * (1.0F - var8));
        float var12 = (float)(var10 + var1.connectedCrystal.y - 1.0 - var1.y - (var1.prevY - var1.y) * (1.0F - var8));
        float var13 = (float)(var1.connectedCrystal.z - var1.z - (var1.prevZ - var1.z) * (1.0F - var8));
        float var14 = MathHelper.sqrt(var11 * var11 + var13 * var13);
        float var15 = MathHelper.sqrt(var11 * var11 + var12 * var12 + var13 * var13);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4 + 2.0F, (float)var6);
        GlStateManager.rotate((float)(-Math.atan2(var13, var11)) * 180.0F / (float) Math.PI - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((float)(-Math.atan2(var14, var12)) * 180.0F / (float) Math.PI - 90.0F, 1.0F, 0.0F, 0.0F);
        Tessellator var16 = Tessellator.getInstance();
        BufferBuilder var17 = var16.getBuffer();
        DiffuseLighting.disable();
        GlStateManager.disableCull();
        this.bindTexture(CRYSTAL_BEAM_TEXTURE);
        GlStateManager.shadeModel(7425);
        float var18 = 0.0F - (var1.ticksAlive + var8) * 0.01F;
        float var19 = MathHelper.sqrt(var11 * var11 + var12 * var12 + var13 * var13) / 32.0F - (var1.ticksAlive + var8) * 0.01F;
        var17.method_9737(5);
        byte var20 = 8;

        for (int var21 = 0; var21 <= var20; var21++) {
            float var22 = MathHelper.sin(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
            float var23 = MathHelper.cos(var21 % var20 * (float) Math.PI * 2.0F / var20) * 0.75F;
            float var24 = var21 % var20 * 1.0F / var20;
            var17.method_21807(0);
            var17.method_9728(var22 * 0.2F, var23 * 0.2F, 0.0, var24, var19);
            var17.method_21807(16777215);
            var17.method_9728(var22, var23, var15, var24, var18);
        }

        var16.method_9927();
        GlStateManager.enableCull();
        GlStateManager.shadeModel(7424);
        DiffuseLighting.enableNormally();
        GlStateManager.popMatrix();
    }

    protected Identifier getTexture(EnderDragonEntity var1) {
        return DRAGON_TEXTURE;
    }
}

