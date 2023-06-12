package net.minecraft.world.item;

import java.util.stream.Stream;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemUtils {
    public static InteractionResultHolder<ItemStack> startUsingInstantly(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    public static ItemStack createFilledResult(ItemStack emptyStack, Player player, ItemStack filledStack, boolean preventDuplicates) {
        boolean bl = player.getAbilities().instabuild;
        if (preventDuplicates && bl) {
            if (!player.getInventory().contains(filledStack)) {
                player.getInventory().add(filledStack);
            }

            return emptyStack;
        } else {
            if (!bl) {
                emptyStack.shrink(1);
            }

            if (emptyStack.isEmpty()) {
                return filledStack;
            }

            if (!player.getInventory().add(filledStack)) {
                player.drop(filledStack, false);
            }

            return emptyStack;
        }
    }

    public static ItemStack createFilledResult(ItemStack emptyStack, Player player, ItemStack filledStack) {
        return createFilledResult(emptyStack, player, filledStack, true);
    }

    public static void onContainerDestroyed(ItemEntity itemEntity, Stream<ItemStack> containerContents) {
        Level level = itemEntity.level();
        if (!level.isClientSide) {
            containerContents.forEach(
                itemStack -> level.addFreshEntity(new ItemEntity(level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), itemStack))
            );
        }
    }
}

