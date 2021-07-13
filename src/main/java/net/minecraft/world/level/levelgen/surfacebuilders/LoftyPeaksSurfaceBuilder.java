package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class LoftyPeaksSurfaceBuilder extends NoiseMaterialSurfaceBuilder {
    private final NoiseMaterialSurfaceBuilder.SteepMaterial steepMaterial;

    public LoftyPeaksSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
        this.steepMaterial = new NoiseMaterialSurfaceBuilder.SteepMaterial(Blocks.STONE.defaultBlockState(), true, false, false, true);
    }

    @Nullable
    protected NoiseMaterialSurfaceBuilder.SteepMaterial getSteepMaterial() {
        return this.steepMaterial;
    }

    protected BlockState getTopMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        return surfaceBuilderBaseConfiguration.getTopMaterial();
    }

    protected BlockState getMidMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        return surfaceBuilderBaseConfiguration.getUnderMaterial();
    }
}

