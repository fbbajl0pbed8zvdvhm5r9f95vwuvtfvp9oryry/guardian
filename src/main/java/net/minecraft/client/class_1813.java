package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.SettingsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.WeightedSoundSet;

@Environment(EnvType.CLIENT)
class class_1813 extends ButtonWidget {
    class_1813(SettingsScreen var1, int var2, int var3, int var4, int var5, int var6, String var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.field_7764 = var1;
    }

    @Override
    public void playDownSound(SoundManager var1) {
        WeightedSoundSet var2 = var1.getSoundSet(SoundCategory.ANIMALS, SoundCategory.BLOCKS, SoundCategory.MOBS, SoundCategory.PLAYERS, SoundCategory.WEATHER);
        if (var2 != null) {
            var1.play(PositionedSoundInstance.master(var2.getIdentifier(), 0.5F));
        }
    }
}

