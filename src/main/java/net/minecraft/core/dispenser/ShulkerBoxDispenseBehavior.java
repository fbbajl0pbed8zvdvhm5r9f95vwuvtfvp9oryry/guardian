package net.minecraft.core.dispenser;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;
import org.slf4j.Logger;

public class ShulkerBoxDispenseBehavior extends OptionalDispenseItemBehavior {
    private static final Logger LOGGER = LogUtils.getLogger();

    protected ItemStack execute(BlockSource blockSource, ItemStack itemStack) {
        this.setSuccess(false);
        Item item = itemStack.getItem();
        if (item instanceof BlockItem) {
            Direction direction = (Direction)blockSource.getBlockState().getValue(DispenserBlock.FACING);
            BlockPos blockPos = blockSource.getPos().relative(direction);
            Direction direction2 = blockSource.getLevel().isEmptyBlock(blockPos.below()) ? direction : Direction.UP;

            try {
                this.setSuccess(((BlockItem)item).place(new DirectionalPlaceContext(blockSource.getLevel(), blockPos, direction, itemStack, direction2)).consumesAction());
            } catch (Exception var8) {
                LOGGER.error((String)"Error trying to place shulker box at {}", (Object)blockPos, (Object)var8);
            }
        }

        return itemStack;
    }
}

