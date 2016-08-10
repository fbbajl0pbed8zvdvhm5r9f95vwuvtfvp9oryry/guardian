package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.AbstractSkeletonEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SkeletonRenderer extends UndeadMobRenderer<AbstractSkeletonEntity> {
    private static final Identifier SKELETON_LOCATION = new Identifier("textures/entity/skeleton/skeleton.png");

    public SkeletonRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SkeletonModel(), 0.5F);
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new ArmorLayer(this) {
            @Override
            protected void hideAll() {
                this.innerModel = new SkeletonModel(0.5F, true);
                this.outerModel = new SkeletonModel(1.0F, true);
            }
        });
    }

    @Override
    public void glTranslate() {
        GlStateManager.translatef(0.09375F, 0.1875F, 0.0F);
    }

    protected Identifier getTextureLocation(AbstractSkeletonEntity abstractSkeletonEntity) {
        return SKELETON_LOCATION;
    }
}

