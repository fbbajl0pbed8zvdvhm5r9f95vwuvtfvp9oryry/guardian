package net.minecraft.world.item.enchantment;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class ProtectionEnchantment extends Enchantment {
    public final ProtectionEnchantment.Type type;

    public ProtectionEnchantment(Enchantment.EnchantmentDefinition definition, ProtectionEnchantment.Type type) {
        super(definition);
        this.type = type;
    }

    /**
     * Calculates the damage protection of the enchantment based on level and damage source passed.
     * 
     * @param level The level of the enchantment being used.
     * @param source The source of the damage.
     */
    @Override
    public int getDamageProtection(int level, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return 0;
        } else if (this.type == ProtectionEnchantment.Type.ALL) {
            return level;
        } else if (this.type == ProtectionEnchantment.Type.FIRE && source.is(DamageTypeTags.IS_FIRE)) {
            return level * 2;
        } else if (this.type == ProtectionEnchantment.Type.FALL && source.is(DamageTypeTags.IS_FALL)) {
            return level * 3;
        } else if (this.type == ProtectionEnchantment.Type.EXPLOSION && source.is(DamageTypeTags.IS_EXPLOSION)) {
            return level * 2;
        } else {
            return this.type == ProtectionEnchantment.Type.PROJECTILE && source.is(DamageTypeTags.IS_PROJECTILE) ? level * 2 : 0;
        }
    }

    /**
     * Determines if the enchantment passed can be applied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        if (ench instanceof ProtectionEnchantment protectionEnchantment) {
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
            damage *= Mth.clamp(1.0 - i * 0.15, 0.0, 1.0);
        }

        return damage;
    }

    public enum Type {
        ALL,
        FIRE,
        FALL,
        EXPLOSION,
        PROJECTILE;
    }
}

