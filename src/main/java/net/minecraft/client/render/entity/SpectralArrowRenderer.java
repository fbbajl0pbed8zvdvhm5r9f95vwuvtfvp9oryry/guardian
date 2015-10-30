package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SpectralArrowRenderer extends AbstractArrowRenderer<SpectralArrowEntity> {
    public static final Identifier SPECTRAL_ARROW_LOCATION = new Identifier("textures/entity/projectiles/spectral_arrow.png");

    public SpectralArrowRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    protected Identifier getTextureLocation(SpectralArrowEntity spectralArrowEntity) {
        return SPECTRAL_ARROW_LOCATION;
    }
}

