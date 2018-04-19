package net.minecraft.world;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.gen.WorldGeneratorType;

public final class WorldSettings {
    private final long seed;
    private final GameMode gameMode;
    private final boolean generateStructures;
    private final boolean hardcore;
    private final WorldGeneratorType generatorType;
    private boolean allowCommands;
    private boolean generateBonusChest;
    private JsonElement generatorOptions = new JsonObject();

    public WorldSettings(long l, GameMode gameMode, boolean bl, boolean bl2, WorldGeneratorType worldGeneratorType) {
        this.seed = l;
        this.gameMode = gameMode;
        this.generateStructures = bl;
        this.hardcore = bl2;
        this.generatorType = worldGeneratorType;
    }

    public WorldSettings(WorldData worldData) {
        this(worldData.getSeed(), worldData.getDefaultGameMode(), worldData.allowStructures(), worldData.isHardcore(), worldData.getGeneratorType());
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

    public WorldSettings setGeneratorOptions(JsonElement jsonElement) {
        this.generatorOptions = jsonElement;
        return this;
    }

    public boolean generateBonusChest() {
        return this.generateBonusChest;
    }

    public long getSeed() {
        return this.seed;
    }

    public GameMode getGameMode() {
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

    public static GameMode getGameMode(int i) {
        return GameMode.byId(i);
    }

    public JsonElement getGeneratorOptions() {
        return this.generatorOptions;
    }
}

