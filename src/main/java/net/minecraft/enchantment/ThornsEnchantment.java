package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class ThornsEnchantment extends Enchantment {
    public ThornsEnchantment(int var1, int var2) {
        super(var1, var2, EnchantmentTarget.ARMOR_TORSO);
        this.setName("thorns");
    }

    @Override
    public int getMinimumPower(int var1) {
        return 10 + 20 * (var1 - 1);
    }

    @Override
    public int getMaximumPower(int var1) {
        return super.getMinimumPower(var1) + 50;
    }

    @Override
    public int getMaximumLevel() {
        return 3;
    }

    @Override
    public boolean isAcceptableItem(ItemStack var1) {
        return var1.getItem() instanceof ArmorItem ? true : super.isAcceptableItem(var1);
    }

    public static boolean shouldDamageAttacker(int var0, Random var1) {
        return var0 <= 0 ? false : var1.nextFloat() < 0.15F * var0;
    }

    public static int getDamageAmount(int var0, Random var1) {
        return var0 > 10 ? var0 - 10 : 1 + var1.nextInt(4);
    }

    public static void method_4661(Entity var0, MobEntity var1, Random var2) {
        int var3 = EnchantmentHelper.method_4657(var1);
        ItemStack var4 = EnchantmentHelper.method_4649(Enchantment.THORNS, var1);
        if (shouldDamageAttacker(var3, var2)) {
            var0.damage(DamageSource.thorns(var1), getDamageAmount(var3, var2));
            var0.playSound("damage.thorns", 0.5F, 1.0F);
            if (var4 != null) {
                var4.method_3406(3, var1);
            }
        } else if (var4 != null) {
            var4.method_3406(1, var1);
        }
    }
}

