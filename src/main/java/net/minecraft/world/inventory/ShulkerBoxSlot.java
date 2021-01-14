package net.minecraft.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ShulkerBoxBlock;

public class ShulkerBoxSlot extends Slot {
    public ShulkerBoxSlot(Container container, int i, int j, int k) {
        super(container, i, j, k);
    }

    /**
     * Check if the stack is allowed to be placed in this slot, used for armor slots as well as furnace fuel.
     */
    @Override
    public boolean mayPlace(ItemStack stack) {
        return !(Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock);
    }
}

