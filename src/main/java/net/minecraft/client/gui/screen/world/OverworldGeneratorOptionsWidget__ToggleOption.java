package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OverworldGeneratorOptionsWidget__ToggleOption extends OverworldGeneratorOptionsWidget__GeneratorOption {
    private final boolean defaultValue;

    public OverworldGeneratorOptionsWidget__ToggleOption(int var1, String var2, boolean var3, boolean var4) {
        super(var1, var2, var3);
        this.defaultValue = var4;
    }

    public boolean getDefaultValue() {
        return this.defaultValue;
    }
}

