package net.minecraft.sounds;

import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;

public class SoundEvent {
    public static final Codec<SoundEvent> CODEC;
    private final ResourceLocation location;

    public SoundEvent(ResourceLocation resourceLocation) {
        this.location = resourceLocation;
    }

    public ResourceLocation getLocation() {
        return this.location;
    }

    static {
        CODEC = ResourceLocation.CODEC.xmap(SoundEvent::new, (soundEvent) -> {
            return soundEvent.location;
        });
    }
}

