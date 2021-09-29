package net.minecraft.world.gen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.registry.Registry;

public record RandomPatchFeatureConfig(
    int tries, int xzSpread, int ySpread, Set<Block> allowedOn, Set<BlockState> disallowedOn, boolean onlyInAir, Supplier<ConfiguredFeature<?, ?>> feature
) implements FeatureConfig {
    public static final Codec<RandomPatchFeatureConfig> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codecs.POSITIVE_INT.fieldOf("tries").orElse(128).forGetter(RandomPatchFeatureConfig::tries),
                Codecs.NONNEGATIVE_INT.fieldOf("xz_spread").orElse(7).forGetter(RandomPatchFeatureConfig::xzSpread),
                Codecs.NONNEGATIVE_INT.fieldOf("y_spread").orElse(3).forGetter(RandomPatchFeatureConfig::ySpread),
                Registry.BLOCK.listOf().xmap(Set::copyOf, List::copyOf).fieldOf("allowed_on").forGetter(RandomPatchFeatureConfig::allowedOn),
                BlockState.CODEC.listOf().xmap(Set::copyOf, List::copyOf).fieldOf("disallowed_on").forGetter(RandomPatchFeatureConfig::disallowedOn),
                Codec.BOOL.fieldOf("only_in_air").forGetter(RandomPatchFeatureConfig::onlyInAir),
                ConfiguredFeature.REGISTRY_CODEC.fieldOf("feature").forGetter(RandomPatchFeatureConfig::feature)
            )
            .apply(instance, RandomPatchFeatureConfig::new)
    );
}

