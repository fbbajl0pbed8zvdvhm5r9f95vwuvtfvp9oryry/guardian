package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

public class BiomeFilter extends PlacementFilter {
    private static final BiomeFilter INSTANCE = new BiomeFilter();
    public static Codec<BiomeFilter> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });

    private BiomeFilter() {
    }

    public static BiomeFilter biome() {
        return INSTANCE;
    }

    protected boolean shouldPlace(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos) {
        PlacedFeature placedFeature = (PlacedFeature)placementContext.topFeature().orElseThrow(() -> {
            return new IllegalStateException("Tried to biome check an unregistered feature, or a feature that should not restrict the biome");
        });
        Holder<Biome> holder = placementContext.getLevel().getBiome(blockPos);
        return placementContext.generator().getBiomeGenerationSettings(holder).hasFeature(placedFeature);
    }

    public PlacementModifierType<?> type() {
        return PlacementModifierType.BIOME_FILTER;
    }
}

