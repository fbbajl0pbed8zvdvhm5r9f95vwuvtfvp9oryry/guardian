package net.minecraft.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class GlassBottleItem extends Item {
    public GlassBottleItem() {
        this.setCreativeModeTab(CreativeModeTab.BREWING);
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

            if (world.getBlockState(blockPos).getBlock().getMaterial() == Material.WATER) {
                itemStack.size--;
                playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
                if (itemStack.size <= 0) {
                    return new InteractionResultHolder<>(InteractionResult.SUCCESS, new ItemStack(Items.POTION));
                }

                if (!playerEntity.inventory.addItem(new ItemStack(Items.POTION))) {
                    playerEntity.dropItem(new ItemStack(Items.POTION), false);
                }

                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            }
        }

        return new InteractionResultHolder<>(InteractionResult.CANT_USE, itemStack);
    }
}

