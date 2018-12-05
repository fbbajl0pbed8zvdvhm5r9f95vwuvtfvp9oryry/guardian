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

public class PumpkinPatchFeature extends Feature<FlowerConfiguration> {
    protected final BlockState f_83692759;

    public PumpkinPatchFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function, BlockState blockState) {
        super(function);
        this.f_83692759 = blockState;
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        int i = 0;

        for (int j = 0; j < 64; j++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2) && worldAccess.getBlockState(blockPos2.down()).getBlock() == Blocks.GRASS_BLOCK) {
                worldAccess.setBlockState(blockPos2, this.f_83692759, 2);
                i++;
            }
        }

        return i > 0;
    }
}

