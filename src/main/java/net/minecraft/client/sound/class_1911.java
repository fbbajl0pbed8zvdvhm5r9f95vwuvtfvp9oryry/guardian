package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_1911 implements SoundContainer {
    final Identifier field_8219;

    class_1911(SoundManager var1, String var2, class_1897 var3) {
        this.field_8222 = var1;
        this.field_8220 = var2;
        this.field_8221 = var3;
        this.field_8219 = new Identifier(this.field_8220, this.field_8221.method_7059());
    }

    @Override
    public int getWeight() {
        WeightedSoundSet var1 = (WeightedSoundSet)SoundManager.method_7123(this.field_8222).get(this.field_8219);
        return var1 == null ? 0 : var1.getWeight();
    }

    public Sound getSound() {
        WeightedSoundSet var1 = (WeightedSoundSet)SoundManager.method_7123(this.field_8222).get(this.field_8219);
        return var1 == null ? SoundManager.MISSING_SOUND : var1.getSound();
    }
}

