package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.unmapped.C_7604176;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class TopSolidHeightMapNoiseBiasedDecorator extends FeatureDecorator<C_7604176> {
    public TopSolidHeightMapNoiseBiasedDecorator(Function<Dynamic<?>, ? extends C_7604176> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        C_7604176 c_7604176,
        Feature<C> feature,
        C configuration
    ) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / c_7604176.f_5348897, blockPos.getZ() / c_7604176.f_5348897);
        int i = (int)Math.ceil((d + c_7604176.f_5125955) * c_7604176.f_0754083);

        for (int j = 0; j < i; j++) {
            int k = random.nextInt(16);
            int l = random.nextInt(16);
            int m = worldAccess.getHeight(c_7604176.f_6863579, blockPos.getX() + k, blockPos.getZ() + l);
            feature.place(worldAccess, chunkGenerator, random, new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l), configuration);
        }

        return false;
    }
}

