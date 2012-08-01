package net.minecraft.enchantment;

import net.minecraft.entity.mob.MobEntity;

final class EnchantmentHelper__DamageModifier implements EnchantmentHelper__AttackModifier {
    public int damage;
    public MobEntity entity;

    private EnchantmentHelper__DamageModifier() {
    }

    @Override
    public void apply(Enchantment var1, int var2) {
        this.damage = this.damage + var1.getExtraDamage(var2, this.entity);
    }
}

