package com.mojang.realmsclient.util;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record WorldGenerationInfo(String seed, LevelType levelType, boolean generateStructures, Set<String> experiments) {
    public WorldGenerationInfo(String string, LevelType levelType, boolean bl, Set<String> set) {
        this.seed = string;
        this.levelType = levelType;
        this.generateStructures = bl;
        this.experiments = set;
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

    public Set<String> experiments() {
        return this.experiments;
    }
}

