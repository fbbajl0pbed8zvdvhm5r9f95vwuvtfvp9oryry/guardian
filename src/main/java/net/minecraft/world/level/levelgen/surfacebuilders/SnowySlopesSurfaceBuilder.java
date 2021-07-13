package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Blocks;

public class SnowySlopesSurfaceBuilder extends GroveSurfaceBuilder {
    private final NoiseMaterialSurfaceBuilder.SteepMaterial steepMaterial;

    public SnowySlopesSurfaceBuilder(Codec<SurfaceBuilderBaseConfiguration> codec) {
        super(codec);
        this.steepMaterial = new NoiseMaterialSurfaceBuilder.SteepMaterial(Blocks.STONE.defaultBlockState(), true, false, false, true);
    }

    @Nullable
    protected NoiseMaterialSurfaceBuilder.SteepMaterial getSteepMaterial() {
        return this.steepMaterial;
    }
}

