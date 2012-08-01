package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.CowEntity;

@Environment(EnvType.CLIENT)
public class CowEntityRenderer extends MobEntityRenderer {
    public CowEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    public void render(CowEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }
}

