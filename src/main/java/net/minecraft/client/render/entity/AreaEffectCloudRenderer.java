package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class AreaEffectCloudRenderer extends EntityRenderer<AreaEffectCloudEntity> {
    public AreaEffectCloudRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    @Nullable
    protected Identifier getTextureLocation(AreaEffectCloudEntity areaEffectCloudEntity) {
        return null;
    }
}

