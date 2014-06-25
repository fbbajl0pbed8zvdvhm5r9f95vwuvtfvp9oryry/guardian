package net.minecraft.client.sound.instance;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.GuardianEntity;

@Environment(EnvType.CLIENT)
public class GuardianAttackSoundInstance extends AbstractTickableSoundInstance {
    private final GuardianEntity guardian;

    public GuardianAttackSoundInstance(GuardianEntity var1) {
        super(new Identifier("minecraft:mob.guardian.attack"));
        this.guardian = var1;
        this.attenuation = SoundInstance__Attenuation.NONE;
        this.looping = true;
        this.period = 0;
    }

    @Override
    public void tick() {
        if (!this.guardian.removed && this.guardian.hasBeamTarget()) {
            this.x = (float)this.guardian.x;
            this.y = (float)this.guardian.y;
            this.z = (float)this.guardian.z;
            float var1 = this.guardian.getBeamProgress(0.0F);
            this.volume = 0.0F + 1.0F * var1 * var1;
            this.pitch = 0.7F + 0.5F * var1;
        } else {
            this.done = true;
        }
    }
}

