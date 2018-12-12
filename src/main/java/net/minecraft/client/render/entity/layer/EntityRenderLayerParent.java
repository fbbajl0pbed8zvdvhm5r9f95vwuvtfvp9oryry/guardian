package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface EntityRenderLayerParent<T extends Entity, M extends Model<T>> {
    M getModel();

    void bindTexture(Identifier identifier);

    void setLightColor(T entity);
}

