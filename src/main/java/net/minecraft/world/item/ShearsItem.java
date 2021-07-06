package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ShearsItem extends Item {
    public ShearsItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Called when a Block is destroyed using this Item. Return true to trigger the "Use Item" statistic.
     */
    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity entityLiving) {
        if (!level.isClientSide && !state.is(BlockTags.FIRE)) {
            stack.hurtAndBreak(1, entityLiving, contextEntity -> contextEntity.broadcastBreakEvent(EquipmentSlot.MAINHAND));
        }

        return !state.is(BlockTags.LEAVES)
                && !state.is(Blocks.COBWEB)
                && !state.is(Blocks.GRASS)
                && !state.is(Blocks.FERN)
                && !state.is(Blocks.DEAD_BUSH)
                && !state.is(Blocks.HANGING_ROOTS)
                && !state.is(Blocks.VINE)
                && !state.is(Blocks.TRIPWIRE)
                && !state.is(BlockTags.WOOL)
            ? super.mineBlock(stack, level, state, pos, entityLiving)
            : true;
    }

    /**
     * Check whether this Item can harvest the given Block
     */
    @Override
    public boolean isCorrectToolForDrops(BlockState block) {
        return block.is(Blocks.COBWEB) || block.is(Blocks.REDSTONE_WIRE) || block.is(Blocks.TRIPWIRE);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB) || state.is(BlockTags.LEAVES)) {
            return 15.0F;
        } else if (state.is(BlockTags.WOOL)) {
            return 5.0F;
        } else {
            return !state.is(Blocks.VINE) && !state.is(Blocks.GLOW_LICHEN) ? super.getDestroySpeed(stack, state) : 2.0F;
        }
    }
}

