package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public abstract class C_9800569<M extends C_3403949<M>, S extends C_3449060<M>> extends C_1126235 implements C_9768178 {
    protected final C_4983465 f_8423823;
    protected final LightType f_0254388;
    protected final S f_5839032;
    private boolean f_4403670 = false;

    public C_9800569(C_4983465 c_4983465, LightType lightType, S c_3449060) {
        super(16, 256, 8192);
        this.f_8423823 = c_4983465;
        this.f_0254388 = lightType;
        this.f_5839032 = c_3449060;
    }

    @Override
    protected void m_6587250(long l) {
        this.f_5839032.m_7860037();
        if (this.f_5839032.m_3820382(BlockPos.blockToSectionPos(l))) {
            super.m_6587250(l);
        }
    }

    protected int m_8502256(long l) {
        this.f_5839032.m_7860037();
        if (BlockPos.m_6088457(l)) {
            return 0;
        }

        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);
        BlockView blockView = this.f_8423823.m_6525570(i >> 4, k >> 4);
        return blockView != null ? blockView.getBlockOpacity(i, j, k) : 16;
    }

    @Override
    protected boolean m_4295929(long l) {
        return l == -1L;
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        return 0;
    }

    @Override
    protected int m_3448744(long l) {
        return l == -1L ? 0 : 15 - this.f_5839032.m_8863214(l);
    }

    protected int m_6147041(ChunkNibbleStorage chunkNibbleStorage, long l) {
        return 15 - chunkNibbleStorage.get(BlockPos.parseX(l) & 15, BlockPos.parseY(l) & 15, BlockPos.parseZ(l) & 15);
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
            if (i == 0) {
                return i;
            }
        }

        this.f_4403670 = false;
        this.f_5839032.m_6457911();
        return i;
    }

    protected void m_8968193(int i, int j, int k, ChunkNibbleStorage chunkNibbleStorage) {
        long l = BlockPos.toLong(i << 4, j << 4, k << 4);
        this.f_5839032.m_1693006(l, chunkNibbleStorage);
    }

    @Nullable
    @Override
    public ChunkNibbleStorage m_6899586(int i, int j, int k) {
        long l = BlockPos.toLong(i << 4, j << 4, k << 4);
        return this.f_5839032.m_3117414(l, false);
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
        this.m_6587250(blockPos.toLong());
    }

    public void m_2866815(BlockPos blockPos, int i) {
    }

    @Override
    public void m_3567210(int i, int j, int k, boolean bl) {
        long l = BlockPos.toLong(i << 4, j << 4, k << 4);
        this.f_5839032.m_4302288(l, bl);
    }

    public void m_3077572(int i, int j, boolean bl) {
        long l = BlockPos.m_7559758(BlockPos.toLong(i << 4, 0, j << 4));
        this.f_5839032.m_0459065(l, bl);
    }
}

