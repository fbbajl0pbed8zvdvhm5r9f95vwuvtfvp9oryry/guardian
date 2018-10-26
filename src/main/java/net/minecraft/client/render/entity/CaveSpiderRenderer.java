package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class CaveSpiderRenderer extends SpiderRenderer<CaveSpiderEntity> {
    private static final Identifier CAVE_SPIDER_LOCATION = new Identifier("textures/entity/spider/cave_spider.png");

    public CaveSpiderRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.shadowSize *= 0.7F;
    }

    protected void applyScale(CaveSpiderEntity caveSpiderEntity, float f) {
        GlStateManager.m_77345436(0.7F, 0.7F, 0.7F);
    }

    protected Identifier getTextureLocation(CaveSpiderEntity caveSpiderEntity) {
        return CAVE_SPIDER_LOCATION;
    }
}

