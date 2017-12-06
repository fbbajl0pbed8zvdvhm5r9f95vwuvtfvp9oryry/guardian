package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ShearsItem extends Item {
    public ShearsItem() {
        this.setMaxStackSize(1);
        this.setMaxDamage(238);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean mineBlock(ItemStack itemStack, World world, BlockState blockState, BlockPos blockPos, LivingEntity livingEntity) {
        if (!world.isClient) {
            itemStack.takeDamageAndBreak(1, livingEntity);
        }

        Block block = blockState.getBlock();
        return blockState.getMaterial() != Material.LEAVES
                && block != Blocks.WEB
                && block != Blocks.GRASS
                && block != Blocks.FERN
                && block != Blocks.DEADBUSH
                && block != Blocks.VINE
                && block != Blocks.TRIPWIRE
                && !BlockTags.WOOL.contains(block)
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
        if (block == Blocks.WEB || blockState.getMaterial() == Material.LEAVES) {
            return 15.0F;
        } else {
            return BlockTags.WOOL.contains(block) ? 5.0F : super.getMiningSpeed(itemStack, blockState);
        }
    }
}

