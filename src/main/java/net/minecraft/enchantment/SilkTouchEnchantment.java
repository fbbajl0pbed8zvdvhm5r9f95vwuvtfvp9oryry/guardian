package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class SilkTouchEnchantment extends Enchantment {
    protected SilkTouchEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.DIGGER, equipmentSlots);
        this.setKey("untouching");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 15;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return super.getMinXpRequirement(i) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return super.isCompatible(enchantment) && enchantment != Enchantments.FORTUNE;
    }

    @Override
    public boolean canEnchant(ItemStack itemStack) {
        return itemStack.getItem() == Items.SHEARS ? true : super.canEnchant(itemStack);
    }
}

