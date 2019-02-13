package net.minecraft.unmapped;

import net.minecraft.block.DispenserBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionResult;

public class C_25004370 extends C_43789904 {
    @Override
    protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
        this.f_18468345 = false;
        Item item = itemStack.getItem();
        if (item instanceof BlockItem) {
            Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
            BlockPos blockPos = iBlockSource.getPos().offset(direction);
            Direction direction2 = iBlockSource.getWorld().isAir(blockPos.down()) ? direction : Direction.UP;
            this.f_18468345 = ((BlockItem)item).place(new ShulkerBoxPlaceContext(iBlockSource.getWorld(), blockPos, direction, itemStack, direction2))
                == InteractionResult.SUCCESS;
            if (this.f_18468345) {
                itemStack.decrease(1);
            }
        }

        return itemStack;
    }
}

