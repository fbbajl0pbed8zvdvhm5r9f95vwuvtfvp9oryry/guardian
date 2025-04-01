package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;

public record PlaceTemplateConfiguration(List<ResourceLocation> templates, Optional<Rotation> forcedRotation) implements FeatureConfiguration {
    public static final Codec<PlaceTemplateConfiguration> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                ResourceLocation.CODEC.listOf().fieldOf("template").forGetter(PlaceTemplateConfiguration::templates),
                Rotation.CODEC.optionalFieldOf("forced_rotation").forGetter(PlaceTemplateConfiguration::forcedRotation)
            )
            .apply(instance, PlaceTemplateConfiguration::new)
    );

    public PlaceTemplateConfiguration(List<ResourceLocation> list) {
        this(list, Optional.empty());
    }

    public PlaceTemplateConfiguration(List<ResourceLocation> list, Rotation rotation) {
        this(list, Optional.of(rotation));
    }
}

