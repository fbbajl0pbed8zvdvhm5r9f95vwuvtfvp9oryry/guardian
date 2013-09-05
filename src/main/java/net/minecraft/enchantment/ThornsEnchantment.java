package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class ThornsEnchantment extends Enchantment {
    public ThornsEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentCategory.ARMOR_TORSO);
        this.setKey("thorns");
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return 10 + 20 * (var1 - 1);
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return super.getMinXpRequirement(var1) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean canEnchant(ItemStack var1) {
        return var1.getItem() instanceof ArmorItem ? true : super.canEnchant(var1);
    }

    @Override
    public void applyProtectionWildcard(LivingEntity var1, Entity var2, int var3) {
        if (var2 instanceof LivingEntity) {
            Random var4 = var1.getRandom();
            ItemStack var5 = EnchantmentHelper.getEquipmentWithEnchantment(Enchantment.THORNS, (LivingEntity)var2);
            if (shouldDamageAttacker(var3, var4)) {
                var1.takeDamage(DamageSource.thorns(var2), getDamageAmount(var3, var4));
                var1.playSound("damage.thorns", 0.5F, 1.0F);
                if (var5 != null) {
                    var5.takeDamageAndBreak(3, (LivingEntity)var2);
                }
            } else if (var5 != null) {
                var5.takeDamageAndBreak(1, (LivingEntity)var2);
            }
        }
    }

    public static boolean shouldDamageAttacker(int var0, Random var1) {
        return var0 <= 0 ? false : var1.nextFloat() < 0.15F * var0;
    }

    public static int getDamageAmount(int var0, Random var1) {
        return var0 > 10 ? var0 - 10 : 1 + var1.nextInt(4);
    }
}

