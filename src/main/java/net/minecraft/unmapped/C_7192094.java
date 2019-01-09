package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkStatus;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_7192094 implements C_9126287 {
    private static final Logger f_3020372 = LogManager.getLogger();
    private final int f_7497237;
    private int f_1742462;
    private long f_9784747;
    private long f_4435547 = Long.MAX_VALUE;

    public C_7192094(int i) {
        int j = i * 2 + 1;
        this.f_7497237 = j * j;
    }

    @Override
    public void m_8219927(ChunkPos chunkPos) {
        this.f_4435547 = Utils.getTimeMillis();
        this.f_9784747 = this.f_4435547;
    }

    @Override
    public void m_1692224(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        if (chunkStatus == ChunkStatus.FULL_CHUNK) {
            this.f_1742462++;
        }

        int i = this.m_5961749();
        if (Utils.getTimeMillis() > this.f_4435547) {
            this.f_4435547 += 500L;
            f_3020372.info(new TranslatableText("menu.preparingSpawn", MathHelper.clamp(i, 0, 100)).getString());
        }
    }

    @Override
    public void m_1844557() {
        f_3020372.info("Time elapsed: {} ms", Utils.getTimeMillis() - this.f_9784747);
        this.f_4435547 = Long.MAX_VALUE;
    }

    public int m_5961749() {
        return MathHelper.floor(this.f_1742462 * 100.0F / this.f_7497237);
    }
}

