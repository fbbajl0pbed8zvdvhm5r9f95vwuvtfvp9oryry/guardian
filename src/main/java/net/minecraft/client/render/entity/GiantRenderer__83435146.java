package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ZombieModel;

@Environment(EnvType.CLIENT)
class GiantRenderer__83435146 extends ArmorLayer {
    GiantRenderer__83435146(GiantRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_43715600 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new ZombieModel(0.5F, true);
        this.outerModel = new ZombieModel(1.0F, true);
    }
}

