package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.MooshroomMushroomFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class MooshroomEntityRenderer extends MobEntityRenderer {
    private static final Identifier MOOSHROOM_TEX = new Identifier("textures/entity/cow/mooshroom.png");

    public MooshroomEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
        this.addFeature(new MooshroomMushroomFeatureRenderer(this));
    }

    protected Identifier getTexture(MooshroomEntity var1) {
        return MOOSHROOM_TEX;
    }
}

