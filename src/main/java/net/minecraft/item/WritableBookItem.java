package net.minecraft.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.world.World;

public class WritableBookItem extends Item {
    public WritableBookItem(int var1) {
        super(var1);
        this.setMaxCount(1);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        var3.openBookEditScreen(var1);
        return var1;
    }

    @Override
    public boolean shouldSyncNbtToClient() {
        return true;
    }

    public static boolean method_3466(NbtCompound var0) {
        if (var0 == null) {
            return false;
        }

        if (!var0.contains("pages")) {
            return false;
        }

        NbtList var1 = (NbtList)var0.get("pages");

        for (int var2 = 0; var2 < var1.size(); var2++) {
            NbtString var3 = (NbtString)var1.getItem(var2);
            if (var3.value == null) {
                return false;
            }

            if (var3.value.length() > 256) {
                return false;
            }
        }

        return true;
    }
}

