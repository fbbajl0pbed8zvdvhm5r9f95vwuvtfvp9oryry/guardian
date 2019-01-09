package net.minecraft.unmapped;

import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class C_6301657 implements C_9126287 {
    private final C_9126287 f_9021786;
    private final C_7154685<Runnable> f_2376030;

    public C_6301657(C_9126287 c_9126287, Executor executor) {
        this.f_9021786 = c_9126287;
        this.f_2376030 = C_7154685.m_6029101(executor, "progressListener");
    }

    @Override
    public void m_8219927(ChunkPos chunkPos) {
        this.f_2376030.tell(() -> this.f_9021786.m_8219927(chunkPos));
    }

    @Override
    public void m_1692224(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        this.f_2376030.tell(() -> this.f_9021786.m_1692224(chunkPos, chunkStatus));
    }

    @Override
    public void m_1844557() {
        this.f_2376030.tell(this.f_9021786::m_1844557);
    }
}

