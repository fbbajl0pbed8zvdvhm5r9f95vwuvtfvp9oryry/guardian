package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__92594467 implements Callable {
    ItemRenderer__92594467(ItemRenderer var1, ItemStack var2) {
        this.f_13609355 = var1;
        this.f_21899865 = var2;
    }

    public String call() {
        return String.valueOf(this.f_21899865.hasEnchantmentGlint());
    }
}

