package net.minecraft.server.packs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

public record FeatureFlagsMetadataSection(FeatureFlagSet flags) {
    private static final Codec<FeatureFlagsMetadataSection> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(FeatureFlags.CODEC.fieldOf("enabled").forGetter(FeatureFlagsMetadataSection::flags)).apply(instance, (Function)(FeatureFlagsMetadataSection::new));
    });
    public static final MetadataSectionType<FeatureFlagsMetadataSection> TYPE;

    public FeatureFlagsMetadataSection(FeatureFlagSet featureFlagSet) {
        this.flags = featureFlagSet;
    }

    public FeatureFlagSet flags() {
        return this.flags;
    }

    static {
        TYPE = MetadataSectionType.fromCodec("features", CODEC);
    }
}

