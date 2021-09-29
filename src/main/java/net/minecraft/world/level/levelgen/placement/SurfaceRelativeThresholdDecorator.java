package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;

public class SurfaceRelativeThresholdDecorator extends FilterDecorator<SurfaceRelativeThresholdConfiguration> {
    public SurfaceRelativeThresholdDecorator(Codec<SurfaceRelativeThresholdConfiguration> codec) {
        super(codec);
    }

    protected boolean shouldPlace(
        DecorationContext decorationContext, Random random, SurfaceRelativeThresholdConfiguration surfaceRelativeThresholdConfiguration, BlockPos blockPos
    ) {
        long l = decorationContext.getHeight(surfaceRelativeThresholdConfiguration.heightmap, blockPos.getX(), blockPos.getZ());
        long m = l + surfaceRelativeThresholdConfiguration.minInclusive;
        long n = l + surfaceRelativeThresholdConfiguration.maxInclusive;
        return m <= blockPos.getY() && blockPos.getY() <= n;
    }
}

