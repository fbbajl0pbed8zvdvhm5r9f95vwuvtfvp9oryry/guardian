package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ArrowRenderer extends AbstractArrowRenderer<ArrowEntity> {
    public static final Identifier ARROW_LOCATION = new Identifier("textures/entity/projectiles/arrow.png");
    public static final Identifier TIPPED_ARROW_LOCATION = new Identifier("textures/entity/projectiles/tipped_arrow.png");

    public ArrowRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected Identifier getTextureLocation(ArrowEntity arrowEntity) {
        return arrowEntity.getColor() > 0 ? TIPPED_ARROW_LOCATION : ARROW_LOCATION;
    }
}

