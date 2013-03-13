package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.PigEntity;

@Environment(EnvType.CLIENT)
public class PigEntityRenderer extends MobEntityRenderer {
    public PigEntityRenderer(EntityModel var1, EntityModel var2, float var3) {
        super(var1, var3);
        this.method_1556(var2);
    }

    protected int method_1579(PigEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.isSaddled()) {
            this.method_1529("/mob/saddle.png");
            return 1;
        } else {
            return -1;
        }
    }

    public void render(PigEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }
}

