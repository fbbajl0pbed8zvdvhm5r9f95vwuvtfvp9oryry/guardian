package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;

@Environment(EnvType.CLIENT)
class ItemRenderer__89602189 implements ItemModelProvider {
    ItemRenderer__89602189(ItemRenderer var1) {
        this.f_96895680 = var1;
    }

    @Override
    public ModelIdentifier provide(ItemStack var1) {
        return PotionItem.isSplashPotion(var1.getMetadata())
            ? new ModelIdentifier("bottle_splash", "inventory")
            : new ModelIdentifier("bottle_drinkable", "inventory");
    }
}

