package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class CaveDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<CaveDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(CaveSurface.CODEC.fieldOf("surface").forGetter((caveDecoratorConfiguration) -> {
            return caveDecoratorConfiguration.surface;
        }), Codec.INT.fieldOf("floor_to_ceiling_search_range").forGetter((caveDecoratorConfiguration) -> {
            return caveDecoratorConfiguration.floorToCeilingSearchRange;
        }), Codec.BOOL.fieldOf("allow_water").forGetter((caveDecoratorConfiguration) -> {
            return caveDecoratorConfiguration.allowWater;
        })).apply(instance, (Function3)(CaveDecoratorConfiguration::new));
    });
    public final CaveSurface surface;
    public final int floorToCeilingSearchRange;
    public final boolean allowWater;

    public CaveDecoratorConfiguration(CaveSurface caveSurface, int i, boolean bl) {
        this.surface = caveSurface;
        this.floorToCeilingSearchRange = i;
        this.allowWater = bl;
    }
}

