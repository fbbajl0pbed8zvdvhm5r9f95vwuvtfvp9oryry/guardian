package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public abstract class C_9800569<M extends C_3403949<M>, S extends C_3449060<M>> extends C_1126235 implements C_9768178 {
    private static final Direction[] f_9152472 = Direction.values();
    protected final C_4983465 f_8423823;
    protected final LightType f_0254388;
    protected final S f_5839032;
    private boolean f_4403670;
    protected final BlockPos.Mutable f_2378267 = new BlockPos.Mutable();
    private final long[] f_3698728 = new long[2];
    private final BlockView[] f_4823200 = new BlockView[2];

    public C_9800569(C_4983465 c_4983465, LightType lightType, S c_3449060) {
        super(16, 256, 8192);
        this.f_8423823 = c_4983465;
        this.f_0254388 = lightType;
        this.f_5839032 = c_3449060;
        this.m_8039588();
    }

    @Override
    protected void m_6587250(long l) {
        this.f_5839032.m_7860037();
        if (this.f_5839032.m_3820382(SectionPos.blockToSectionPos(l))) {
            super.m_6587250(l);
        }
    }

    @Nullable
    private BlockView m_3311556(int i, int j) {
        long l = ChunkPos.toLong(i, j);

        for (int k = 0; k < 2; k++) {
            if (l == this.f_3698728[k]) {
                return this.f_4823200[k];
            }
        }

        BlockView blockView = this.f_8423823.m_6525570(i, j);

        for (int m = 1; m > 0; m--) {
            this.f_3698728[m] = this.f_3698728[m - 1];
            this.f_4823200[m] = this.f_4823200[m - 1];
        }

        this.f_3698728[0] = l;
        this.f_4823200[0] = blockView;
        return blockView;
    }

    private void m_8039588() {
        Arrays.fill(this.f_3698728, ChunkPos.INVALID);
        Arrays.fill(this.f_4823200, null);
    }

    protected BlockState m_5777066(long l, @Nullable AtomicInteger atomicInteger) {
        if (l == Long.MAX_VALUE) {
            if (atomicInteger != null) {
                atomicInteger.set(0);
            }

            return Blocks.AIR.defaultState();
        } else {
            int i = SectionPos.blockToSectionCoord(BlockPos.parseX(l));
            int j = SectionPos.blockToSectionCoord(BlockPos.parseZ(l));
            BlockView blockView = this.m_3311556(i, j);
            if (blockView == null) {
                if (atomicInteger != null) {
                    atomicInteger.set(16);
                }

                return Blocks.BEDROCK.defaultState();
            } else {
                this.f_2378267.set(l);
                BlockState blockState = blockView.getBlockState(this.f_2378267);
                boolean bl = blockState.hasAmbientOcclusion() && blockState.m_5284400();
                if (atomicInteger != null) {
                    atomicInteger.set(blockState.getOpacity(this.f_8423823.m_8827957(), this.f_2378267));
                }

                return bl ? blockState : Blocks.AIR.defaultState();
            }
        }
    }

    protected VoxelShape m_1284750(BlockState blockState, long l, Direction direction) {
        return blockState.hasAmbientOcclusion() ? blockState.m_3883488(this.f_8423823.m_8827957(), this.f_2378267.set(l), direction) : VoxelShapes.empty();
    }

    public static int m_2397827(
        BlockView blockView, BlockState blockState, BlockPos blockPos, BlockState blockState2, BlockPos blockPos2, Direction direction, int i
    ) {
        boolean bl = blockState.hasAmbientOcclusion() && blockState.m_5284400();
        boolean bl2 = blockState2.hasAmbientOcclusion() && blockState2.m_5284400();
        if (!bl && !bl2) {
            return i;
        }

        VoxelShape voxelShape = bl ? blockState.getOcclusionShape(blockView, blockPos) : VoxelShapes.empty();
        VoxelShape voxelShape2 = bl2 ? blockState2.getOcclusionShape(blockView, blockPos2) : VoxelShapes.empty();
        return VoxelShapes.adjacentSidesCoverSquare(voxelShape, voxelShape2, direction) ? 16 : i;
    }

    @Override
    protected boolean m_4295929(long l) {
        return l == Long.MAX_VALUE;
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        return 0;
    }

    @Override
    protected int m_3448744(long l) {
        return l == Long.MAX_VALUE ? 0 : 15 - this.f_5839032.m_8863214(l);
    }

    protected int m_6147041(ChunkNibbleStorage chunkNibbleStorage, long l) {
        return 15
            - chunkNibbleStorage.get(
                SectionPos.blockToLocalCoord(BlockPos.parseX(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseY(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseZ(l))
            );
    }

    @Override
    protected void m_5647383(long l, int i) {
        this.f_5839032.m_8347844(l, Math.min(15, 15 - i));
    }

    @Override
    protected int m_4438850(long l, long m, int i) {
        return 0;
    }

    public boolean m_6833204() {
        return this.m_4949222() || this.f_5839032.m_4949222() || this.f_5839032.m_9258922();
    }

    public int m_7713225(int i, boolean bl, boolean bl2) {
        if (!this.f_4403670) {
            if (this.f_5839032.m_4949222()) {
                i = this.f_5839032.m_1026112(i);
                if (i == 0) {
                    return i;
                }
            }

            this.f_5839032.m_3559157(this, bl, bl2);
        }

        this.f_4403670 = true;
        if (this.m_4949222()) {
            i = this.m_1026112(i);
            this.m_8039588();
            if (i == 0) {
                return i;
            }
        }

        this.f_4403670 = false;
        this.f_5839032.m_6457911();
        return i;
    }

    protected void m_8968193(long l, @Nullable ChunkNibbleStorage chunkNibbleStorage) {
        this.f_5839032.m_1693006(l, chunkNibbleStorage);
    }

    @Nullable
    @Override
    public ChunkNibbleStorage m_6899586(SectionPos sectionPos) {
        return this.f_5839032.m_6804641(sectionPos.toLong());
    }

    @Override
    public int m_7382250(BlockPos blockPos) {
        return this.f_5839032.m_6791745(blockPos.toLong());
    }

    @Environment(EnvType.CLIENT)
    public String m_2119320(long l) {
        return "" + this.f_5839032.m_3448744(l);
    }

    public void m_7979386(BlockPos blockPos) {
        long l = blockPos.toLong();
        this.m_6587250(l);

        for (Direction direction : f_9152472) {
            this.m_6587250(BlockPos.offset(l, direction));
        }
    }

    public void m_2866815(BlockPos blockPos, int i) {
    }

    @Override
    public void m_3567210(SectionPos sectionPos, boolean bl) {
        this.f_5839032.m_4302288(sectionPos.toLong(), bl);
    }

    public void m_3077572(ChunkPos chunkPos, boolean bl) {
        long l = SectionPos.m_9461445(SectionPos.toLong(chunkPos.x, 0, chunkPos.z));
        this.f_5839032.m_7860037();
        this.f_5839032.m_0459065(l, bl);
    }

    public void m_1726608(ChunkPos chunkPos, boolean bl) {
        long l = SectionPos.m_9461445(SectionPos.toLong(chunkPos.x, 0, chunkPos.z));
        this.f_5839032.m_7088226(l, bl);
    }
}

