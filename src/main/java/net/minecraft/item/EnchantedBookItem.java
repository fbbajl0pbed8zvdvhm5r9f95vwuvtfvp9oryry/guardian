package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public class EnchantedBookItem extends Item {
    public EnchantedBookItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }

    @Override
    public boolean isEnchantable(ItemStack itemStack) {
        return false;
    }

    public static NbtList getStoredEnchantments(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        return nbtCompound != null ? nbtCompound.getList("StoredEnchantments", 10) : new NbtList();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        super.addHoverText(itemStack, world, list, tooltipFlag);
        NbtList nbtList = getStoredEnchantments(itemStack);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            Enchantment enchantment = Enchantment.REGISTRY.get(Identifier.parse(nbtCompound.getString("id")));
            if (enchantment != null) {
                list.add(enchantment.getName(nbtCompound.getInt("lvl")).setFormatting(Formatting.GRAY));
            }
        }
    }

    public static void addEnchantment(ItemStack itemStack, EnchantmentEntry enchantmentEntry) {
        NbtList nbtList = getStoredEnchantments(itemStack);
        boolean bl = true;
        Identifier identifier = Enchantment.REGISTRY.getKey(enchantmentEntry.enchantment);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            Identifier identifier2 = Identifier.parse(nbtCompound.getString("id"));
            if (identifier2 != null && identifier2.equals(identifier)) {
                if (nbtCompound.getInt("lvl") < enchantmentEntry.level) {
                    nbtCompound.putShort("lvl", (short)enchantmentEntry.level);
                }

                bl = false;
                break;
            }
        }

        if (bl) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putString("id", String.valueOf(identifier));
            nbtCompound2.putShort("lvl", (short)enchantmentEntry.level);
            nbtList.add(nbtCompound2);
        }

        itemStack.getOrCreateNbt().put("StoredEnchantments", nbtList);
    }

    public static ItemStack withEnchantment(EnchantmentEntry enchantmentEntry) {
        ItemStack itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        addEnchantment(itemStack, enchantmentEntry);
        return itemStack;
    }

    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (creativeModeTab == CreativeModeTab.SEARCH) {
            for (Enchantment enchantment : Enchantment.REGISTRY) {
                if (enchantment.category != null) {
                    for (int i = enchantment.getMinLevel(); i <= enchantment.getMaxLevel(); i++) {
                        defaultedList.add(withEnchantment(new EnchantmentEntry(enchantment, i)));
                    }
                }
            }
        } else if (creativeModeTab.getEnchantmentCategories().length != 0) {
            for (Enchantment enchantment2 : Enchantment.REGISTRY) {
                if (creativeModeTab.hasEchantmentCategory(enchantment2.category)) {
                    defaultedList.add(withEnchantment(new EnchantmentEntry(enchantment2, enchantment2.getMaxLevel())));
                }
            }
        }
    }
}

