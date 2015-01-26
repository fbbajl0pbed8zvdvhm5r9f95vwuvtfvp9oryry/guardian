package net.minecraft.block.dispenser;

import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockSource;

public interface DispenseBehavior {
    DispenseBehavior NONE = new DispenseBehavior() {
        @Override
        public ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
            return itemStack;
        }
    };

    ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack);
}

