package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class BookAndQuillItem extends Item {
    public BookAndQuillItem() {
        this.setMaxStackSize(1);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        playerEntity.openEditBookScreen(itemStack, interactionHand);
        playerEntity.incrementStat(Stats.itemUsed(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    public static boolean isValid(NbtCompound nbtCompound) {
        if (nbtCompound == null) {
            return false;
        }

        if (!nbtCompound.contains("pages", 9)) {
            return false;
        }

        NbtList nbtList = nbtCompound.getList("pages", 8);

        for (int i = 0; i < nbtList.size(); i++) {
            String string = nbtList.getString(i);
            if (string == null) {
                return false;
            }

            if (string.length() > 32767) {
                return false;
            }
        }

        return true;
    }
}

