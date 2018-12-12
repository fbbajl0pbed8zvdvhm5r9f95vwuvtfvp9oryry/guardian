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
public class C_07934004 implements BlockBiomeView {
    protected final int f_30738319;
    protected final int f_08240408;
    protected final BlockPos f_14078573;
    protected final int f_10114529;
    protected final int f_25272328;
    protected final int f_98645542;
    protected final WorldChunk[][] f_79466250;
    protected final BlockState[] f_48632632;
    protected final FluidState[] f_55772446;
    protected final World f_08134756;

    @Nullable
    public static C_07934004 m_51598896(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
        int j = blockPos.getX() - i >> 4;
        int k = blockPos.getZ() - i >> 4;
        int l = blockPos2.getX() + i >> 4;
        int m = blockPos2.getZ() + i >> 4;
        WorldChunk[][] worldChunks = new WorldChunk[l - j + 1][m - k + 1];

        for (int n = j; n <= l; n++) {
            for (int o = k; o <= m; o++) {
                worldChunks[n - j][o - k] = world.m_27928573(n, o);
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
        return new C_07934004(world, j, k, worldChunks, blockPos3, blockPos4);
    }

    public C_07934004(World world, int i, int j, WorldChunk[][] worldChunks, BlockPos blockPos, BlockPos blockPos2) {
        this.f_08134756 = world;
        this.f_30738319 = i;
        this.f_08240408 = j;
        this.f_79466250 = worldChunks;
        this.f_14078573 = blockPos;
        this.f_10114529 = blockPos2.getX() - blockPos.getX() + 1;
        this.f_25272328 = blockPos2.getY() - blockPos.getY() + 1;
        this.f_98645542 = blockPos2.getZ() - blockPos.getZ() + 1;
        this.f_48632632 = new BlockState[this.f_10114529 * this.f_25272328 * this.f_98645542];
        this.f_55772446 = new FluidState[this.f_10114529 * this.f_25272328 * this.f_98645542];

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
            int k = (mutable.getX() >> 4) - i;
            int l = (mutable.getZ() >> 4) - j;
            WorldChunk worldChunk = worldChunks[k][l];
            int m = this.m_87366295(mutable);
            this.f_48632632[m] = worldChunk.getBlockState(mutable);
            this.f_55772446[m] = worldChunk.getFluidState(mutable);
        }
    }

    protected final int m_87366295(BlockPos blockPos) {
        return this.m_30976625(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    protected int m_30976625(int i, int j, int k) {
        int l = i - this.f_14078573.getX();
        int m = j - this.f_14078573.getY();
        int n = k - this.f_14078573.getZ();
        return n * this.f_10114529 * this.f_25272328 + m * this.f_10114529 + l;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.f_48632632[this.m_87366295(blockPos)];
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.f_55772446[this.m_87366295(blockPos)];
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.f_08134756.getLight(lightType, blockPos);
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.f_30738319;
        int j = (blockPos.getZ() >> 4) - this.f_08240408;
        return this.f_79466250[i][j].m_60829861(blockPos);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.m_02624372(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity m_02624372(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        int i = (blockPos.getX() >> 4) - this.f_30738319;
        int j = (blockPos.getZ() >> 4) - this.f_08240408;
        return this.f_79466250[i][j].getBlockEntity(blockPos, blockEntityCreationType);
    }
}

