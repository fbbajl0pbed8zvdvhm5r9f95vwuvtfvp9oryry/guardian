package net.minecraft.world.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;

public class ChunkStatus {
    public static final ChunkStatus EMPTY = m_4232696(
        "empty", null, -1, false, ChunkStatus.ChunkType.PROTO_CHUNK, (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus f_0220240 = m_0735529(
        "structure_starts",
        EMPTY,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(m_8131443()) || !chunkAccess.updatesHeightMaps()) {
                ChunkPos chunkPos = chunkAccess.getPos();
                int i = chunkPos.x;
                int j = chunkPos.z;
                serverChunkCache.m_4366730().m_0306347(i, j, true);
            }

            if (!chunkAccess.getStatus().isAtLeast(chunkStatus) && world.getData().allowStructures()) {
                abstractChunkGenerator.m_6100832(chunkAccess, abstractChunkGenerator, world.getStorage().getStructureManager());
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    );
    public static final ChunkStatus f_1486285 = m_4232696(
        "structure_references",
        f_0220240,
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1893809(new WorldGenRegion(world, list), chunkAccess)
    );
    public static final ChunkStatus f_2737686 = m_4232696(
        "biomes",
        f_1486285,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_9109516(chunkAccess)
    );
    public static final ChunkStatus f_9665686 = m_4232696(
        "noise",
        f_2737686,
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_6318238(new WorldGenRegion(world, list), chunkAccess)
    );
    public static final ChunkStatus BASE = m_4232696(
        "surface",
        f_9665686,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_6667540(chunkAccess)
    );
    public static final ChunkStatus CARVED = m_4232696(
        "carvers",
        BASE,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1530121(chunkAccess, GenerationStep.Carving.AIR)
    );
    public static final ChunkStatus LIQUID_CARVED = m_4232696(
        "liquid_carvers", CARVED, 0, true, ChunkStatus.ChunkType.PROTO_CHUNK, (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            abstractChunkGenerator.m_1530121(chunkAccess, GenerationStep.Carving.LIQUID);
            chunkAccess.addHeightMaps(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        }
    );
    public static final ChunkStatus DECORATED = m_4232696(
        "features",
        LIQUID_CARVED,
        8,
        true,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_4129669(new WorldGenRegion(world, list))
    );
    public static final ChunkStatus LIGHTED = m_0735529(
        "light", DECORATED, 1, true, ChunkStatus.ChunkType.PROTO_CHUNK, (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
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
        }
    );
    public static final ChunkStatus MOBS_SPAWNED = m_4232696(
        "spawn",
        LIGHTED,
        0,
        true,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1060834(new WorldGenRegion(world, list))
    );
    public static final ChunkStatus FINALIZED = m_0735529(
        "heightmaps",
        MOBS_SPAWNED,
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
    );
    public static final ChunkStatus FULL_CHUNK = m_0735529(
        "full",
        FINALIZED,
        0,
        true,
        ChunkStatus.ChunkType.WORLD_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> serverChunkCache.m_1351490((ProtoChunk)chunkAccess)
    );
    private static final List<ChunkStatus> f_6445757 = ImmutableList.of(
        FULL_CHUNK, DECORATED, LIQUID_CARVED, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240, f_0220240
    );
    private static final IntList f_9802016 = Utils.make(new IntArrayList(m_3027297().size()), intArrayList -> {
        int i = 0;

        for (int j = m_3027297().size() - 1; j >= 0; j--) {
            while (i + 1 < f_6445757.size() && j <= f_6445757.get(i + 1).m_0881561()) {
                i++;
            }

            intArrayList.add(0, i);
        }
    });
    private final String key;
    private final int f_7966881;
    private final ChunkStatus f_4420016;
    private final ChunkStatus.C_6638778 task;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final boolean updateHeightMaps;

    private static ChunkStatus m_4232696(
        String string, @Nullable ChunkStatus chunkStatus, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_0879457 c_0879457
    ) {
        return m_0735529(string, chunkStatus, i, bl, chunkType, c_0879457);
    }

    private static ChunkStatus m_0735529(
        String string, @Nullable ChunkStatus chunkStatus, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_6638778 c_6638778
    ) {
        return Registry.register(Registry.f_3397741, string, new ChunkStatus(string, chunkStatus, i, bl, chunkType, c_6638778));
    }

    public static List<ChunkStatus> m_3027297() {
        List<ChunkStatus> list = Lists.newArrayList();

        ChunkStatus chunkStatus;
        for (chunkStatus = FULL_CHUNK; chunkStatus.m_4282424() != chunkStatus; chunkStatus = chunkStatus.m_4282424()) {
            list.add(chunkStatus);
        }

        list.add(chunkStatus);
        Collections.reverse(list);
        return list;
    }

    private static ChunkStatus m_8131443() {
        return LIGHTED;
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
        return f_9802016.getInt(chunkStatus.m_0881561());
    }

    ChunkStatus(String string, @Nullable ChunkStatus chunkStatus, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_6638778 c_6638778) {
        this.key = string;
        this.f_4420016 = chunkStatus == null ? this : chunkStatus;
        this.task = c_6638778;
        this.range = i;
        this.chunkType = chunkType;
        this.updateHeightMaps = bl;
        this.f_7966881 = chunkStatus == null ? 0 : chunkStatus.m_0881561() + 1;
    }

    public int m_0881561() {
        return this.f_7966881;
    }

    public String getKey() {
        return this.key;
    }

    public ChunkStatus m_4282424() {
        return this.f_4420016;
    }

    public CompletableFuture<ChunkAccess> run(ServerChunkCache serverChunkCache, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list) {
        ChunkAccess chunkAccess = list.get(list.size() / 2);
        CompletableFuture<ChunkAccess> completableFuture = this.task
            .doWork(this, serverChunkCache, serverChunkCache.m_8827957(), abstractChunkGenerator, list, chunkAccess);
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

    public static ChunkStatus byKey(String string) {
        return Registry.f_3397741.getOrDefault(Identifier.parse(string));
    }

    public boolean updateHeightMaps() {
        return this.updateHeightMaps;
    }

    public boolean isAtLeast(ChunkStatus chunkStatus) {
        return this.m_0881561() >= chunkStatus.m_0881561();
    }

    interface C_0879457 extends ChunkStatus.C_6638778 {
        @Override
        default CompletableFuture<ChunkAccess> doWork(
            ChunkStatus chunkStatus,
            ServerChunkCache serverChunkCache,
            World world,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        ) {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                this.doWork(serverChunkCache, world, abstractChunkGenerator, list, chunkAccess);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }

        void doWork(
            ServerChunkCache serverChunkCache, World world, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list, ChunkAccess chunkAccess
        );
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

