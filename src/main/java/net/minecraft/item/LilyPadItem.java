package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class LilyPadItem extends PlantBlockItem {
    public LilyPadItem(Block block) {
        super(block, false);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        HitResult hitResult = this.getUseTarget(world, playerEntity, true);
        if (hitResult == null) {
            return new InteractionResultHolder<>(InteractionResult.CANT_USE, itemStack);
        }

        if (hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (!world.canModify(playerEntity, blockPos)) {
                return new InteractionResultHolder<>(InteractionResult.CANT_USE, itemStack);
            }

            if (!playerEntity.canUseItemOn(blockPos.offset(hitResult.face), hitResult.face, itemStack)) {
                return new InteractionResultHolder<>(InteractionResult.CANT_USE, itemStack);
            }

            BlockPos blockPos2 = blockPos.up();
            BlockState blockState = world.getBlockState(blockPos);
            if (blockState.getBlock().getMaterial() == Material.WATER && blockState.get(LiquidBlock.LEVEL) == 0 && world.isAir(blockPos2)) {
                world.setBlockState(blockPos2, Blocks.LILY_PAD.defaultState());
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.size--;
                }

                playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        return new InteractionResultHolder<>(InteractionResult.CANT_USE, itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return Blocks.LILY_PAD.getColor(Blocks.LILY_PAD.getStateFromMetadata(itemStack.getMetadata()));
    }
}

