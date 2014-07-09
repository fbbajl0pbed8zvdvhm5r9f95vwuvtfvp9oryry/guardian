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

    public ProtectionEnchantment(int var1, Identifier var2, int var3, int var4) {
        super(var1, var2, var3, EnchantmentCategory.ARMOR);
        this.type = var4;
        if (var4 == 2) {
            this.category = EnchantmentCategory.ARMOR_FEET;
        }
    }

    @Override
    public int getMinXpRequirement(int var1) {
        return MIN_XP[this.type] + (var1 - 1) * XP_MODIFIER[this.type];
    }

    @Override
    public int getMaxXpRequirement(int var1) {
        return this.getMinXpRequirement(var1) + MAX_XP[this.type];
    }

    @Override
    public int getMaxLevel() {
        return 4;
    }

    @Override
    public int getExtraProtection(int var1, DamageSource var2) {
        if (var2.isOutOfWorld()) {
            return 0;
        } else {
            float var3 = (6 + var1 * var1) / 3.0F;
            if (this.type == 0) {
                return MathHelper.floor(var3 * 0.75F);
            } else if (this.type == 1 && var2.isFire()) {
                return MathHelper.floor(var3 * 1.25F);
            } else if (this.type == 2 && var2 == DamageSource.FALL) {
                return MathHelper.floor(var3 * 2.5F);
            } else if (this.type == 3 && var2.isExplosive()) {
                return MathHelper.floor(var3 * 1.5F);
            } else {
                return this.type == 4 && var2.isProjectile() ? MathHelper.floor(var3 * 1.5F) : 0;
            }
        }
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.protect." + TYPE_NAMES[this.type];
    }

    @Override
    public boolean isCompatible(Enchantment var1) {
        if (var1 instanceof ProtectionEnchantment) {
            ProtectionEnchantment var2 = (ProtectionEnchantment)var1;
            return var2.type == this.type ? false : this.type == 2 || var2.type == 2;
        } else {
            return super.isCompatible(var1);
        }
    }

    public static int modifyOnFireTimer(Entity var0, int var1) {
        int var2 = EnchantmentHelper.getHighestEnchantmentLevel(Enchantment.FIRE_PROTECTION.id, var0.getEquipment());
        if (var2 > 0) {
            var1 -= MathHelper.floor(var1 * (var2 * 0.15F));
        }

        return var1;
    }

    public static double modifyExplosionDamage(Entity var0, double var1) {
        int var3 = EnchantmentHelper.getHighestEnchantmentLevel(Enchantment.BLAST_PROTECTION.id, var0.getEquipment());
        if (var3 > 0) {
            var1 -= MathHelper.floor(var1 * (var3 * 0.15F));
        }

        return var1;
    }
}

