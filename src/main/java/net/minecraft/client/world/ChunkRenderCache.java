package net.minecraft.client.world;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2251;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkCache;

@Environment(EnvType.CLIENT)
public class ChunkRenderCache extends ChunkCache {
    private static final BlockState DEFAULT_STATE = Blocks.AIR.getDefaultState();
    private final BlockPos startPos;
    private int[] field_10663;
    private BlockState[] field_10664;

    public ChunkRenderCache(World var1, BlockPos var2, BlockPos var3, int var4) {
        super(var1, var2, var3, var4);
        this.startPos = var2.subtract(new Vec3i(var4, var4, var4));
        short var5 = 8000;
        this.field_10663 = new int[8000];
        Arrays.fill(this.field_10663, -1);
        this.field_10664 = new BlockState[8000];
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        int var2 = (var1.getX() >> 4) - this.minX;
        int var3 = (var1.getZ() >> 4) - this.minZ;
        return this.chunks[var2][var3].method_9138(var1, class_2251.QUEUED);
    }

    @Override
    public int getLight(BlockPos var1, int var2) {
        int var3 = this.method_9765(var1);
        int var4 = this.field_10663[var3];
        if (var4 == -1) {
            var4 = super.getLight(var1, var2);
            this.field_10663[var3] = var4;
        }

        return var4;
    }

    @Override
    public BlockState getBlockState(BlockPos var1) {
        int var2 = this.method_9765(var1);
        BlockState var3 = this.field_10664[var2];
        if (var3 == null) {
            var3 = this.method_9764(var1);
            this.field_10664[var2] = var3;
        }

        return var3;
    }

    private BlockState method_9764(BlockPos var1) {
        if (var1.getY() >= 0 && var1.getY() < 256) {
            int var2 = (var1.getX() >> 4) - this.minX;
            int var3 = (var1.getZ() >> 4) - this.minZ;
            return this.chunks[var2][var3].method_9154(var1);
        } else {
            return DEFAULT_STATE;
        }
    }

    private int method_9765(BlockPos var1) {
        int var2 = var1.getX() - this.startPos.getX();
        int var3 = var1.getY() - this.startPos.getY();
        int var4 = var1.getZ() - this.startPos.getZ();
        return var2 * 400 + var4 * 20 + var3;
    }
}

