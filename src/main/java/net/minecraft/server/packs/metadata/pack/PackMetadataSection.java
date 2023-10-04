package net.minecraft.server.packs.metadata.pack;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.InclusiveRange;

public record PackMetadataSection(Component description, int packFormat, Optional<InclusiveRange<Integer>> supportedFormats) {
    public static final Codec<PackMetadataSection> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ComponentSerialization.CODEC.fieldOf("description").forGetter(PackMetadataSection::description), Codec.INT.fieldOf("pack_format").forGetter(PackMetadataSection::packFormat), InclusiveRange.codec(Codec.INT).optionalFieldOf("supported_formats").forGetter(PackMetadataSection::supportedFormats)).apply(instance, (Function3)(PackMetadataSection::new));
    });
    public static final MetadataSectionType<PackMetadataSection> TYPE;

    public PackMetadataSection(Component component, int i, Optional<InclusiveRange<Integer>> optional) {
        this.description = component;
        this.packFormat = i;
        this.supportedFormats = optional;
    }

    public Component description() {
        return this.description;
    }

    public int packFormat() {
        return this.packFormat;
    }

    public Optional<InclusiveRange<Integer>> supportedFormats() {
        return this.supportedFormats;
    }

    static {
        TYPE = MetadataSectionType.fromCodec("pack", CODEC);
    }
}

