package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CaveSpiderEntityRenderer extends SpiderEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/spider/cave_spider.png");

    public CaveSpiderEntityRenderer() {
        this.shadowSize *= 0.7F;
    }

    protected void scale(CaveSpiderEntity var1, float var2) {
        GL11.glScalef(0.7F, 0.7F, 0.7F);
    }

    protected Identifier getTexture(CaveSpiderEntity var1) {
        return TEXTURE;
    }
}

