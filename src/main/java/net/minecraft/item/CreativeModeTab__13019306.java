package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentCategory;

final class CreativeModeTab__13019306 extends CreativeModeTab {
    CreativeModeTab__13019306(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconItem() {
        return Item.IRON_AXE.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addItems(List<ItemStack> var1) {
        super.addItems(var1);
        this.addEnchantedBooks(var1, EnchantmentCategory.DIGGER);
    }
}

