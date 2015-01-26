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
        NOT_SET(-1, ""),
        SURVIVAL(0, "survival"),
        CREATIVE(1, "creative"),
        ADVENTURE(2, "adventure"),
        SPECTATOR(3, "spectator");

        int id;
        String key;

        GameMode(int i, String string) {
            this.id = i;
            this.key = string;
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
            for (WorldSettings.GameMode gameMode : values()) {
                if (gameMode.id == i) {
                    return gameMode;
                }
            }

            return SURVIVAL;
        }

        @Environment(EnvType.CLIENT)
        public static WorldSettings.GameMode byKey(String string) {
            for (WorldSettings.GameMode gameMode : values()) {
                if (gameMode.key.equals(string)) {
                    return gameMode;
                }
            }

            return SURVIVAL;
        }
    }
}

