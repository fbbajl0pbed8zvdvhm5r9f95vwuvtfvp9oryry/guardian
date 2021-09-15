package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class StoneShoreSurfaceBuilder extends NoiseMaterialSurfaceBuilder {
    public StoneShoreSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
    }

    @Nullable
    protected NoiseMaterialSurfaceBuilder.SteepMaterial getSteepMaterial() {
        return null;
    }

    protected BlockState getTopMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        return this.getMaterial(0.03175, i, j, Blocks.STONE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(), -0.05, 0.05);
    }

    protected BlockState getMidMaterial(SurfaceBuilderBaseConfiguration surfaceBuilderBaseConfiguration, int i, int j) {
        return this.getMaterial(0.03175, i, j, Blocks.STONE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(), -0.05, 0.05);
    }
}

