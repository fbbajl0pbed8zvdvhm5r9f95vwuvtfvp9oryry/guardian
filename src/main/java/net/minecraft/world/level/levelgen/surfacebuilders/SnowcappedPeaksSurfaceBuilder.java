package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SnowcappedPeaksSurfaceBuilder extends NoiseMaterialSurfaceBuilder {
    private final NoiseMaterialSurfaceBuilder.SteepMaterial steepMaterial;

    public SnowcappedPeaksSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
        this.steepMaterial = new NoiseMaterialSurfaceBuilder.SteepMaterial(Blocks.PACKED_ICE.defaultBlockState(), true, false, false, true);
    }

    @Nullable
    protected NoiseMaterialSurfaceBuilder.SteepMaterial getSteepMaterial() {
        return this.steepMaterial;
    }

    protected BlockState getTopMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        BlockState blockState = this.getMaterial(0.5, i, j, Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.ICE.defaultBlockState(), 0.0, 0.025);
        blockState = this.getMaterial(0.0625, i, j, blockState, Blocks.PACKED_ICE.defaultBlockState(), 0.0, 0.2);
        return blockState;
    }

    protected BlockState getMidMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        BlockState blockState = this.getMaterial(0.5, i, j, Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.ICE.defaultBlockState(), -0.0625, 0.025);
        blockState = this.getMaterial(0.0625, i, j, blockState, Blocks.PACKED_ICE.defaultBlockState(), -0.5, 0.2);
        return blockState;
    }
}

