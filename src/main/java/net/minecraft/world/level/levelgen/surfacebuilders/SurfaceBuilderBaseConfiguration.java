package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.BlockState;

public class SurfaceBuilderBaseConfiguration implements SurfaceBuilderConfiguration {
    public static final Codec<SurfaceBuilderBaseConfiguration> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                BlockState.CODEC.fieldOf("top_material").forGetter(surfaceBuilderBaseConfiguration -> surfaceBuilderBaseConfiguration.topMaterial),
                BlockState.CODEC.fieldOf("under_material").forGetter(surfaceBuilderBaseConfiguration -> surfaceBuilderBaseConfiguration.underMaterial),
                BlockState.CODEC
                    .fieldOf("underwater_material")
                    .forGetter(surfaceBuilderBaseConfiguration -> surfaceBuilderBaseConfiguration.underwaterMaterial)
            )
            .apply(instance, SurfaceBuilderBaseConfiguration::new)
    );
    private final BlockState topMaterial;
    private final BlockState underMaterial;
    private final BlockState underwaterMaterial;

    public SurfaceBuilderBaseConfiguration(BlockState topMaterial, BlockState underMaterial, BlockState underwaterMaterial) {
        this.topMaterial = topMaterial;
        this.underMaterial = underMaterial;
        this.underwaterMaterial = underwaterMaterial;
    }

    /**
     * The state to be placed as the top level of surface, above water. Typically grass or sand.
     */
    @Override
    public BlockState getTopMaterial() {
        return this.topMaterial;
    }

    /**
     * The state to be placed underneath the surface, above water. Typically dirt under grass, or more sand under sand.
     */
    @Override
    public BlockState getUnderMaterial() {
        return this.underMaterial;
    }

    /**
     * The state to be placed under water (below sea level). Typically gravel.
     */
    @Override
    public BlockState getUnderwaterMaterial() {
        return this.underwaterMaterial;
    }
}

