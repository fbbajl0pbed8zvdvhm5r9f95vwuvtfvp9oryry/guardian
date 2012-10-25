package net.minecraft.world.level;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.GameMode;

public final class LevelInfo {
    private final long seed;
    private final GameMode field_4566;
    private final boolean structures;
    private final boolean hardcore;
    private final LevelGeneratorType generatorType;
    private boolean commands;
    private boolean bonusChest;
    private String generatorOptions = "";

    public LevelInfo(long var1, GameMode var3, boolean var4, boolean var5, LevelGeneratorType var6) {
        this.seed = var1;
        this.field_4566 = var3;
        this.structures = var4;
        this.hardcore = var5;
        this.generatorType = var6;
    }

    public LevelInfo(LevelProperties var1) {
        this(var1.getSeed(), var1.getGamemode(), var1.hasStructures(), var1.isHardcore(), var1.getGeneratorType());
    }

    public LevelInfo setBonusChest() {
        this.bonusChest = true;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public LevelInfo enableCommands() {
        this.commands = true;
        return this;
    }

    public LevelInfo setGeneratorOptions(String var1) {
        this.generatorOptions = var1;
        return this;
    }

    public boolean hasBonusChest() {
        return this.bonusChest;
    }

    public long getSeed() {
        return this.seed;
    }

    public GameMode method_3758() {
        return this.field_4566;
    }

    public boolean isHardcore() {
        return this.hardcore;
    }

    public boolean hasStructures() {
        return this.structures;
    }

    public LevelGeneratorType getGeneratorType() {
        return this.generatorType;
    }

    public boolean allowCommands() {
        return this.commands;
    }

    public static GameMode method_3754(int var0) {
        return GameMode.setGameModeWithId(var0);
    }

    public String getGeneratorOptions() {
        return this.generatorOptions;
    }
}

