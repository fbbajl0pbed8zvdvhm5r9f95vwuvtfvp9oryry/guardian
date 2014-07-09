package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

final class Bootstrap__64848471 extends DispenseItemBehavior {
    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        if (var3.isAir(var4)) {
            if (!var3.isClient) {
                BlockState var5 = Blocks.COMMAND_BLOCK.defaultState().set(CommandBlock.TRIGGERED, false);
                var3.setBlockState(var4, var5, 3);
                BlockItem.setBlockNbt(var3, var4, var2);
                var3.updateNeighbors(var1.getPos(), var1.getBlock());
            }

            var2.size--;
        }

        return var2;
    }

    @Override
    protected void playSound(IBlockSource var1) {
    }

    @Override
    protected void doWorldEvent(IBlockSource var1, Direction var2) {
    }
}

