package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public abstract class C_71862855<M extends C_76216631<M>, S extends C_60041178<M>> extends C_33517948 implements C_30229235 {
    protected final C_23010493 f_44876715;
    protected final LightType f_01431849;
    protected final S f_09061425;
    private boolean f_92668869 = false;

    public C_71862855(C_23010493 c_23010493, LightType lightType, S c_60041178) {
        super(16, 256, 8192);
        this.f_44876715 = c_23010493;
        this.f_01431849 = lightType;
        this.f_09061425 = c_60041178;
    }

    @Override
    protected void m_88520906(long l) {
        this.f_09061425.m_12183393();
        if (this.f_09061425.m_01360377(BlockPos.blockToSectionPos(l))) {
            super.m_88520906(l);
        }
    }

    protected int m_20798825(long l) {
        this.f_09061425.m_12183393();
        if (BlockPos.m_78903109(l)) {
            return 0;
        }

        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);
        BlockView blockView = this.f_44876715.m_16648713(i >> 4, k >> 4);
        return blockView != null ? blockView.getBlockOpacity(i, j, k) : 16;
    }

    @Override
    protected boolean m_19391488(long l) {
        return l == -1L;
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        return 0;
    }

    @Override
    protected int m_46092813(long l) {
        return l == -1L ? 0 : 15 - this.f_09061425.m_20335006(l);
    }

    protected int m_69599760(ChunkNibbleStorage chunkNibbleStorage, long l) {
        return 15 - chunkNibbleStorage.get(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15);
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
            if (i == 0) {
                return i;
            }
        }

        this.f_92668869 = false;
        this.f_09061425.m_77810308();
        return i;
    }

    protected void m_72142591(int i, int j, int k, ChunkNibbleStorage chunkNibbleStorage) {
        long l = BlockPos.toLong(i << 4, j << 4, k << 4);
        this.f_09061425.m_71452856(l, chunkNibbleStorage);
    }

    @Nullable
    @Override
    public ChunkNibbleStorage m_51678358(int i, int j, int k) {
        long l = BlockPos.toLong(i << 4, j << 4, k << 4);
        return this.f_09061425.m_46496608(l, false);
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
        this.m_88520906(blockPos.toLong());
    }

    public void m_46881776(BlockPos blockPos, int i) {
    }

    @Override
    public void m_45169760(int i, int j, int k, boolean bl) {
        long l = BlockPos.toLong(i << 4, j << 4, k << 4);
        this.f_09061425.m_95147927(l, bl);
    }

    public void m_33580596(int i, int j, boolean bl) {
        long l = BlockPos.m_09104451(BlockPos.toLong(i << 4, 0, j << 4));
        this.f_09061425.m_11807919(l, bl);
    }
}

