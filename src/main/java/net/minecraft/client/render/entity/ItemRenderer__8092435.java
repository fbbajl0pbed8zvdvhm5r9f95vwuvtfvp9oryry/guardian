package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;

@Environment(EnvType.CLIENT)
class ItemRenderer__8092435 implements ItemModelProvider {
    ItemRenderer__8092435(ItemRenderer var1) {
        this.f_0233321 = var1;
    }

    @Override
    public ModelIdentifier provide(ItemStack var1) {
        return PotionItem.isSplashPotion(var1.getMetadata())
            ? new ModelIdentifier("bottle_splash", "inventory")
            : new ModelIdentifier("bottle_drinkable", "inventory");
    }
}

