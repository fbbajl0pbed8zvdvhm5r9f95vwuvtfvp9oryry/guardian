package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class BlueIceFeature extends Feature<FlowerConfiguration> {
    public BlueIceFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        if (blockPos.getY() > worldAccess.getSeaLevel() - 1) {
            return false;
        }

        if (worldAccess.getBlockState(blockPos).getBlock() != Blocks.WATER && worldAccess.getBlockState(blockPos.down()).getBlock() != Blocks.WATER) {
            return false;
        }

        boolean bl = false;

        for (Direction direction : Direction.values()) {
            if (direction != Direction.DOWN && worldAccess.getBlockState(blockPos.offset(direction)).getBlock() == Blocks.PACKED_ICE) {
                bl = true;
                break;
            }
        }

        if (!bl) {
            return false;
        }

        worldAccess.setBlockState(blockPos, Blocks.BLUE_ICE.defaultState(), 2);

        for (int i = 0; i < 200; i++) {
            int j = random.nextInt(5) - random.nextInt(6);
            int k = 3;
            if (j < 2) {
                k += j / 2;
            }

            if (k >= 1) {
                BlockPos blockPos2 = blockPos.add(random.nextInt(k) - random.nextInt(k), j, random.nextInt(k) - random.nextInt(k));
                BlockState blockState = worldAccess.getBlockState(blockPos2);
                Block block = blockState.getBlock();
                if (blockState.getMaterial() == Material.AIR || block == Blocks.WATER || block == Blocks.PACKED_ICE || block == Blocks.ICE) {
                    for (Direction direction2 : Direction.values()) {
                        Block block2 = worldAccess.getBlockState(blockPos2.offset(direction2)).getBlock();
                        if (block2 == Blocks.BLUE_ICE) {
                            worldAccess.setBlockState(blockPos2, Blocks.BLUE_ICE.defaultState(), 2);
                            break;
                        }
                    }
                }
            }
        }

        return true;
    }
}

