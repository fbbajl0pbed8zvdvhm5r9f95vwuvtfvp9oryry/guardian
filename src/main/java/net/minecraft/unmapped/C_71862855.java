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

public abstract class C_71862855<M extends C_76216631<M>, S extends C_60041178<M>> extends C_33517948 implements C_30229235 {
    private static final Direction[] f_69361894 = Direction.values();
    protected final C_23010493 f_44876715;
    protected final LightType f_01431849;
    protected final S f_09061425;
    private boolean f_92668869;
    private final BlockPos.Mutable f_12982914 = new BlockPos.Mutable();
    private final BlockPos.Mutable f_10105491 = new BlockPos.Mutable();
    private final BlockPos.Mutable f_79519424 = new BlockPos.Mutable();
    private final long[] f_70934607 = new long[2];
    private final BlockView[] f_10799812 = new BlockView[2];

    public C_71862855(C_23010493 c_23010493, LightType lightType, S c_60041178) {
        super(16, 256, 8192);
        this.f_44876715 = c_23010493;
        this.f_01431849 = lightType;
        this.f_09061425 = c_60041178;
        this.m_56448218();
    }

    @Override
    protected void m_88520906(long l) {
        this.f_09061425.m_12183393();
        if (this.f_09061425.m_01360377(SectionPos.blockToSectionPos(l))) {
            super.m_88520906(l);
        }
    }

    @Nullable
    private BlockView m_46682929(int i, int j) {
        long l = ChunkPos.toLong(i, j);

        for (int k = 0; k < 2; k++) {
            if (l == this.f_70934607[k]) {
                return this.f_10799812[k];
            }
        }

        BlockView blockView = this.f_44876715.m_16648713(i, j);

        for (int m = 1; m > 0; m--) {
            this.f_70934607[m] = this.f_70934607[m - 1];
            this.f_10799812[m] = this.f_10799812[m - 1];
        }

        this.f_70934607[0] = l;
        this.f_10799812[0] = blockView;
        return blockView;
    }

    private void m_56448218() {
        Arrays.fill(this.f_70934607, ChunkPos.INVALID);
        Arrays.fill(this.f_10799812, null);
    }

    protected int m_40608457(long l, long m) {
        this.f_09061425.m_12183393();
        if (!BlockPos.m_78903109(l) && !BlockPos.m_78903109(m)) {
            this.f_12982914.set(l);
            this.f_10105491.set(m);
            int i = SectionPos.blockToSectionCoord(this.f_12982914.getX());
            int j = SectionPos.blockToSectionCoord(this.f_12982914.getZ());
            int k = SectionPos.blockToSectionCoord(this.f_10105491.getX());
            int n = SectionPos.blockToSectionCoord(this.f_10105491.getZ());
            BlockView blockView = this.m_46682929(k, n);
            if (blockView == null) {
                return 16;
            }

            BlockState blockState = blockView.getBlockState(this.f_10105491);
            BlockView blockView2 = this.f_44876715.m_18984568();
            int o = blockState.getOpacity(blockView2, this.f_10105491);
            if (!blockState.m_10025167() && o >= 15) {
                return 16;
            }

            BlockView blockView3;
            if (i == k && j == n) {
                blockView3 = blockView;
            } else {
                blockView3 = this.m_46682929(i, j);
            }

            if (blockView3 == null) {
                return 16;
            }

            int p = Integer.signum(this.f_10105491.getX() - this.f_12982914.getX());
            int q = Integer.signum(this.f_10105491.getY() - this.f_12982914.getY());
            int r = Integer.signum(this.f_10105491.getZ() - this.f_12982914.getZ());
            Direction direction = Direction.m_03449521(this.f_79519424.set(p, q, r));
            if (direction == null) {
                return 16;
            }

            BlockState blockState2 = blockView3.getBlockState(this.f_12982914);
            return m_15283789(blockView2, blockState2, this.f_12982914, blockState, this.f_10105491, direction, o);
        } else {
            return 0;
        }
    }

    public static int m_15283789(
        BlockView blockView, BlockState blockState, BlockPos blockPos, BlockState blockState2, BlockPos blockPos2, Direction direction, int i
    ) {
        boolean bl = blockState.hasAmbientOcclusion() && blockState.m_10025167();
        boolean bl2 = blockState2.hasAmbientOcclusion() && blockState2.m_10025167();
        if (!bl && !bl2) {
            return i;
        }

        VoxelShape voxelShape = bl ? blockState.getOcclusionShape(blockView, blockPos) : VoxelShapes.empty();
        VoxelShape voxelShape2 = bl2 ? blockState2.getOcclusionShape(blockView, blockPos2) : VoxelShapes.empty();
        return VoxelShapes.adjacentSidesCoverSquare(voxelShape, voxelShape2, direction) ? 16 : i;
    }

    @Override
    protected boolean m_19391488(long l) {
        return l == Long.MAX_VALUE;
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        return 0;
    }

    @Override
    protected int m_46092813(long l) {
        return l == Long.MAX_VALUE ? 0 : 15 - this.f_09061425.m_20335006(l);
    }

    protected int m_69599760(ChunkNibbleStorage chunkNibbleStorage, long l) {
        return 15
            - chunkNibbleStorage.get(
                SectionPos.blockToLocalCoord(BlockPos.parseX(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseY(l)),
                SectionPos.blockToLocalCoord(BlockPos.parseZ(l))
            );
    }

    @Override
    protected void m_96468888(long l, int i) {
        this.f_09061425.m_25490378(l, Math.min(15, 15 - i));
    }

    @Override
    protected int m_16781641(long l, long m, int i) {
        return 0;
    }

    public boolean m_39898025() {
        return this.m_00935784() || this.f_09061425.m_00935784() || this.f_09061425.m_21905523();
    }

    public int m_18181192(int i, boolean bl, boolean bl2) {
        if (!this.f_92668869) {
            if (this.f_09061425.m_00935784()) {
                i = this.f_09061425.m_81276075(i);
                if (i == 0) {
                    return i;
                }
            }

            this.f_09061425.m_73263358(this, bl, bl2);
        }

        this.f_92668869 = true;
        if (this.m_00935784()) {
            i = this.m_81276075(i);
            this.m_56448218();
            if (i == 0) {
                return i;
            }
        }

        this.f_92668869 = false;
        this.f_09061425.m_77810308();
        return i;
    }

    protected void m_72142591(long l, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_09061425.m_71452856(l, chunkNibbleStorage);
    }

    @Nullable
    @Override
    public ChunkNibbleStorage m_51678358(SectionPos sectionPos) {
        return this.f_09061425.m_46496608(sectionPos.toLong(), false);
    }

    @Override
    public int m_01234367(BlockPos blockPos) {
        return this.f_09061425.m_76184289(blockPos.toLong());
    }

    @Environment(EnvType.CLIENT)
    public String m_37827194(long l) {
        return "" + this.f_09061425.m_46092813(l);
    }

    public void m_03494719(BlockPos blockPos) {
        long l = blockPos.toLong();
        this.m_88520906(l);

        for (Direction direction : f_69361894) {
            this.m_88520906(BlockPos.offset(l, direction));
        }
    }

    public void m_46881776(BlockPos blockPos, int i) {
    }

    @Override
    public void m_45169760(SectionPos sectionPos, boolean bl) {
        this.f_09061425.m_95147927(sectionPos.toLong(), bl);
    }

    public void m_33580596(ChunkPos chunkPos, boolean bl) {
        long l = SectionPos.m_66878152(SectionPos.toLong(chunkPos.x, 0, chunkPos.z));
        this.f_09061425.m_11807919(l, bl);
    }
}

