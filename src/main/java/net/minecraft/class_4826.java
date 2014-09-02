package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.SkeletonEntityRenderer;
import net.minecraft.client.render.entity.feature.ArmorRenderer;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;

@Environment(EnvType.CLIENT)
class class_4826 extends ArmorRenderer {
    class_4826(SkeletonEntityRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.field_11136 = var1;
    }

    @Override
    protected void init() {
        this.secondLayer = new SkeletonEntityModel(0.5F, true);
        this.firstLayer = new SkeletonEntityModel(1.0F, true);
    }
}

