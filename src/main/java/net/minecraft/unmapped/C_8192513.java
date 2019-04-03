package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class C_8192513 implements C_9126287 {
    private final C_7192094 f_2431516;
    private final Long2ObjectOpenHashMap<ChunkStatus> f_5317867;
    private ChunkPos f_8823872 = new ChunkPos(0, 0);
    private final int f_6177993;
    private final int f_5943483;
    private final int f_5862448;
    private boolean f_8289691;

    public C_8192513(int i) {
        this.f_2431516 = new C_7192094(i);
        this.f_6177993 = i * 2 + 1;
        this.f_5943483 = i + ChunkStatus.m_2492549();
        this.f_5862448 = this.f_5943483 * 2 + 1;
        this.f_5317867 = new Long2ObjectOpenHashMap<>();
    }

    @Override
    public void m_8219927(ChunkPos chunkPos) {
        if (this.f_8289691) {
            this.f_2431516.m_8219927(chunkPos);
            this.f_8823872 = chunkPos;
        }
    }

    @Override
    public void m_1692224(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        if (this.f_8289691) {
            this.f_2431516.m_1692224(chunkPos, chunkStatus);
            if (chunkStatus == null) {
                this.f_5317867.remove(chunkPos.toLong());
            } else {
                this.f_5317867.put(chunkPos.toLong(), chunkStatus);
            }
        }
    }

    public void m_5300077() {
        this.f_8289691 = true;
        this.f_5317867.clear();
    }

    @Override
    public void m_1844557() {
        this.f_8289691 = false;
        this.f_2431516.m_1844557();
    }

    public int m_7797441() {
        return this.f_6177993;
    }

    public int m_4726422() {
        return this.f_5862448;
    }

    public int m_5530356() {
        return this.f_2431516.m_5961749();
    }

    @Nullable
    public ChunkStatus m_0565415(int i, int j) {
        return this.f_5317867.get(ChunkPos.toLong(i + this.f_8823872.x - this.f_5943483, j + this.f_8823872.z - this.f_5943483));
    }
}

