package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.BlazeModel;
import net.minecraft.entity.mob.monster.BlazeEntity;

@Environment(EnvType.CLIENT)
public class BlazeRenderer extends MobRenderer<BlazeEntity> {
    private int handModel = ((BlazeModel)this.model).getNumberOfTopRods();

    public BlazeRenderer() {
        super(new BlazeModel(), 0.5F);
    }

    public void render(BlazeEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((BlazeModel)this.model).getNumberOfTopRods();
        if (var10 != this.handModel) {
            this.handModel = var10;
            this.model = new BlazeModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }
}

