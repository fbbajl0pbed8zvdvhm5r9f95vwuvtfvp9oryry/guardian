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
    private final SpiderEyesLayer f_05092607 = new SpiderEyesLayer(this);

    public SpiderRenderer(EntityRenderDispatcher var1) {
        super(var1, new SpiderModel(), 1.0F);
    }

    protected float getDeathYaw(SpiderEntity var1) {
        return 180.0F;
    }

    protected void renderLayers(SpiderEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_05092607.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected Identifier getTextureLocation(SpiderEntity var1) {
        return SPIDER_LOCATION;
    }
}

