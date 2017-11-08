package net.minecraft.enchantment;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;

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
    public int getMinXpRequirement(int i) {
        return this.type.getMinXpRequirement() + (i - 1) * this.type.getXpRequirementPerLevel();
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + this.type.getXpRequirementPerLevel();
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int getExtraProtection(int i, DamageSource damageSource) {
        if (damageSource.isOutOfWorld()) {
            return 0;
        } else if (this.type == ProtectionEnchantment.Type.ALL) {
            return i;
        } else if (this.type == ProtectionEnchantment.Type.FIRE && damageSource.isFire()) {
            return i * 2;
        } else if (this.type == ProtectionEnchantment.Type.FALL && damageSource == DamageSource.FALL) {
            return i * 3;
        } else if (this.type == ProtectionEnchantment.Type.EXPLOSION && damageSource.isExplosive()) {
            return i * 2;
        } else {
            return this.type == ProtectionEnchantment.Type.PROJECTILE && damageSource.isProjectile() ? i * 2 : 0;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getTranslationKey() {
        return "enchantment.protect." + this.type.getKey();
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        if (enchantment instanceof ProtectionEnchantment) {
            ProtectionEnchantment protectionEnchantment = (ProtectionEnchantment)enchantment;
            return this.type == protectionEnchantment.type
                ? false
                : this.type == ProtectionEnchantment.Type.FALL || protectionEnchantment.type == ProtectionEnchantment.Type.FALL;
        } else {
            return super.isCompatible(enchantment);
        }
    }

    public static int modifyOnFireTimer(LivingEntity livingEntity, int i) {
        int j = EnchantmentHelper.getLevel(Enchantments.FIRE_PROTECTION, livingEntity);
        if (j > 0) {
            i -= MathHelper.floor(i * (j * 0.15F));
        }

        return i;
    }

    public static double modifyExplosionDamage(LivingEntity livingEntity, double d) {
        int i = EnchantmentHelper.getLevel(Enchantments.BLAST_PROTECTION, livingEntity);
        if (i > 0) {
            d -= MathHelper.floor(d * (i * 0.15F));
        }

        return d;
    }

    public enum Type {
        ALL("all", 1, 11, 20),
        FIRE("fire", 10, 8, 12),
        FALL("fall", 5, 6, 10),
        EXPLOSION("explosion", 5, 8, 12),
        PROJECTILE("projectile", 3, 6, 15);

        private final String key;
        private final int minXpRequirement;
        private final int xpRequirementPerLevel;
        private final int maxXpRequirement;

        Type(String string, int i, int j, int k) {
            this.key = string;
            this.minXpRequirement = i;
            this.xpRequirementPerLevel = j;
            this.maxXpRequirement = k;
        }

        @Environment(EnvType.CLIENT)
        public String getKey() {
            return this.key;
        }

        public int getMinXpRequirement() {
            return this.minXpRequirement;
        }

        public int getXpRequirementPerLevel() {
            return this.xpRequirementPerLevel;
        }
    }
}

