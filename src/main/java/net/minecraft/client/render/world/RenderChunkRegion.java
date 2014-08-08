package net.minecraft.client.render.world;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldRegion;
import net.minecraft.world.chunk.WorldChunk__BlockEntityCreationType;

@Environment(EnvType.CLIENT)
public class RenderChunkRegion extends WorldRegion {
    private static final BlockState AIR_STATE = Blocks.AIR.defaultState();
    private final BlockPos center;
    private int[] light;
    private BlockState[] blocks;

    public RenderChunkRegion(World var1, BlockPos var2, BlockPos var3, int var4) {
        super(var1, var2, var3, var4);
        this.center = var2.subtract(new Vec3i(var4, var4, var4));
        short var5 = 8000;
        this.light = new int[8000];
        Arrays.fill(this.light, -1);
        this.blocks = new BlockState[8000];
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        int var2 = (var1.getX() >> 4) - this.chunkX;
        int var3 = (var1.getZ() >> 4) - this.chunkZ;
        return this.chunks[var2][var3].getBlockEntity(var1, WorldChunk__BlockEntityCreationType.QUEUED);
    }

    @Override
    public int getLightColor(BlockPos var1, int var2) {
        int var3 = this.index(var1);
        int var4 = this.light[var3];
        if (var4 == -1) {
            var4 = super.getLightColor(var1, var2);
            this.light[var3] = var4;
        }

        return var4;
    }

    @Override
    public BlockState getBlockState(BlockPos var1) {
        int var2 = this.index(var1);
        BlockState var3 = this.blocks[var2];
        if (var3 == null) {
            var3 = this.getBlockStateFromChunk(var1);
            this.blocks[var2] = var3;
        }

        return var3;
    }

    private BlockState getBlockStateFromChunk(BlockPos var1) {
        if (var1.getY() >= 0 && var1.getY() < 256) {
            int var2 = (var1.getX() >> 4) - this.chunkX;
            int var3 = (var1.getZ() >> 4) - this.chunkZ;
            return this.chunks[var2][var3].getBlockState(var1);
        } else {
            return AIR_STATE;
        }
    }

    private int index(BlockPos var1) {
        int var2 = var1.getX() - this.center.getX();
        int var3 = var1.getY() - this.center.getY();
        int var4 = var1.getZ() - this.center.getZ();
        return var2 * 400 + var4 * 20 + var3;
    }
}

