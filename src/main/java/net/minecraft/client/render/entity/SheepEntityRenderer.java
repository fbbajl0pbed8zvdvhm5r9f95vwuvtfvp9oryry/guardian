package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.SheepWoolFeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SheepEntityRenderer extends MobEntityRenderer {
    private static final Identifier SHEEP_TEX = new Identifier("textures/entity/sheep/sheep.png");

    public SheepEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1, var2, var3);
        this.addFeature(new SheepWoolFeatureRenderer(this));
    }

    protected Identifier getTexture(SheepEntity var1) {
        return SHEEP_TEX;
    }
}

