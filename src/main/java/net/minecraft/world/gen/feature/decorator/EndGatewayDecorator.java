package net.minecraft.world.gen.feature.decorator;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.chunk.TheEndChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class EndGatewayDecorator extends FeatureDecorator<NoneDecoratorConfiguration> {
    public EndGatewayDecorator(Function<Dynamic<?>, ? extends NoneDecoratorConfiguration> function) {
        super(function);
    }

    public <C extends Configuration> boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneDecoratorConfiguration noneDecoratorConfiguration,
        Feature<C> feature,
        C configuration
    ) {
        boolean bl = false;
        if (random.nextInt(700) == 0) {
            int i = random.nextInt(16);
            int j = random.nextInt(16);
            int k = worldAccess.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos.add(i, 0, j)).getY();
            if (k > 0) {
                int l = k + 3 + random.nextInt(7);
                BlockPos blockPos2 = blockPos.add(i, l, j);
                feature.place(worldAccess, chunkGenerator, random, blockPos2, configuration);
                BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
                if (blockEntity instanceof EndGatewayBlockEntity) {
                    EndGatewayBlockEntity endGatewayBlockEntity = (EndGatewayBlockEntity)blockEntity;
                    endGatewayBlockEntity.setExitPos(((TheEndChunkGenerator)chunkGenerator).getSpawnPoint());
                }
            }
        }

        return false;
    }
}

