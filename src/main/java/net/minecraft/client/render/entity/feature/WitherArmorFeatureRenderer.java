package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.WitherEntityRenderer;
import net.minecraft.client.render.entity.model.WitherEntityModel;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitherArmorFeatureRenderer implements FeatureRenderer {
    private static final Identifier WITHER_REGEN_TEXTURE = new Identifier("textures/entity/wither/wither_armor.png");
    private final WitherEntityRenderer witherEntityRenderer;
    private final WitherEntityModel model = new WitherEntityModel(0.5F);

    public WitherArmorFeatureRenderer(WitherEntityRenderer var1) {
        this.witherEntityRenderer = var1;
    }

    public void render(WitherEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.shouldRenderOverlay()) {
            GlStateManager.depthMask(!var1.isInvisible());
            this.witherEntityRenderer.bindTexture(WITHER_REGEN_TEXTURE);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var9 = var1.ticksAlive + var4;
            float var10 = MathHelper.cos(var9 * 0.02F) * 3.0F;
            float var11 = var9 * 0.01F;
            GlStateManager.translate(var10, var11, 0.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.enableBlend();
            float var12 = 0.5F;
            GlStateManager.color(var12, var12, var12, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(1, 1);
            this.model.animateModel(var1, var2, var3, var4);
            this.model.copy(this.witherEntityRenderer.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            GlStateManager.matrixMode(5888);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

