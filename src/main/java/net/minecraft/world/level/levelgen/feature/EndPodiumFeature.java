package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPodiumFeature extends Feature<NoneFeatureConfiguration> {
    public static final BlockPos END_PODIUM_LOCATION;
    private final boolean active;

    public EndPodiumFeature(boolean bl) {
        super(NoneFeatureConfiguration::deserialize);
        this.active = bl;
    }

    public boolean place(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, NoneFeatureConfiguration noneFeatureConfiguration) {
        Iterator var7 = BlockPos.betweenClosed(new BlockPos(blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4), new BlockPos(blockPos.getX() + 4, blockPos.getY() + 32, blockPos.getZ() + 4)).iterator();

        while(true) {
            BlockPos blockPos2;
            boolean bl;
            do {
                if (!var7.hasNext()) {
                    for(int i = 0; i < 4; ++i) {
                        this.setBlock(levelAccessor, blockPos.above(i), Blocks.BEDROCK.defaultBlockState());
                    }

                    BlockPos blockPos3 = blockPos.above(2);
                    Iterator var12 = Direction.Plane.HORIZONTAL.iterator();

                    while(var12.hasNext()) {
                        Direction direction = (Direction)var12.next();
                        this.setBlock(levelAccessor, blockPos3.relative(direction), (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, direction));
                    }

                    return true;
                }

                blockPos2 = (BlockPos)var7.next();
                bl = blockPos2.closerThan(blockPos, 2.5);
            } while(!bl && !blockPos2.closerThan(blockPos, 3.5));

            if (blockPos2.getY() < blockPos.getY()) {
                if (bl) {
                    this.setBlock(levelAccessor, blockPos2, Blocks.BEDROCK.defaultBlockState());
                } else if (blockPos2.getY() < blockPos.getY()) {
                    this.setBlock(levelAccessor, blockPos2, Blocks.END_STONE.defaultBlockState());
                }
            } else if (blockPos2.getY() > blockPos.getY()) {
                this.setBlock(levelAccessor, blockPos2, Blocks.AIR.defaultBlockState());
            } else if (!bl) {
                this.setBlock(levelAccessor, blockPos2, Blocks.BEDROCK.defaultBlockState());
            } else if (this.active) {
                this.setBlock(levelAccessor, new BlockPos(blockPos2), Blocks.END_PORTAL.defaultBlockState());
            } else {
                this.setBlock(levelAccessor, new BlockPos(blockPos2), Blocks.AIR.defaultBlockState());
            }
        }
    }

    static {
        END_PODIUM_LOCATION = BlockPos.ZERO;
    }
}

