package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.MeshDefinition;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_4821 implements MeshDefinition {
    class_4821(ItemRenderer var1) {
        this.field_11118 = var1;
    }

    @Override
    public ModelIdentifier getIdentifier(ItemStack var1) {
        return new ModelIdentifier("banner", "inventory");
    }
}

