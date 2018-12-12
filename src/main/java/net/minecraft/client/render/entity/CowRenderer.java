package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.CowModel;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class CowRenderer extends MobRenderer<CowEntity, CowModel<CowEntity>> {
    private static final Identifier COW_LOCATION = new Identifier("textures/entity/cow/cow.png");

    public CowRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new CowModel<>(), 0.7F);
    }

    protected Identifier getTextureLocation(CowEntity cowEntity) {
        return COW_LOCATION;
    }
}

