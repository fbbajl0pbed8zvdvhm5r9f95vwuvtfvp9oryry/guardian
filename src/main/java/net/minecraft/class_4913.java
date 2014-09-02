package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

final class class_4913 extends ItemDispenserBehavior {
    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        World var3 = var1.getWorld();
        BlockPos var4 = var1.getBlockPos().offset(DispenserBlock.getDirection(var1.getBlockStateData()));
        if (var3.isAir(var4)) {
            if (!var3.isClient) {
                BlockState var5 = Blocks.COMMAND_BLOCK.getDefaultState().with(CommandBlock.TRIGGERED, false);
                var3.setBlockState(var4, var5, 3);
                BlockItem.method_11270(var3, var4, var2);
                var3.updateNeighborsAlways(var1.getBlockPos(), var1.method_21796());
            }

            var2.count--;
        }

        return var2;
    }

    @Override
    protected void playSound(BlockPointer var1) {
    }

    @Override
    protected void spawnParticles(BlockPointer var1, Direction var2) {
    }
}

