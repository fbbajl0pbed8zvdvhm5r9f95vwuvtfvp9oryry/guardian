package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SnowGolemHeadLayer;
import net.minecraft.client.render.model.entity.SnowGolemModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.SnowGolemEntity;

@Environment(EnvType.CLIENT)
public class SnowGolemRenderer extends MobRenderer {
    private static final Identifier SNOW_GOLEM_LOCATION = new Identifier("textures/entity/snowman.png");

    public SnowGolemRenderer(EntityRenderDispatcher var1) {
        super(var1, new SnowGolemModel(), 0.5F);
        this.addLayer(new SnowGolemHeadLayer(this));
    }

    protected Identifier getTextureLocation(SnowGolemEntity var1) {
        return SNOW_GOLEM_LOCATION;
    }

    public SnowGolemModel getModel() {
        return (SnowGolemModel)super.getModel();
    }
}

