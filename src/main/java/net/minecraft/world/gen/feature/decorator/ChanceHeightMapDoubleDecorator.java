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

public class ChanceHeightMapDoubleDecorator extends FeatureDecorator<ChanceDecoratorConfiguration> {
    public ChanceHeightMapDoubleDecorator(Function<Dynamic<?>, ? extends ChanceDecoratorConfiguration> function) {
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
            int k = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(i, 0, j)).getY() * 2;
            if (k <= 0) {
                return Stream.empty();
            }

            int l = random.nextInt(k);
            return Stream.of(blockPos.add(i, l, j));
        } else {
            return Stream.empty();
        }
    }
}

