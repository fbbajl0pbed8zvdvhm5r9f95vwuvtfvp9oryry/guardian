package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.SilverfishEntityModel;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SilverfishEntityRenderer extends MobEntityRenderer {
    private static final Identifier SILVERFISH_TEX = new Identifier("textures/entity/silverfish.png");

    public SilverfishEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new SilverfishEntityModel(), 0.3F);
    }

    protected float method_5771(SilverfishEntity var1) {
        return 180.0F;
    }

    protected Identifier getTexture(SilverfishEntity var1) {
        return SILVERFISH_TEX;
    }
}

