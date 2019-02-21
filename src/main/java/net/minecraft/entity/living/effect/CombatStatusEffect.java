package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.unmapped.C_3995554;

public class CombatStatusEffect extends StatusEffect {
    protected final double modifier;

    protected CombatStatusEffect(C_3995554 c_3995554, int i, double d) {
        super(c_3995554, i);
        this.modifier = d;
    }

    @Override
    public double getModifier(int i, AttributeModifier attributeModifier) {
        return this.modifier * (i + 1);
    }
}

