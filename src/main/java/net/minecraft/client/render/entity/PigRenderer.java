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
    private PigSaddleLayer f_56072055 = new PigSaddleLayer(this);

    public PigRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
    }

    protected void renderLayers(PigEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_56072055.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected Identifier getTextureLocation(PigEntity var1) {
        return PIG_LOCATION;
    }
}

