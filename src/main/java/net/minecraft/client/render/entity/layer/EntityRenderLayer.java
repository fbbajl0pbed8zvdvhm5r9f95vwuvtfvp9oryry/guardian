package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public abstract class EntityRenderLayer<T extends Entity, M extends Model<T>> {
    private final EntityRenderLayerParent<T, M> renderer;

    public EntityRenderLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent) {
        this.renderer = entityRenderLayerParent;
    }

    public M getModel() {
        return this.renderer.getModel();
    }

    public void bindTexture(Identifier identifier) {
        this.renderer.bindTexture(identifier);
    }

    public void setLightColor(T entity) {
        this.renderer.setLightColor(entity);
    }

    public abstract void render(T entity, float f, float g, float h, float i, float j, float k, float l);

    public abstract boolean colorsWhenDamaged();
}

