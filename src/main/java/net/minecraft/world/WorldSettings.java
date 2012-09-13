package net.minecraft.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.gen.WorldGeneratorType;

public final class WorldSettings {
    private final long seed;
    private final WorldSettings__GameMode gameMode;
    private final boolean generateStructures;
    private final boolean hardcore;
    private final WorldGeneratorType generatorType;
    private boolean allowCommands;
    private boolean generateBonusChest;
    private String generatorOptions = "";

    public WorldSettings(long var1, WorldSettings__GameMode var3, boolean var4, boolean var5, WorldGeneratorType var6) {
        this.seed = var1;
        this.gameMode = var3;
        this.generateStructures = var4;
        this.hardcore = var5;
        this.generatorType = var6;
    }

    public WorldSettings(WorldData var1) {
        this(var1.getSeed(), var1.getDefaultGamemode(), var1.allowStructures(), var1.isHardcore(), var1.getGeneratorType());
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

    @Environment(EnvType.CLIENT)
    public WorldSettings setGeneratorOptions(String var1) {
        this.generatorOptions = var1;
        return this;
    }

    public boolean generateBonusChest() {
        return this.generateBonusChest;
    }

    public long getSeed() {
        return this.seed;
    }

    public WorldSettings__GameMode getGameMode() {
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

    public static WorldSettings__GameMode getGameModeById(int var0) {
        return WorldSettings__GameMode.byId(var0);
    }

    public String getGeneratorOptions() {
        return this.generatorOptions;
    }
}

