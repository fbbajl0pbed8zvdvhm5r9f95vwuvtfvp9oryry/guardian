package net.minecraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class WritableBookItem extends Item {
    public WritableBookItem() {
        this.setMaxCount(1);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        var3.openBookEditScreen(var1);
        var3.incrementStat(Stats.USED[Item.getRawId(this)]);
        return var1;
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

            if (var3.length() > 32767) {
                return false;
            }
        }

        return true;
    }
}

