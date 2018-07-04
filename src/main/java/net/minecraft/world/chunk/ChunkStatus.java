package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;
import net.minecraft.util.Task;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public enum ChunkStatus implements Task<ChunkPos, ChunkStatus> {
    EMPTY("empty", null, -1, false, ChunkStatus.ChunkType.PROTO_CHUNK),
    BASE("base", new BaseChunkTask(), 0, false, ChunkStatus.ChunkType.PROTO_CHUNK),
    CARVED("carved", new CarveChunkTask(), 0, false, ChunkStatus.ChunkType.PROTO_CHUNK),
    LIQUID_CARVED("liquid_carved", new CarveLiquidChunkTask(), 1, false, ChunkStatus.ChunkType.PROTO_CHUNK),
    DECORATED("decorated", new DecorateChunkTask(), 1, true, ChunkStatus.ChunkType.PROTO_CHUNK) {
        @Override
        public void prepare(ChunkPos chunkPos, BiConsumer<ChunkPos, ChunkStatus> biConsumer) {
            int i = chunkPos.x;
            int j = chunkPos.z;
            ChunkStatus chunkStatus = this.getParent();
            int k = 8;

            for (int l = i - 8; l <= i + 8; l++) {
                if (l < i - 1 || l > i + 1) {
                    for (int m = j - 8; m <= j + 8; m++) {
                        if (m < j - 1 || m > j + 1) {
                            ChunkPos chunkPos2 = new ChunkPos(l, m);
                            biConsumer.accept(chunkPos2, EMPTY);
                        }
                    }
                }
            }

            for (int n = i - 1; n <= i + 1; n++) {
                for (int o = j - 1; o <= j + 1; o++) {
                    ChunkPos chunkPos3 = new ChunkPos(n, o);
                    biConsumer.accept(chunkPos3, chunkStatus);
                }
            }
        }
    },
    LIGHTED("lighted", new LightChunkTask(), 1, true, ChunkStatus.ChunkType.PROTO_CHUNK),
    MOBS_SPAWNED("mobs_spawned", new SpawnMobsChunkTask(), 0, true, ChunkStatus.ChunkType.PROTO_CHUNK),
    FINALIZED("finalized", new FinalizeChunkTask(), 0, true, ChunkStatus.ChunkType.PROTO_CHUNK),
    FULL_CHUNK("fullchunk", new EmptyChunkTask(), 0, true, ChunkStatus.ChunkType.WORLD_CHUNK),
    POST_PROCESSED("postprocessed", new EmptyChunkTask(), 0, true, ChunkStatus.ChunkType.WORLD_CHUNK);

    private static final Map<String, ChunkStatus> BY_KEY = Utils.make(Maps.newHashMap(), hashMap -> {
        for (ChunkStatus chunkStatus : values()) {
            hashMap.put(chunkStatus.getKey(), chunkStatus);
        }
    });
    private final String key;
    @Nullable
    private final ChunkTask task;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final boolean updateHeightMaps;

    ChunkStatus(String string, ChunkTask chunkTask, int i, @Nullable boolean bl, ChunkStatus.ChunkType chunkType) {
        this.key = string;
        this.task = chunkTask;
        this.range = i;
        this.chunkType = chunkType;
        this.updateHeightMaps = bl;
    }

    public String getKey() {
        return this.key;
    }

    public ProtoChunk run(World world, ChunkGenerator<?> chunkGenerator, Map<ChunkPos, ProtoChunk> map, int i, int j) {
        return this.task.run(this, world, chunkGenerator, map, i, j);
    }

    public void prepare(ChunkPos chunkPos, BiConsumer<ChunkPos, ChunkStatus> biConsumer) {
        int i = chunkPos.x;
        int j = chunkPos.z;
        ChunkStatus chunkStatus = this.getParent();

        for (int k = i - this.range; k <= i + this.range; k++) {
            for (int l = j - this.range; l <= j + this.range; l++) {
                biConsumer.accept(new ChunkPos(k, l), chunkStatus);
            }
        }
    }

    public int getRange() {
        return this.range;
    }

    public ChunkStatus.ChunkType getChunkType() {
        return this.chunkType;
    }

    @Nullable
    public static ChunkStatus byKey(String string) {
        return BY_KEY.get(string);
    }

    @Nullable
    public ChunkStatus getParent() {
        return this.ordinal() == 0 ? null : values()[this.ordinal() - 1];
    }

    public boolean updateHeightMaps() {
        return this.updateHeightMaps;
    }

    public boolean isAtLeast(ChunkStatus chunkStatus) {
        return this.ordinal() >= chunkStatus.ordinal();
    }

    public enum ChunkType {
        PROTO_CHUNK,
        WORLD_CHUNK;
    }
}

