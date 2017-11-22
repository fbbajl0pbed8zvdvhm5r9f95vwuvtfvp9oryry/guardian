package net.minecraft.block;

import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockSource;
import net.minecraft.world.World;

public class DropperBlock extends DispenserBlock {
    private final DispenseBehavior dispenseBehavior = new DispenseItemBehavior();

    @Override
    protected DispenseBehavior getDispenseBehavior(ItemStack itemStack) {
        return this.dispenseBehavior;
    }

    @Override
    public BlockEntity createBlockEntity(World world) {
        return new DropperBlockEntity();
    }

    @Override
    protected void dispense(World world, BlockPos blockPos) {
        BlockSource blockSource = new BlockSource(world, blockPos);
        DispenserBlockEntity dispenserBlockEntity = blockSource.getBlockEntity();
        if (dispenserBlockEntity != null) {
            int i = dispenserBlockEntity.pickNonEmptySlot();
            if (i < 0) {
                world.doEvent(1001, blockPos, 0);
            } else {
                ItemStack itemStack = dispenserBlockEntity.getItem(i);
                if (!itemStack.isEmpty()) {
                    Direction direction = world.getBlockState(blockPos).get(FACING);
                    Inventory inventory = HopperBlockEntity.getInventory(world, blockPos.offset(direction));
                    ItemStack itemStack2;
                    if (inventory == null) {
                        itemStack2 = this.dispenseBehavior.dispense(blockSource, itemStack);
                    } else {
                        itemStack2 = HopperBlockEntity.pushItem(dispenserBlockEntity, inventory, itemStack.copy().split(1), direction.getOpposite());
                        if (itemStack2.isEmpty()) {
                            itemStack2 = itemStack.copy();
                            itemStack2.decrease(1);
                        } else {
                            itemStack2 = itemStack.copy();
                        }
                    }

                    dispenserBlockEntity.setItem(i, itemStack2);
                }
            }
        }
    }
}

