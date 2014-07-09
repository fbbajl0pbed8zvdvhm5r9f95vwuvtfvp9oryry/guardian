package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class CaveSpiderRenderer extends SpiderRenderer {
    private static final Identifier CAVE_SPIDER_LOCATION = new Identifier("textures/entity/spider/cave_spider.png");

    public CaveSpiderRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize *= 0.7F;
    }

    protected void applyScale(CaveSpiderEntity var1, float var2) {
        GlStateManager.scalef(0.7F, 0.7F, 0.7F);
    }

    protected Identifier getTextureLocation(CaveSpiderEntity var1) {
        return CAVE_SPIDER_LOCATION;
    }
}

