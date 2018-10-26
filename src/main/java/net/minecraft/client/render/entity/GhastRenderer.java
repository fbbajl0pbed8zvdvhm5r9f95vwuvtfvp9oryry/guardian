package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.GhastModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class GhastRenderer extends MobRenderer<GhastEntity> {
    private static final Identifier GHAST_LOCATION = new Identifier("textures/entity/ghast/ghast.png");
    private static final Identifier GHAST_SHOOTING_LOCATION = new Identifier("textures/entity/ghast/ghast_shooting.png");

    public GhastRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new GhastModel(), 0.5F);
    }

    protected Identifier getTextureLocation(GhastEntity ghastEntity) {
        return ghastEntity.isCharging() ? GHAST_SHOOTING_LOCATION : GHAST_LOCATION;
    }

    protected void applyScale(GhastEntity ghastEntity, float f) {
        float g = 1.0F;
        float h = 4.5F;
        float i = 4.5F;
        GlStateManager.m_77345436(4.5F, 4.5F, 4.5F);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

