package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class SoundPool implements SoundContainer<SoundEvent> {
    private final List<SoundContainer<SoundEvent>> containers = Lists.newArrayList();
    private final Random random = new Random();
    private final Identifier location;
    private final SoundCategory category;
    private final Text subtitle;
    private final double volumeMultiplier;
    private final double pitchMultiplier;

    public SoundPool(Identifier identifier, double d, double e, SoundCategory soundCategory, String string) {
        this.location = identifier;
        this.pitchMultiplier = e;
        this.volumeMultiplier = d;
        this.category = soundCategory;
        this.subtitle = string == null ? null : new TranslatableText(string);
    }

    @Override
    public int getWeight() {
        int i = 0;

        for (SoundContainer<SoundEvent> soundContainer : this.containers) {
            i += soundContainer.getWeight();
        }

        return i;
    }

    public SoundEvent get() {
        int i = this.getWeight();
        if (!this.containers.isEmpty() && i != 0) {
            int j = this.random.nextInt(i);

            for (SoundContainer<SoundEvent> soundContainer : this.containers) {
                j -= soundContainer.getWeight();
                if (j < 0) {
                    return soundContainer.get();
                }
            }

            return SoundManager.MISSING_SOUND;
        } else {
            return SoundManager.MISSING_SOUND;
        }
    }

    public void add(SoundContainer<SoundEvent> soundContainer) {
        this.containers.add(soundContainer);
    }

    public Identifier getLocation() {
        return this.location;
    }

    public SoundCategory getCategory() {
        return this.category;
    }

    public Text getSubtitle() {
        return this.subtitle;
    }
}

