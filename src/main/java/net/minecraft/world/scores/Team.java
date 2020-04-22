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
        if (team == null) {
            return false;
        } else {
            return this == team;
        }
    }

    public abstract String getName();

    public abstract MutableComponent getFormattedName(Component var1);

    @Environment(EnvType.CLIENT)
    public abstract boolean canSeeFriendlyInvisibles();

    public abstract boolean isAllowFriendlyFire();

    public abstract Collection<String> getPlayers();

    @Environment(EnvType.CLIENT)
    public abstract Visibility getNameTagVisibility();

    @Environment(EnvType.CLIENT)
    public abstract ChatFormatting getColor();

    public abstract Visibility getDeathMessageVisibility();

    public abstract CollisionRule getCollisionRule();

    public static enum CollisionRule {
        ALWAYS("always", 0),
        NEVER("never", 1),
        PUSH_OTHER_TEAMS("pushOtherTeams", 2),
        PUSH_OWN_TEAM("pushOwnTeam", 3);

        private static final Map<String, CollisionRule> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap((collisionRule) -> {
            return collisionRule.name;
        }, (collisionRule) -> {
            return collisionRule;
        }));
        public final String name;
        public final int id;

        @Nullable
        public static CollisionRule byName(String string) {
            return (CollisionRule)BY_NAME.get(string);
        }

        private CollisionRule(String string, int i) {
            this.name = string;
            this.id = i;
        }

        public Component getDisplayName() {
            return new TranslatableComponent("team.collision." + this.name);
        }
    }

    public static enum Visibility {
        ALWAYS("always", 0),
        NEVER("never", 1),
        HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
        HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

        private static final Map<String, Visibility> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap((visibility) -> {
            return visibility.name;
        }, (visibility) -> {
            return visibility;
        }));
        public final String name;
        public final int id;

        @Nullable
        public static Visibility byName(String string) {
            return (Visibility)BY_NAME.get(string);
        }

        private Visibility(String string, int i) {
            this.name = string;
            this.id = i;
        }

        public Component getDisplayName() {
            return new TranslatableComponent("team.visibility." + this.name);
        }
    }
}

