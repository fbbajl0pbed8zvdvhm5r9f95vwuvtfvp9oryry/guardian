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
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;

public enum ChunkStatus {
    EMPTY("empty", -1, false, ChunkStatus.ChunkType.PROTO_CHUNK),
    STRUCTURE_STARTS(
        "structure_starts", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_49110382(new WorldGenRegion(world, list), chunkAccess, abstractChunkGenerator);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    BIOMES("biomes", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_50413944(chunkAccess);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    NOISE("noise", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_98587515(chunkAccess);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    STRUCTURE_REFERENCES(
        "structure_references",
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_99640899(new WorldGenRegion(world, list), chunkAccess, abstractChunkGenerator);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    STRUCTURE_PROJECTION(
        "structure_projection",
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_56763669(new WorldGenRegion(world, list), chunkAccess, abstractChunkGenerator);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    BASE(
        "base",
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> m_53185917(
            chunkStatus, serverChunkCache, abstractChunkGenerator, chunkAccess
        )
    ),
    CARVED("carved", 0, false, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_62068603(new WorldGenRegion(world, list), GenerationStep.Carving.AIR);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    LIQUID_CARVED(
        "liquid_carved", 0, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_62068603(new WorldGenRegion(world, list), GenerationStep.Carving.LIQUID);
                chunkAccess.addHeightMaps(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    ),
    DECORATED("decorated", 8, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_54880533(new WorldGenRegion(world, list));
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

        C_04050123 c_04050123 = serverChunkCache.m_42492483();

        for (int k = 0; k < 16; k++) {
            WorldChunkSection worldChunkSection = worldChunkSections[k];
            boolean bl2 = worldChunkSection == WorldChunk.EMPTY || worldChunkSection.isEmpty();
            if (!bl2) {
                c_04050123.m_45169760(i, k, j, false);
            }
        }

        if (!bl) {
            c_04050123.m_60985086(i, j, false);
            chunkAccess.getLights().forEach(blockPos -> c_04050123.m_53998397(blockPos, chunkAccess.getBlockLight(blockPos)));
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }),
    MOBS_SPAWNED(
        "mobs_spawned", 0, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                abstractChunkGenerator.m_31974134(new WorldGenRegion(world, list));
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
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> serverChunkCache.m_66779346((ProtoChunk)chunkAccess)
    );

    private static final Map<String, ChunkStatus> BY_KEY = Utils.make(Maps.newHashMap(), hashMap -> {
        for (ChunkStatus chunkStatus : values()) {
            hashMap.put(chunkStatus.getKey(), chunkStatus);
        }
    });
    private static final List<ChunkStatus> f_11662116 = ImmutableList.of(
        FULL_CHUNK,
        DECORATED,
        LIQUID_CARVED,
        NOISE,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS
    );
    private static final IntList f_20615483 = Utils.make(new IntArrayList(values().length), intArrayList -> {
        int i = 0;

        for (int j = values().length - 1; j >= 0; j--) {
            while (i + 1 < f_11662116.size() && j <= f_11662116.get(i + 1).ordinal()) {
                i++;
            }

            intArrayList.add(0, i);
        }
    });
    private final String key;
    private final ChunkStatus.C_47540903 task;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final boolean updateHeightMaps;

    private static CompletableFuture<ChunkAccess> m_53185917(
        ChunkStatus chunkStatus, ServerChunkCache serverChunkCache, AbstractChunkGenerator<?> abstractChunkGenerator, ChunkAccess chunkAccess
    ) {
        if (!chunkAccess.getStatus().isAtLeast(LIGHTED) || !chunkAccess.updatesHeightMaps()) {
            ChunkPos chunkPos = chunkAccess.getPos();
            int i = chunkPos.x;
            int j = chunkPos.z;
            serverChunkCache.m_42492483().m_60985086(i, j, true);
        }

        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            abstractChunkGenerator.m_64016995(chunkAccess);
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }

    public static ChunkStatus m_36707625(int i) {
        if (i >= f_11662116.size()) {
            return EMPTY;
        } else {
            return i < 0 ? FULL_CHUNK : f_11662116.get(i);
        }
    }

    public static int m_25463468() {
        return f_11662116.size();
    }

    public static int m_18089344(ChunkStatus chunkStatus) {
        return f_20615483.getInt(chunkStatus.ordinal());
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

    ChunkStatus(String string, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_47540903 c_47540903) {
        this.key = string;
        this.task = c_47540903;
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
        CompletableFuture<ChunkAccess> completableFuture = this.task.m_78823569(this, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess);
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

    interface C_47540903 {
        CompletableFuture<ChunkAccess> m_78823569(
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

