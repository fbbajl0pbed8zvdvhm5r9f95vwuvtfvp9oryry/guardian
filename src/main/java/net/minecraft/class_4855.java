package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.WeightedSoundSet;
import net.minecraft.client.sound.class_1897;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_4855 implements SoundContainer {
    final Identifier field_22388;

    class_4855(SoundManager var1, String var2, class_1897 var3) {
        this.field_22391 = var1;
        this.field_22389 = var2;
        this.field_22390 = var3;
        this.field_22388 = new Identifier(this.field_22389, this.field_22390.method_7059());
    }

    @Override
    public int getWeight() {
        WeightedSoundSet var1 = (WeightedSoundSet)SoundManager.method_7123(this.field_22391).get(this.field_22388);
        return var1 == null ? 0 : var1.getWeight();
    }

    public Sound getSound() {
        WeightedSoundSet var1 = (WeightedSoundSet)SoundManager.method_7123(this.field_22391).get(this.field_22388);
        return var1 == null ? SoundManager.MISSING_SOUND : var1.getSound();
    }
}

