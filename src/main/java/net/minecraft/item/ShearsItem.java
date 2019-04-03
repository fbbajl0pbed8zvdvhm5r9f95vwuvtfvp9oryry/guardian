package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ShearsItem extends Item {
    public ShearsItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (!world.isClient) {
            itemStack.takeDamageAndBreak(1, livingEntity, livingEntityx -> livingEntityx.m_74654843(EquipmentSlot.MAIN_HAND));
        }

        Block block = blockState.getBlock();
        return !blockState.is(BlockTags.LEAVES)
                && block != Blocks.WEB
                && block != Blocks.GRASS
                && block != Blocks.FERN
                && block != Blocks.DEADBUSH
                && block != Blocks.VINE
                && block != Blocks.TRIPWIRE
                && !block.is(BlockTags.WOOL)
            ? super.mineBlock(itemStack, world, blockState, blockPos, livingEntity)
            : true;
    }

    @Override
    public boolean canMineBlock(BlockState blockState) {
        Block block = blockState.getBlock();
        return block == Blocks.WEB || block == Blocks.REDSTONE_WIRE || block == Blocks.TRIPWIRE;
    }

    @Override
    public float getMiningSpeed(ItemStack itemStack, BlockState blockState) {
        Block block = blockState.getBlock();
        if (block == Blocks.WEB || blockState.is(BlockTags.LEAVES)) {
            return 15.0F;
        } else {
            return block.is(BlockTags.WOOL) ? 5.0F : super.getMiningSpeed(itemStack, blockState);
        }
    }
}

