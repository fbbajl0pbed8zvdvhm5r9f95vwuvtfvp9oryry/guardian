package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockSource;

public interface DispenseBehavior {
    DispenseBehavior NONE = new DispenseBehavior__14973091();

    ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack);
}

