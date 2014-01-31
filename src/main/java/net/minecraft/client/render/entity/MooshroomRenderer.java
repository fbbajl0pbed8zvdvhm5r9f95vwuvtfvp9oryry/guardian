package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.MushroomLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;

@Environment(EnvType.CLIENT)
public class MooshroomRenderer extends MobRenderer {
    private static final Identifier MOOSHROOM_LOCATION = new Identifier("textures/entity/cow/mooshroom.png");

    public MooshroomRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
        this.addLayer(new MushroomLayer(this));
    }

    protected Identifier getTextureLocation(MooshroomEntity var1) {
        return MOOSHROOM_LOCATION;
    }
}

