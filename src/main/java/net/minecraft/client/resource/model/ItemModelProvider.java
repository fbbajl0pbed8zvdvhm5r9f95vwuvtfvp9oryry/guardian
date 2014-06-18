package net.minecraft.client.resource.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public interface ItemModelProvider {
    ModelIdentifier provide(ItemStack itemStack);
}

