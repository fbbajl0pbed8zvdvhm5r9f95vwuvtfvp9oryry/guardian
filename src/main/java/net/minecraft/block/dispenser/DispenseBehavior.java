package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockSource;

public interface DispenseBehavior {
    DispenseBehavior NONE = new DispenseBehavior__9418305();

    ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack);
}

