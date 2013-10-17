package net.minecraft.client.sound.system;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.client.sound.SoundList__Sound;
import net.minecraft.client.sound.SoundPool;

@Environment(EnvType.CLIENT)
class SoundManager__38726288 implements SoundContainer {
    final Identifier id;

    SoundManager__38726288(SoundManager var1, String var2, SoundList__Sound var3) {
        this.manager = var1;
        this.namespace = var2;
        this.entry = var3;
        this.id = new Identifier(this.namespace, this.entry.getName());
    }

    @Override
    public int getWeight() {
        SoundPool var1 = (SoundPool)SoundManager.m_70314374(this.manager).get(this.id);
        return var1 == null ? 0 : var1.getWeight();
    }

    public Sound get() {
        SoundPool var1 = (SoundPool)SoundManager.m_70314374(this.manager).get(this.id);
        return var1 == null ? SoundManager.MISSING_SOUND : var1.get();
    }
}

