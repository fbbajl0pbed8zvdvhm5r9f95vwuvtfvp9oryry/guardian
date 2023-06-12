package net.minecraft.client.sounds;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.SoundInstance;

/**
 * The SoundEventListener interface defines a listener for sound events.
 * Classes implementing this interface can be registered as listeners to receive notifications when a sound is played.
 */
@Environment(EnvType.CLIENT)
public interface SoundEventListener {
    /**
     * Called when a sound is played.
     * 
     * @param sound the sound instance being played
     * @param accessor the accessor for weighed sound events associated with the sound
     */
    void onPlaySound(SoundInstance sound, WeighedSoundEvents accessor);
}

