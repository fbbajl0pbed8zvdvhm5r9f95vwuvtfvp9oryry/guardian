package net.minecraft.client.render.entity;

import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
class ItemRenderer__62744077 implements Callable {
    ItemRenderer__62744077(ItemRenderer var1, ItemStack var2) {
        this.f_80834652 = var1;
        this.f_09551240 = var2;
    }

    public String call() {
        return String.valueOf(this.f_09551240.getNbt());
    }
}

