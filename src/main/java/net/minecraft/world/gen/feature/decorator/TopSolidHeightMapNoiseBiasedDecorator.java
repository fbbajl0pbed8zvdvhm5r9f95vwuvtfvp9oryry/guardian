package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_80862044;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class TopSolidHeightMapNoiseBiasedDecorator extends FeatureDecorator<C_80862044> {
    public TopSolidHeightMapNoiseBiasedDecorator(Function<Dynamic<?>, ? extends C_80862044> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        C_80862044 c_80862044,
        Feature<C> feature,
        C configuration
    ) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / c_80862044.f_61727001, blockPos.getZ() / c_80862044.f_61727001);
        int i = (int)Math.ceil((d + c_80862044.f_87524129) * c_80862044.f_55325029);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            int m = worldAccess.getHeight(c_80862044.f_04870126, blockPos.getX() + k, blockPos.getZ() + l);
            feature.place(worldAccess, chunkGenerator, random, new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l), configuration);
        }

        return false;
    }
}

