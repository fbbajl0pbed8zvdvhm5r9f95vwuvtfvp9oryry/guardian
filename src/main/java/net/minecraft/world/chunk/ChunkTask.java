package net.minecraft.world.chunk;

import java.util.Map;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class ChunkTask {
    private static final Logger LOGGER = LogManager.getLogger();

    protected ProtoChunk[] collectChunks(ChunkStatus chunkStatus, int i, int j, Map<ChunkPos, ProtoChunk> map) {
        int k = chunkStatus.getRange();
        ProtoChunk[] protoChunks = new ProtoChunk[(1 + 2 * k) * (1 + 2 * k)];
        int l = 0;

        for (int m = -k; m <= k; m++) {
            for (int n = -k; n <= k; n++) {
                ProtoChunk protoChunk = map.get(new ChunkPos(i + n, j + m));
                protoChunk.setUpdateHeightMaps(chunkStatus.updateHeightMaps());
                protoChunks[l++] = protoChunk;
            }
        }

        return protoChunks;
    }

    public ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, Map<ChunkPos, ProtoChunk> map, int i, int j) {
        ProtoChunk[] protoChunks = this.collectChunks(chunkStatus, i, j, map);
        return this.run(chunkStatus, world, chunkGenerator, protoChunks, i, j);
    }

    protected abstract ProtoChunk run(ChunkStatus chunkStatus, World world, ChunkGenerator<?> chunkGenerator, ProtoChunk[] protoChunks, int i, int j);
}

