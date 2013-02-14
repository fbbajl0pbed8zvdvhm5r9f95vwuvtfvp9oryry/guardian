package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtString;
import net.minecraft.text.Formatting;
import net.minecraft.world.World;

public class WrittenBookItem extends Item {
    public WrittenBookItem(int var1) {
        super(var1);
        this.setMaxStackSize(1);
    }

    public static boolean isValid(NbtCompound var0) {
        if (!BookAndQuillItem.isValid(var0)) {
            return false;
        }

        if (!var0.contains("title")) {
            return false;
        }

        String var1 = var0.getString("title");
        return var1 == null || var1.length() > 16 ? false : var0.contains("author");
    }

    @Override
    public String getName(ItemStack var1) {
        if (var1.hasNbt()) {
            NbtCompound var2 = var1.getNbt();
            NbtString var3 = (NbtString)var2.get("title");
            if (var3 != null) {
                return var3.toString();
            }
        }

        return super.getName(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List<String> var3, boolean var4) {
        if (var1.hasNbt()) {
            NbtCompound var5 = var1.getNbt();
            NbtString var6 = (NbtString)var5.get("author");
            if (var6 != null) {
                var3.add(Formatting.GRAY + String.format(I18n.translate("book.byAuthor", var6.value)));
            }
        }
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        var3.openEditBookScreen(var1);
        return var1;
    }

    @Override
    public boolean shouldSyncNbt() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }
}

