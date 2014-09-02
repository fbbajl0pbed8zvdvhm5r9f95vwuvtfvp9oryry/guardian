package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.MeshDefinition;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;

@Environment(EnvType.CLIENT)
class class_4819 implements MeshDefinition {
    class_4819(ItemRenderer var1) {
        this.field_11116 = var1;
    }

    @Override
    public ModelIdentifier getIdentifier(ItemStack var1) {
        return PotionItem.isThrowable(var1.getData())
            ? new ModelIdentifier("bottle_splash", "inventory")
            : new ModelIdentifier("bottle_drinkable", "inventory");
    }
}

