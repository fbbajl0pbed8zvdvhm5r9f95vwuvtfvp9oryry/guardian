package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

public interface InventoryMaker {
    SidedInventory makeInventory(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos);
}

