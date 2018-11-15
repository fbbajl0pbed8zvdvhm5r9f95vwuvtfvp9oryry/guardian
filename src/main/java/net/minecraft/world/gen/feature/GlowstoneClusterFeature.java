package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class GlowstoneClusterFeature extends Feature<FlowerConfiguration> {
    public GlowstoneClusterFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        if (!worldAccess.isAir(blockPos)) {
            return false;
        }

        if (worldAccess.getBlockState(blockPos.up()).getBlock() != Blocks.NETHERRACK) {
            return false;
        }

        worldAccess.setBlockState(blockPos, Blocks.GLOWSTONE.defaultState(), 2);

        for (int i = 0; i < 1500; i++) {
            BlockPos blockPos2 = blockPos.add(random.nextInt(8) - random.nextInt(8), -random.nextInt(12), random.nextInt(8) - random.nextInt(8));
            if (worldAccess.getBlockState(blockPos2).isAir()) {
                int j = 0;

                for (Direction direction : Direction.values()) {
                    if (worldAccess.getBlockState(blockPos2.offset(direction)).getBlock() == Blocks.GLOWSTONE) {
                        j++;
                    }

                    if (j > 1) {
                        break;
                    }
                }

                if (j == 1) {
                    worldAccess.setBlockState(blockPos2, Blocks.GLOWSTONE.defaultState(), 2);
                }
            }
        }

        return true;
    }
}

