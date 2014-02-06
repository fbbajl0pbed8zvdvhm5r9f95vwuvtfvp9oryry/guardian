package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.SkeletonModel;

@Environment(EnvType.CLIENT)
class SkeletonRenderer__40964868 extends ArmorLayer {
    SkeletonRenderer__40964868(SkeletonRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_37611639 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new SkeletonModel(0.5F, true);
        this.outerModel = new SkeletonModel(1.0F, true);
    }
}

