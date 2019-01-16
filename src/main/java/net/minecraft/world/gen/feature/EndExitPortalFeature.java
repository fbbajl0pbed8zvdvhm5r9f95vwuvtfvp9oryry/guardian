package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class EndExitPortalFeature extends Feature<FlowerConfiguration> {
    public static final BlockPos PORTAL_POS = BlockPos.ORIGIN;
    private final boolean active;

    public EndExitPortalFeature(boolean bl) {
        super(FlowerConfiguration::m_09962017);
        this.active = bl;
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        for (BlockPos blockPos2 : BlockPos.iterateRegion(
            new BlockPos(blockPos.getX() - 4, blockPos.getY() - 1, blockPos.getZ() - 4),
            new BlockPos(blockPos.getX() + 4, blockPos.getY() + 32, blockPos.getZ() + 4)
        )) {
            double d = blockPos2.distanceTo(blockPos.getX(), blockPos2.getY(), blockPos.getZ());
            if (d <= 3.5) {
                if (blockPos2.getY() < blockPos.getY()) {
                    if (d <= 2.5) {
                        this.setBlockState(worldAccess, blockPos2, Blocks.BEDROCK.defaultState());
                    } else if (blockPos2.getY() < blockPos.getY()) {
                        this.setBlockState(worldAccess, blockPos2, Blocks.END_STONE.defaultState());
                    }
                } else if (blockPos2.getY() > blockPos.getY()) {
                    this.setBlockState(worldAccess, blockPos2, Blocks.AIR.defaultState());
                } else if (d > 2.5) {
                    this.setBlockState(worldAccess, blockPos2, Blocks.BEDROCK.defaultState());
                } else if (this.active) {
                    this.setBlockState(worldAccess, new BlockPos(blockPos2), Blocks.END_PORTAL.defaultState());
                } else {
                    this.setBlockState(worldAccess, new BlockPos(blockPos2), Blocks.AIR.defaultState());
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            this.setBlockState(worldAccess, blockPos.up(i), Blocks.BEDROCK.defaultState());
        }

        BlockPos blockPos3 = blockPos.up(2);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            this.setBlockState(worldAccess, blockPos3.offset(direction), Blocks.WALL_TORCH.defaultState().set(WallTorchBlock.FACING, direction));
        }

        return true;
    }
}

