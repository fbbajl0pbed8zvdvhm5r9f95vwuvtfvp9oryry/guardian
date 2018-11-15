package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class SimpleBlockFeature extends Feature<SimpleBlockConfiguration> {
    public SimpleBlockFeature(Function<Dynamic<?>, ? extends SimpleBlockConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        SimpleBlockConfiguration simpleBlockConfiguration
    ) {
        if (simpleBlockConfiguration.placeOn.contains(worldAccess.getBlockState(blockPos.down()))
            && simpleBlockConfiguration.placeIn.contains(worldAccess.getBlockState(blockPos))
            && simpleBlockConfiguration.placeUnder.contains(worldAccess.getBlockState(blockPos.up()))) {
            worldAccess.setBlockState(blockPos, simpleBlockConfiguration.state, 2);
            return true;
        } else {
            return false;
        }
    }
}

