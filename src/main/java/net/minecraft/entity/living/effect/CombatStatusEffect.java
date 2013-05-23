package net.minecraft.entity.living.effect;

import net.minecraft.entity.living.attribute.AttributeModifier;

public class CombatStatusEffect extends StatusEffect {
    protected CombatStatusEffect(int var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public double getModifier(int var1, AttributeModifier var2) {
        double var3 = 0.0;

        for (int var5 = 0; var5 < var1 + 1; var5++) {
            if (this.id == StatusEffect.WEAKNESS.id) {
                var3 = var3 * 0.8F - 0.5;
                if (var3 < 0.0) {
                    return 0.0;
                }
            } else {
                var3 = var3 * 1.3F + 1.0;
            }
        }

        return var3;
    }
}

