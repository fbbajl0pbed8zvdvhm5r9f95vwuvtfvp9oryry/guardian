package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPointer;

public class PotionDispenserBehavior implements DispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior;

    public PotionDispenserBehavior(MinecraftServer var1) {
        this.field_5288 = var1;
        this.itemDispenserBehavior = new ItemDispenserBehavior();
    }

    @Override
    public ItemStack dispense(BlockPointer var1, ItemStack var2) {
        return PotionItem.isThrowable(var2.getData())
            ? new PotionProjectileDispenserBehavior(this, var2).dispense(var1, var2)
            : this.itemDispenserBehavior.dispense(var1, var2);
    }
}

