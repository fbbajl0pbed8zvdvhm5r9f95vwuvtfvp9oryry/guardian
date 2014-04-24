package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.world.gen.chunk.OverworldGeneratorOptions__Builder;

@Environment(EnvType.CLIENT)
class CustomizeWorldPresetsScreen__CustomWorldPreset {
    public String name;
    public Identifier iconLocation;
    public OverworldGeneratorOptions__Builder generatorOptions;

    public CustomizeWorldPresetsScreen__CustomWorldPreset(String var1, Identifier var2, OverworldGeneratorOptions__Builder var3) {
        this.name = var1;
        this.iconLocation = var2;
        this.generatorOptions = var3;
    }
}

