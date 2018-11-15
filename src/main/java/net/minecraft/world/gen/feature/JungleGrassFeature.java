package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class JungleGrassFeature extends Feature<FlowerConfiguration> {
    public JungleGrassFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public BlockState pickPlant(Random random) {
        return random.nextInt(4) == 0 ? Blocks.FERN.defaultState() : Blocks.GRASS.defaultState();
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        BlockState blockState = this.pickPlant(random);

        for (BlockState blockState2 = worldAccess.getBlockState(blockPos);
            (blockState2.isAir() || blockState2.is(BlockTags.LEAVES)) && blockPos.getY() > 0;
            blockState2 = worldAccess.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        int i = 0;

        for (int j = 0; j < 128; j++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2)
                && worldAccess.getBlockState(blockPos2.down()).getBlock() != Blocks.PODZOL
                && blockState.canSurvive(worldAccess, blockPos2)) {
                worldAccess.setBlockState(blockPos2, blockState, 2);
                i++;
            }
        }

        return i > 0;
    }
}

