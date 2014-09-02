package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.WitchHeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.WitchEntityModel;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WitchEntityRenderer extends MobEntityRenderer {
    private static final Identifier WITCH_TEX = new Identifier("textures/entity/witch.png");

    public WitchEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new WitchEntityModel(0.0F), 0.5F);
        this.addFeature(new WitchHeldItemFeatureRenderer(this));
    }

    public void render(WitchEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ((WitchEntityModel)this.model).field_5133 = var1.getStackInHand() != null;
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(WitchEntity var1) {
        return WITCH_TEX;
    }

    @Override
    public void translate() {
        GlStateManager.translate(0.0F, 0.1875F, 0.0F);
    }

    protected void scale(WitchEntity var1, float var2) {
        float var3 = 0.9375F;
        GlStateManager.scale(var3, var3, var3);
    }
}

