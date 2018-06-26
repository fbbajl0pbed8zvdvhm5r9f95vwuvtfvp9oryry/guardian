package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockSource;

public interface DispenseBehavior {
    DispenseBehavior NONE = (iBlockSource, itemStack) -> itemStack;

    ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack);
}

