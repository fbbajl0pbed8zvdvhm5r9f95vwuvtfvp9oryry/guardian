package com.mojang.realmsclient.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record WorldGenerationInfo(String seed, LevelType levelType, boolean generateStructures) {
    public WorldGenerationInfo(String string, LevelType levelType, boolean bl) {
        this.seed = string;
        this.levelType = levelType;
        this.generateStructures = bl;
    }

    public String seed() {
        return this.seed;
    }

    public LevelType levelType() {
        return this.levelType;
    }

    public boolean generateStructures() {
        return this.generateStructures;
    }
}

