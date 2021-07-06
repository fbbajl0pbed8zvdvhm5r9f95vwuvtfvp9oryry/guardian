package com.mojang.realmsclient.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

@Environment(EnvType.CLIENT)
public enum LevelType {
    DEFAULT(0, new TranslatableComponent("generator.default")),
    FLAT(1, new TranslatableComponent("generator.flat")),
    LARGE_BIOMES(2, new TranslatableComponent("generator.large_biomes")),
    AMPLIFIED(3, new TranslatableComponent("generator.amplified"));

    private final int index;
    private final Component name;

    LevelType(int index, Component name) {
        this.index = index;
        this.name = name;
    }

    public Component getName() {
        return this.name;
    }

    public int getDtoIndex() {
        return this.index;
    }
}

