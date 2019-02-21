package net.minecraft.entity.living.effect;

import net.minecraft.unmapped.C_54359974;

public class InstantStatusEffect extends StatusEffect {
    public InstantStatusEffect(C_54359974 c_54359974, int i) {
        super(c_54359974, i);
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

