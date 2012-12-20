package net.minecraft.item.itemgroup;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.item.Item;

final class CombatItemGroup extends ItemGroup {
    CombatItemGroup(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconMeta() {
        return Item.IRON_AXE.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void showItems(List var1) {
        super.showItems(var1);
        this.showBooks(var1, EnchantmentTarget.DIGGER);
    }
}

