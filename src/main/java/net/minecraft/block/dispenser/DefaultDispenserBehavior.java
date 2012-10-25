package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;

final class DefaultDispenserBehavior implements DispenserBehavior {
    @Override
    public ItemStack dispense(BlockPointer var1, ItemStack var2) {
        return var2;
    }
}

