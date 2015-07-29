package net.minecraft.entity.living.effect;

public class InstantStatusEffect extends StatusEffect {
    public InstantStatusEffect(boolean bl, int i) {
        super(bl, i);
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

