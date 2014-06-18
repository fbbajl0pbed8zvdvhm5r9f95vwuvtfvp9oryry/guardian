package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__70318280 implements ItemModelProvider {
    ItemRenderer__70318280(ItemRenderer var1) {
        this.f_18037916 = var1;
    }

    @Override
    public ModelIdentifier provide(ItemStack var1) {
        return new ModelIdentifier("enchanted_book", "inventory");
    }
}

