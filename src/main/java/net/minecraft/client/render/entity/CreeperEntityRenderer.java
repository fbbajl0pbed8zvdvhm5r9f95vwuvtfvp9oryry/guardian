package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.CreeperLightningFeatureRenderer;
import net.minecraft.client.render.entity.model.CreeperEntityModel;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class CreeperEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/creeper/creeper.png");

    public CreeperEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new CreeperEntityModel(), 0.5F);
        this.addFeature(new CreeperLightningFeatureRenderer(this));
    }

    protected void scale(CreeperEntity var1, float var2) {
        float var3 = var1.getClientFuseTime(var2);
        float var4 = 1.0F + MathHelper.sin(var3 * 100.0F) * var3 * 0.01F;
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        var3 *= var3;
        var3 *= var3;
        float var5 = (1.0F + var3 * 0.4F) * var4;
        float var6 = (1.0F + var3 * 0.1F) / var4;
        GlStateManager.scale(var5, var6, var5);
    }

    protected int method_1504(CreeperEntity var1, float var2, float var3) {
        float var4 = var1.getClientFuseTime(var3);
        if ((int)(var4 * 10.0F) % 2 == 0) {
            return 0;
        }

        int var5 = (int)(var4 * 0.2F * 255.0F);
        var5 = MathHelper.clamp(var5, 0, 255);
        return var5 << 24 | 16777215;
    }

    protected Identifier getTexture(CreeperEntity var1) {
        return TEXTURE;
    }
}

