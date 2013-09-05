package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__4848817 implements Callable {
    ItemRenderer__4848817(ItemRenderer var1, ItemStack var2) {
        this.f_8882856 = var1;
        this.f_9427943 = var2;
    }

    public String call() {
        return String.valueOf(this.f_9427943.getNbt());
    }
}

