package net.minecraft.enchantment;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;

public class ThornsEnchantment extends Enchantment {
    public ThornsEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ARMOR_TORSO, equipmentSlots);
        this.setKey("thorns");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 10 + 20 * (i - 1);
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
        return itemStack.getItem() instanceof ArmorItem ? true : super.canEnchant(itemStack);
    }

    @Override
    public void applyProtectionWildcard(LivingEntity livingEntity, Entity entity, int i) {
        Random random = livingEntity.getRandom();
        ItemStack itemStack = EnchantmentHelper.getEquipmentWithEnchantment(Enchantments.THORNS, livingEntity);
        if (shouldDamageAttacker(i, random)) {
            if (entity != null) {
                entity.takeDamage(DamageSource.thorns(livingEntity), getDamageAmount(i, random));
                entity.playSound(SoundEvents.ENCHANT_THORNS_HIT, 0.5F, 1.0F);
            }

            if (itemStack != null) {
                itemStack.takeDamageAndBreak(3, livingEntity);
            }
        } else if (itemStack != null) {
            itemStack.takeDamageAndBreak(1, livingEntity);
        }
    }

    public static boolean shouldDamageAttacker(int i, Random random) {
        return i <= 0 ? false : random.nextFloat() < 0.15F * i;
    }

    public static int getDamageAmount(int i, Random random) {
        return i > 10 ? i - 10 : 1 + random.nextInt(4);
    }
}

