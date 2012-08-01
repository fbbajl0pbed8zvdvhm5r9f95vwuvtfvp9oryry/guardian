package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.BlazeEntityModel;
import net.minecraft.entity.mob.BlazeEntity;

@Environment(EnvType.CLIENT)
public class BlazeEntityRenderer extends MobEntityRenderer {
    private int field_2084 = ((BlazeEntityModel)this.field_2130).method_1168();

    public BlazeEntityRenderer() {
        super(new BlazeEntityModel(), 0.5F);
    }

    public void render(BlazeEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((BlazeEntityModel)this.field_2130).method_1168();
        if (var10 != this.field_2084) {
            this.field_2084 = var10;
            this.field_2130 = new BlazeEntityModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }
}

