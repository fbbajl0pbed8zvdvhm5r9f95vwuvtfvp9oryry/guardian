package net.minecraft.scoreboard;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2290;

public abstract class AbstractTeam {
    public boolean isEqual(AbstractTeam var1) {
        return var1 == null ? false : this == var1;
    }

    public abstract String getName();

    public abstract String decorateName(String name);

    @Environment(EnvType.CLIENT)
    public abstract boolean shouldShowFriendlyInvisibles();

    public abstract boolean isFriendlyFireAllowed();

    public abstract Collection getPlayerList();

    @Environment(EnvType.CLIENT)
    public abstract class_2290 method_9363();

    public abstract class_2290 method_9364();
}

