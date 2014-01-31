package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SpiderEyesLayer;
import net.minecraft.client.render.model.entity.SpiderModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SpiderEntity;

@Environment(EnvType.CLIENT)
public class SpiderRenderer extends MobRenderer {
    private static final Identifier SPIDER_LOCATION = new Identifier("textures/entity/spider/spider.png");

    public SpiderRenderer(EntityRenderDispatcher var1) {
        super(var1, new SpiderModel(), 1.0F);
        this.addLayer(new SpiderEyesLayer(this));
    }

    protected float getDeathYaw(SpiderEntity var1) {
        return 180.0F;
    }

    protected Identifier getTextureLocation(SpiderEntity var1) {
        return SPIDER_LOCATION;
    }
}

