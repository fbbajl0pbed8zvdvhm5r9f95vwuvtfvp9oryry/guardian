package net.minecraft.world.scores;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TranslatableComponent;

public abstract class Team {
    public boolean isAlliedTo(@Nullable Team team) {
        return team == null ? false : this == team;
    }

    public abstract String getName();

    public abstract MutableComponent getFormattedName(Component component);

    @Environment(EnvType.CLIENT)
    public abstract boolean canSeeFriendlyInvisibles();

    public abstract boolean isAllowFriendlyFire();

    public abstract Collection<String> getPlayers();

    @Environment(EnvType.CLIENT)
    public abstract Team.Visibility getNameTagVisibility();

    @Environment(EnvType.CLIENT)
    public abstract ChatFormatting getColor();

    public abstract Team.Visibility getDeathMessageVisibility();

    public abstract Team.CollisionRule getCollisionRule();

    public enum CollisionRule {
        ALWAYS("always", 0),
        NEVER("never", 1),
        PUSH_OTHER_TEAMS("pushOtherTeams", 2),
        PUSH_OWN_TEAM("pushOwnTeam", 3);

        private static final Map<String, Team.CollisionRule> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(collisionRule -> collisionRule.name, collisionRule -> (Team.CollisionRule)collisionRule));
        public final String name;
        public final int id;

        @Nullable
        public static Team.CollisionRule byName(String string) {
            return BY_NAME.get(string);
        }

        CollisionRule(String string, int i) {
            this.name = string;
            this.id = i;
        }

        public Component getDisplayName() {
            return new TranslatableComponent("team.collision." + this.name);
        }
    }

    public enum Visibility {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

        private static final Map<String, Team.Visibility> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(visibility -> visibility.name, visibility -> (Team.Visibility)visibility));
        public final String name;
        public final int id;

        @Nullable
        public static Team.Visibility byName(String string) {
            return BY_NAME.get(string);
        }

        Visibility(String string, int i) {
            this.name = string;
            this.id = i;
        }

        public Component getDisplayName() {
            return new TranslatableComponent("team.visibility." + this.name);
        }
    }
}

