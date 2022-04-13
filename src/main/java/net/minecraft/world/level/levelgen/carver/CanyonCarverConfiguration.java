package net.minecraft.world.level.levelgen.carver;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public class CanyonCarverConfiguration extends CarverConfiguration {
    public static final Codec<CanyonCarverConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(CarverConfiguration.CODEC.forGetter((canyonCarverConfiguration) -> {
            return canyonCarverConfiguration;
        }), FloatProvider.CODEC.fieldOf("vertical_rotation").forGetter((canyonCarverConfiguration) -> {
            return canyonCarverConfiguration.verticalRotation;
        }), CanyonCarverConfiguration.CanyonShapeConfiguration.CODEC.fieldOf("shape").forGetter((canyonCarverConfiguration) -> {
            return canyonCarverConfiguration.shape;
        })).apply(instance, (Function3)(CanyonCarverConfiguration::new));
    });
    public final FloatProvider verticalRotation;
    public final CanyonShapeConfiguration shape;

    public CanyonCarverConfiguration(float f, HeightProvider heightProvider, FloatProvider floatProvider, VerticalAnchor verticalAnchor, CarverDebugSettings carverDebugSettings, HolderSet<Block> holderSet, FloatProvider floatProvider2, CanyonShapeConfiguration canyonShapeConfiguration) {
        super(f, heightProvider, floatProvider, verticalAnchor, carverDebugSettings, holderSet);
        this.verticalRotation = floatProvider2;
        this.shape = canyonShapeConfiguration;
    }

    public CanyonCarverConfiguration(CarverConfiguration carverConfiguration, FloatProvider floatProvider, CanyonShapeConfiguration canyonShapeConfiguration) {
        this(carverConfiguration.probability, carverConfiguration.y, carverConfiguration.yScale, carverConfiguration.lavaLevel, carverConfiguration.debugSettings, carverConfiguration.replaceable, floatProvider, canyonShapeConfiguration);
    }

    public static class CanyonShapeConfiguration {
        public static final Codec<CanyonShapeConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(FloatProvider.CODEC.fieldOf("distance_factor").forGetter((canyonShapeConfiguration) -> {
                return canyonShapeConfiguration.distanceFactor;
            }), FloatProvider.CODEC.fieldOf("thickness").forGetter((canyonShapeConfiguration) -> {
                return canyonShapeConfiguration.thickness;
            }), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("width_smoothness").forGetter((canyonShapeConfiguration) -> {
                return canyonShapeConfiguration.widthSmoothness;
            }), FloatProvider.CODEC.fieldOf("horizontal_radius_factor").forGetter((canyonShapeConfiguration) -> {
                return canyonShapeConfiguration.horizontalRadiusFactor;
            }), Codec.FLOAT.fieldOf("vertical_radius_default_factor").forGetter((canyonShapeConfiguration) -> {
                return canyonShapeConfiguration.verticalRadiusDefaultFactor;
            }), Codec.FLOAT.fieldOf("vertical_radius_center_factor").forGetter((canyonShapeConfiguration) -> {
                return canyonShapeConfiguration.verticalRadiusCenterFactor;
            })).apply(instance, (Function6)(CanyonShapeConfiguration::new));
        });
        public final FloatProvider distanceFactor;
        public final FloatProvider thickness;
        public final int widthSmoothness;
        public final FloatProvider horizontalRadiusFactor;
        public final float verticalRadiusDefaultFactor;
        public final float verticalRadiusCenterFactor;

        public CanyonShapeConfiguration(FloatProvider floatProvider, FloatProvider floatProvider2, int i, FloatProvider floatProvider3, float f, float g) {
            this.widthSmoothness = i;
            this.horizontalRadiusFactor = floatProvider3;
            this.verticalRadiusDefaultFactor = f;
            this.verticalRadiusCenterFactor = g;
            this.distanceFactor = floatProvider;
            this.thickness = floatProvider2;
        }
    }
}

