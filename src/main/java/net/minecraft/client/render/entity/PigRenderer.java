package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;

@Environment(EnvType.CLIENT)
public class PigRenderer extends MobRenderer {
    private static final Identifier PIG_SADDLE_LOCATION = new Identifier("textures/entity/pig/pig_saddle.png");
    private static final Identifier PIG_LOCATION = new Identifier("textures/entity/pig/pig.png");

    public PigRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.setDecorationModel(var2);
    }

    protected int bindTexture(PigEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.isSaddled()) {
            this.bindTexture(PIG_SADDLE_LOCATION);
            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTextureLocation(PigEntity var1) {
        return PIG_LOCATION;
    }
}

