package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SquidModel;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SquidRenderer extends MobRenderer<SquidEntity, SquidModel<SquidEntity>> {
    private static final Identifier SQUID_LOCATION = new Identifier("textures/entity/squid.png");

    public SquidRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SquidModel<>(), 0.7F);
    }

    protected Identifier getTextureLocation(SquidEntity squidEntity) {
        return SQUID_LOCATION;
    }

    protected void applyRotation(SquidEntity squidEntity, float f, float g, float h) {
        float i = MathHelper.m_0266501(h, squidEntity.lastBodyPitch, squidEntity.bodyPitch);
        float j = MathHelper.m_0266501(h, squidEntity.lastBodyRoll, squidEntity.bodyRoll);
        GlStateManager.translatef(0.0F, 0.5F, 0.0F);
        GlStateManager.rotatef(180.0F - g, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(i, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(j, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(0.0F, -1.2F, 0.0F);
    }

    protected float getBob(SquidEntity squidEntity, float f) {
        return MathHelper.m_0266501(f, squidEntity.lastTentacleRotation, squidEntity.tentacleRotation);
    }
}

