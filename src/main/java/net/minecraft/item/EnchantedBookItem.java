package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class EnchantedBookItem extends Item {
    public EnchantedBookItem(int var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }

    @Override
    public boolean isEnchantable(ItemStack var1) {
        return false;
    }

    public NbtList getStoredEnchantments(ItemStack var1) {
        return var1.nbt != null && var1.nbt.contains("StoredEnchantments") ? (NbtList)var1.nbt.get("StoredEnchantments") : new NbtList();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Rarity getRarity(ItemStack var1) {
        return this.getStoredEnchantments(var1).size() > 0 ? Rarity.UNCOMMON : super.getRarity(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        super.addHoverText(var1, var2, var3, var4);
        NbtList var5 = this.getStoredEnchantments(var1);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.size(); var6++) {
                short var7 = ((NbtCompound)var5.get(var6)).getShort("id");
                short var8 = ((NbtCompound)var5.get(var6)).getShort("lvl");
                if (Enchantment.BY_ID[var7] != null) {
                    var3.add(Enchantment.BY_ID[var7].getName(var8));
                }
            }
        }
    }

    public void addEnchantment(ItemStack var1, EnchantmentEntry var2) {
        NbtList var3 = this.getStoredEnchantments(var1);
        boolean var4 = true;

        for (int var5 = 0; var5 < var3.size(); var5++) {
            NbtCompound var6 = (NbtCompound)var3.get(var5);
            if (var6.getShort("id") == var2.enchantment.id) {
                if (var6.getShort("lvl") < var2.level) {
                    var6.putShort("lvl", (short)var2.level);
                }

                var4 = false;
                break;
            }
        }

        if (var4) {
            NbtCompound var7 = new NbtCompound();
            var7.putShort("id", (short)var2.enchantment.id);
            var7.putShort("lvl", (short)var2.level);
            var3.addElement(var7);
        }

        if (!var1.hasNbt()) {
            var1.setNbt(new NbtCompound());
        }

        var1.getNbt().put("StoredEnchantments", var3);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack withEnchantment(EnchantmentEntry var1) {
        ItemStack var2 = new ItemStack(this);
        this.addEnchantment(var2, var1);
        return var2;
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(Enchantment var1, List var2) {
        for (int var3 = var1.getMinLevel(); var3 <= var1.getMaxLevel(); var3++) {
            var2.add(this.withEnchantment(new EnchantmentEntry(var1, var3)));
        }
    }
}

