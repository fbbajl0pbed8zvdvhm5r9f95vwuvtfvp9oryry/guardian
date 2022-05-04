package net.minecraft.world.entity.monster.warden;

import java.util.Arrays;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public enum AngerLevel {
    CALM(0, SoundEvents.WARDEN_AMBIENT, SoundEvents.WARDEN_LISTENING),
    AGITATED(40, SoundEvents.WARDEN_AGITATED, SoundEvents.WARDEN_LISTENING_ANGRY),
    ANGRY(80, SoundEvents.WARDEN_ANGRY, SoundEvents.WARDEN_LISTENING_ANGRY);

    private static final AngerLevel[] SORTED_LEVELS = (AngerLevel[])Util.make(values(), (angerLevels) -> {
        Arrays.sort(angerLevels, (angerLevel, angerLevel2) -> {
            return Integer.compare(angerLevel2.minimumAnger, angerLevel.minimumAnger);
        });
    });
    private final int minimumAnger;
    private final SoundEvent ambientSound;
    private final SoundEvent listeningSound;

    private AngerLevel(int i, SoundEvent soundEvent, SoundEvent soundEvent2) {
        this.minimumAnger = i;
        this.ambientSound = soundEvent;
        this.listeningSound = soundEvent2;
    }

    public int getMinimumAnger() {
        return this.minimumAnger;
    }

    public SoundEvent getAmbientSound() {
        return this.ambientSound;
    }

    public SoundEvent getListeningSound() {
        return this.listeningSound;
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

    public boolean isAngry() {
        return this == ANGRY;
    }
}

