package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.PigRenderer;
import net.minecraft.client.render.model.entity.PigModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;

@Environment(EnvType.CLIENT)
public class PigSaddleLayer implements EntityRenderLayer {
    private static final Identifier PIG_SADDLE_LOCATION = new Identifier("textures/entity/pig/pig_saddle.png");
    private final PigRenderer parent;
    private final PigModel model = new PigModel(0.5F);

    public PigSaddleLayer(PigRenderer var1) {
        this.parent = var1;
    }

    public void render(PigEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.isSaddled()) {
            this.parent.bindTexture(PIG_SADDLE_LOCATION);
            this.model.copyPropertiesFrom(this.parent.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

