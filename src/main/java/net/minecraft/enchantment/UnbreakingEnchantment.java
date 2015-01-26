package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;

public class UnbreakingEnchantment extends Enchantment {
    protected UnbreakingEnchantment(int i, Identifier identifier, int j) {
        super(i, identifier, j, EnchantmentCategory.BREAKABLE);
        this.setKey("durability");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 5 + (i - 1) * 8;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return super.getMinXpRequirement(i) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean canEnchant(ItemStack itemStack) {
        return itemStack.isDamageable() ? true : super.canEnchant(itemStack);
    }

    public static boolean shouldReduceDamage(ItemStack itemStack, int i, Random random) {
        return itemStack.getItem() instanceof ArmorItem && random.nextFloat() < 0.6F ? false : random.nextInt(i + 1) > 0;
    }
}

