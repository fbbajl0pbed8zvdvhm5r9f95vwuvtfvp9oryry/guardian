package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class AreaEffectCloudRenderer extends EntityRenderer<AreaEffectCloudEntity> {
    public AreaEffectCloudRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(AreaEffectCloudEntity areaEffectCloudEntity, double d, double e, double f, float g, float h) {
        super.render(areaEffectCloudEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(AreaEffectCloudEntity areaEffectCloudEntity) {
        return null;
    }
}

