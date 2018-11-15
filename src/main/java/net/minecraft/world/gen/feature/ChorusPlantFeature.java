package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChorusFlowerBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class ChorusPlantFeature extends Feature<FlowerConfiguration> {
    public ChorusPlantFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        if (worldAccess.isAir(blockPos.up()) && worldAccess.getBlockState(blockPos).getBlock() == Blocks.END_STONE) {
            ChorusFlowerBlock.generate(worldAccess, blockPos.up(), random, 8);
            return true;
        } else {
            return false;
        }
    }
}

