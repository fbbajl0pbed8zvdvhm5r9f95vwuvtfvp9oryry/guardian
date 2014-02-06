package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.SkeletonModel;

@Environment(EnvType.CLIENT)
class SkeletonRenderer__7469195 extends ArmorLayer {
    SkeletonRenderer__7469195(SkeletonRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_3261466 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new SkeletonModel(0.5F, true);
        this.outerModel = new SkeletonModel(1.0F, true);
    }
}

