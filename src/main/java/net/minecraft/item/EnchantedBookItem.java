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
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }

    @Override
    public boolean isEnchantable(ItemStack itemStack) {
        return false;
    }

    @Override
    public Rarity getRarity(ItemStack itemStack) {
        return !this.getStoredEnchantments(itemStack).isEmpty() ? Rarity.UNCOMMON : super.getRarity(itemStack);
    }

    public NbtList getStoredEnchantments(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null && nbtCompound.contains("StoredEnchantments", 9) ? (NbtList)nbtCompound.get("StoredEnchantments") : new NbtList();
    }

    public void addEnchantment(ItemStack itemStack, EnchantmentEntry enchantmentEntry) {
        NbtList nbtList = this.getStoredEnchantments(itemStack);
        boolean bl = true;

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            if (Enchantment.byId(nbtCompound.getShort("id")) == enchantmentEntry.enchantment) {
                if (nbtCompound.getShort("lvl") < enchantmentEntry.level) {
                    nbtCompound.putShort("lvl", (short)enchantmentEntry.level);
                }

                bl = false;
                break;
            }
        }

        if (bl) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putShort("id", (short)Enchantment.getId(enchantmentEntry.enchantment));
            nbtCompound2.putShort("lvl", (short)enchantmentEntry.level);
            nbtList.addElement(nbtCompound2);
        }

        if (!itemStack.hasNbt()) {
            itemStack.setNbt(new NbtCompound());
        }

        itemStack.getNbt().put("StoredEnchantments", nbtList);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        super.addHoverText(itemStack, playerEntity, list, bl);
        NbtList nbtList = this.getStoredEnchantments(itemStack);
        if (nbtList != null) {
            for (int i = 0; i < nbtList.size(); i++) {
                int j = nbtList.getCompound(i).getShort("id");
                int k = nbtList.getCompound(i).getShort("lvl");
                if (Enchantment.byId(j) != null) {
                    list.add(Enchantment.byId(j).getName(k));
                }
            }
        }
    }

    public ItemStack withEnchantment(EnchantmentEntry enchantmentEntry) {
        ItemStack itemStack = new ItemStack(this);
        this.addEnchantment(itemStack, enchantmentEntry);
        return itemStack;
    }

    public LootEntry createLoot(Random random) {
        return this.createLoot(random, 1, 1, 1);
    }

    @Environment(EnvType.CLIENT)
    public void addToCreativeMenu(Enchantment enchantment, List<ItemStack> list) {
        for (int i = enchantment.getMinLevel(); i <= enchantment.getMaxLevel(); i++) {
            list.add(this.withEnchantment(new EnchantmentEntry(enchantment, i)));
        }
    }

    public LootEntry createLoot(Random random, int i, int j, int k) {
        ItemStack itemStack = new ItemStack(Items.BOOK);
        EnchantmentHelper.addRandomEnchantment(random, itemStack, 30, true);
        return new LootEntry(itemStack, i, j, k);
    }
}

