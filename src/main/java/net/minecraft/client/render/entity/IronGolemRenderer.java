package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.IronGolemFlowerInHandLayer;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class IronGolemRenderer extends MobRenderer<IronGolemEntity, IronGolemModel<IronGolemEntity>> {
    private static final Identifier IRON_GOLEM_LOCATION = new Identifier("textures/entity/iron_golem.png");

    public IronGolemRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IronGolemModel<>(), 0.5F);
        this.addLayer(new IronGolemFlowerInHandLayer(this));
    }

    protected Identifier getTextureLocation(IronGolemEntity ironGolemEntity) {
        return IRON_GOLEM_LOCATION;
    }

    protected void applyRotation(IronGolemEntity ironGolemEntity, float f, float g, float h) {
        super.applyRotation(ironGolemEntity, f, g, h);
        if (!(ironGolemEntity.walkAnimationSpeed < 0.01)) {
            float i = 13.0F;
            float j = ironGolemEntity.walkAnimationProgress - ironGolemEntity.walkAnimationSpeed * (1.0F - h) + 6.0F;
            float k = (Math.abs(j % 13.0F - 6.5F) - 3.25F) / 3.25F;
            GlStateManager.rotatef(6.5F * k, 0.0F, 0.0F, 1.0F);
        }
    }
}

