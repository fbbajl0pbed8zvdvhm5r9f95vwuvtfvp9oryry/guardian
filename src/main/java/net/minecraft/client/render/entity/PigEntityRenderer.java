package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.PigSaddleFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PigEntityRenderer extends MobEntityRenderer {
    private static final Identifier PIG_TEX = new Identifier("textures/entity/pig/pig.png");

    public PigEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
        this.addFeature(new PigSaddleFeatureRenderer(this));
    }

    protected Identifier getTexture(PigEntity var1) {
        return PIG_TEX;
    }
}

