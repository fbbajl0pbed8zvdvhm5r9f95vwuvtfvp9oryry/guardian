package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;

@Environment(EnvType.CLIENT)
public class PigRenderer extends MobRenderer {
    public PigRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.setDecorationModel(var2);
    }

    protected int bindTexture(PigEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.isSaddled()) {
            this.bindTexture("/mob/saddle.png");
            return 1;
        } else {
            return -1;
        }
    }

    public void render(PigEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }
}

