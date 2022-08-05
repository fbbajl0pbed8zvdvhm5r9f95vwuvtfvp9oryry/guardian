package net.minecraft.client.sounds;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class WeighedSoundEvents implements Weighted<Sound> {
    private final List<Weighted<Sound>> list = Lists.newArrayList();
    private final RandomSource random = RandomSource.create();
    private final ResourceLocation location;
    @Nullable
    private final Component subtitle;

    public WeighedSoundEvents(ResourceLocation location, @Nullable String subtitleKey) {
        this.location = location;
        this.subtitle = subtitleKey == null ? null : Component.translatable(subtitleKey);
    }

    @Override
    public int getWeight() {
        int i = 0;

        for (Weighted<Sound> weighted : this.list) {
            i += weighted.getWeight();
        }

        return i;
    }

    public Sound getSound(RandomSource randomSource) {
        int i = this.getWeight();
        if (!this.list.isEmpty() && i != 0) {
            int j = randomSource.nextInt(i);

            for (Weighted<Sound> weighted : this.list) {
                j -= weighted.getWeight();
                if (j < 0) {
                    return weighted.getSound(randomSource);
                }
            }

            return SoundManager.EMPTY_SOUND;
        } else {
            return SoundManager.EMPTY_SOUND;
        }
    }

    public void addSound(Weighted<Sound> accessor) {
        this.list.add(accessor);
    }

    public ResourceLocation getResourceLocation() {
        return this.location;
    }

    @Nullable
    public Component getSubtitle() {
        return this.subtitle;
    }

    @Override
    public void preloadIfRequired(SoundEngine engine) {
        for (Weighted<Sound> weighted : this.list) {
            weighted.preloadIfRequired(engine);
        }
    }
}

