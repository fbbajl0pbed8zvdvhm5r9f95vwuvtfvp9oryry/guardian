package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

public class SurfaceBuilderBaseConfiguration implements SurfaceBuilderConfiguration {
    public static final Codec<SurfaceBuilderBaseConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockState.CODEC.fieldOf("top_material").forGetter((surfaceBuilderBaseConfiguration) -> {
            return surfaceBuilderBaseConfiguration.topMaterial;
        }), BlockState.CODEC.fieldOf("under_material").forGetter((surfaceBuilderBaseConfiguration) -> {
            return surfaceBuilderBaseConfiguration.underMaterial;
        }), BlockState.CODEC.fieldOf("underwater_material").forGetter((surfaceBuilderBaseConfiguration) -> {
            return surfaceBuilderBaseConfiguration.underwaterMaterial;
        })).apply(instance, (Function3)(SurfaceBuilderBaseConfiguration::new));
    });
    private final BlockState topMaterial;
    private final BlockState underMaterial;
    private final BlockState underwaterMaterial;

    public SurfaceBuilderBaseConfiguration(BlockState blockState, BlockState blockState2, BlockState blockState3) {
        this.topMaterial = blockState;
        this.underMaterial = blockState2;
        this.underwaterMaterial = blockState3;
    }

    public BlockState getTopMaterial() {
        return this.topMaterial;
    }

    public BlockState getUnderMaterial() {
        return this.underMaterial;
    }

    public BlockState getUnderwaterMaterial() {
        return this.underwaterMaterial;
    }
}

