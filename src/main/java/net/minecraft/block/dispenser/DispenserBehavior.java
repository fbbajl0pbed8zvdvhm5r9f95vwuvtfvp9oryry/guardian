package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;

public interface DispenserBehavior {
    DispenserBehavior INSTANCE = new DefaultDispenserBehavior();

    ItemStack dispense(BlockPointer pointer, ItemStack stack);
}

