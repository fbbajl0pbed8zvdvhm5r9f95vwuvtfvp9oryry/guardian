package net.minecraft.world.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemUtils {
    public static InteractionResultHolder<ItemStack> useDrink(Level level, Player player, InteractionHand interactionHand) {
        player.startUsingItem(interactionHand);
        return InteractionResultHolder.consume(player.getItemInHand(interactionHand));
    }

    public static ItemStack createFilledResult(ItemStack emptyStack, Player player, ItemStack filledStack, boolean preventDuplicates) {
        boolean bl = player.abilities.instabuild;
        if (preventDuplicates && bl) {
            if (!player.inventory.contains(filledStack)) {
                player.inventory.add(filledStack);
            }

            return emptyStack;
        } else {
            if (!bl) {
                emptyStack.shrink(1);
            }

            if (emptyStack.isEmpty()) {
                return filledStack;
            }

            if (!player.inventory.add(filledStack)) {
                player.drop(filledStack, false);
            }

            return emptyStack;
        }
    }

    public static ItemStack createFilledResult(ItemStack emptyStack, Player player, ItemStack filledStack) {
        return createFilledResult(emptyStack, player, filledStack, true);
    }
}

