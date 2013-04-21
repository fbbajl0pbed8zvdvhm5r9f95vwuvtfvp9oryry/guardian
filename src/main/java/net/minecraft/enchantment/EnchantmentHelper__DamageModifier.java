package net.minecraft.enchantment;

import net.minecraft.entity.living.LivingEntity;

final class EnchantmentHelper__DamageModifier implements EnchantmentHelper__AttackModifier {
    public float damage;
    public LivingEntity entity;

    private EnchantmentHelper__DamageModifier() {
    }

    @Override
    public void apply(Enchantment var1, int var2) {
        this.damage = this.damage + var1.getExtraDamage(var2, this.entity);
    }
}

