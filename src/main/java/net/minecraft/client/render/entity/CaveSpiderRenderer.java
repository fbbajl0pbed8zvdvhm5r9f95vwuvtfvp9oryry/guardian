package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CaveSpiderRenderer extends SpiderRenderer {
    private static final Identifier CAVE_SPIDER_LOCATION = new Identifier("textures/entity/spider/cave_spider.png");

    public CaveSpiderRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize *= 0.7F;
    }

    protected void applyScale(CaveSpiderEntity var1, float var2) {
        GL11.glScalef(0.7F, 0.7F, 0.7F);
    }

    protected Identifier getTextureLocation(CaveSpiderEntity var1) {
        return CAVE_SPIDER_LOCATION;
    }
}

