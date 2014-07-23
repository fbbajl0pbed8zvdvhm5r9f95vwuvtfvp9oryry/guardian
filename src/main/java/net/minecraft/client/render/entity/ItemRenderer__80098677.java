package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__80098677 implements ItemModelProvider {
    ItemRenderer__80098677(ItemRenderer var1) {
        this.f_63488646 = var1;
    }

    @Override
    public ModelIdentifier provide(ItemStack var1) {
        return new ModelIdentifier("banner", "inventory");
    }
}

