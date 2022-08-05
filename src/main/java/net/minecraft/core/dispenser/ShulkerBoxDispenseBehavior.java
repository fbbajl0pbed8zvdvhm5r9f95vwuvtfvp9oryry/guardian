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

    /**
     * Dispense the specified stack, play the dispense sound, and spawn particles.
     */
    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        this.setSuccess(false);
        Item item = stack.getItem();
        if (item instanceof BlockItem) {
            Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
            BlockPos blockPos = source.getPos().relative(direction);
            Direction direction2 = source.getLevel().isEmptyBlock(blockPos.below()) ? direction : Direction.UP;

            try {
                this.setSuccess(
                    ((BlockItem)item).place(new DirectionalPlaceContext(source.getLevel(), blockPos, direction, stack, direction2)).consumesAction()
                );
            } catch (Exception exception) {
                LOGGER.error("Error trying to place shulker box at {}", blockPos, exception);
            }
        }

        return stack;
    }
}

