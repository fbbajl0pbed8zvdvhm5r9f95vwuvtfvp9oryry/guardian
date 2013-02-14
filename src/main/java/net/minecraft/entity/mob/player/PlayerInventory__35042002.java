package net.minecraft.entity.mob.player;

import java.util.concurrent.Callable;
import net.minecraft.item.ItemStack;

class PlayerInventory__35042002 implements Callable<String> {
    PlayerInventory__35042002(PlayerInventory var1, ItemStack var2) {
        this.f_63344581 = var1;
        this.f_72533416 = var2;
    }

    public String call() {
        return this.f_72533416.getHoverName();
    }
}

