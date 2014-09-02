package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.ArmorStandEntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorRenderer;
import net.minecraft.client.render.entity.model.ArmorStandArmorEntityModel;

@Environment(EnvType.CLIENT)
class class_4812 extends ArmorRenderer {
    class_4812(ArmorStandEntityRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.field_11096 = var1;
    }

    @Override
    protected void init() {
        this.secondLayer = new ArmorStandArmorEntityModel(0.5F);
        this.firstLayer = new ArmorStandArmorEntityModel(1.0F);
    }
}

