package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1901;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class GuardianAttackSoundInstance extends MovingSoundInstance {
    private final GuardianEntity field_11342;

    public GuardianAttackSoundInstance(GuardianEntity var1) {
        super(new Identifier("minecraft:mob.guardian.attack"));
        this.field_11342 = var1;
        this.field_8143 = class_1901.NONE;
        this.repeat = true;
        this.repeatDelay = 0;
    }

    @Override
    public void tick() {
        if (!this.field_11342.removed && this.field_11342.hasBeamTarget()) {
            this.x = (float)this.field_11342.x;
            this.y = (float)this.field_11342.y;
            this.z = (float)this.field_11342.z;
            float var1 = this.field_11342.getBeamProgress(0.0F);
            this.volume = 0.0F + 1.0F * var1 * var1;
            this.pitch = 0.7F + 0.5F * var1;
        } else {
            this.done = true;
        }
    }
}

