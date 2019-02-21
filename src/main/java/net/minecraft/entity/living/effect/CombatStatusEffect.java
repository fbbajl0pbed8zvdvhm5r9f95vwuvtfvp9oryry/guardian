package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.unmapped.C_54359974;

public class CombatStatusEffect extends StatusEffect {
    protected final double modifier;

    protected CombatStatusEffect(C_54359974 c_54359974, int i, double d) {
        super(c_54359974, i);
        this.modifier = d;
    }

    @Override
    public double getModifier(int i, AttributeModifier attributeModifier) {
        return this.modifier * (i + 1);
    }
}

