package net.minecraft.entity.effect;

import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.util.Identifier;

public class CombatStatusEffect extends StatusEffect {
    protected CombatStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public double adjustModifierAmount(int var1, AttributeModifier var2) {
        return this.id == StatusEffect.WEAKNESS.id ? -0.5F * (var1 + 1) : 1.3 * (var1 + 1);
    }
}

