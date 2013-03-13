package net.minecraft.scoreboard;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Team {
    private final Scoreboard scoreboardInstance;
    private final String name;
    private final Set playerList = new HashSet();
    private String displayName;
    private String prefix = "";
    private String suffix = "";
    private boolean friendlyFire = true;
    private boolean showFriendlyInvisibles = true;

    public Team(Scoreboard var1, String var2) {
        this.scoreboardInstance = var1;
        this.name = var2;
        this.displayName = var2;
    }

    public String method_4854() {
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
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public Collection getPlayerList() {
        return this.playerList;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public void setPrefix(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Prefix cannot be null");
        }

        this.prefix = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public String getSuffix() {
        return this.suffix;
    }

    public void setSuffix(String var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Suffix cannot be null");
        }

        this.suffix = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public static String method_4851(Team var0, String var1) {
        return var0 == null ? var1 : var0.getPrefix() + var1 + var0.getSuffix();
    }

    public boolean method_4862() {
        return this.friendlyFire;
    }

    public void setFriendlyFireAllowed(boolean var1) {
        this.friendlyFire = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public boolean method_4863() {
        return this.showFriendlyInvisibles;
    }

    public void setShowFriendlyInvisibles(boolean var1) {
        this.showFriendlyInvisibles = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public int getFriendlyFlagsBitwise() {
        int var1 = 0;
        int var2 = 0;
        if (this.method_4862()) {
            var1 |= 1 << var2++;
        }

        if (this.method_4863()) {
            var1 |= 1 << var2++;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void setFriendlyFlagsBitwise(int var1) {
        int var2 = 0;
        this.setFriendlyFireAllowed((var1 & 1 << var2++) > 0);
        this.setShowFriendlyInvisibles((var1 & 1 << var2++) > 0);
    }
}

