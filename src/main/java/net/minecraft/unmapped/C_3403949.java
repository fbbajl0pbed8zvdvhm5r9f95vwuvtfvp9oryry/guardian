package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public abstract class C_3403949<M extends C_3403949<M>> {
    private final long[] f_5981670 = new long[2];
    private final ChunkNibbleStorage[] f_0943601 = new ChunkNibbleStorage[2];
    private boolean f_3842228;
    protected final Long2ObjectOpenHashMap<ChunkNibbleStorage> f_8623067;

    protected C_3403949(Long2ObjectOpenHashMap<ChunkNibbleStorage> long2ObjectOpenHashMap) {
        this.f_8623067 = long2ObjectOpenHashMap;
        this.m_2618739();
        this.f_3842228 = true;
    }

    public abstract M m_1385441();

    public void m_6427069(long l) {
        this.f_8623067.put(l, this.f_8623067.get(l).m_5105535());
        this.m_2618739();
    }

    public boolean m_8760665(long l) {
        return this.f_8623067.containsKey(l);
    }

    @Nullable
    public ChunkNibbleStorage m_5851222(long l) {
        if (this.f_3842228) {
            for (int i = 0; i < 2; i++) {
                if (l == this.f_5981670[i]) {
                    return this.f_0943601[i];
                }
            }
        }

        ChunkNibbleStorage chunkNibbleStorage = this.f_8623067.get(l);
        if (chunkNibbleStorage == null) {
            return null;
        }

        if (this.f_3842228) {
            for (int j = 1; j > 0; j--) {
                this.f_5981670[j] = this.f_5981670[j - 1];
                this.f_0943601[j] = this.f_0943601[j - 1];
            }

            this.f_5981670[0] = l;
            this.f_0943601[0] = chunkNibbleStorage;
        }

        return chunkNibbleStorage;
    }

    @Nullable
    public ChunkNibbleStorage m_7133398(long l) {
        return this.f_8623067.remove(l);
    }

    public void m_6750394(long l, ChunkNibbleStorage chunkNibbleStorage) {
        this.f_8623067.put(l, chunkNibbleStorage);
    }

    public void m_2618739() {
        for (int i = 0; i < 2; i++) {
            this.f_5981670[i] = Long.MAX_VALUE;
            this.f_0943601[i] = null;
        }
    }

    public void m_6936621() {
        this.f_3842228 = false;
    }
}

