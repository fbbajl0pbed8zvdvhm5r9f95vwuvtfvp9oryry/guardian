package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SheepFurLayer;
import net.minecraft.client.render.model.entity.SheepModel;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SheepRenderer extends MobRenderer<SheepEntity, SheepModel<SheepEntity>> {
    private static final Identifier SHEEP_LOCATION = new Identifier("textures/entity/sheep/sheep.png");

    public SheepRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new SheepModel<>(), 0.7F);
        this.addLayer(new SheepFurLayer(this));
    }

    protected Identifier getTextureLocation(SheepEntity sheepEntity) {
        return SHEEP_LOCATION;
    }
}

