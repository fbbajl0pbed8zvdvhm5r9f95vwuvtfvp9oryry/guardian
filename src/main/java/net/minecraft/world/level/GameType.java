package net.minecraft.world.level;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.player.Abilities;

public enum GameType {
    NOT_SET(-1, ""),
    SURVIVAL(0, "survival"),
    CREATIVE(1, "creative"),
    ADVENTURE(2, "adventure"),
    SPECTATOR(3, "spectator");

    private final int id;
    private final String name;

    GameType(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Returns the ID of this game type
     */
    public int getId() {
        return this.id;
    }

    /**
     * Returns the name of this game type
     */
    public String getName() {
        return this.name;
    }

    public Component getDisplayName() {
        return new TranslatableComponent("gameMode." + this.name);
    }

    /**
     * Configures the player capabilities based on the game type
     */
    public void updatePlayerAbilities(Abilities capabilities) {
        if (this == CREATIVE) {
            capabilities.mayfly = true;
            capabilities.instabuild = true;
            capabilities.invulnerable = true;
        } else if (this == SPECTATOR) {
            capabilities.mayfly = true;
            capabilities.instabuild = false;
            capabilities.invulnerable = true;
            capabilities.flying = true;
        } else {
            capabilities.mayfly = false;
            capabilities.instabuild = false;
            capabilities.invulnerable = false;
            capabilities.flying = false;
        }

        capabilities.mayBuild = !this.isBlockPlacingRestricted();
    }

    /**
     * Returns true if this is the ADVENTURE game type
     */
    public boolean isBlockPlacingRestricted() {
        return this == ADVENTURE || this == SPECTATOR;
    }

    /**
     * Returns true if this is the CREATIVE game type
     */
    public boolean isCreative() {
        return this == CREATIVE;
    }

    /**
     * Returns true if this is the SURVIVAL or ADVENTURE game type
     */
    public boolean isSurvival() {
        return this == SURVIVAL || this == ADVENTURE;
    }

    /**
     * Gets the game type by it's ID. Will be survival if none was found.
     */
    public static GameType byId(int id) {
        return byId(id, SURVIVAL);
    }

    public static GameType byId(int targetId, GameType fallback) {
        for (GameType gameType : values()) {
            if (gameType.id == targetId) {
                return gameType;
            }
        }

        return fallback;
    }

    /**
     * Gets the game type registered with the specified name. If no matches were found, survival will be returned.
     */
    public static GameType byName(String gamemodeName) {
        return byName(gamemodeName, SURVIVAL);
    }

    public static GameType byName(String targetName, GameType fallback) {
        for (GameType gameType : values()) {
            if (gameType.name.equals(targetName)) {
                return gameType;
            }
        }

        return fallback;
    }
}

