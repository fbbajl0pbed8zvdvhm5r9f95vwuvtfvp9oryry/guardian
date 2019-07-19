package net.minecraft.world.item.enchantment;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public class ProtectionEnchantment extends Enchantment {
    public final ProtectionEnchantment.Type type;

    public ProtectionEnchantment(Enchantment.Rarity rarity, ProtectionEnchantment.Type type, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ARMOR, equipmentSlots);
        this.type = type;
        if (type == ProtectionEnchantment.Type.FALL) {
            this.category = EnchantmentCategory.ARMOR_FEET;
        }
    }

    @Override
    public int getMinCost(int i) {
        return this.type.getMinCost() + (i - 1) * this.type.getLevelCost();
    }

    @Override
    public int getMaxCost(int i) {
        return this.getMinCost(i) + this.type.getLevelCost();
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int getDamageProtection(int i, DamageSource damageSource) {
        if (damageSource.isBypassInvul()) {
            return 0;
        } else if (this.type == ProtectionEnchantment.Type.ALL) {
            return i;
        } else if (this.type == ProtectionEnchantment.Type.FIRE && damageSource.isFire()) {
            return i * 2;
        } else if (this.type == ProtectionEnchantment.Type.FALL && damageSource == DamageSource.FALL) {
            return i * 3;
        } else if (this.type == ProtectionEnchantment.Type.EXPLOSION && damageSource.isExplosion()) {
            return i * 2;
        } else {
            return this.type == ProtectionEnchantment.Type.PROJECTILE && damageSource.isProjectile() ? i * 2 : 0;
        }
    }

    @Override
    public boolean checkCompatibility(Enchantment enchantment) {
        if (enchantment instanceof ProtectionEnchantment) {
            ProtectionEnchantment protectionEnchantment = (ProtectionEnchantment)enchantment;
            return this.type == protectionEnchantment.type
                ? false
                : this.type == ProtectionEnchantment.Type.FALL || protectionEnchantment.type == ProtectionEnchantment.Type.FALL;
        } else {
            return super.checkCompatibility(enchantment);
        }
    }

    public static int getFireAfterDampener(LivingEntity livingEntity, int i) {
        int j = EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_PROTECTION, livingEntity);
        if (j > 0) {
            i -= Mth.floor(i * (j * 0.15F));
        }

        return i;
    }

    public static double getExplosionKnockbackAfterDampener(LivingEntity livingEntity, double d) {
        int i = EnchantmentHelper.getEnchantmentLevel(Enchantments.BLAST_PROTECTION, livingEntity);
        if (i > 0) {
            d -= Mth.floor(d * (i * 0.15F));
        }

        return d;
    }

    public enum Type {
        ALL("all", 1, 11),
        FIRE("fire", 10, 8),
        FALL("fall", 5, 6),
        EXPLOSION("explosion", 5, 8),
        PROJECTILE("projectile", 3, 6);

        private final String name;
        private final int minCost;
        private final int levelCost;

        Type(String string, int i, int j) {
            this.name = string;
            this.minCost = i;
            this.levelCost = j;
        }

        public int getMinCost() {
            return this.minCost;
        }

        public int getLevelCost() {
            return this.levelCost;
        }
    }
}

