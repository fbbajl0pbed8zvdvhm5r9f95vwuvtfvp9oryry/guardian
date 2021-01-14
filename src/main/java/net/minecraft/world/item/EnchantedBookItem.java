package net.minecraft.world.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;

public class EnchantedBookItem extends Item {
    public EnchantedBookItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Returns true if this item has an enchantment glint. By default, this returns <code>stack.isItemEnchanted()</code>, but other items can override it (for instance, written books always return true).
     * 
     * Note that if you override this method, you generally want to also call the super version (on {@link Item}) to get the glint for enchanted items. Of course, that is unnecessary if the overwritten version always returns true.
     */
    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    /**
     * Checks isDamagable and if it cannot be stacked
     */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    public static ListTag getEnchantments(ItemStack enchantedBookStack) {
        CompoundTag compoundTag = enchantedBookStack.getTag();
        return compoundTag != null ? compoundTag.getList("StoredEnchantments", 10) : new ListTag();
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Environment(EnvType.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        ItemStack.appendEnchantmentNames(tooltip, getEnchantments(stack));
    }

    /**
     * Adds an stored enchantment to an enchanted book ItemStack
     */
    public static void addEnchantment(ItemStack stack, EnchantmentInstance instance) {
        ListTag listTag = getEnchantments(stack);
        boolean bl = true;
        ResourceLocation resourceLocation = Registry.ENCHANTMENT.getKey(instance.enchantment);

        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag = listTag.getCompound(i);
            ResourceLocation resourceLocation2 = ResourceLocation.tryParse(compoundTag.getString("id"));
            if (resourceLocation2 != null && resourceLocation2.equals(resourceLocation)) {
                if (compoundTag.getInt("lvl") < instance.level) {
                    compoundTag.putShort("lvl", (short)instance.level);
                }

                bl = false;
                break;
            }
        }

        if (bl) {
            CompoundTag compoundTag2 = new CompoundTag();
            compoundTag2.putString("id", String.valueOf(resourceLocation));
            compoundTag2.putShort("lvl", (short)instance.level);
            listTag.add(compoundTag2);
        }

        stack.getOrCreateTag().put("StoredEnchantments", listTag);
    }

    /**
     * Returns the ItemStack of an enchanted version of this item.
     */
    public static ItemStack createForEnchantment(EnchantmentInstance instance) {
        ItemStack itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        addEnchantment(itemStack, instance);
        return itemStack;
    }

    /**
     * returns a list of items with the same ID, but different meta (eg: dye returns 16 items)
     */
    @Override
    public void fillItemCategory(CreativeModeTab group, NonNullList<ItemStack> items) {
        if (group == CreativeModeTab.TAB_SEARCH) {
            for (Enchantment enchantment : Registry.ENCHANTMENT) {
                if (enchantment.category != null) {
                    for (int i = enchantment.getMinLevel(); i <= enchantment.getMaxLevel(); i++) {
                        items.add(createForEnchantment(new EnchantmentInstance(enchantment, i)));
                    }
                }
            }
        } else if (group.getEnchantmentCategories().length != 0) {
            for (Enchantment enchantment2 : Registry.ENCHANTMENT) {
                if (group.hasEnchantmentCategory(enchantment2.category)) {
                    items.add(createForEnchantment(new EnchantmentInstance(enchantment2, enchantment2.getMaxLevel())));
                }
            }
        }
    }
}

