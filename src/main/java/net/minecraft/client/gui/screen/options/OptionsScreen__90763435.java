package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.SoundEngine;

@Environment(EnvType.CLIENT)
class OptionsScreen__90763435 extends ButtonWidget {
    OptionsScreen__90763435(OptionsScreen var1, int var2, int var3, int var4, int var5, int var6, String var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.optionScreen = var1;
    }

    @Override
    public void playClickSound(SoundEngine var1) {
        var1.playRandom();
    }
}

