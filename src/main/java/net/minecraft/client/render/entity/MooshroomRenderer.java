package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.MushroomLayer;
import net.minecraft.client.render.model.entity.CowModel;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class MooshroomRenderer extends MobRenderer<MooshroomEntity> {
    private static final Identifier MOOSHROOM_LOCATION = new Identifier("textures/entity/cow/mooshroom.png");

    public MooshroomRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new CowModel(), 0.7F);
        this.addLayer(new MushroomLayer(this));
    }

    public CowModel getModel() {
        return (CowModel)super.getModel();
    }

    protected Identifier getTextureLocation(MooshroomEntity mooshroomEntity) {
        return MOOSHROOM_LOCATION;
    }
}

