package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.attribute.AttributeModifier;

public class CombatStatusEffect extends StatusEffect {
    protected CombatStatusEffect(int var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public double getModifier(int var1, AttributeModifier var2) {
        return this.id == StatusEffect.WEAKNESS.id ? -0.5F * (var1 + 1) : 1.3 * (var1 + 1);
    }
}

