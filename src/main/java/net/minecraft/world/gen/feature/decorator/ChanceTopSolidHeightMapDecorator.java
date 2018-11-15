package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class ChanceTopSolidHeightMapDecorator extends FeatureDecorator<ChanceDecoratorConfiguration> {
    public ChanceTopSolidHeightMapDecorator(Function<Dynamic<?>, ? extends ChanceDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        ChanceDecoratorConfiguration chanceDecoratorConfiguration,
        BlockPos blockPos
    ) {
        if (random.nextFloat() < 1.0F / chanceDecoratorConfiguration.chance) {
            int i = random.nextInt(16);
            int j = random.nextInt(16);
            int k = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, blockPos.getX() + i, blockPos.getZ() + j);
            return Stream.of(new BlockPos(blockPos.getX() + i, k, blockPos.getZ() + j));
        } else {
            return Stream.empty();
        }
    }
}

