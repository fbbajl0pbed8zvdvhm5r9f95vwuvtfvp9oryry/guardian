package net.minecraft.item;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class BookAndQuillItem extends Item {
    public BookAndQuillItem() {
        this.setMaxStackSize(1);
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        var3.openEditBookScreen(var1);
        var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        return var1;
    }

    @Override
    public boolean shouldSyncNbt() {
        return true;
    }

    public static boolean isValid(NbtCompound var0) {
        if (var0 == null) {
            return false;
        }

        if (!var0.contains("pages", 9)) {
            return false;
        }

        NbtList var1 = var0.getList("pages", 8);

        for (int var2 = 0; var2 < var1.size(); var2++) {
            String var3 = var1.getString(var2);
            if (var3 == null) {
                return false;
            }

            if (var3.length() > 256) {
                return false;
            }
        }

        return true;
    }
}

