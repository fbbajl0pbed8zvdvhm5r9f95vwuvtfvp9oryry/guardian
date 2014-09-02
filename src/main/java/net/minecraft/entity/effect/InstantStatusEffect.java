package net.minecraft.entity.effect;

import net.minecraft.util.Identifier;

public class InstantStatusEffect extends StatusEffect {
    public InstantStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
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

