package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class DungeonsDecorator extends FeatureDecorator<DungeonsDecoratorConfiguration> {
    public DungeonsDecorator(Function<Dynamic<?>, ? extends DungeonsDecoratorConfiguration> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        DungeonsDecoratorConfiguration dungeonsDecoratorConfiguration,
        BlockPos blockPos
    ) {
        int i = dungeonsDecoratorConfiguration.chance;
        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(abstractChunkGenerator.m_00454496());
            int l = random.nextInt(16);
            return blockPos.add(j, k, l);
        });
    }
}

