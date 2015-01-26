package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

public class ProtectionEnchantment extends Enchantment {
    private static final String[] TYPE_NAMES = new String[]{"all", "fire", "fall", "explosion", "projectile"};
    private static final int[] MIN_XP = new int[]{1, 10, 5, 5, 3};
    private static final int[] XP_MODIFIER = new int[]{11, 8, 6, 8, 6};
    private static final int[] MAX_XP = new int[]{20, 12, 10, 12, 15};
    public final int type;

    public ProtectionEnchantment(int i, Identifier identifier, int j, int k) {
        super(i, identifier, j, EnchantmentCategory.ARMOR);
        this.type = k;
        if (k == 2) {
            this.category = EnchantmentCategory.ARMOR_FEET;
        }
    }

    @Override
    public int getMinXpRequirement(int i) {
        return MIN_XP[this.type] + (i - 1) * XP_MODIFIER[this.type];
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + MAX_XP[this.type];
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int getExtraProtection(int i, DamageSource damageSource) {
        if (damageSource.isOutOfWorld()) {
            return 0;
        } else {
            float f = (6 + i * i) / 3.0F;
            if (this.type == 0) {
                return MathHelper.floor(f * 0.75F);
            } else if (this.type == 1 && damageSource.isFire()) {
                return MathHelper.floor(f * 1.25F);
            } else if (this.type == 2 && damageSource == DamageSource.FALL) {
                return MathHelper.floor(f * 2.5F);
            } else if (this.type == 3 && damageSource.isExplosive()) {
                return MathHelper.floor(f * 1.5F);
            } else {
                return this.type == 4 && damageSource.isProjectile() ? MathHelper.floor(f * 1.5F) : 0;
            }
        }
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.protect." + TYPE_NAMES[this.type];
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        if (enchantment instanceof ProtectionEnchantment) {
            ProtectionEnchantment protectionEnchantment = (ProtectionEnchantment)enchantment;
            return protectionEnchantment.type == this.type ? false : this.type == 2 || protectionEnchantment.type == 2;
        } else {
            return super.isCompatible(enchantment);
        }
    }

    public static int modifyOnFireTimer(Entity entity, int i) {
        int j = EnchantmentHelper.getHighestEnchantmentLevel(Enchantment.FIRE_PROTECTION.id, entity.getEquipment());
        if (j > 0) {
            i -= MathHelper.floor(i * (j * 0.15F));
        }

        return i;
    }

    public static double modifyExplosionDamage(Entity entity, double d) {
        int i = EnchantmentHelper.getHighestEnchantmentLevel(Enchantment.BLAST_PROTECTION.id, entity.getEquipment());
        if (i > 0) {
            d -= MathHelper.floor(d * (i * 0.15F));
        }

        return d;
    }
}

