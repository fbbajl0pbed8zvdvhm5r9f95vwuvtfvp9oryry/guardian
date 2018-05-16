package net.minecraft.world.chunk;

import java.util.Map;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ChunkTask {
    private static final Logger LOGGER = LogManager.getLogger();

    protected ChunkAccess[] collectChunks(ChunkStatus chunkStatus, int i, int j, Map<ChunkPos, ChunkAccess> map) {
        int k = chunkStatus.getRange();
        ChunkAccess[] chunkAccesss = new ChunkAccess[(1 + 2 * k) * (1 + 2 * k)];
        int l = 0;

        for (int m = -k; m <= k; m++) {
            for (int n = -k; n <= k; n++) {
                ChunkAccess chunkAccess = map.get(new ChunkPos(i + n, j + m));
                chunkAccess.setUpdateHeightMaps(chunkStatus.updateHeightMaps());
                chunkAccesss[l++] = chunkAccess;
            }
        }

        return chunkAccesss;
    }

    public ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, Map<ChunkPos, ChunkAccess> map, int i, int j) {
        ChunkAccess[] chunkAccesss = this.collectChunks(chunkStatus, i, j, map);
        return this.run(chunkStatus, world, chunkGenerator, chunkAccesss, i, j);
    }

    protected abstract ChunkAccess run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ChunkAccess[] chunkAccesss, int i, int j);
}

