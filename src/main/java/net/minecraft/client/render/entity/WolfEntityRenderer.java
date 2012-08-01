package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.WolfEntity;

@Environment(EnvType.CLIENT)
public class WolfEntityRenderer extends MobEntityRenderer {
    public WolfEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    public void render(WolfEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected float method_1612(WolfEntity var1, float var2) {
        return var1.method_2882();
    }
}

