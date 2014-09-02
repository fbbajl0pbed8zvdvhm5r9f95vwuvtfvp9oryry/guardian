package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.IronGolemFlowerFeatureRenderer;
import net.minecraft.client.render.entity.model.IronGolemEntityModel;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class IronGolemEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/iron_golem.png");

    public IronGolemEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new IronGolemEntityModel(), 0.5F);
        this.addFeature(new IronGolemFlowerFeatureRenderer(this));
    }

    protected Identifier getTexture(IronGolemEntity var1) {
        return TEXTURE;
    }

    protected void method_5777(IronGolemEntity var1, float var2, float var3, float var4) {
        super.method_5777(var1, var2, var3, var4);
        if (!(var1.field_6749 < 0.01)) {
            float var5 = 13.0F;
            float var6 = var1.field_6750 - var1.field_6749 * (1.0F - var4) + 6.0F;
            float var7 = (Math.abs(var6 % var5 - var5 * 0.5F) - var5 * 0.25F) / (var5 * 0.25F);
            GlStateManager.rotate(6.5F * var7, 0.0F, 0.0F, 1.0F);
        }
    }
}

