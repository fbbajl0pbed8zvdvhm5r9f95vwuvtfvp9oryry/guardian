package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.SpiderEyesFeatureRenderer;
import net.minecraft.client.render.entity.model.SpiderEntityModel;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SpiderEntityRenderer extends MobEntityRenderer {
    private static final Identifier SPIDER_TEX = new Identifier("textures/entity/spider/spider.png");

    public SpiderEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new SpiderEntityModel(), 1.0F);
        this.addFeature(new SpiderEyesFeatureRenderer(this));
    }

    protected float method_5771(SpiderEntity var1) {
        return 180.0F;
    }

    protected Identifier getTexture(SpiderEntity var1) {
        return SPIDER_TEX;
    }
}

