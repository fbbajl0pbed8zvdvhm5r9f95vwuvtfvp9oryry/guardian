package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.PigSaddleLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;

@Environment(EnvType.CLIENT)
public class PigRenderer extends MobRenderer {
    private static final Identifier PIG_LOCATION = new Identifier("textures/entity/pig/pig.png");

    public PigRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
        this.addLayer(new PigSaddleLayer(this));
    }

    protected Identifier getTextureLocation(PigEntity var1) {
        return PIG_LOCATION;
    }
}

