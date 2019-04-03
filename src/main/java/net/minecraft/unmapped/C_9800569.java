package net.minecraft.unmapped;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    private final BlockPos.Mutable f_5958409 = new BlockPos.Mutable();
    private final BlockPos.Mutable f_2114883 = new BlockPos.Mutable();
    private final BlockPos.Mutable f_7286160 = new BlockPos.Mutable();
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

    protected int m_6016370(long l, long m) {
        this.f_5839032.m_7860037();
        if (!BlockPos.m_6088457(l) && !BlockPos.m_6088457(m)) {
            this.f_5958409.set(l);
            this.f_2114883.set(m);
            int i = SectionPos.blockToSectionCoord(this.f_5958409.getX());
            int j = SectionPos.blockToSectionCoord(this.f_5958409.getZ());
            int k = SectionPos.blockToSectionCoord(this.f_2114883.getX());
            int n = SectionPos.blockToSectionCoord(this.f_2114883.getZ());
            BlockView blockView = this.m_3311556(k, n);
            if (blockView == null) {
                return 16;
            }

            BlockState blockState = blockView.getBlockState(this.f_2114883);
            BlockView blockView2 = this.f_8423823.m_8827957();
            int o = blockState.getOpacity(blockView2, this.f_2114883);
            if (!blockState.m_5284400() && o >= 15) {
                return 16;
            }

            BlockView blockView3;
            if (i == k && j == n) {
                blockView3 = blockView;
            } else {
                blockView3 = this.m_3311556(i, j);
            }

            if (blockView3 == null) {
                return 16;
            }

            int p = Integer.signum(this.f_2114883.getX() - this.f_5958409.getX());
            int q = Integer.signum(this.f_2114883.getY() - this.f_5958409.getY());
            int r = Integer.signum(this.f_2114883.getZ() - this.f_5958409.getZ());
            Direction direction = Direction.m_1440102(this.f_7286160.set(p, q, r));
            if (direction == null) {
                return 16;
            }

            BlockState blockState2 = blockView3.getBlockState(this.f_5958409);
            return m_2397827(blockView2, blockState2, this.f_5958409, blockState, this.f_2114883, direction, o);
        } else {
            return 0;
        }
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

    protected void m_8968193(long l, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_5839032.m_1693006(l, chunkNibbleStorage);
    }

    @Nullable
    @Override
    public ChunkNibbleStorage m_6899586(SectionPos sectionPos) {
        return this.f_5839032.m_3117414(sectionPos.toLong(), false);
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
        this.f_5839032.m_0459065(l, bl);
    }
}

