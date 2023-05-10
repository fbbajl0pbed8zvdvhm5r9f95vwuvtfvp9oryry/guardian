package net.minecraft.world.level.levelgen.feature;

import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EndPodiumFeature extends Feature<NoneFeatureConfiguration> {
    public static final int PODIUM_RADIUS = 4;
    public static final int PODIUM_PILLAR_HEIGHT = 4;
    public static final int RIM_RADIUS = 1;
    public static final float CORNER_ROUNDING = 0.5F;
    private static final BlockPos END_PODIUM_LOCATION;
    private final boolean active;

    public static BlockPos getLocation(BlockPos blockPos) {
        return END_PODIUM_LOCATION.offset(blockPos);
    }

    public EndPodiumFeature(boolean bl) {
        super(NoneFeatureConfiguration.CODEC);
        this.active = bl;
    }

    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        Iterator var4 = BlockPos.betweenClosed(new BlockPos(blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4), new BlockPos(blockPos.getX() + 4, blockPos.getY() + 32, blockPos.getZ() + 4)).iterator();

        while(true) {
            BlockPos blockPos2;
            boolean bl;
            do {
                if (!var4.hasNext()) {
                    for(int i = 0; i < 4; ++i) {
                        this.setBlock(worldGenLevel, blockPos.above(i), Blocks.BEDROCK.defaultBlockState());
                    }

                    BlockPos blockPos3 = blockPos.above(2);
                    Iterator var9 = Direction.Plane.HORIZONTAL.iterator();

                    while(var9.hasNext()) {
                        Direction direction = (Direction)var9.next();
                        this.setBlock(worldGenLevel, blockPos3.relative(direction), (BlockState)Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, direction));
                    }

                    return true;
                }

                blockPos2 = (BlockPos)var4.next();
                bl = blockPos2.closerThan(blockPos, 2.5);
            } while(!bl && !blockPos2.closerThan(blockPos, 3.5));

            if (blockPos2.getY() < blockPos.getY()) {
                if (bl) {
                    this.setBlock(worldGenLevel, blockPos2, Blocks.BEDROCK.defaultBlockState());
                } else if (blockPos2.getY() < blockPos.getY()) {
                    this.setBlock(worldGenLevel, blockPos2, Blocks.END_STONE.defaultBlockState());
                }
            } else if (blockPos2.getY() > blockPos.getY()) {
                this.setBlock(worldGenLevel, blockPos2, Blocks.AIR.defaultBlockState());
            } else if (!bl) {
                this.setBlock(worldGenLevel, blockPos2, Blocks.BEDROCK.defaultBlockState());
            } else if (this.active) {
                this.setBlock(worldGenLevel, new BlockPos(blockPos2), Blocks.END_PORTAL.defaultBlockState());
            } else {
                this.setBlock(worldGenLevel, new BlockPos(blockPos2), Blocks.AIR.defaultBlockState());
            }
        }
    }

    static {
        END_PODIUM_LOCATION = BlockPos.ZERO;
    }
}

