package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class MelonPatchFeature extends Feature<FlowerConfiguration> {
    public MelonPatchFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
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
            BlockState blockState = Blocks.MELON_BLOCK.defaultState();
            if (worldAccess.getBlockState(blockPos2).getMaterial().isReplaceable()
                && worldAccess.getBlockState(blockPos2.down()).getBlock() == Blocks.GRASS_BLOCK) {
                worldAccess.setBlockState(blockPos2, blockState, 2);
            }
        }

        return true;
    }
}

