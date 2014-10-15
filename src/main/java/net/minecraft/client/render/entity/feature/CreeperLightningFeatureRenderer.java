package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.CreeperEntityRenderer;
import net.minecraft.client.render.entity.model.CreeperEntityModel;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class CreeperLightningFeatureRenderer implements FeatureRenderer {
    private static final Identifier lightningArmour = new Identifier("textures/entity/creeper/creeper_armor.png");
    private final CreeperEntityRenderer renderer;
    private final CreeperEntityModel model = new CreeperEntityModel(2.0F);

    public CreeperLightningFeatureRenderer(CreeperEntityRenderer var1) {
        this.renderer = var1;
    }

    public void render(CreeperEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.method_3074()) {
            boolean var9 = var1.isInvisible();
            GlStateManager.depthMask(!var9);
            this.renderer.bindTexture(lightningArmour);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            float var10 = var1.ticksAlive + var4;
            GlStateManager.translate(var10 * 0.01F, var10 * 0.01F, 0.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.enableBlend();
            float var11 = 0.5F;
            GlStateManager.color(var11, var11, var11, 1.0F);
            GlStateManager.disableLighting();
            GlStateManager.blendFunc(1, 1);
            this.model.copy(this.renderer.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
            GlStateManager.matrixMode(5890);
            GlStateManager.loadIdentity();
            GlStateManager.matrixMode(5888);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.depthMask(var9);
        }
    }

    @Override
    public boolean combineTextures() {
        return false;
    }
}

