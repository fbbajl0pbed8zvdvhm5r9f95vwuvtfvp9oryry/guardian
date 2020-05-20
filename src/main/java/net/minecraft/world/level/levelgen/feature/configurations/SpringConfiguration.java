package net.minecraft.world.level.levelgen.feature.configurations;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.FluidState;

public class SpringConfiguration implements FeatureConfiguration {
    public static final Codec<SpringConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(FluidState.CODEC.fieldOf("state").forGetter((springConfiguration) -> {
            return springConfiguration.state;
        }), Codec.BOOL.fieldOf("requires_block_below").withDefault((Object)true).forGetter((springConfiguration) -> {
            return springConfiguration.requiresBlockBelow;
        }), Codec.INT.fieldOf("rock_count").withDefault((int)4).forGetter((springConfiguration) -> {
            return springConfiguration.rockCount;
        }), Codec.INT.fieldOf("hole_count").withDefault((int)1).forGetter((springConfiguration) -> {
            return springConfiguration.holeCount;
        }), Registry.BLOCK.listOf().fieldOf("valid_blocks").xmap(ImmutableSet::copyOf, ImmutableList::copyOf).forGetter((springConfiguration) -> {
            return springConfiguration.validBlocks;
        })).apply(instance, (Function5)(SpringConfiguration::new));
    });
    public final FluidState state;
    public final boolean requiresBlockBelow;
    public final int rockCount;
    public final int holeCount;
    public final Set<Block> validBlocks;

    public SpringConfiguration(FluidState fluidState, boolean bl, int i, int j, Set<Block> set) {
        this.state = fluidState;
        this.requiresBlockBelow = bl;
        this.rockCount = i;
        this.holeCount = j;
        this.validBlocks = set;
    }
}

