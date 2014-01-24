package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__50987182 implements Callable {
    ItemRenderer__50987182(ItemRenderer var1, ItemStack var2) {
        this.f_26743114 = var1;
        this.f_11041289 = var2;
    }

    public String call() {
        return String.valueOf(this.f_11041289.getItem());
    }
}

