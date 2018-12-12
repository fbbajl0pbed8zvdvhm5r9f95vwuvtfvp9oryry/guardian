package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.StrayOverlayLayer;
import net.minecraft.entity.living.mob.monster.AbstractSkeletonEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class StrayRenderer extends SkeletonRenderer {
    private static final Identifier STRAY_LOCATION = new Identifier("textures/entity/skeleton/stray.png");

    public StrayRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.addLayer(new StrayOverlayLayer<>(this));
    }

    @Override
    protected Identifier getTextureLocation(AbstractSkeletonEntity abstractSkeletonEntity) {
        return STRAY_LOCATION;
    }
}

