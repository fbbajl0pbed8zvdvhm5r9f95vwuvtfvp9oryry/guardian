package net.minecraft.scoreboard;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class AbstractTeam {
    public boolean isEqual(AbstractTeam team) {
        return team == null ? false : this == team;
    }

    public abstract String getName();

    public abstract String decorateName(String name);

    @Environment(EnvType.CLIENT)
    public abstract boolean shouldShowFriendlyInvisibles();

    public abstract boolean isFriendlyFireAllowed();

    public abstract Collection<String> getPlayerList();

    @Environment(EnvType.CLIENT)
    public abstract AbstractTeam.VisibilityRule getNameTagVisibilityRule();

    public abstract AbstractTeam.VisibilityRule getDeathMessageVisibilityRule();

    public enum VisibilityRule {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

        private static Map<String, AbstractTeam.VisibilityRule> RULES = Maps.newHashMap();
        public final String name;
        public final int id;

        public static String[] getValuesAsArray() {
            return RULES.keySet().toArray(new String[RULES.size()]);
        }

        public static AbstractTeam.VisibilityRule getRuleByName(String name) {
            return RULES.get(name);
        }

        VisibilityRule(String string, int i) {
            this.name = string;
            this.id = i;
        }

        static {
            for (AbstractTeam.VisibilityRule visibilityRule : values()) {
                RULES.put(visibilityRule.name, visibilityRule);
            }
        }
    }
}

