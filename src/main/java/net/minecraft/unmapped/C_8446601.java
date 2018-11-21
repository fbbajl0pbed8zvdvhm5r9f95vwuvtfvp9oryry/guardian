package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;

@Environment(EnvType.CLIENT)
public class C_8446601 implements BlockBiomeView {
    protected final int f_7738038;
    protected final int f_7676090;
    protected final BlockPos f_2945300;
    protected final int f_9632401;
    protected final int f_3006941;
    protected final int f_2261756;
    protected final WorldChunk[][] f_6670347;
    protected final BlockState[] f_6180912;
    protected final FluidState[] f_4788757;
    protected final World f_6722196;

    @Nullable
    public static C_8446601 m_9999057(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
        int j = blockPos.getX() - i >> 4;
        int k = blockPos.getZ() - i >> 4;
        int l = blockPos2.getX() + i >> 4;
        int m = blockPos2.getZ() + i >> 4;
        WorldChunk[][] worldChunks = new WorldChunk[l - j + 1][m - k + 1];

        for (int n = j; n <= l; n++) {
            for (int o = k; o <= m; o++) {
                worldChunks[n - j][o - k] = world.getChunkAt(n, o);
            }
        }

        boolean bl = true;

        for (int p = blockPos.getX() >> 4; p <= blockPos2.getX() >> 4; p++) {
            for (int q = blockPos.getZ() >> 4; q <= blockPos2.getZ() >> 4; q++) {
                WorldChunk worldChunk = worldChunks[p - j][q - k];
                if (!worldChunk.isEmpty(blockPos.getY(), blockPos2.getY())) {
                    bl = false;
                }
            }
        }

        if (bl) {
            return null;
        }

        int r = 1;
        BlockPos blockPos3 = blockPos.add(-1, -1, -1);
        BlockPos blockPos4 = blockPos2.add(1, 1, 1);
        return new C_8446601(world, j, k, worldChunks, blockPos3, blockPos4);
    }

    public C_8446601(World world, int i, int j, WorldChunk[][] worldChunks, BlockPos blockPos, BlockPos blockPos2) {
        this.f_6722196 = world;
        this.f_7738038 = i;
        this.f_7676090 = j;
        this.f_6670347 = worldChunks;
        this.f_2945300 = blockPos;
        this.f_9632401 = blockPos2.getX() - blockPos.getX() + 1;
        this.f_3006941 = blockPos2.getY() - blockPos.getY() + 1;
        this.f_2261756 = blockPos2.getZ() - blockPos.getZ() + 1;
        this.f_6180912 = new BlockState[this.f_9632401 * this.f_3006941 * this.f_2261756];
        this.f_4788757 = new FluidState[this.f_9632401 * this.f_3006941 * this.f_2261756];

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
            int k = (mutable.getX() >> 4) - i;
            int l = (mutable.getZ() >> 4) - j;
            WorldChunk worldChunk = worldChunks[k][l];
            int m = this.m_0884136(mutable);
            this.f_6180912[m] = worldChunk.getBlockState(mutable);
            this.f_4788757[m] = worldChunk.getFluidState(mutable);
        }
    }

    protected final int m_0884136(BlockPos blockPos) {
        return this.m_5410991(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    protected int m_5410991(int i, int j, int k) {
        int l = i - this.f_2945300.getX();
        int m = j - this.f_2945300.getY();
        int n = k - this.f_2945300.getZ();
        return n * this.f_9632401 * this.f_3006941 + m * this.f_9632401 + l;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.f_6180912[this.m_0884136(blockPos)];
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.f_4788757[this.m_0884136(blockPos)];
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.f_6722196.getLight(lightType, blockPos);
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.f_7738038;
        int j = (blockPos.getZ() >> 4) - this.f_7676090;
        return this.f_6670347[i][j].m_8916721(blockPos);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.m_7565334(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity m_7565334(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        int i = (blockPos.getX() >> 4) - this.f_7738038;
        int j = (blockPos.getZ() >> 4) - this.f_7676090;
        return this.f_6670347[i][j].getBlockEntity(blockPos, blockEntityCreationType);
    }
}

