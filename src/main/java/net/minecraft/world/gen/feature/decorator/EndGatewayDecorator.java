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

public class EndGatewayDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    public EndGatewayDecorator(Function<Dynamic<?>, ? extends NoneDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        BlockPos blockPos
    ) {
        if (random.nextInt(700) == 0) {
            int i = random.nextInt(16);
            int j = random.nextInt(16);
            int k = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(i, 0, j)).getY();
            if (k > 0) {
                int l = k + 3 + random.nextInt(7);
                return Stream.of(blockPos.add(i, l, j));
            }
        }

        return Stream.empty();
    }
}

