package net.minecraft.scoreboard.team;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class AbstractTeam {
    public boolean isAlliedTo(AbstractTeam var1) {
        return var1 == null ? false : this == var1;
    }

    public abstract String getName();

    public abstract String getMemberDisplayName(String string);

    @Environment(EnvType.CLIENT)
    public abstract boolean showFriendlyInvisibles();

    public abstract boolean allowFriendlyFire();

    public abstract Collection getMembers();

    @Environment(EnvType.CLIENT)
    public abstract AbstractTeam__Visibility getNameTagVisibility();

    public abstract AbstractTeam__Visibility getDeathMessageVisibility();
}

