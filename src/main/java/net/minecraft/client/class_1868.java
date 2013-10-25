package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_1868 implements Callable {
    class_1868(ItemRenderer var1, ItemStack var2) {
        this.field_8008 = var1;
        this.field_8007 = var2;
    }

    public String call() {
        return String.valueOf(this.field_8007.hasEnchantmentGlint());
    }
}

