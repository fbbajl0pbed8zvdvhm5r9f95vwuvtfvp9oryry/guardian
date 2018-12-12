package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.PigSaddleLayer;
import net.minecraft.client.render.model.entity.PigModel;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class PigRenderer extends MobRenderer<PigEntity, PigModel<PigEntity>> {
    private static final Identifier PIG_LOCATION = new Identifier("textures/entity/pig/pig.png");

    public PigRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new PigModel<>(), 0.7F);
        this.addLayer(new PigSaddleLayer(this));
    }

    protected Identifier getTextureLocation(PigEntity pigEntity) {
        return PIG_LOCATION;
    }
}

