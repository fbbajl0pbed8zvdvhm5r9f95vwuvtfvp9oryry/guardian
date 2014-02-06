package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ZombieModel;

@Environment(EnvType.CLIENT)
class ZombieRenderer__6609267 extends ArmorLayer {
    ZombieRenderer__6609267(ZombieRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_6810856 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new ZombieModel(0.5F, true);
        this.outerModel = new ZombieModel(1.0F, true);
    }
}

