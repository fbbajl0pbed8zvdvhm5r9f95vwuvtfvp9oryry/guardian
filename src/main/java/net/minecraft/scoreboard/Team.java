package net.minecraft.scoreboard;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2290;
import net.minecraft.util.Formatting;

public class Team extends AbstractTeam {
    private final Scoreboard scoreboardInstance;
    private final String name;
    private final Set playerList = Sets.newHashSet();
    private String displayName;
    private String prefix = "";
    private String suffix = "";
    private boolean friendlyFire = true;
    private boolean showFriendlyInvisibles = true;
    private class_2290 field_10271 = class_2290.ALWAYS;
    private class_2290 field_10272 = class_2290.ALWAYS;
    private Formatting currentFormatting = Formatting.RESET;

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

    @Override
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

    @Override
    public class_2290 method_9363() {
        return this.field_10271;
    }

    @Override
    public class_2290 method_9364() {
        return this.field_10272;
    }

    public void method_9353(class_2290 var1) {
        this.field_10271 = var1;
        this.scoreboardInstance.updateScoreboardTeam(this);
    }

    public void method_9354(class_2290 var1) {
        this.field_10272 = var1;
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

    public void setFormatting(Formatting var1) {
        this.currentFormatting = var1;
    }

    public Formatting getFormatting() {
        return this.currentFormatting;
    }
}

