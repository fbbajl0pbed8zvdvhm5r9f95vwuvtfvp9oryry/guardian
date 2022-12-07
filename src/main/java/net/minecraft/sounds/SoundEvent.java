package net.minecraft.sounds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.ResourceLocation;

public class SoundEvent {
    public static final Codec<SoundEvent> DIRECT_CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ResourceLocation.CODEC.fieldOf("sound_id").forGetter(SoundEvent::getLocation),
                Codec.FLOAT.optionalFieldOf("range").forGetter(SoundEvent::fixedRange)
            )
            .apply(instance, SoundEvent::create)
    );
    public static final Codec<Holder<SoundEvent>> CODEC = RegistryFileCodec.create(Registries.SOUND_EVENT, DIRECT_CODEC);
    private static final float DEFAULT_RANGE = 16.0F;
    private final ResourceLocation location;
    private final float range;
    private final boolean newSystem;

    private static SoundEvent create(ResourceLocation location, Optional<Float> range) {
        return range.<SoundEvent>map(r -> createFixedRangeEvent(location, r)).orElseGet(() -> createVariableRangeEvent(location));
    }

    public static SoundEvent createVariableRangeEvent(ResourceLocation location) {
        return new SoundEvent(location, 16.0F, false);
    }

    public static SoundEvent createFixedRangeEvent(ResourceLocation location, float range) {
        return new SoundEvent(location, range, true);
    }

    private SoundEvent(ResourceLocation location, float range, boolean newSystem) {
        this.location = location;
        this.range = range;
        this.newSystem = newSystem;
    }

    public ResourceLocation getLocation() {
        return this.location;
    }

    public float getRange(float volume) {
        if (this.newSystem) {
            return this.range;
        } else {
            return volume > 1.0F ? 16.0F * volume : 16.0F;
        }
    }

    private Optional<Float> fixedRange() {
        return this.newSystem ? Optional.of(this.range) : Optional.empty();
    }

    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(this.location);
        buffer.writeOptional(this.fixedRange(), FriendlyByteBuf::writeFloat);
    }

    public static SoundEvent readFromNetwork(FriendlyByteBuf buffer) {
        ResourceLocation resourceLocation = buffer.readResourceLocation();
        Optional<Float> optional = buffer.readOptional(FriendlyByteBuf::readFloat);
        return create(resourceLocation, optional);
    }
}

