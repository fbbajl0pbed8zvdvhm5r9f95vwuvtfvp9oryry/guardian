package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function10;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

public class VegetationPatchConfiguration implements FeatureConfiguration {
    public static final Codec<VegetationPatchConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ResourceLocation.CODEC.fieldOf("replaceable").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.replaceable;
        }), BlockStateProvider.CODEC.fieldOf("ground_state").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.groundState;
        }), ConfiguredFeature.CODEC.fieldOf("vegetation_feature").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.vegetationFeature;
        }), CaveSurface.CODEC.fieldOf("surface").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.surface;
        }), IntProvider.codec(1, 128).fieldOf("depth").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.depth;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("extra_bottom_block_chance").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.extraBottomBlockChance;
        }), Codec.intRange(1, 256).fieldOf("vertical_range").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.verticalRange;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("vegetation_chance").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.vegetationChance;
        }), IntProvider.CODEC.fieldOf("xz_radius").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.xzRadius;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("extra_edge_column_chance").forGetter((vegetationPatchConfiguration) -> {
            return vegetationPatchConfiguration.extraEdgeColumnChance;
        })).apply(instance, (Function10)(VegetationPatchConfiguration::new));
    });
    public final ResourceLocation replaceable;
    public final BlockStateProvider groundState;
    public final Supplier<ConfiguredFeature<?, ?>> vegetationFeature;
    public final CaveSurface surface;
    public final IntProvider depth;
    public final float extraBottomBlockChance;
    public final int verticalRange;
    public final float vegetationChance;
    public final IntProvider xzRadius;
    public final float extraEdgeColumnChance;

    public VegetationPatchConfiguration(ResourceLocation resourceLocation, BlockStateProvider blockStateProvider, Supplier<ConfiguredFeature<?, ?>> supplier, CaveSurface caveSurface, IntProvider intProvider, float f, int i, float g, IntProvider intProvider2, float h) {
        this.replaceable = resourceLocation;
        this.groundState = blockStateProvider;
        this.vegetationFeature = supplier;
        this.surface = caveSurface;
        this.depth = intProvider;
        this.extraBottomBlockChance = f;
        this.verticalRange = i;
        this.vegetationChance = g;
        this.xzRadius = intProvider2;
        this.extraEdgeColumnChance = h;
    }
}

