package net.minecraft.unmapped;

import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class C_25970914 implements C_27121018 {
    private final C_27121018 f_93724615;
    private final C_38572019<Runnable> f_55526224;

    public C_25970914(C_27121018 c_27121018, Executor executor) {
        this.f_93724615 = c_27121018;
        this.f_55526224 = C_38572019.m_29112897(executor, "progressListener");
    }

    @Override
    public void m_14812484(ChunkPos chunkPos) {
        this.f_55526224.tell(() -> this.f_93724615.m_14812484(chunkPos));
    }

    @Override
    public void m_26959197(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        this.f_55526224.tell(() -> this.f_93724615.m_26959197(chunkPos, chunkStatus));
    }

    @Override
    public void m_23012151() {
        this.f_55526224.tell(this.f_93724615::m_23012151);
    }
}

