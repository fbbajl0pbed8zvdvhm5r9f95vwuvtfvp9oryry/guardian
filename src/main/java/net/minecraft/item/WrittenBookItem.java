package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public class WrittenBookItem extends Item {
    public WrittenBookItem() {
        this.setMaxCount(1);
    }

    public static boolean isValid(NbtCompound var0) {
        if (!WritableBookItem.isValid(var0)) {
            return false;
        }

        if (!var0.contains("title", 8)) {
            return false;
        }

        String var1 = var0.getString("title");
        return var1 == null || var1.length() > 16 ? false : var0.contains("author", 8);
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        if (var1.hasNbt()) {
            NbtCompound var2 = var1.getNbt();
            String var3 = var2.getString("title");
            if (!ChatUtil.isEmpty(var3)) {
                return var3;
            }
        }

        return super.getDisplayName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt();
            String var6 = var5.getString("author");
            if (!ChatUtil.isEmpty(var6)) {
                var3.add(Formatting.GRAY + CommonI18n.translate("book.byAuthor", var6));
            }
        }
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

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }
}

