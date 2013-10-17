package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.system.SoundManager;

@Environment(EnvType.CLIENT)
class OptionsScreen__90763435 extends ButtonWidget {
    OptionsScreen__90763435(OptionsScreen var1, int var2, int var3, int var4, int var5, int var6, String var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.optionScreen = var1;
    }

    @Override
    public void playClickSound(SoundManager var1) {
        SoundPool var2 = var1.getRandom(SoundCategory.ANIMALS, SoundCategory.BLOCKS, SoundCategory.MOBS, SoundCategory.PLAYERS, SoundCategory.WEATHER);
        if (var2 != null) {
            var1.play(SimpleSoundInstance.of(var2.getLocation(), 0.5F));
        }
    }
}

