package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.gen.structure.LootEntry;

public class EnchantedBookItem extends Item {
    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack var1) {
        return true;
    }

    @Override
    public boolean isEnchantable(ItemStack var1) {
        return false;
    }

    @Override
    public Rarity getRarity(ItemStack var1) {
        return this.getStoredEnchantments(var1).size() > 0 ? Rarity.UNCOMMON : super.getRarity(var1);
    }

    public NbtList getStoredEnchantments(ItemStack var1) {
        NbtCompound var2 = var1.getNbt();
        return var2 != null && var2.contains("StoredEnchantments", 9) ? (NbtList)var2.get("StoredEnchantments") : new NbtList();
    }

    public void addEnchantment(ItemStack var1, EnchantmentEntry var2) {
        NbtList var3 = this.getStoredEnchantments(var1);
        boolean var4 = true;

        for (int var5 = 0; var5 < var3.size(); var5++) {
            NbtCompound var6 = var3.getCompound(var5);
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
    @Override
    public void addHoverText(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        super.addHoverText(var1, var2, var3, var4);
        NbtList var5 = this.getStoredEnchantments(var1);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.size(); var6++) {
                short var7 = var5.getCompound(var6).getShort("id");
                short var8 = var5.getCompound(var6).getShort("lvl");
                if (Enchantment.byId(var7) != null) {
                    var3.add(Enchantment.byId(var7).getName(var8));
                }
            }
        }
    }

    public ItemStack withEnchantment(EnchantmentEntry var1) {
        ItemStack var2 = new ItemStack(this);
        this.addEnchantment(var2, var1);
        return var2;
    }

    public LootEntry createLoot(Random var1) {
        return this.createLoot(var1, 1, 1, 1);
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(Enchantment var1, List var2) {
        for (int var3 = var1.getMinLevel(); var3 <= var1.getMaxLevel(); var3++) {
            var2.add(this.withEnchantment(new EnchantmentEntry(var1, var3)));
        }
    }

    public LootEntry createLoot(Random var1, int var2, int var3, int var4) {
        ItemStack var5 = new ItemStack(Items.BOOK, 1, 0);
        EnchantmentHelper.addRandomEnchantment(var1, var5, 30);
        return new LootEntry(var5, var2, var3, var4);
    }
}

