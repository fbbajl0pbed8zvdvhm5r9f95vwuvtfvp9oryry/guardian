package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class FlintAndSteelItem extends Item {
    public FlintAndSteelItem() {
        this.maxStackSize = 1;
        this.setMaxDamage(64);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        blockPos = blockPos.offset(direction);
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return InteractionResult.FAIL;
        }

        if (world.getBlockState(blockPos).getMaterial() == Material.AIR) {
            world.playSound(playerEntity, blockPos, SoundEvents.ITEM_FLINTANDSTEEL_USE, SoundCategory.BLOCKS, 1.0F, random.nextFloat() * 0.4F + 0.8F);
            world.setBlockState(blockPos, Blocks.FIRE.defaultState(), 11);
        }

        if (playerEntity instanceof ServerPlayerEntity) {
            CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
        }

        itemStack.takeDamageAndBreak(1, playerEntity);
        return InteractionResult.SUCCESS;
    }
}

