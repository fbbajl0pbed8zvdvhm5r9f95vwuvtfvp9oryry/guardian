package net.minecraft.entity.mob.player;

import java.util.concurrent.Callable;
import net.minecraft.item.ItemStack;

class PlayerInventory__1711861 implements Callable<String> {
    PlayerInventory__1711861(PlayerInventory var1, ItemStack var2) {
        this.f_2759886 = var1;
        this.f_8451211 = var2;
    }

    public String call() {
        return this.f_8451211.getHoverName();
    }
}

