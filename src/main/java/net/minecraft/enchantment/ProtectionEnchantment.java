package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class ProtectionEnchantment extends Enchantment {
    private static final String[] TYPES = new String[]{"all", "fire", "fall", "explosion", "projectile"};
    private static final int[] MINIMUM_ENCHANTABILITY = new int[]{1, 10, 5, 5, 3};
    private static final int[] field_4500 = new int[]{11, 8, 6, 8, 6};
    private static final int[] MAXIMUM_ENCHANTABILITY = new int[]{20, 12, 10, 12, 15};
    public final int protectionTypeId;

    public ProtectionEnchantment(int var1, Identifier var2, int var3, int var4) {
        super(var1, var2, var3, EnchantmentTarget.ALL_ARMOR);
        this.protectionTypeId = var4;
        if (var4 == 2) {
            this.target = EnchantmentTarget.FEET;
        }
    }

    @Override
    public int getMinimumPower(int var1) {
        return MINIMUM_ENCHANTABILITY[this.protectionTypeId] + (var1 - 1) * field_4500[this.protectionTypeId];
    }

    @Override
    public int getMaximumPower(int var1) {
        return this.getMinimumPower(var1) + MAXIMUM_ENCHANTABILITY[this.protectionTypeId];
    }

    @Override
    public int getMaximumLevel() {
        return 4;
    }

    @Override
    public int getProtectionAmount(int var1, DamageSource var2) {
        if (var2.isOutOfWorld()) {
            return 0;
        } else {
            float var3 = (6 + var1 * var1) / 3.0F;
            if (this.protectionTypeId == 0) {
                return MathHelper.floor(var3 * 0.75F);
            } else if (this.protectionTypeId == 1 && var2.isFire()) {
                return MathHelper.floor(var3 * 1.25F);
            } else if (this.protectionTypeId == 2 && var2 == DamageSource.FALL) {
                return MathHelper.floor(var3 * 2.5F);
            } else if (this.protectionTypeId == 3 && var2.isExplosive()) {
                return MathHelper.floor(var3 * 1.5F);
            } else {
                return this.protectionTypeId == 4 && var2.isProjectile() ? MathHelper.floor(var3 * 1.5F) : 0;
            }
        }
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.protect." + TYPES[this.protectionTypeId];
    }

    @Override
    public boolean differs(Enchantment var1) {
        if (var1 instanceof ProtectionEnchantment) {
            ProtectionEnchantment var2 = (ProtectionEnchantment)var1;
            return var2.protectionTypeId == this.protectionTypeId ? false : this.protectionTypeId == 2 || var2.protectionTypeId == 2;
        } else {
            return super.differs(var1);
        }
    }

    public static int method_4659(Entity var0, int var1) {
        int var2 = EnchantmentHelper.getLevel(Enchantment.FIRE_PROTECTION.id, var0.getArmorStacks());
        if (var2 > 0) {
            var1 -= MathHelper.floor(var1 * (var2 * 0.15F));
        }

        return var1;
    }

    public static double method_4658(Entity var0, double var1) {
        int var3 = EnchantmentHelper.getLevel(Enchantment.BLAST_PROTECTION.id, var0.getArmorStacks());
        if (var3 > 0) {
            var1 -= MathHelper.floor(var1 * (var3 * 0.15F));
        }

        return var1;
    }
}

