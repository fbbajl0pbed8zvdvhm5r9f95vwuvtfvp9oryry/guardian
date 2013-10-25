package net.minecraft.scoreboard;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class AbstractTeam {
    public boolean isEqual(AbstractTeam var1) {
        return var1 == null ? false : this == var1;
    }

    public abstract String getName();

    public abstract String decorateName(String name);

    @Environment(EnvType.CLIENT)
    public abstract boolean shouldShowFriendlyInvisibles();

    public abstract boolean isFriendlyFireAllowed();
}

