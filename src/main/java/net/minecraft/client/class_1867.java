package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_1867 implements Callable {
    class_1867(ItemRenderer var1, ItemStack var2) {
        this.field_8006 = var1;
        this.field_8005 = var2;
    }

    public String call() {
        return String.valueOf(this.field_8005.getNbt());
    }
}

