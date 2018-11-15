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

public class DarkOakTreeDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    public DarkOakTreeDecorator(Function<Dynamic<?>, ? extends NoneDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        BlockPos blockPos
    ) {
        return IntStream.range(0, 16).mapToObj(i -> {
            int j = i / 4;
            int k = i % 4;
            int l = j * 4 + 1 + random.nextInt(3);
            int m = k * 4 + 1 + random.nextInt(3);
            return worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(l, 0, m));
        });
    }
}

