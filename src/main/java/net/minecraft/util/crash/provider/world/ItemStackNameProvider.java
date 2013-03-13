package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

class ItemStackNameProvider implements Callable {
    ItemStackNameProvider(PlayerInventory var1, ItemStack var2) {
        this.playerInventory = var1;
        this.itemStack = var2;
    }

    public String call() {
        return this.itemStack.getCustomName();
    }
}

