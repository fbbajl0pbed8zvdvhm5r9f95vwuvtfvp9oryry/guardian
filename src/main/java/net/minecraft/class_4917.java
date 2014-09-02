package net.minecraft;

import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.util.math.BlockPointer;

final class class_4917 implements DispenserBehavior {
    private final ItemDispenserBehavior field_11739 = new ItemDispenserBehavior();

    @Override
    public ItemStack dispense(BlockPointer var1, ItemStack var2) {
        return PotionItem.isThrowable(var2.getData()) ? new class_4918(this, var2).dispense(var1, var2) : this.field_11739.dispense(var1, var2);
    }
}

