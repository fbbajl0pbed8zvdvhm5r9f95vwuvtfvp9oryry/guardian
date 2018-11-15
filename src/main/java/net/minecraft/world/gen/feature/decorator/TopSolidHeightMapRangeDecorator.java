package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class TopSolidHeightMapRangeDecorator extends FeatureDecorator<RangeDecoratorConfiguration> {
    public TopSolidHeightMapRangeDecorator(Function<Dynamic<?>, ? extends RangeDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        RangeDecoratorConfiguration rangeDecoratorConfiguration,
        BlockPos blockPos
    ) {
        int i = random.nextInt(rangeDecoratorConfiguration.max - rangeDecoratorConfiguration.min) + rangeDecoratorConfiguration.min;
        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, blockPos.getX() + j, blockPos.getZ() + k);
            return new BlockPos(blockPos.getX() + j, l, blockPos.getZ() + k);
        });
    }
}

