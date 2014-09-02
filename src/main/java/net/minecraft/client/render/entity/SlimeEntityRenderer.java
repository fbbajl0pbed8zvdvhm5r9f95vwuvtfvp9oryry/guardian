package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.SlimeFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SlimeEntityRenderer extends MobEntityRenderer {
    private static final Identifier SLIME_TEX = new Identifier("textures/entity/slime/slime.png");

    public SlimeEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
        this.addFeature(new SlimeFeatureRenderer(this));
    }

    public void render(SlimeEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.shadowSize = 0.25F * var1.getSize();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void scale(SlimeEntity var1, float var2) {
        float var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        GlStateManager.scale(var5 * var3, 1.0F / var5 * var3, var5 * var3);
    }

    protected Identifier getTexture(SlimeEntity var1) {
        return SLIME_TEX;
    }
}

