package net.minecraft.scoreboard;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;

public abstract class AbstractTeam {
    public boolean isEqual(@Nullable AbstractTeam team) {
        return team == null ? false : this == team;
    }

    public abstract String getName();

    public abstract Text method_18122(Text text);

    @Environment(EnvType.CLIENT)
    public abstract boolean shouldShowFriendlyInvisibles();

    public abstract boolean isFriendlyFireAllowed();

    public abstract Formatting method_12130();

    @Environment(EnvType.CLIENT)
    public abstract AbstractTeam.VisibilityRule getNameTagVisibilityRule();

    public abstract Collection<String> getPlayerList();

    public abstract AbstractTeam.VisibilityRule getDeathMessageVisibilityRule();

    public abstract AbstractTeam.CollisionRule method_12129();

    public enum CollisionRule {
        ALWAYS("always", 0),
        NEVER("never", 1),
        PUSH_OTHER_TEAMS("pushOtherTeams", 2),
        PUSH_OWN_TEAM("pushOwnTeam", 3);

        private static final Map<String, AbstractTeam.CollisionRule> field_19877 = Arrays.stream(values())
            .collect(Collectors.toMap(collisionRule -> collisionRule.name, collisionRule -> (AbstractTeam.CollisionRule)collisionRule));
        public final String name;
        public final int id;

        @Nullable
        public static AbstractTeam.CollisionRule method_12132(String string) {
            return field_19877.get(string);
        }

        CollisionRule(String string, int i) {
            this.name = string;
            this.id = i;
        }

        public Text method_18124() {
            return new TranslatableText("team.collision." + this.name);
        }
    }

    public enum VisibilityRule {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

        private static final Map<String, AbstractTeam.VisibilityRule> field_19878 = Arrays.stream(values())
            .collect(Collectors.toMap(visibilityRule -> visibilityRule.name, visibilityRule -> (AbstractTeam.VisibilityRule)visibilityRule));
        public final String name;
        public final int id;

        @Nullable
        public static AbstractTeam.VisibilityRule getRuleByName(String name) {
            return field_19878.get(name);
        }

        VisibilityRule(String string, int i) {
            this.name = string;
            this.id = i;
        }

        public Text method_18127() {
            return new TranslatableText("team.visibility." + this.name);
        }
    }
}

