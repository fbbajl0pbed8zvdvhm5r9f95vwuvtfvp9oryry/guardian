package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class PointedDripstoneConfiguration implements FeatureConfiguration {
    public static final Codec<PointedDripstoneConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.floatRange(0.0F, 1.0F).fieldOf("chance_of_taller_dripstone").orElse(0.2F).forGetter((pointedDripstoneConfiguration) -> {
            return pointedDripstoneConfiguration.chanceOfTallerDripstone;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("chance_of_directional_spread").orElse(0.7F).forGetter((pointedDripstoneConfiguration) -> {
            return pointedDripstoneConfiguration.chanceOfDirectionalSpread;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("chance_of_spread_radius2").orElse(0.5F).forGetter((pointedDripstoneConfiguration) -> {
            return pointedDripstoneConfiguration.chanceOfSpreadRadius2;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("chance_of_spread_radius3").orElse(0.5F).forGetter((pointedDripstoneConfiguration) -> {
            return pointedDripstoneConfiguration.chanceOfSpreadRadius3;
        })).apply(instance, (Function4)(PointedDripstoneConfiguration::new));
    });
    public final float chanceOfTallerDripstone;
    public final float chanceOfDirectionalSpread;
    public final float chanceOfSpreadRadius2;
    public final float chanceOfSpreadRadius3;

    public PointedDripstoneConfiguration(float f, float g, float h, float i) {
        this.chanceOfTallerDripstone = f;
        this.chanceOfDirectionalSpread = g;
        this.chanceOfSpreadRadius2 = h;
        this.chanceOfSpreadRadius3 = i;
    }
}

