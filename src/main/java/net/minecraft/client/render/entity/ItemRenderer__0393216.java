package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__0393216 implements Callable {
    ItemRenderer__0393216(ItemRenderer var1, ItemStack var2) {
        this.f_9535800 = var1;
        this.f_5052091 = var2;
    }

    public String call() {
        return String.valueOf(this.f_5052091.getItem());
    }
}

