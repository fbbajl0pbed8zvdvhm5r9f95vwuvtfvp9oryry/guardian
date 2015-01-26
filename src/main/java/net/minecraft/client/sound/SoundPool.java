package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SoundPool implements SoundContainer<Sound> {
    private final List<SoundContainer<Sound>> containers = Lists.newArrayList();
    private final Random random = new Random();
    private final Identifier location;
    private final SoundCategory category;
    private double volumeMultiplier;
    private double pitchMultiplier;

    public SoundPool(Identifier identifier, double d, double e, SoundCategory soundCategory) {
        this.location = identifier;
        this.pitchMultiplier = e;
        this.volumeMultiplier = d;
        this.category = soundCategory;
    }

    @Override
    public int getWeight() {
        int i = 0;

        for (SoundContainer<Sound> soundContainer : this.containers) {
            i += soundContainer.getWeight();
        }

        return i;
    }

    public Sound get() {
        int i = this.getWeight();
        if (!this.containers.isEmpty() && i != 0) {
            int j = this.random.nextInt(i);

            for (SoundContainer<Sound> soundContainer : this.containers) {
                j -= soundContainer.getWeight();
                if (j < 0) {
                    Sound sound = soundContainer.get();
                    sound.setVolume(sound.getVolume() * this.volumeMultiplier);
                    sound.setPitch(sound.getPitch() * this.pitchMultiplier);
                    return sound;
                }
            }

            return SoundManager.MISSING_SOUND;
        } else {
            return SoundManager.MISSING_SOUND;
        }
    }

    public void add(SoundContainer<Sound> soundContainer) {
        this.containers.add(soundContainer);
    }

    public Identifier getLocation() {
        return this.location;
    }

    public SoundCategory getCategory() {
        return this.category;
    }
}

