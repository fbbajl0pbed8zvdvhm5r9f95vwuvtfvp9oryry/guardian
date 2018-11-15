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

public class IcebergDecorator extends FeatureDecorator<ChanceDecoratorConfiguration> {
    public IcebergDecorator(Function<Dynamic<?>, ? extends ChanceDecoratorConfiguration> function) {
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
            int i = random.nextInt(8) + 4;
            int j = random.nextInt(8) + 4;
            return Stream.of(worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(i, 0, j)));
        } else {
            return Stream.empty();
        }
    }
}

