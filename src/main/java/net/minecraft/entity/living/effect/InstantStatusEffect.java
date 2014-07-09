package net.minecraft.entity.living.effect;

import net.minecraft.resource.Identifier;

public class InstantStatusEffect extends StatusEffect {
    public InstantStatusEffect(int var1, Identifier var2, boolean var3, int var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public boolean isInstant() {
        return true;
    }

    @Override
    public boolean shouldApply(int var1, int var2) {
        return var1 >= 1;
    }
}

