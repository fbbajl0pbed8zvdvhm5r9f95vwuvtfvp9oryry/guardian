package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.BlazeModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.BlazeEntity;

@Environment(EnvType.CLIENT)
public class BlazeRenderer extends MobRenderer {
    private static final Identifier BLAZE_LOCATION = new Identifier("textures/entity/blaze.png");

    public BlazeRenderer(EntityRenderDispatcher var1) {
        super(var1, new BlazeModel(), 0.5F);
    }

    protected Identifier getTextureLocation(BlazeEntity var1) {
        return BLAZE_LOCATION;
    }
}

