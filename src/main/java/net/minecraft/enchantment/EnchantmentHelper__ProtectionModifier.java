package net.minecraft.enchantment;

import net.minecraft.entity.damage.DamageSource;

final class EnchantmentHelper__ProtectionModifier implements EnchantmentHelper__AttackModifier {
    public int protection;
    public DamageSource source;

    private EnchantmentHelper__ProtectionModifier() {
    }

    @Override
    public void apply(Enchantment var1, int var2) {
        this.protection = this.protection + var1.getExtraProtection(var2, this.source);
    }
}

