package net.minecraft.enchantment;

import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class ThornsEnchantment extends Enchantment {
    public ThornsEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ARMOR_TORSO, equipmentSlots);
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 10 + 20 * (i - 1);
    }

    @Override
    public int m_92551733(int i) {
        return super.getMinXpRequirement(i) + 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean canEnchant(ItemStack itemStack) {
        return itemStack.getItem() instanceof ArmorItem ? true : super.canEnchant(itemStack);
    }

    @Override
    public void applyProtectionWildcard(LivingEntity livingEntity, Entity entity, int i) {
        Random random = livingEntity.getRandom();
        Entry<EquipmentSlot, ItemStack> entry = EnchantmentHelper.getEquipmentWithEnchantment(Enchantments.THORNS, livingEntity);
        if (shouldDamageAttacker(i, random)) {
            if (entity != null) {
                entity.takeDamage(DamageSource.thorns(livingEntity), getDamageAmount(i, random));
            }

            if (entry != null) {
                entry.getValue().takeDamageAndBreak(3, livingEntity, livingEntityx -> livingEntityx.m_74654843(entry.getKey()));
            }
        } else if (entry != null) {
            entry.getValue().takeDamageAndBreak(1, livingEntity, livingEntityx -> livingEntityx.m_74654843(entry.getKey()));
        }
    }

    public static boolean shouldDamageAttacker(int i, Random random) {
        return i <= 0 ? false : random.nextFloat() < 0.15F * i;
    }

    public static int getDamageAmount(int i, Random random) {
        return i > 10 ? i - 10 : 1 + random.nextInt(4);
    }
}

