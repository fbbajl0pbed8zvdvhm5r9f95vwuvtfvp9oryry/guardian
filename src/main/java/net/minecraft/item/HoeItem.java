package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class HoeItem extends Item {
    protected Item.Tier tier;

    public HoeItem(Item.Tier tier) {
        this.tier = tier;
        this.maxStackSize = 1;
        this.setMaxDamage(tier.getDurability());
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (direction != Direction.DOWN && world.getBlockState(blockPos.up()).getBlock().getMaterial() == Material.AIR) {
            if (block == Blocks.GRASS || block == Blocks.GRASS_PATH) {
                return this.tillBlock(itemStack, playerEntity, world, blockPos, Blocks.FARMLAND.defaultState());
            }

            if (block == Blocks.DIRT) {
                switch ((DirtBlock.Variant)blockState.get(DirtBlock.VARIANT)) {
                    case DIRT:
                        return this.tillBlock(itemStack, playerEntity, world, blockPos, Blocks.FARMLAND.defaultState());
                    case COARSE_DIRT:
                        return this.tillBlock(
                            itemStack, playerEntity, world, blockPos, Blocks.DIRT.defaultState().set(DirtBlock.VARIANT, DirtBlock.Variant.DIRT)
                        );
                }
            }
        }

        return InteractionResult.CANT_USE;
    }

    protected InteractionResult tillBlock(ItemStack itemStack, PlayerEntity playerEntity, World world, BlockPos blockPos, BlockState blockState) {
        world.playSound(
            blockPos.getX() + 0.5F,
            blockPos.getY() + 0.5F,
            blockPos.getZ() + 0.5F,
            blockState.getBlock().sounds.getStepping(),
            (blockState.getBlock().sounds.getVolume() + 1.0F) / 2.0F,
            blockState.getBlock().sounds.getPitch() * 0.8F
        );
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        world.setBlockState(blockPos, blockState);
        itemStack.takeDamageAndBreak(1, playerEntity);
        return InteractionResult.SUCCESS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public String getTierName() {
        return this.tier.toString();
    }
}

