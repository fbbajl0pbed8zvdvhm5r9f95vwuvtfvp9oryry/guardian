package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BushBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class DoublePlantFeature extends Feature<DoublePlantConfiguration> {
    public DoublePlantFeature(Function<Dynamic<?>, ? extends DoublePlantConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        DoublePlantConfiguration doublePlantConfiguration
    ) {
        boolean bl = false;

        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2) && blockPos2.getY() < 254 && doublePlantConfiguration.plant.canSurvive(worldAccess, blockPos2)) {
                ((BushBlock)doublePlantConfiguration.plant.getBlock()).place(worldAccess, blockPos2, 2);
                bl = true;
            }
        }

        return bl;
    }
}

