package net.minecraft.entity.living.effect;

import net.minecraft.unmapped.C_3995554;

public class InstantStatusEffect extends StatusEffect {
    public InstantStatusEffect(C_3995554 c_3995554, int i) {
        super(c_3995554, i);
    }

    @Override
    public boolean isInstant() {
        return true;
    }

    @Override
    public boolean shouldApply(int i, int j) {
        return i >= 1;
    }
}

