package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SilverfishModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;

@Environment(EnvType.CLIENT)
public class SilverfishRenderer extends MobRenderer {
    private static final Identifier SILVERFISH_LOCATION = new Identifier("textures/entity/silverfish.png");

    public SilverfishRenderer(EntityRenderDispatcher var1) {
        super(var1, new SilverfishModel(), 0.3F);
    }

    protected float getDeathYaw(SilverfishEntity var1) {
        return 180.0F;
    }

    protected Identifier getTextureLocation(SilverfishEntity var1) {
        return SILVERFISH_LOCATION;
    }
}

