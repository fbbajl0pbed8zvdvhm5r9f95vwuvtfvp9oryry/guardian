package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.system.SoundEngine;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;

@Environment(EnvType.CLIENT)
public class SoundPool implements SoundContainer<Sound> {
    private final List<SoundContainer<Sound>> containers = Lists.newArrayList();
    private final Random random = new Random();
    private final Identifier location;
    private final Text subtitle;

    public SoundPool(Identifier identifier, @Nullable String string) {
        this.location = identifier;
        this.subtitle = string == null ? null : new TranslatableText(string);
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
                    return soundContainer.get();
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

    @Nullable
    public Text getSubtitle() {
        return this.subtitle;
    }

    @Override
    public void m_01898177(SoundEngine soundEngine) {
        for (SoundContainer<Sound> soundContainer : this.containers) {
            soundContainer.m_01898177(soundEngine);
        }
    }
}

