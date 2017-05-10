package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class MilkBucketItem extends Item {
    public MilkBucketItem() {
        this.setMaxStackSize(1);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        if (livingEntity instanceof ServerPlayerEntity) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)livingEntity;
            CriterionTriggers.CONSUME_ITEM.run(serverPlayerEntity, itemStack);
            serverPlayerEntity.incrementStat(Stats.itemUsed(this));
        }

        if (livingEntity instanceof PlayerEntity && !((PlayerEntity)livingEntity).abilities.creativeMode) {
            itemStack.decrease(1);
        }

        if (!world.isClient) {
            livingEntity.clearStatusEffects();
        }

        return itemStack.isEmpty() ? new ItemStack(Items.BUCKET) : itemStack;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, playerEntity.getItemInHand(interactionHand));
    }
}

