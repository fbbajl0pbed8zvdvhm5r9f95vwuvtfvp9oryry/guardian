package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_80862044;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class TopSolidHeightMapNoiseBiasedDecorator extends FeatureDecorator<C_80862044> {
    public TopSolidHeightMapNoiseBiasedDecorator(Function<Dynamic<?>, ? extends C_80862044> function) {
        super(function);
    }

    public Stream<BlockPos> place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        C_80862044 c_80862044,
        BlockPos blockPos
    ) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / c_80862044.f_61727001, blockPos.getZ() / c_80862044.f_61727001);
        int i = (int)Math.ceil((d + c_80862044.f_87524129) * c_80862044.f_55325029);
        return IntStream.range(0, i).mapToObj(ix -> {
            int j = random.nextInt(16);
            int k = random.nextInt(16);
            int l = worldAccess.getHeight(c_80862044.f_04870126, blockPos.getX() + j, blockPos.getZ() + k);
            return new BlockPos(blockPos.getX() + j, l, blockPos.getZ() + k);
        });
    }
}

