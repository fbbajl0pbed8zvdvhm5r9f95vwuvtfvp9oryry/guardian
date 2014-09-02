package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.MeshDefinition;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_4823 implements MeshDefinition {
    class_4823(ItemRenderer var1) {
        this.field_11120 = var1;
    }

    @Override
    public ModelIdentifier getIdentifier(ItemStack var1) {
        return new ModelIdentifier("filled_map", "inventory");
    }
}

