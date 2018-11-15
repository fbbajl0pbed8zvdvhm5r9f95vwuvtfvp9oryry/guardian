package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class ReplaceBlockFeature extends Feature<ReplaceBlockConfiguration> {
    public ReplaceBlockFeature(Function<Dynamic<?>, ? extends ReplaceBlockConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        ReplaceBlockConfiguration replaceBlockConfiguration
    ) {
        if (worldAccess.getBlockState(blockPos).getBlock() == replaceBlockConfiguration.replacePredicate.getBlock()) {
            worldAccess.setBlockState(blockPos, replaceBlockConfiguration.state, 2);
        }

        return true;
    }
}

