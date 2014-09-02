package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SlimeEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.entity.mob.SlimeEntity;

@Environment(EnvType.CLIENT)
public class SlimeFeatureRenderer implements FeatureRenderer {
    private final SlimeEntityRenderer renderer;
    private final EntityModel model = new SlimeEntityModel(0);

    public SlimeFeatureRenderer(SlimeEntityRenderer var1) {
        this.renderer = var1;
    }

    public void render(SlimeEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isInvisible()) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableNormalize();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            this.model.copy(this.renderer.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
            GlStateManager.disableBlend();
            GlStateManager.disableNormalize();
        }
    }

    @Override
    public boolean combineTextures() {
        return true;
    }
}

