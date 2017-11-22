package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.LivingEntity;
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
                && block != Blocks.WHITE_WOOL
                && block != Blocks.ORANGE_WOOL
                && block != Blocks.MAGENTA_WOOL
                && block != Blocks.LIGHT_BLUE_WOOL
                && block != Blocks.YELLOW_WOOL
                && block != Blocks.LIME_WOOL
                && block != Blocks.PINK_WOOL
                && block != Blocks.GRAY_WOOL
                && block != Blocks.LIGHT_GRAY_WOOL
                && block != Blocks.CYAN_WOOL
                && block != Blocks.PURPLE_WOOL
                && block != Blocks.BLUE_WOOL
                && block != Blocks.BROWN_WOOL
                && block != Blocks.GREEN_WOOL
                && block != Blocks.RED_WOOL
                && block != Blocks.BLACK_WOOL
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
            return block != Blocks.WHITE_WOOL
                    && block != Blocks.ORANGE_WOOL
                    && block != Blocks.MAGENTA_WOOL
                    && block != Blocks.LIGHT_BLUE_WOOL
                    && block != Blocks.YELLOW_WOOL
                    && block != Blocks.LIME_WOOL
                    && block != Blocks.PINK_WOOL
                    && block != Blocks.GRAY_WOOL
                    && block != Blocks.LIGHT_GRAY_WOOL
                    && block != Blocks.CYAN_WOOL
                    && block != Blocks.PURPLE_WOOL
                    && block != Blocks.BLUE_WOOL
                    && block != Blocks.BROWN_WOOL
                    && block != Blocks.GREEN_WOOL
                    && block != Blocks.RED_WOOL
                    && block != Blocks.BLACK_WOOL
                ? super.getMiningSpeed(itemStack, blockState)
                : 5.0F;
        }
    }
}

