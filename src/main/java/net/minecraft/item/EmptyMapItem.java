package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class EmptyMapItem extends NetworkSyncedItem {
    protected EmptyMapItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = FilledMapItem.of(world, playerEntity.x, playerEntity.z, (byte)0, true, false);
        ItemStack itemStack2 = playerEntity.getItemInHand(interactionHand);
        itemStack2.decrease(1);
        if (itemStack2.isEmpty()) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        }

        if (!playerEntity.inventory.addItem(itemStack.copy())) {
            playerEntity.dropItem(itemStack, false);
        }

        playerEntity.incrementStat(Stats.itemUsed(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
    }
}

