package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class CaveDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<CaveDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(CaveSurface.CODEC.fieldOf("surface").forGetter((caveDecoratorConfiguration) -> {
            return caveDecoratorConfiguration.surface;
        }), Codec.INT.fieldOf("floor_to_ceiling_search_range").forGetter((caveDecoratorConfiguration) -> {
            return caveDecoratorConfiguration.floorToCeilingSearchRange;
        })).apply(instance, (BiFunction)(CaveDecoratorConfiguration::new));
    });
    public final CaveSurface surface;
    public final int floorToCeilingSearchRange;

    public CaveDecoratorConfiguration(CaveSurface caveSurface, int i) {
        this.surface = caveSurface;
        this.floorToCeilingSearchRange = i;
    }
}

