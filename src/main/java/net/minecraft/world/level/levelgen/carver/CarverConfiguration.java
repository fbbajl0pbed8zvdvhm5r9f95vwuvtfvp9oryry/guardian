package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.configurations.ProbabilityFeatureConfiguration;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class CarverConfiguration extends ProbabilityFeatureConfiguration {
    public static final MapCodec<CarverConfiguration> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter((carverConfiguration) -> {
            return carverConfiguration.probability;
        }), HeightProvider.CODEC.fieldOf("y").forGetter((carverConfiguration) -> {
            return carverConfiguration.y;
        }), FloatProvider.CODEC.fieldOf("yScale").forGetter((carverConfiguration) -> {
            return carverConfiguration.yScale;
        }), VerticalAnchor.CODEC.fieldOf("lava_level").forGetter((carverConfiguration) -> {
            return carverConfiguration.lavaLevel;
        }), CarverDebugSettings.CODEC.optionalFieldOf("debug_settings", CarverDebugSettings.DEFAULT).forGetter((carverConfiguration) -> {
            return carverConfiguration.debugSettings;
        }), RegistryCodecs.homogeneousList(Registries.BLOCK).fieldOf("replaceable").forGetter((carverConfiguration) -> {
            return carverConfiguration.replaceable;
        })).apply(instance, (Function6)(CarverConfiguration::new));
    });
    public final HeightProvider y;
    public final FloatProvider yScale;
    public final VerticalAnchor lavaLevel;
    public final CarverDebugSettings debugSettings;
    public final HolderSet<Block> replaceable;

    public CarverConfiguration(float f, HeightProvider heightProvider, FloatProvider floatProvider, VerticalAnchor verticalAnchor, CarverDebugSettings carverDebugSettings, HolderSet<Block> holderSet) {
        super(f);
        this.y = heightProvider;
        this.yScale = floatProvider;
        this.lavaLevel = verticalAnchor;
        this.debugSettings = carverDebugSettings;
        this.replaceable = holderSet;
    }
}

