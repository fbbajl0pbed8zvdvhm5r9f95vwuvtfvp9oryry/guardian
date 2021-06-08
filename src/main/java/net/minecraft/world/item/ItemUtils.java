package net.minecraft.world.item;

import java.util.stream.Stream;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class ItemUtils {
    public static InteractionResultHolder<ItemStack> startUsingInstantly(Level level, Player player, InteractionHand interactionHand) {
        player.startUsingItem(interactionHand);
        return InteractionResultHolder.consume(player.getItemInHand(interactionHand));
    }

    public static ItemStack createFilledResult(ItemStack empty, Player player, ItemStack filled, boolean preventDuplicates) {
        boolean bl = player.getAbilities().instabuild;
        if (preventDuplicates && bl) {
            if (!player.getInventory().contains(filled)) {
                player.getInventory().add(filled);
            }

            return empty;
        } else {
            if (!bl) {
                empty.shrink(1);
            }

            if (empty.isEmpty()) {
                return filled;
            }

            if (!player.getInventory().add(filled)) {
                player.drop(filled, false);
            }

            return empty;
        }
    }

    public static ItemStack createFilledResult(ItemStack empty, Player player, ItemStack filled) {
        return createFilledResult(empty, player, filled, true);
    }

    public static void onContainerDestroyed(ItemEntity itemEntity, Stream<ItemStack> stream) {
        Level level = itemEntity.level;
        if (!level.isClientSide) {
            stream.forEach(itemStack -> level.addFreshEntity(new ItemEntity(level, itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(), itemStack)));
        }
    }
}

