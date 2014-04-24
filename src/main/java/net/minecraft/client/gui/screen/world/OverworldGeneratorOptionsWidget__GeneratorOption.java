package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OverworldGeneratorOptionsWidget__GeneratorOption {
    private final int id;
    private final String message;
    private final boolean visible;

    public OverworldGeneratorOptionsWidget__GeneratorOption(int var1, String var2, boolean var3) {
        this.id = var1;
        this.message = var2;
        this.visible = var3;
    }

    public int getId() {
        return this.id;
    }

    public String getMessage() {
        return this.message;
    }

    public boolean isVisible() {
        return this.visible;
    }
}

