package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SilverfishModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;

@Environment(EnvType.CLIENT)
public class EndermiteRenderer extends MobRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/endermite.png");

    public EndermiteRenderer(EntityRenderDispatcher var1) {
        super(var1, new SilverfishModel(), 0.3F);
    }

    protected float getDeathYaw(EndermiteEntity var1) {
        return 180.0F;
    }

    protected Identifier getTextureLocation(EndermiteEntity var1) {
        return TEXTURE;
    }
}

