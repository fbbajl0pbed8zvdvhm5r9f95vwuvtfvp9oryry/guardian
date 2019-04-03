package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class C_94984965 implements C_27121018 {
    private final C_19746946 f_23519715;
    private final Long2ObjectOpenHashMap<ChunkStatus> f_67696963;
    private ChunkPos f_47832951 = new ChunkPos(0, 0);
    private final int f_93452541;
    private final int f_74361076;
    private final int f_97953495;
    private boolean f_20192449;

    public C_94984965(int i) {
        this.f_23519715 = new C_19746946(i);
        this.f_93452541 = i * 2 + 1;
        this.f_74361076 = i + ChunkStatus.m_25463468();
        this.f_97953495 = this.f_74361076 * 2 + 1;
        this.f_67696963 = new Long2ObjectOpenHashMap<>();
    }

    @Override
    public void m_14812484(ChunkPos chunkPos) {
        if (this.f_20192449) {
            this.f_23519715.m_14812484(chunkPos);
            this.f_47832951 = chunkPos;
        }
    }

    @Override
    public void m_26959197(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        if (this.f_20192449) {
            this.f_23519715.m_26959197(chunkPos, chunkStatus);
            if (chunkStatus == null) {
                this.f_67696963.remove(chunkPos.toLong());
            } else {
                this.f_67696963.put(chunkPos.toLong(), chunkStatus);
            }
        }
    }

    public void m_31723376() {
        this.f_20192449 = true;
        this.f_67696963.clear();
    }

    @Override
    public void m_23012151() {
        this.f_20192449 = false;
        this.f_23519715.m_23012151();
    }

    public int m_48620274() {
        return this.f_93452541;
    }

    public int m_15936803() {
        return this.f_97953495;
    }

    public int m_92737831() {
        return this.f_23519715.m_03447205();
    }

    @Nullable
    public ChunkStatus m_19575953(int i, int j) {
        return this.f_67696963.get(ChunkPos.toLong(i + this.f_47832951.x - this.f_74361076, j + this.f_47832951.z - this.f_74361076));
    }
}

