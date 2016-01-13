package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.world.gen.WorldGeneratorType;

public final class WorldSettings {
    private final long seed;
    private final WorldSettings.GameMode gameMode;
    private final boolean generateStructures;
    private final boolean hardcore;
    private final WorldGeneratorType generatorType;
    private boolean allowCommands;
    private boolean generateBonusChest;
    private String generatorOptions = "";

    public WorldSettings(long l, WorldSettings.GameMode gameMode, boolean bl, boolean bl2, WorldGeneratorType worldGeneratorType) {
        this.seed = l;
        this.gameMode = gameMode;
        this.generateStructures = bl;
        this.hardcore = bl2;
        this.generatorType = worldGeneratorType;
    }

    public WorldSettings(WorldData worldData) {
        this(worldData.getSeed(), worldData.getDefaultGamemode(), worldData.allowStructures(), worldData.isHardcore(), worldData.getGeneratorType());
    }

    public WorldSettings enableBonusChest() {
        this.generateBonusChest = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public WorldSettings enableCommands() {
        this.allowCommands = true;
        return this;
    }

    public WorldSettings setGeneratorOptions(String string) {
        this.generatorOptions = string;
        return this;
    }

    public boolean generateBonusChest() {
        return this.generateBonusChest;
    }

    public long getSeed() {
        return this.seed;
    }

    public WorldSettings.GameMode getGameMode() {
        return this.gameMode;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public boolean allowStructures() {
        return this.generateStructures;
    }

    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }

    public boolean allowCommands() {
        return this.allowCommands;
    }

    public static WorldSettings.GameMode getGameModeById(int i) {
        return WorldSettings.GameMode.byId(i);
    }

    public String getGeneratorOptions() {
        return this.generatorOptions;
    }

    public enum GameMode {
        NOT_SET(-1, "", ""),
        SURVIVAL(0, "survival", "s"),
        CREATIVE(1, "creative", "c"),
        ADVENTURE(2, "adventure", "a"),
        SPECTATOR(3, "spectator", "sp");

        int id;
        String key;
        String shortId;

        GameMode(int i, String string, String string2) {
            this.id = i;
            this.key = string;
            this.shortId = string2;
        }

        public int getId() {
            return this.id;
        }

        public String getKey() {
            return this.key;
        }

        public void apply(PlayerAbilities playerAbilities) {
            if (this == CREATIVE) {
                playerAbilities.canFly = true;
                playerAbilities.creativeMode = true;
                playerAbilities.invulnerable = true;
            } else if (this == SPECTATOR) {
                playerAbilities.canFly = true;
                playerAbilities.creativeMode = false;
                playerAbilities.invulnerable = true;
                playerAbilities.flying = true;
            } else {
                playerAbilities.canFly = false;
                playerAbilities.creativeMode = false;
                playerAbilities.invulnerable = false;
                playerAbilities.flying = false;
            }

            playerAbilities.canModifyWorld = !this.restrictsWorldModification();
        }

        public boolean restrictsWorldModification() {
            return this == ADVENTURE || this == SPECTATOR;
        }

        public boolean isCreative() {
            return this == CREATIVE;
        }

        public boolean isSurvival() {
            return this == SURVIVAL || this == ADVENTURE;
        }

        public static WorldSettings.GameMode byId(int i) {
            return byIdOrDefault(i, SURVIVAL);
        }

        public static WorldSettings.GameMode byIdOrDefault(int i, WorldSettings.GameMode gameMode) {
            for (WorldSettings.GameMode gameMode2 : values()) {
                if (gameMode2.id == i) {
                    return gameMode2;
                }
            }

            return gameMode;
        }

        @Environment(EnvType.CLIENT)
        public static WorldSettings.GameMode byKey(String string) {
            return byKeyOrDefault(string, SURVIVAL);
        }

        public static WorldSettings.GameMode byKeyOrDefault(String string, WorldSettings.GameMode gameMode) {
            for (WorldSettings.GameMode gameMode2 : values()) {
                if (gameMode2.key.equals(string) || gameMode2.shortId.equals(string)) {
                    return gameMode2;
                }
            }

            return gameMode;
        }
    }
}

