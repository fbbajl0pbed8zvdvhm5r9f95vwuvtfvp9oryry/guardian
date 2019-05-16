package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

@Environment(EnvType.CLIENT)
public class GuardianAttackSoundInstance extends AbstractTickableSoundInstance {
    private final GuardianEntity guardian;

    public GuardianAttackSoundInstance(GuardianEntity guardianEntity) {
        super(SoundEvents.ENTITY_GUARDIAN_ATTACK, SoundCategory.MOBS);
        this.guardian = guardianEntity;
        this.attenuation = SoundInstance.Attenuation.NONE;
        this.looping = true;
        this.period = 0;
    }

    @Override
    public void m_65302345() {
        if (!this.guardian.removed && this.guardian.getAttackTarget() == null) {
            this.x = (float)this.guardian.x;
            this.y = (float)this.guardian.y;
            this.z = (float)this.guardian.z;
            float f = this.guardian.getBeamProgress(0.0F);
            this.pitch = 0.0F + 1.0F * f * f;
            this.volume = 0.7F + 0.5F * f;
        } else {
            this.done = true;
        }
    }
}

