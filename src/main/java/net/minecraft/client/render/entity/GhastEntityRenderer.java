package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.GhastEntityModel;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class GhastEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/ghast/ghast.png");
    private static final Identifier ANGRY_TEXTURE = new Identifier("textures/entity/ghast/ghast_shooting.png");

    public GhastEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new GhastEntityModel(), 0.5F);
    }

    protected Identifier getTexture(GhastEntity var1) {
        return var1.isShooting() ? ANGRY_TEXTURE : TEXTURE;
    }

    protected void scale(GhastEntity var1, float var2) {
        float var3 = 1.0F;
        float var4 = (8.0F + var3) / 2.0F;
        float var5 = (8.0F + 1.0F / var3) / 2.0F;
        GlStateManager.scale(var5, var4, var5);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

