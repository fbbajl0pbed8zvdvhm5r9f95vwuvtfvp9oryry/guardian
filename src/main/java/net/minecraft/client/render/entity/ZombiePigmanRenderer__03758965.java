package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.model.entity.ZombieModel;

@Environment(EnvType.CLIENT)
class ZombiePigmanRenderer__03758965 extends ArmorLayer {
    ZombiePigmanRenderer__03758965(ZombiePigmanRenderer var1, LivingEntityRenderer var2) {
        super(var2);
        this.f_87607423 = var1;
    }

    @Override
    protected void hideAll() {
        this.innerModel = new ZombieModel(0.5F, true);
        this.outerModel = new ZombieModel(1.0F, true);
    }
}

