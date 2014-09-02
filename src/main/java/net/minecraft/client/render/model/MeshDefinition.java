package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public interface MeshDefinition {
    ModelIdentifier getIdentifier(ItemStack stack);
}

