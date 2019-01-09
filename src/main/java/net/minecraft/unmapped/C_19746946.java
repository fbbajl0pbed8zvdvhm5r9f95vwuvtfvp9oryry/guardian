package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkStatus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_19746946 implements C_27121018 {
    private static final Logger f_68955015 = LogManager.getLogger();
    private final int f_71932708;
    private int f_08886762;
    private long f_70795013;
    private long f_93840737 = Long.MAX_VALUE;

    public C_19746946(int i) {
        int j = i * 2 + 1;
        this.f_71932708 = j * j;
    }

    @Override
    public void m_14812484(ChunkPos chunkPos) {
        this.f_93840737 = Utils.getTimeMillis();
        this.f_70795013 = this.f_93840737;
    }

    @Override
    public void m_26959197(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        if (chunkStatus == ChunkStatus.FULL_CHUNK) {
            this.f_08886762++;
        }

        int i = this.m_03447205();
        if (Utils.getTimeMillis() > this.f_93840737) {
            this.f_93840737 += 500L;
            f_68955015.info(new TranslatableText("menu.preparingSpawn", MathHelper.clamp(i, 0, 100)).getString());
        }
    }

    @Override
    public void m_23012151() {
        f_68955015.info("Time elapsed: {} ms", Utils.getTimeMillis() - this.f_70795013);
        this.f_93840737 = Long.MAX_VALUE;
    }

    public int m_03447205() {
        return MathHelper.floor(this.f_08886762 * 100.0F / this.f_71932708);
    }
}

