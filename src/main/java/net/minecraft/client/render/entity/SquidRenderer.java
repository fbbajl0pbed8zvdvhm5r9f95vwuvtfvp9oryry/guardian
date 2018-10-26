package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SquidModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SquidRenderer extends MobRenderer<SquidEntity> {
    private static final Identifier SQUID_LOCATION = new Identifier("textures/entity/squid.png");

    public SquidRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SquidModel(), 0.7F);
    }

    protected Identifier getTextureLocation(SquidEntity squidEntity) {
        return SQUID_LOCATION;
    }

    protected void applyRotation(SquidEntity squidEntity, float f, float g, float h) {
        float i = squidEntity.lastBodyPitch + (squidEntity.bodyPitch - squidEntity.lastBodyPitch) * h;
        float j = squidEntity.lastBodyRoll + (squidEntity.bodyRoll - squidEntity.lastBodyRoll) * h;
        GlStateManager.m_36201038(0.0F, 0.5F, 0.0F);
        GlStateManager.m_51248307(180.0F - g, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_51248307(i, 1.0F, 0.0F, 0.0F);
        GlStateManager.m_51248307(j, 0.0F, 1.0F, 0.0F);
        GlStateManager.m_36201038(0.0F, -1.2F, 0.0F);
    }

    protected float getBob(SquidEntity squidEntity, float f) {
        return squidEntity.lastTentacleRotation + (squidEntity.tentacleRotation - squidEntity.lastTentacleRotation) * f;
    }
}

