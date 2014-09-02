package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

class class_4547 implements Callable {
    class_4547(PlayerInventory var1, ItemStack var2) {
        this.field_6158 = var1;
        this.field_6157 = var2;
    }

    public String call() {
        return this.field_6157.getCustomName();
    }
}

