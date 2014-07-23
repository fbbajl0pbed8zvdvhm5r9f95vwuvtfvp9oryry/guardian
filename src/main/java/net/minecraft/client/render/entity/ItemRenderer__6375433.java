package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__6375433 implements ItemModelProvider {
    ItemRenderer__6375433(ItemRenderer var1) {
        this.f_9896018 = var1;
    }

    @Override
    public ModelIdentifier provide(ItemStack var1) {
        return new ModelIdentifier("banner", "inventory");
    }
}

