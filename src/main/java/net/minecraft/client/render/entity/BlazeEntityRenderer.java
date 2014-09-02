package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.BlazeEntityModel;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class BlazeEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/blaze.png");

    public BlazeEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new BlazeEntityModel(), 0.5F);
    }

    protected Identifier getTexture(BlazeEntity var1) {
        return TEXTURE;
    }
}

