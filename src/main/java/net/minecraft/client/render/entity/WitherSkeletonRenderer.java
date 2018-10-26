package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.AbstractSkeletonEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class WitherSkeletonRenderer extends SkeletonRenderer {
    private static final Identifier WITHER_SKELETON_LOCATION = new Identifier("textures/entity/skeleton/wither_skeleton.png");

    public WitherSkeletonRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    @Override
    protected Identifier getTextureLocation(AbstractSkeletonEntity abstractSkeletonEntity) {
        return WITHER_SKELETON_LOCATION;
    }

    protected void applyScale(AbstractSkeletonEntity abstractSkeletonEntity, float f) {
        GlStateManager.m_77345436(1.2F, 1.2F, 1.2F);
    }
}

