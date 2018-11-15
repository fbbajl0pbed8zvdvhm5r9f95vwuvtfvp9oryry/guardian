package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class ChorusPlantDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    public ChorusPlantDecorator(Function<Dynamic<?>, ? extends NoneDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        BlockPos blockPos
    ) {
        int i = random.nextInt(5);
        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(j, 0, k)).getY();
            if (l > 0) {
                int m = l - 1;
                return new BlockPos(blockPos.getX() + j, m, blockPos.getZ() + k);
            } else {
                return null;
            }
        }).filter(Objects::nonNull);
    }
}

