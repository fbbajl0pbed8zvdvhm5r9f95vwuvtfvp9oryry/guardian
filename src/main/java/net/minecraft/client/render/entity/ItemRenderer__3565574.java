package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__3565574 implements Callable {
    ItemRenderer__3565574(ItemRenderer var1, ItemStack var2) {
        this.f_8225746 = var1;
        this.f_8473863 = var2;
    }

    public String call() {
        return String.valueOf(this.f_8473863.getMetadata());
    }
}

