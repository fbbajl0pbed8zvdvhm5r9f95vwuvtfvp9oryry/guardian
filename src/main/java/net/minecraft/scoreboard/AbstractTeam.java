package net.minecraft.scoreboard;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

public abstract class AbstractTeam {
    public boolean isEqual(@Nullable AbstractTeam abstractTeam) {
        return abstractTeam == null ? false : this == abstractTeam;
    }

    public abstract String getName();

    public abstract Component modifyText(Component component);

    @Environment(EnvType.CLIENT)
    public abstract boolean shouldShowFriendlyInvisibles();

    public abstract boolean isFriendlyFireAllowed();

    public abstract ChatFormat getColor();

    @Environment(EnvType.CLIENT)
    public abstract AbstractTeam.VisibilityRule getNameTagVisibilityRule();

    public abstract Collection<String> getPlayerList();

    public abstract AbstractTeam.VisibilityRule getDeathMessageVisibilityRule();

    public abstract AbstractTeam.CollisionRule getCollisionRule();

    public enum CollisionRule {
        field_1437("always", 0),
        field_1435("never", 1),
        field_1434("pushOtherTeams", 2),
        field_1440("pushOwnTeam", 3);

        private static final Map<String, AbstractTeam.CollisionRule> COLLISION_RULES = Arrays.stream(values())
            .collect(Collectors.toMap(collisionRule -> collisionRule.name, collisionRule -> (AbstractTeam.CollisionRule)collisionRule));
        public final String name;
        public final int value;

        @Nullable
        public static AbstractTeam.CollisionRule getRule(String string) {
            return COLLISION_RULES.get(string);
        }

        CollisionRule(String string, int i) {
            this.name = string;
            this.value = i;
        }

        public Component getTranslationKey() {
            return new TranslatableComponent("team.collision." + this.name);
        }
    }

    public enum VisibilityRule {
        field_1442("always", 0),
        field_1443("never", 1),
        field_1444("hideForOtherTeams", 2),
        field_1446("hideForOwnTeam", 3);

        private static final Map<String, AbstractTeam.VisibilityRule> VISIBILITY_RULES = Arrays.stream(values())
            .collect(Collectors.toMap(visibilityRule -> visibilityRule.name, visibilityRule -> (AbstractTeam.VisibilityRule)visibilityRule));
        public final String name;
        public final int value;

        @Nullable
        public static AbstractTeam.VisibilityRule getRule(String string) {
            return VISIBILITY_RULES.get(string);
        }

        VisibilityRule(String string, int i) {
            this.name = string;
            this.value = i;
        }

        public Component getTranslationKey() {
            return new TranslatableComponent("team.visibility." + this.name);
        }
    }
}

