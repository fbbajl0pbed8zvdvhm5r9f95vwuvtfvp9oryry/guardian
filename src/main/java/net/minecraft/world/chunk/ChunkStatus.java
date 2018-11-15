package net.minecraft.world.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;

public enum ChunkStatus {
    EMPTY("empty", -1, false, ChunkStatus.ChunkType.PROTO_CHUNK),
    f_0220240(
        "structure_starts", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_6100832(new WorldGenRegion(world, list), chunkAccess, abstractChunkGenerator);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    f_2737686("biomes", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_9109516(chunkAccess);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    f_9665686("noise", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_8872366(chunkAccess);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    f_1486285(
        "structure_references",
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_1893809(new WorldGenRegion(world, list), chunkAccess, abstractChunkGenerator);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    f_6607247(
        "structure_projection",
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_4310609(new WorldGenRegion(world, list), chunkAccess, abstractChunkGenerator);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    BASE(
        "base",
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> m_2816317(
            chunkStatus, serverChunkCache, abstractChunkGenerator, chunkAccess
        )
    ),
    CARVED("carved", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_1530121(new WorldGenRegion(world, list), GenerationStep.Carving.AIR);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    LIQUID_CARVED(
        "liquid_carved", 0, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_1530121(new WorldGenRegion(world, list), GenerationStep.Carving.LIQUID);
                chunkAccess.addHeightMaps(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    DECORATED("decorated", 8, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_4129669(new WorldGenRegion(world, list));
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    LIGHTED("lighted", 1, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        chunkAccess.setSource(serverChunkCache);
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        boolean bl = chunkAccess.getStatus().isAtLeast(chunkStatus) && chunkAccess.updatesHeightMaps();
        WorldChunkSection[] worldChunkSections = chunkAccess.getSections();
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
        }

        C_5079592 c_5079592 = serverChunkCache.m_4366730();

        for (int k = 0; k < 16; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            boolean bl2 = worldChunkSection == WorldChunk.EMPTY || worldChunkSection.isEmpty();
            if (!bl2) {
                c_5079592.m_3567210(i, k, j, false);
            }
        }

        if (!bl) {
            c_5079592.m_0306347(i, j, false);
            chunkAccess.getLights().forEach(blockPos -> c_5079592.m_6088664(blockPos, chunkAccess.getBlockLight(blockPos)));
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    MOBS_SPAWNED(
        "mobs_spawned", 0, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_1060834(new WorldGenRegion(world, list));
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    FINALIZED(
        "finalized",
        0,
        true,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                chunkAccess.addHeightMaps(
                    HeightMap.Type.MOTION_BLOCKING, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, HeightMap.Type.OCEAN_FLOOR, HeightMap.Type.WORLD_SURFACE
                );
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    FULL_CHUNK(
        "fullchunk",
        0,
        true,
        ChunkStatus.ChunkType.WORLD_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> serverChunkCache.m_1351490((ProtoChunk)chunkAccess)
    );

    private static final Map<String, ChunkStatus> BY_KEY = Utils.make(Maps.newHashMap(), hashMap -> {
        for (ChunkStatus chunkStatus : values()) {
            hashMap.put(chunkStatus.getKey(), chunkStatus);
        }
    });
    private static final List<ChunkStatus> f_6445757 = ImmutableList.of(
        FULL_CHUNK, DECORATED, LIQUID_CARVED, f_9665686, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240
    );
    private static final IntList f_9802016 = Utils.make(new IntArrayList(values().length), intArrayList -> {
        int i = 0;

        for (int j = values().length - 1; j >= 0; j--) {
            while (i + 1 < f_6445757.size() && j <= f_6445757.get(i + 1).ordinal()) {
                i++;
            }

            intArrayList.add(0, i);
        }
    });
    private final String key;
    private final ChunkStatus.C_6638778 task;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final boolean updateHeightMaps;

    private static CompletableFuture<ChunkAccess> m_2816317(
        ChunkStatus chunkStatus, ServerChunkCache serverChunkCache, AbstractChunkGenerator<?> abstractChunkGenerator, ChunkAccess chunkAccess
    ) {
        if (!chunkAccess.getStatus().isAtLeast(LIGHTED) || !chunkAccess.updatesHeightMaps()) {
            ChunkPos chunkPos = chunkAccess.getPos();
            int i = chunkPos.x;
            int j = chunkPos.z;
            serverChunkCache.m_4366730().m_0306347(i, j, true);
        }

        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_6667540(chunkAccess);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }

    public static ChunkStatus m_8278601(int i) {
        if (i >= f_6445757.size()) {
            return EMPTY;
        } else {
            return i < 0 ? FULL_CHUNK : f_6445757.get(i);
        }
    }

    public static int m_2492549() {
        return f_6445757.size();
    }

    public static int m_0650033(ChunkStatus chunkStatus) {
        return f_9802016.getInt(chunkStatus.ordinal());
    }

    ChunkStatus(String string, int i, boolean bl, ChunkStatus.ChunkType chunkType) {
        this(
            string,
            i,
            bl,
            chunkType,
            (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> CompletableFuture.completedFuture(chunkAccess)
        );
    }

    ChunkStatus(String string, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_6638778 c_6638778) {
        this.key = string;
        this.task = c_6638778;
        this.range = i;
        this.chunkType = chunkType;
        this.updateHeightMaps = bl;
    }

    public String getKey() {
        return this.key;
    }

    public CompletableFuture<ChunkAccess> run(
        ServerChunkCache serverChunkCache, World world, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list
    ) {
        ChunkAccess chunkAccess = list.get(list.size() / 2);
        CompletableFuture<ChunkAccess> completableFuture = this.task.doWork(this, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess);
        return this.chunkType == ChunkStatus.ChunkType.PROTO_CHUNK ? completableFuture.thenApply(chunkAccessx -> {
            ((ProtoChunk)chunkAccessx).setStatus(this);
            return chunkAccessx;
        }) : completableFuture;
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

    public boolean updateHeightMaps() {
        return this.updateHeightMaps;
    }

    public boolean isAtLeast(ChunkStatus chunkStatus) {
        return this.ordinal() >= chunkStatus.ordinal();
    }

    interface C_6638778 {
        CompletableFuture<ChunkAccess> doWork(
            ChunkStatus chunkStatus,
            ServerChunkCache serverChunkCache,
            World world,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        );
    }

    public enum ChunkType {
        PROTO_CHUNK,
        WORLD_CHUNK;
    }
}

