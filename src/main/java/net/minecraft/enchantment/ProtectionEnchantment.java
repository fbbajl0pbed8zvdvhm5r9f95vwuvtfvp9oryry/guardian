package net.minecraft.enchantment;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.damage.DamageSource;

public class ProtectionEnchantment extends Enchantment {
    private static final String[] TYPES = new String[]{"all", "fire", "fall", "explosion", "projectile"};
    private static final int[] MINIMUM_ENCHANTABILITY = new int[]{1, 10, 5, 5, 3};
    private static final int[] field_4500 = new int[]{11, 8, 6, 8, 6};
    private static final int[] MAXIMUM_ENCHANTABILITY = new int[]{20, 12, 10, 12, 15};
    public final int protectionTypeId;

    public ProtectionEnchantment(int var1, int var2, int var3) {
        super(var1, var2, EnchantmentTarget.ARMOR);
        this.protectionTypeId = var3;
        if (var3 == 2) {
            this.target = EnchantmentTarget.ARMOR_FEET;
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
            int var3 = (6 + var1 * var1) / 2;
            if (this.protectionTypeId == 0) {
                return var3;
            } else if (this.protectionTypeId == 1 && var2.isFire()) {
                return var3;
            } else if (this.protectionTypeId == 2 && var2 == DamageSource.FALL) {
                return var3 * 2;
            } else if ((this.protectionTypeId != 3 || var2 != DamageSource.field_3138) && var2 != DamageSource.EXPLOSION) {
                return this.protectionTypeId == 4 && var2.isProjectile() ? var3 : 0;
            } else {
                return var3;
            }
        }
    }

    @Environment(EnvType.CLIENT)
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
}

