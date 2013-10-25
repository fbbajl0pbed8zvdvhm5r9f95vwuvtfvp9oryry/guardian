package net.minecraft.scoreboard;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Team extends AbstractTeam {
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

    @Override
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

    @Override
    public String decorateName(String var1) {
        return this.getPrefix() + var1 + this.getSuffix();
    }

    public static String decorateName(AbstractTeam var0, String var1) {
        return var0 == null ? var1 : var0.decorateName(var1);
    }

    @Override
    public boolean isFriendlyFireAllowed() {
        return this.friendlyFire;
    }

    public void setFriendlyFireAllowed(boolean var1) {
        this.friendlyFire = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    @Override
    public boolean shouldShowFriendlyInvisibles() {
        return this.showFriendlyInvisibles;
    }

    public void setShowFriendlyInvisibles(boolean var1) {
        this.showFriendlyInvisibles = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public int getFriendlyFlagsBitwise() {
        byte var1 = 0;
        if (this.isFriendlyFireAllowed()) {
            var1 |= 1;
        }

        if (this.shouldShowFriendlyInvisibles()) {
            var1 |= 2;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void setFriendlyFlagsBitwise(int var1) {
        this.setFriendlyFireAllowed((var1 & 1) > 0);
        this.setShowFriendlyInvisibles((var1 & 2) > 0);
    }
}

