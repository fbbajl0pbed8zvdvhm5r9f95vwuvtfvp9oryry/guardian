package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ArmorStandArmorModel;

@Environment(EnvType.CLIENT)
class ArmorStandRenderer__9565799 extends ArmorLayer {
    ArmorStandRenderer__9565799(ArmorStandRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_1400452 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new ArmorStandArmorModel(0.5F);
        this.outerModel = new ArmorStandArmorModel(1.0F);
    }
}

