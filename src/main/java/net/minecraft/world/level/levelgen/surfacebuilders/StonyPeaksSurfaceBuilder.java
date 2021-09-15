package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class StonyPeaksSurfaceBuilder extends NoiseMaterialSurfaceBuilder {
    public StonyPeaksSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    @Nullable
    protected NoiseMaterialSurfaceBuilder.SteepMaterial getSteepMaterial() {
        return null;
    }

    protected BlockState getTopMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        return this.getMaterial(0.015, i, j, Blocks.STONE.defaultBlockState(), Blocks.CALCITE.defaultBlockState(), -0.0125, 0.0125);
    }

    protected BlockState getMidMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        return this.getMaterial(0.015, i, j, Blocks.STONE.defaultBlockState(), Blocks.CALCITE.defaultBlockState(), -0.0125, 0.0125);
    }
}

