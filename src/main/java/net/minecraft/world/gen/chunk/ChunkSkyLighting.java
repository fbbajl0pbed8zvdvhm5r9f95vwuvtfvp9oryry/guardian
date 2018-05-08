package net.minecraft.world.gen.chunk;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRegion;

public class ChunkSkyLighting extends ChunkLighting {
    public static final Direction[] CARDINAL_DIRECTIONS = new Direction[]{Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH};

    @Override
    public LightType getType() {
        return LightType.SKY;
    }

    public void lightChunk(WorldGenRegion worldGenRegion, ChunkAccess chunkAccess) {
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();
        BlockPos.PooledMutable pooledMutable2 = BlockPos.PooledMutable.origin();

        try {
            for (int k = 0; k < 16; k++) {
                for (int l = 0; l < 16; l++) {
                    int m = chunkAccess.getHeight(HeightMap.Type.LIGHT_BLOCKING, k, l) + 1;
                    int n = k + i;
                    int o = l + j;

                    for (int p = m; p < chunkAccess.getSections().length * 16 - 1; p++) {
                        pooledMutable.set(n, p, o);
                        this.setLight(worldGenRegion, pooledMutable, 15);
                    }

                    this.m_07132541(chunkAccess.getPos(), n, m, o, 15);

                    for (Direction direction : CARDINAL_DIRECTIONS) {
                        int q = worldGenRegion.getHeight(HeightMap.Type.LIGHT_BLOCKING, n + direction.getOffsetX(), o + direction.getOffsetZ());
                        if (q - m >= 2) {
                            for (int r = m; r <= q; r++) {
                                pooledMutable2.set(n + direction.getOffsetX(), r, o + direction.getOffsetZ());
                                int s = worldGenRegion.getBlockState(pooledMutable2).getOpacity(worldGenRegion, pooledMutable2);
                                if (s != worldGenRegion.getMaxLight()) {
                                    this.setLight(worldGenRegion, pooledMutable2, 15 - s - 1);
                                    this.m_90177824(chunkAccess.getPos(), pooledMutable2, 15 - s - 1);
                                }
                            }
                        }
                    }
                }
            }

            this.m_61059285(worldGenRegion, chunkAccess.getPos());
        } finally {
            pooledMutable.release();
            pooledMutable2.release();
        }
    }
}

