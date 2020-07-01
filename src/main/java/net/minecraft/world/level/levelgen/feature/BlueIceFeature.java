package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Material;

public class BlueIceFeature extends Feature<NoneFeatureConfiguration> {
    public BlueIceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public boolean place(WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, NoneFeatureConfiguration noneFeatureConfiguration) {
        if (blockPos.getY() > worldGenLevel.getSeaLevel() - 1) {
            return false;
        } else if (!worldGenLevel.getBlockState(blockPos).is(Blocks.WATER) && !worldGenLevel.getBlockState(blockPos.below()).is(Blocks.WATER)) {
            return false;
        } else {
            boolean bl = false;
            Direction[] var7 = Direction.values();
            int j = var7.length;

            int k;
            for(k = 0; k < j; ++k) {
                Direction direction = var7[k];
                if (direction != Direction.DOWN && worldGenLevel.getBlockState(blockPos.relative(direction)).is(Blocks.PACKED_ICE)) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                return false;
            } else {
                worldGenLevel.setBlock(blockPos, Blocks.BLUE_ICE.defaultBlockState(), 2);

                for(int i = 0; i < 200; ++i) {
                    j = random.nextInt(5) - random.nextInt(6);
                    k = 3;
                    if (j < 2) {
                        k += j / 2;
                    }

                    if (k >= 1) {
                        BlockPos blockPos2 = blockPos.offset(random.nextInt(k) - random.nextInt(k), j, random.nextInt(k) - random.nextInt(k));
                        BlockState blockState = worldGenLevel.getBlockState(blockPos2);
                        if (blockState.getMaterial() == Material.AIR || blockState.is(Blocks.WATER) || blockState.is(Blocks.PACKED_ICE) || blockState.is(Blocks.ICE)) {
                            Direction[] var12 = Direction.values();
                            int var13 = var12.length;

                            for(int var14 = 0; var14 < var13; ++var14) {
                                Direction direction2 = var12[var14];
                                BlockState blockState2 = worldGenLevel.getBlockState(blockPos2.relative(direction2));
                                if (blockState2.is(Blocks.BLUE_ICE)) {
                                    worldGenLevel.setBlock(blockPos2, Blocks.BLUE_ICE.defaultBlockState(), 2);
                                    break;
                                }
                            }
                        }
                    }
                }

                return true;
            }
        }
    }
}

