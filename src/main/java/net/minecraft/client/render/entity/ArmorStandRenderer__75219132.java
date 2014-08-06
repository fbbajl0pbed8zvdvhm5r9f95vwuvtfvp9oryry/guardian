package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ArmorStandArmorModel;

@Environment(EnvType.CLIENT)
class ArmorStandRenderer__75219132 extends ArmorLayer {
    ArmorStandRenderer__75219132(ArmorStandRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_81620528 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new ArmorStandArmorModel(0.5F);
        this.outerModel = new ArmorStandArmorModel(1.0F);
    }
}

