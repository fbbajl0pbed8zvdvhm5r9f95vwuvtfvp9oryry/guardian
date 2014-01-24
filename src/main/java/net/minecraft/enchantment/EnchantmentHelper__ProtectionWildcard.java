package net.minecraft.enchantment;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;

final class EnchantmentHelper__ProtectionWildcard implements EnchantmentHelper__AttackModifier {
    public LivingEntity attacker;
    public Entity target;

    private EnchantmentHelper__ProtectionWildcard() {
    }

    @Override
    public void apply(Enchantment var1, int var2) {
        var1.applyProtectionWildcard(this.attacker, this.target, var2);
    }
}

