package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_7604176;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class TopSolidHeightMapNoiseBiasedDecorator extends FeatureDecorator<C_7604176> {
    public TopSolidHeightMapNoiseBiasedDecorator(Function<Dynamic<?>, ? extends C_7604176> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        C_7604176 c_7604176,
        BlockPos blockPos
    ) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / c_7604176.f_5348897, blockPos.getZ() / c_7604176.f_5348897);
        int i = (int)Math.ceil((d + c_7604176.f_5125955) * c_7604176.f_0754083);
        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = worldAccess.getHeight(c_7604176.f_6863579, blockPos.getX() + j, blockPos.getZ() + k);
            return new BlockPos(blockPos.getX() + j, l, blockPos.getZ() + k);
        });
    }
}

