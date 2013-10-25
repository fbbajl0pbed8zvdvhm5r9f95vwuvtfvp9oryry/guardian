package net.minecraft.client;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class class_1865 implements Callable {
    class_1865(ItemRenderer var1, ItemStack var2) {
        this.field_8002 = var1;
        this.field_8001 = var2;
    }

    public String call() {
        return String.valueOf(this.field_8001.getItem());
    }
}

