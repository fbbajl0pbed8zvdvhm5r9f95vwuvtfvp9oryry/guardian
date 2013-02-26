package net.minecraft.scoreboard.team;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.Scoreboard;

public class Team {
    private final Scoreboard scoreboard;
    private final String name;
    private final Set members = new HashSet();
    private String displayName;
    private String prefix = "";
    private String suffix = "";
    private boolean allowFriendlyFire = true;
    private boolean showFriendlyInvisibles = true;

    public Team(Scoreboard var1, String var2) {
        this.scoreboard = var1;
        this.name = var2;
        this.displayName = var2;
    }

    public String getName() {
        return this.name;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null");
        }

        this.displayName = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public Collection getMembers() {
        return this.members;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public void setPrefix(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Prefix cannot be null");
        }

        this.prefix = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public String getSuffix() {
        return this.suffix;
    }

    public void setSuffix(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Suffix cannot be null");
        }

        this.suffix = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public static String getMemberDisplayName(Team var0, String var1) {
        return var0 == null ? var1 : var0.getPrefix() + var1 + var0.getSuffix();
    }

    public boolean allowFriendlyFire() {
        return this.allowFriendlyFire;
    }

    public void setAllowFriendlyFire(boolean var1) {
        this.allowFriendlyFire = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public boolean showFriendlyInvisibles() {
        return this.showFriendlyInvisibles;
    }

    public void setShowFriendlyInvisibles(boolean var1) {
        this.showFriendlyInvisibles = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public int packFriendlyFlags() {
        int var1 = 0;
        int var2 = 0;
        if (this.allowFriendlyFire()) {
            var1 |= 1 << var2++;
        }

        if (this.showFriendlyInvisibles()) {
            var1 |= 1 << var2++;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void unpackFriendlyFlags(int var1) {
        int var2 = 0;
        this.setAllowFriendlyFire((var1 & 1 << var2++) > 0);
        this.setShowFriendlyInvisibles((var1 & 1 << var2++) > 0);
    }
}

