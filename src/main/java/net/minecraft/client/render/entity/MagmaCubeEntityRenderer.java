package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.MagmaCubeEntityModel;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class MagmaCubeEntityRenderer extends MobEntityRenderer {
    private static final Identifier MAGMA_CUBE_TEX = new Identifier("textures/entity/slime/magmacube.png");

    public MagmaCubeEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new MagmaCubeEntityModel(), 0.25F);
    }

    protected Identifier getTexture(MagmaCubeEntity var1) {
        return MAGMA_CUBE_TEX;
    }

    protected void scale(MagmaCubeEntity var1, float var2) {
        int var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        float var6 = var3;
        GlStateManager.scale(var5 * var6, 1.0F / var5 * var6, var5 * var6);
    }
}

