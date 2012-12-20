package net.minecraft.item.itemgroup;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.EnchantmentTarget;
import net.minecraft.item.Item;

final class BuildingBlocksItemGroup extends ItemGroup {
    BuildingBlocksItemGroup(int var1, String var2) {
        super(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getIconMeta() {
        return Item.GOLD_SWORD.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void showItems(List var1) {
        super.showItems(var1);
        this.showBooks(
            var1,
            EnchantmentTarget.ARMOR,
            EnchantmentTarget.ARMOR_FEET,
            EnchantmentTarget.ARMOR_HEAD,
            EnchantmentTarget.ARMOR_LEGS,
            EnchantmentTarget.ARMOR_TORSO,
            EnchantmentTarget.BOW,
            EnchantmentTarget.WEAPON
        );
    }
}

