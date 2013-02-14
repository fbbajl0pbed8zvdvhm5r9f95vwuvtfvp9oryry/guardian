package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentCategory;

final class CreativeModeTab__98228739 extends CreativeModeTab {
    CreativeModeTab__98228739(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconItem() {
        return Item.GOLDEN_SWORD.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addItems(List<ItemStack> var1) {
        super.addItems(var1);
        this.addEnchantedBooks(
            var1,
            EnchantmentCategory.ARMOR,
            EnchantmentCategory.ARMOR_FEET,
            EnchantmentCategory.ARMOR_HEAD,
            EnchantmentCategory.ARMOR_LEGS,
            EnchantmentCategory.ARMOR_TORSO,
            EnchantmentCategory.BOW,
            EnchantmentCategory.WEAPON
        );
    }
}

