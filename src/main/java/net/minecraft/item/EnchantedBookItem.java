package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Rarity;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.MathHelper;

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

    public NbtList getEnchantmentNbt(ItemStack var1) {
        return var1.nbt != null && var1.nbt.contains("StoredEnchantments") ? (NbtList)var1.nbt.get("StoredEnchantments") : new NbtList();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Rarity getRarity(ItemStack var1) {
        return this.getEnchantmentNbt(var1).size() > 0 ? Rarity.UNCOMMON : super.getRarity(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        super.appendTooltip(var1, var2, var3, var4);
        NbtList var5 = this.getEnchantmentNbt(var1);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.size(); var6++) {
                short var7 = ((NbtCompound)var5.getItem(var6)).getShort("id");
                short var8 = ((NbtCompound)var5.getItem(var6)).getShort("lvl");
                if (Enchantment.ALL_ENCHANTMENTS[var7] != null) {
                    var3.add(Enchantment.ALL_ENCHANTMENTS[var7].getTranslatedName(var8));
                }
            }
        }
    }

    public void addEnchantment(ItemStack var1, EnchantmentLevelEntry var2) {
        NbtList var3 = this.getEnchantmentNbt(var1);
        boolean var4 = true;

        for (int var5 = 0; var5 < var3.size(); var5++) {
            NbtCompound var6 = (NbtCompound)var3.getItem(var5);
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
            var3.addItem(var7);
        }

        if (!var1.hasNbt()) {
            var1.setNbt(new NbtCompound());
        }

        var1.getNbt().put("StoredEnchantments", var3);
    }

    public ItemStack getAsItemStack(EnchantmentLevelEntry var1) {
        ItemStack var2 = new ItemStack(this);
        this.addEnchantment(var2, var1);
        return var2;
    }

    @Environment(EnvType.CLIENT)
    public void getEnchantments(Enchantment var1, List var2) {
        for (int var3 = var1.getMinimumLevel(); var3 <= var1.getMaximumLevel(); var3++) {
            var2.add(this.getAsItemStack(new EnchantmentLevelEntry(var1, var3)));
        }
    }

    public ItemStack method_4605(Random var1) {
        Enchantment var2 = Enchantment.field_5457[var1.nextInt(Enchantment.field_5457.length)];
        ItemStack var3 = new ItemStack(this.id, 1, 0);
        int var4 = MathHelper.nextInt(var1, var2.getMinimumLevel(), var2.getMaximumLevel());
        this.addEnchantment(var3, new EnchantmentLevelEntry(var2, var4));
        return var3;
    }

    public WeightedRandomChestContent getLootTable(Random var1) {
        return this.method_4606(var1, 1, 1, 1);
    }

    public WeightedRandomChestContent method_4606(Random var1, int var2, int var3, int var4) {
        Enchantment var5 = Enchantment.field_5457[var1.nextInt(Enchantment.field_5457.length)];
        ItemStack var6 = new ItemStack(this.id, 1, 0);
        int var7 = MathHelper.nextInt(var1, var5.getMinimumLevel(), var5.getMaximumLevel());
        this.addEnchantment(var6, new EnchantmentLevelEntry(var5, var7));
        return new WeightedRandomChestContent(var6, var2, var3, var4);
    }
}

