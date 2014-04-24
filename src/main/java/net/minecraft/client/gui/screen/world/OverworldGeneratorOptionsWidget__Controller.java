package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface OverworldGeneratorOptionsWidget__Controller {
    void setValue(int i, boolean bl);

    void setValue(int i, float f);

    void setValue(int i, String string);
}

