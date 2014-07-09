package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.MagmaCubeModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class MagmaCubeRenderer extends MobRenderer {
    private static final Identifier MAGMA_CUBE_LOCATION = new Identifier("textures/entity/slime/magmacube.png");

    public MagmaCubeRenderer(EntityRenderDispatcher var1) {
        super(var1, new MagmaCubeModel(), 0.25F);
    }

    protected Identifier getTextureLocation(MagmaCubeEntity var1) {
        return MAGMA_CUBE_LOCATION;
    }

    protected void applyScale(MagmaCubeEntity var1, float var2) {
        int var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        float var6 = var3;
        GlStateManager.scalef(var5 * var6, 1.0F / var5 * var6, var5 * var6);
    }
}

