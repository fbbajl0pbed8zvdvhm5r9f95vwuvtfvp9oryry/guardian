package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.GhastModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class GhastRenderer extends MobRenderer {
    private static final Identifier GHAST_LOCATION = new Identifier("textures/entity/ghast/ghast.png");
    private static final Identifier GHAST_SHOOTING_LOCATION = new Identifier("textures/entity/ghast/ghast_shooting.png");

    public GhastRenderer(EntityRenderDispatcher var1) {
        super(var1, new GhastModel(), 0.5F);
    }

    protected Identifier getTextureLocation(GhastEntity var1) {
        return var1.isCharging() ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
    }

    protected void applyScale(GhastEntity var1, float var2) {
        float var3 = 1.0F;
        float var4 = (8.0F + var3) / 2.0F;
        float var5 = (8.0F + 1.0F / var3) / 2.0F;
        GlStateManager.scalef(var5, var4, var5);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

