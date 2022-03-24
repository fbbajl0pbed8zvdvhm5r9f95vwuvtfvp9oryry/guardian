package net.minecraft.world.entity.monster.warden;

import java.util.Arrays;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum AngerLevel {
    CALM(0, SoundEvents.WARDEN_AMBIENT),
    AGITATED(40, SoundEvents.WARDEN_AGITATED),
    ANGRY(80, SoundEvents.WARDEN_ANGRY);

    private static final AngerLevel[] SORTED_LEVELS = (AngerLevel[])Util.make(values(), (angerLevels) -> {
        Arrays.sort(angerLevels, (angerLevel, angerLevel2) -> {
            return Integer.compare(angerLevel2.minimumAnger, angerLevel.minimumAnger);
        });
    });
    private final int minimumAnger;
    private final SoundEvent ambientSound;

    private AngerLevel(int i, SoundEvent soundEvent) {
        this.minimumAnger = i;
        this.ambientSound = soundEvent;
    }

    public int getMinimumAnger() {
        return this.minimumAnger;
    }

    public SoundEvent getAmbientSound() {
        return this.ambientSound;
    }

    public static AngerLevel byAnger(int i) {
        AngerLevel[] var1 = SORTED_LEVELS;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            AngerLevel angerLevel = var1[var3];
            if (i >= angerLevel.minimumAnger) {
                return angerLevel;
            }
        }

        return CALM;
    }
}

