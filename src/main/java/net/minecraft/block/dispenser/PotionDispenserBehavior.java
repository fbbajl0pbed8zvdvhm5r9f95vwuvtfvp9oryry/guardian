package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.util.math.BlockPointer;

final class PotionDispenserBehavior implements DispenserBehavior {
    private final ItemDispenserBehavior itemDispenserBehavior = new ItemDispenserBehavior();

    @Override
    public ItemStack dispense(BlockPointer var1, ItemStack var2) {
        return PotionItem.isThrowable(var2.getData())
            ? new PotionProjectileDispenserBehavior(this, var2).dispense(var1, var2)
            : this.itemDispenserBehavior.dispense(var1, var2);
    }
}

