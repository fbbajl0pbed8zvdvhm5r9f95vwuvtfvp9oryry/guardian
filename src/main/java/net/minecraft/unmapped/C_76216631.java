package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public abstract class C_76216631<M extends C_76216631<M>> {
    private final long[] f_33407363 = new long[2];
    private final ChunkNibbleStorage[] f_35845769 = new ChunkNibbleStorage[2];
    private boolean f_39566829;
    protected final Long2ObjectOpenHashMap<ChunkNibbleStorage> f_12996179;

    protected C_76216631(Long2ObjectOpenHashMap<ChunkNibbleStorage> long2ObjectOpenHashMap) {
        this.f_12996179 = long2ObjectOpenHashMap;
        this.m_65215831();
        this.f_39566829 = true;
    }

    public abstract M m_91687485();

    public void m_75750604(long l) {
        this.f_12996179.put(l, this.f_12996179.get(l).m_47388603());
        this.m_65215831();
    }

    public boolean m_68557027(long l) {
        return this.f_12996179.containsKey(l);
    }

    @Nullable
    public ChunkNibbleStorage m_68975363(long l) {
        if (this.f_39566829) {
            for (int i = 0; i < 2; i++) {
                if (l == this.f_33407363[i]) {
                    return this.f_35845769[i];
                }
            }
        }

        ChunkNibbleStorage chunkNibbleStorage = this.f_12996179.get(l);
        if (chunkNibbleStorage == null) {
            return null;
        }

        if (this.f_39566829) {
            for (int j = 1; j > 0; j--) {
                this.f_33407363[j] = this.f_33407363[j - 1];
                this.f_35845769[j] = this.f_35845769[j - 1];
            }

            this.f_33407363[0] = l;
            this.f_35845769[0] = chunkNibbleStorage;
        }

        return chunkNibbleStorage;
    }

    @Nullable
    public ChunkNibbleStorage m_11145470(long l) {
        return this.f_12996179.remove(l);
    }

    public void m_75817580(long l, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_12996179.put(l, chunkNibbleStorage);
    }

    public void m_65215831() {
        for (int i = 0; i < 2; i++) {
            this.f_33407363[i] = Long.MAX_VALUE;
            this.f_35845769[i] = null;
        }
    }

    public void m_69523126() {
        this.f_39566829 = false;
    }
}

