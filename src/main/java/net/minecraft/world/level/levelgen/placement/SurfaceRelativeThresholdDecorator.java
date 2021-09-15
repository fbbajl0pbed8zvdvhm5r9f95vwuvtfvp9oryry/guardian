package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;

public class SurfaceRelativeThresholdDecorator extends FeatureDecorator<SurfaceRelativeThresholdConfiguration> {
    public SurfaceRelativeThresholdDecorator(Codec<SurfaceRelativeThresholdConfiguration> codec) {
        super(codec);
    }

    public Stream<BlockPos> getPositions(
        DecorationContext decorationContext, Random random, SurfaceRelativeThresholdConfiguration surfaceRelativeThresholdConfiguration, BlockPos blockPos
    ) {
        long l = decorationContext.getHeight(surfaceRelativeThresholdConfiguration.heightmap, blockPos.getX(), blockPos.getZ());
        long m = l + surfaceRelativeThresholdConfiguration.minInclusive;
        long n = l + surfaceRelativeThresholdConfiguration.maxInclusive;
        return blockPos.getY() >= m && blockPos.getY() <= n ? Stream.of(blockPos) : Stream.of();
    }
}

