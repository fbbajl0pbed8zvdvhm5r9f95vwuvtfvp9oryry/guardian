package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.ZombieBaseEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorRenderer;
import net.minecraft.client.render.entity.model.AbstractZombieModel;

@Environment(EnvType.CLIENT)
class class_4827 extends ArmorRenderer {
    class_4827(ZombieBaseEntityRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.field_11141 = var1;
    }

    @Override
    protected void init() {
        this.secondLayer = new AbstractZombieModel(0.5F, true);
        this.firstLayer = new AbstractZombieModel(1.0F, true);
    }
}

