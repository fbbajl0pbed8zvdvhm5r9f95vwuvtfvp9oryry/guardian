package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.instance.AbstractTickableSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

@Environment(EnvType.CLIENT)
public class C_5766722 extends AbstractTickableSoundInstance {
    private final Entity f_0176269;

    public C_5766722(SoundEvent soundEvent, SoundCategory soundCategory, Entity entity) {
        this(soundEvent, soundCategory, 1.0F, 1.0F, entity);
    }

    public C_5766722(SoundEvent soundEvent, SoundCategory soundCategory, float f, float g, Entity entity) {
        super(soundEvent, soundCategory);
        this.pitch = f;
        this.volume = g;
        this.f_0176269 = entity;
        this.x = (float)this.f_0176269.x;
        this.y = (float)this.f_0176269.y;
        this.z = (float)this.f_0176269.z;
    }

    @Override
    public void m_1976244() {
        if (this.f_0176269.removed) {
            this.done = true;
        } else {
            this.x = (float)this.f_0176269.x;
            this.y = (float)this.f_0176269.y;
            this.z = (float)this.f_0176269.z;
        }
    }
}

