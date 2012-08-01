package net.minecraft.entity.effect;

public class InstantStatusEffect extends StatusEffect {
    public InstantStatusEffect(int var1, boolean var2, int var3) {
        super(var1, var2, var3);
    }

    @Override
    public boolean isInstant() {
        return true;
    }

    @Override
    public boolean canApplyUpdateEffect(int var1, int var2) {
        return var1 >= 1;
    }
}

