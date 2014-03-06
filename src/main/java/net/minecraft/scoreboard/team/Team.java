package net.minecraft.scoreboard.team;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.text.Formatting;

public class Team extends AbstractTeam {
    private final Scoreboard scoreboard;
    private final String name;
    private final Set members = Sets.newHashSet();
    private String displayName;
    private String prefix = "";
    private String suffix = "";
    private boolean allowFriendlyFire = true;
    private boolean showFriendlyInvisibles = true;
    private AbstractTeam__Visibility nameTagVisibility = AbstractTeam__Visibility.ALWAYS;
    private AbstractTeam__Visibility deathMessageVisibility = AbstractTeam__Visibility.ALWAYS;
    private Formatting color = Formatting.RESET;

    public Team(Scoreboard var1, String var2) {
        this.scoreboard = var1;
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
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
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

    @Override
    public String getMemberDisplayName(String var1) {
        return this.getPrefix() + var1 + this.getSuffix();
    }

    public static String getMemberDisplayName(AbstractTeam var0, String var1) {
        return var0 == null ? var1 : var0.getMemberDisplayName(var1);
    }

    @Override
    public boolean allowFriendlyFire() {
        return this.allowFriendlyFire;
    }

    public void setAllowFriendlyFire(boolean var1) {
        this.allowFriendlyFire = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
    public boolean showFriendlyInvisibles() {
        return this.showFriendlyInvisibles;
    }

    public void setShowFriendlyInvisibles(boolean var1) {
        this.showFriendlyInvisibles = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    @Override
    public AbstractTeam__Visibility getNameTagVisibility() {
        return this.nameTagVisibility;
    }

    @Override
    public AbstractTeam__Visibility getDeathMessageVisibility() {
        return this.deathMessageVisibility;
    }

    public void setNameTagVisibility(AbstractTeam__Visibility var1) {
        this.nameTagVisibility = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public void setDeathMessageVisibility(AbstractTeam__Visibility var1) {
        this.deathMessageVisibility = var1;
        this.scoreboard.onTeamUpdated(this);
    }

    public int packFriendlyFlags() {
        byte var1 = 0;
        if (this.allowFriendlyFire()) {
            var1 |= 1;
        }

        if (this.showFriendlyInvisibles()) {
            var1 |= 2;
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    public void unpackFriendlyFlags(int var1) {
        this.setAllowFriendlyFire((var1 & 1) > 0);
        this.setShowFriendlyInvisibles((var1 & 2) > 0);
    }

    public void setColor(Formatting var1) {
        this.color = var1;
    }

    public Formatting getColor() {
        return this.color;
    }
}

