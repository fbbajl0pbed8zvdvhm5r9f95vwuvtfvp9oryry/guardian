package net.minecraft.block.dispenser;

import net.minecraft.class_4877;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;

public interface DispenserBehavior {
    DispenserBehavior INSTANCE = new class_4877();

    ItemStack dispense(BlockPointer pointer, ItemStack stack);
}

