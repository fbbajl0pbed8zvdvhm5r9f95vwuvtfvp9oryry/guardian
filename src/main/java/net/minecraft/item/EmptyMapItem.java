package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class EmptyMapItem extends NetworkSyncedItem {
    public EmptyMapItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = FilledMapItem.of(world, MathHelper.floor(playerEntity.x), MathHelper.floor(playerEntity.z), (byte)0, true, false);
        ItemStack itemStack2 = playerEntity.getItemInHand(interactionHand);
        if (!playerEntity.abilities.creativeMode) {
            itemStack2.decrease(1);
        }

        if (itemStack2.isEmpty()) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        }

        if (!playerEntity.inventory.addItem(itemStack.copy())) {
            playerEntity.dropItem(itemStack, false);
        }

        playerEntity.incrementStat(Stats.USED.get(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack2);
    }
}

