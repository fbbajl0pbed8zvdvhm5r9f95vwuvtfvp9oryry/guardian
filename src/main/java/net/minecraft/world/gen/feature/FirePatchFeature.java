package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class FirePatchFeature extends Feature<FlowerConfiguration> {
    public FirePatchFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        for (int i = 0; i < 64; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2) && worldAccess.getBlockState(blockPos2.down()).getBlock() == Blocks.NETHERRACK) {
                worldAccess.setBlockState(blockPos2, Blocks.FIRE.defaultState(), 2);
            }
        }

        return true;
    }
}

