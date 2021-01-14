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
    /**
     * Same as ==
     */
    public boolean isAlliedTo(@Nullable Team other) {
        return other == null ? false : this == other;
    }

    /**
     * Retrieve the name by which this team is registered in the scoreboard
     */
    public abstract String getName();

    public abstract MutableComponent getFormattedName(Component formattedName);

    /**
     * Checks whether members of this team can see other members that are invisible.
     */
    @Environment(EnvType.CLIENT)
    public abstract boolean canSeeFriendlyInvisibles();

    /**
     * Checks whether friendly fire (PVP between members of the team) is allowed.
     */
    public abstract boolean isAllowFriendlyFire();

    /**
     * Gets a collection of all members of this team.
     */
    public abstract Collection<String> getPlayers();

    /**
     * Gets the visibility flags for player name tags.
     */
    @Environment(EnvType.CLIENT)
    public abstract Team.Visibility getNameTagVisibility();

    /**
     * Gets the color for this team. The team color is used mainly for team kill objectives and team-specific setDisplay usage" it does _not_ affect all situations (for instance, the prefix is used for the glowing effect).
     */
    @Environment(EnvType.CLIENT)
    public abstract ChatFormatting getColor();

    /**
     * Gets the visibility flags for player death messages.
     */
    public abstract Team.Visibility getDeathMessageVisibility();

    /**
     * Gets the rule to be used for handling collisions with members of this team.
     */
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
        public static Team.CollisionRule byName(String name) {
            return BY_NAME.get(name);
        }

        CollisionRule(String name, int id) {
            this.name = name;
            this.id = id;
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
        public static Team.Visibility byName(String name) {
            return BY_NAME.get(name);
        }

        Visibility(String name, int id) {
            this.name = name;
            this.id = id;
        }

        public Component getDisplayName() {
            return new TranslatableComponent("team.visibility." + this.name);
        }
    }
}

