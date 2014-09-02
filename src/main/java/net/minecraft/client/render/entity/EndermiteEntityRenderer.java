package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EndermiteEntityModel;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class EndermiteEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/endermite.png");

    public EndermiteEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new EndermiteEntityModel(), 0.3F);
    }

    protected float method_5771(EndermiteEntity var1) {
        return 180.0F;
    }

    protected Identifier getTexture(EndermiteEntity var1) {
        return TEXTURE;
    }
}

