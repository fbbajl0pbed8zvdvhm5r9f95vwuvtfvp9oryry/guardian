package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.ZombiePigmanEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorRenderer;
import net.minecraft.client.render.entity.model.AbstractZombieModel;

@Environment(EnvType.CLIENT)
class class_4825 extends ArmorRenderer {
    class_4825(ZombiePigmanEntityRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.field_11127 = var1;
    }

    @Override
    protected void init() {
        this.secondLayer = new AbstractZombieModel(0.5F, true);
        this.firstLayer = new AbstractZombieModel(1.0F, true);
    }
}

