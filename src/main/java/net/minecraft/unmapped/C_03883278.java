package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.instance.AbstractTickableSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

@Environment(EnvType.CLIENT)
public class C_03883278 extends AbstractTickableSoundInstance {
    private final Entity f_69678175;

    public C_03883278(SoundEvent soundEvent, SoundCategory soundCategory, Entity entity) {
        this(soundEvent, soundCategory, 1.0F, 1.0F, entity);
    }

    public C_03883278(SoundEvent soundEvent, SoundCategory soundCategory, float f, float g, Entity entity) {
        super(soundEvent, soundCategory);
        this.pitch = f;
        this.volume = g;
        this.f_69678175 = entity;
        this.x = (float)this.f_69678175.x;
        this.y = (float)this.f_69678175.y;
        this.z = (float)this.f_69678175.z;
    }

    @Override
    public void m_65302345() {
        if (this.f_69678175.removed) {
            this.done = true;
        } else {
            this.x = (float)this.f_69678175.x;
            this.y = (float)this.f_69678175.y;
            this.z = (float)this.f_69678175.z;
        }
    }
}

