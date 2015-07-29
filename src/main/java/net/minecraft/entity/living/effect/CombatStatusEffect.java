package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.attribute.AttributeModifier;

public class CombatStatusEffect extends StatusEffect {
    protected final double modifier;

    protected CombatStatusEffect(boolean bl, int i, double d) {
        super(bl, i);
        this.modifier = d;
    }

    @Override
    public double getModifier(int i, AttributeModifier attributeModifier) {
        return this.modifier * (i + 1);
    }
}

