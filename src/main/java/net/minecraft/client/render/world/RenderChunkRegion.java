package net.minecraft.client.render.world;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public class RenderChunkRegion extends WorldRegion {
    private static final BlockState AIR_STATE = Blocks.AIR.defaultState();
    private final BlockPos center;
    private int[] light;
    private BlockState[] blocks;

    public RenderChunkRegion(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
        super(world, blockPos, blockPos2, i);
        this.center = blockPos.subtract(new Vec3i(i, i, i));
        int j = 8000;
        this.light = new int[8000];
        Arrays.fill(this.light, -1);
        this.blocks = new BlockState[8000];
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.chunkX;
        int j = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunks[i][j].getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.QUEUED);
    }

    @Override
    public int getLightColor(BlockPos blockPos, int i) {
        int j = this.index(blockPos);
        int k = this.light[j];
        if (k == -1) {
            k = super.getLightColor(blockPos, i);
            this.light[j] = k;
        }

        return k;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        int i = this.index(blockPos);
        BlockState blockState = this.blocks[i];
        if (blockState == null) {
            blockState = this.getBlockStateFromChunk(blockPos);
            this.blocks[i] = blockState;
        }

        return blockState;
    }

    private BlockState getBlockStateFromChunk(BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int i = (blockPos.getX() >> 4) - this.chunkX;
            int j = (blockPos.getZ() >> 4) - this.chunkZ;
            return this.chunks[i][j].getBlockState(blockPos);
        } else {
            return AIR_STATE;
        }
    }

    private int index(BlockPos blockPos) {
        int i = blockPos.getX() - this.center.getX();
        int j = blockPos.getY() - this.center.getY();
        int k = blockPos.getZ() - this.center.getZ();
        return i * 400 + k * 20 + j;
    }
}

