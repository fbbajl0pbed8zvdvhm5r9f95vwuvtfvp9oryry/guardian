package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OverworldGeneratorOptionsWidget__NumberOption extends OverworldGeneratorOptionsWidget__GeneratorOption {
    private final GeneratorOptionSlider__ValueFormatter formatter;
    private final float min;
    private final float max;
    private final float defaultValue;

    public OverworldGeneratorOptionsWidget__NumberOption(
        int var1, String var2, boolean var3, GeneratorOptionSlider__ValueFormatter var4, float var5, float var6, float var7
    ) {
        super(var1, var2, var3);
        this.formatter = var4;
        this.min = var5;
        this.max = var6;
        this.defaultValue = var7;
    }

    public GeneratorOptionSlider__ValueFormatter getFormatter() {
        return this.formatter;
    }

    public float getMin() {
        return this.min;
    }

    public float getMax() {
        return this.max;
    }

    public float getDefaultValue() {
        return this.defaultValue;
    }
}

