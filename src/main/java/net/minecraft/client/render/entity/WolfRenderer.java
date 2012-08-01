package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.mob.passive.animal.tameable.WolfEntity;

@Environment(EnvType.CLIENT)
public class WolfRenderer extends MobRenderer {
    public WolfRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    public void render(WolfEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected float getBob(WolfEntity var1, float var2) {
        return var1.getTailBob();
    }
}

