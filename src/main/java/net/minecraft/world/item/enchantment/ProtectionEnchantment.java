package net.minecraft.world.item.enchantment;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public class ProtectionEnchantment extends Enchantment {
    public final ProtectionEnchantment.Type type;

    public ProtectionEnchantment(Enchantment.Rarity rarity, ProtectionEnchantment.Type type, EquipmentSlot... applicableSlots) {
        super(rarity, type == ProtectionEnchantment.Type.FALL ? EnchantmentCategory.ARMOR_FEET : EnchantmentCategory.ARMOR, applicableSlots);
        this.type = type;
    }

    /**
     * Returns the minimal value of enchantability needed on the enchantment level passed.
     */
    @Override
    public int getMinCost(int enchantmentLevel) {
        return this.type.getMinCost() + (enchantmentLevel - 1) * this.type.getLevelCost();
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return this.getMinCost(enchantmentLevel) + this.type.getLevelCost();
    }

    /**
     * Returns the maximum level that the enchantment can have.
     */
    @Override
    public int getMaxLevel() {
        return 4;
    }

    /**
     * Calculates the damage protection of the enchantment based on level and damage source passed.
     * 
     * @param level The level of the enchantment being used.
     * @param source The source of the damage.
     */
    @Override
    public int getDamageProtection(int level, DamageSource source) {
        if (source.isBypassInvul()) {
            return 0;
        } else if (this.type == ProtectionEnchantment.Type.ALL) {
            return level;
        } else if (this.type == ProtectionEnchantment.Type.FIRE && source.isFire()) {
            return level * 2;
        } else if (this.type == ProtectionEnchantment.Type.FALL && source == DamageSource.FALL) {
            return level * 3;
        } else if (this.type == ProtectionEnchantment.Type.EXPLOSION && source.isExplosion()) {
            return level * 2;
        } else {
            return this.type == ProtectionEnchantment.Type.PROJECTILE && source.isProjectile() ? level * 2 : 0;
        }
    }

    /**
     * Determines if the enchantment passed can be applyied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        if (ench instanceof ProtectionEnchantment) {
            ProtectionEnchantment protectionEnchantment = (ProtectionEnchantment)ench;
            return this.type == protectionEnchantment.type
                ? false
                : this.type == ProtectionEnchantment.Type.FALL || protectionEnchantment.type == ProtectionEnchantment.Type.FALL;
        } else {
            return super.checkCompatibility(ench);
        }
    }

    /**
     * Gets the amount of ticks an entity should be set fire, adjusted for fire protection.
     */
    public static int getFireAfterDampener(LivingEntity livingEntity, int level) {
        int i = EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_PROTECTION, livingEntity);
        if (i > 0) {
            level -= Mth.floor(level * (i * 0.15F));
        }

        return level;
    }

    public static double getExplosionKnockbackAfterDampener(LivingEntity livingEntity, double damage) {
        int i = EnchantmentHelper.getEnchantmentLevel(Enchantments.BLAST_PROTECTION, livingEntity);
        if (i > 0) {
            damage -= Mth.floor(damage * (i * 0.15F));
        }

        return damage;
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

