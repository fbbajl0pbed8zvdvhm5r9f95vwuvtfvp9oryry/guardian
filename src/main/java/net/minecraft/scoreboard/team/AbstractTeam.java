package net.minecraft.scoreboard.team;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

public abstract class AbstractTeam {
    public boolean isAlliedTo(@Nullable AbstractTeam abstractTeam) {
        return abstractTeam == null ? false : this == abstractTeam;
    }

    public abstract String getName();

    public abstract String getMemberDisplayName(String string);

    @Environment(EnvType.CLIENT)
    public abstract boolean showFriendlyInvisibles();

    public abstract boolean allowFriendlyFire();

    public abstract Formatting getColor();

    @Environment(EnvType.CLIENT)
    public abstract AbstractTeam.Visibility getNameTagVisibility();

    public abstract Collection<String> getMembers();

    public abstract AbstractTeam.Visibility getDeathMessageVisibility();

    public abstract AbstractTeam.CollisionRule getCollisionRule();

    public enum CollisionRule {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("pushOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("pushOwnTeam", 3);

        private static final Map<String, AbstractTeam.CollisionRule> BY_KEY = Maps.newHashMap();
        public final String key;
        public final int id;

        @Nullable
        public static AbstractTeam.CollisionRule byKey(String string) {
            return BY_KEY.get(string);
        }

        CollisionRule(String string, int i) {
            this.key = string;
            this.id = i;
        }

        public Text getDisplayName() {
            return new TranslatableText("team.collision." + this.key);
        }

        static {
            for (AbstractTeam.CollisionRule collisionRule : values()) {
                BY_KEY.put(collisionRule.key, collisionRule);
            }
        }
    }

    public enum Visibility {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

        private static final Map<String, AbstractTeam.Visibility> BY_KEY = Maps.newHashMap();
        public final String key;
        public final int id;

        @Nullable
        public static AbstractTeam.Visibility byKey(String string) {
            return BY_KEY.get(string);
        }

        Visibility(String string, int i) {
            this.key = string;
            this.id = i;
        }

        public Text getDisplayName() {
            return new TranslatableText("team.visibility." + this.key);
        }

        static {
            for (AbstractTeam.Visibility visibility : values()) {
                BY_KEY.put(visibility.key, visibility);
            }
        }
    }
}

