package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__82877416 implements Callable {
    ItemRenderer__82877416(ItemRenderer var1, ItemStack var2) {
        this.f_51274297 = var1;
        this.f_49935543 = var2;
    }

    public String call() {
        return String.valueOf(this.f_49935543.getMetadata());
    }
}

