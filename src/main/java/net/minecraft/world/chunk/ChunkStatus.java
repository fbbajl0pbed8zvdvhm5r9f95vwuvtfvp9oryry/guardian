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
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;

public class ChunkStatus {
    public static final ChunkStatus EMPTY = m_87302881(
        "empty", null, -1, false, ChunkStatus.ChunkType.PROTO_CHUNK, (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus STRUCTURE_STARTS = m_10348597(
        "structure_starts",
        EMPTY,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(m_90616811()) || !chunkAccess.updatesHeightMaps()) {
                ChunkPos chunkPos = chunkAccess.getPos();
                int i = chunkPos.x;
                int j = chunkPos.z;
                serverChunkCache.m_42492483().m_60985086(i, j, true);
            }

            if (!chunkAccess.getStatus().isAtLeast(chunkStatus) && world.getData().allowStructures()) {
                abstractChunkGenerator.m_49110382(chunkAccess, abstractChunkGenerator, world.getStorage().getStructureManager());
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }
    );
    public static final ChunkStatus STRUCTURE_REFERENCES = m_87302881(
        "structure_references",
        STRUCTURE_STARTS,
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_99640899(new WorldGenRegion(world, list), chunkAccess)
    );
    public static final ChunkStatus BIOMES = m_87302881(
        "biomes",
        STRUCTURE_REFERENCES,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_50413944(chunkAccess)
    );
    public static final ChunkStatus NOISE = m_87302881(
        "noise",
        BIOMES,
        8,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_77550574(new WorldGenRegion(world, list), chunkAccess)
    );
    public static final ChunkStatus BASE = m_87302881(
        "surface",
        NOISE,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_64016995(chunkAccess)
    );
    public static final ChunkStatus CARVED = m_87302881(
        "carvers",
        BASE,
        0,
        false,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_62068603(chunkAccess, GenerationStep.Carving.AIR)
    );
    public static final ChunkStatus LIQUID_CARVED = m_87302881(
        "liquid_carvers", CARVED, 0, true, ChunkStatus.ChunkType.PROTO_CHUNK, (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> {
            abstractChunkGenerator.m_62068603(chunkAccess, GenerationStep.Carving.LIQUID);
            chunkAccess.addHeightMaps(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
        }
    );
    public static final ChunkStatus DECORATED = m_87302881(
        "features",
        LIQUID_CARVED,
        8,
        true,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_54880533(new WorldGenRegion(world, list))
    );
    public static final ChunkStatus LIGHTED = m_10348597(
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
        }
    );
    public static final ChunkStatus MOBS_SPAWNED = m_87302881(
        "spawn",
        LIGHTED,
        0,
        true,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_31974134(new WorldGenRegion(world, list))
    );
    public static final ChunkStatus FINALIZED = m_10348597(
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
    public static final ChunkStatus FULL_CHUNK = m_10348597(
        "full",
        FINALIZED,
        0,
        true,
        ChunkStatus.ChunkType.WORLD_CHUNK,
        (chunkStatus, serverChunkCache, world, abstractChunkGenerator, list, chunkAccess) -> serverChunkCache.m_66779346((ProtoChunk)chunkAccess)
    );
    private static final List<ChunkStatus> f_11662116 = ImmutableList.of(
        FULL_CHUNK,
        DECORATED,
        LIQUID_CARVED,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS,
        STRUCTURE_STARTS
    );
    private static final IntList f_20615483 = Utils.make(new IntArrayList(m_82504149().size()), intArrayList -> {
        int i = 0;

        for (int j = m_82504149().size() - 1; j >= 0; j--) {
            while (i + 1 < f_11662116.size() && j <= f_11662116.get(i + 1).m_10947423()) {
                i++;
            }

            intArrayList.add(0, i);
        }
    });
    private final String key;
    private final int f_21901558;
    private final ChunkStatus f_84321717;
    private final ChunkStatus.C_47540903 task;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final boolean updateHeightMaps;

    private static ChunkStatus m_87302881(
        String string, @Nullable ChunkStatus chunkStatus, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_21467530 c_21467530
    ) {
        return m_10348597(string, chunkStatus, i, bl, chunkType, c_21467530);
    }

    private static ChunkStatus m_10348597(
        String string, @Nullable ChunkStatus chunkStatus, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_47540903 c_47540903
    ) {
        return Registry.register(Registry.f_57605105, string, new ChunkStatus(string, chunkStatus, i, bl, chunkType, c_47540903));
    }

    public static List<ChunkStatus> m_82504149() {
        List<ChunkStatus> list = Lists.newArrayList();

        ChunkStatus chunkStatus;
        for (chunkStatus = FULL_CHUNK; chunkStatus.m_49204464() != chunkStatus; chunkStatus = chunkStatus.m_49204464()) {
            list.add(chunkStatus);
        }

        list.add(chunkStatus);
        Collections.reverse(list);
        return list;
    }

    private static ChunkStatus m_90616811() {
        return LIGHTED;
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
        return f_20615483.getInt(chunkStatus.m_10947423());
    }

    ChunkStatus(String string, @Nullable ChunkStatus chunkStatus, int i, boolean bl, ChunkStatus.ChunkType chunkType, ChunkStatus.C_47540903 c_47540903) {
        this.key = string;
        this.f_84321717 = chunkStatus == null ? this : chunkStatus;
        this.task = c_47540903;
        this.range = i;
        this.chunkType = chunkType;
        this.updateHeightMaps = bl;
        this.f_21901558 = chunkStatus == null ? 0 : chunkStatus.m_10947423() + 1;
    }

    public int m_10947423() {
        return this.f_21901558;
    }

    public String getKey() {
        return this.key;
    }

    public ChunkStatus m_49204464() {
        return this.f_84321717;
    }

    public CompletableFuture<ChunkAccess> run(ServerChunkCache serverChunkCache, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list) {
        ChunkAccess chunkAccess = list.get(list.size() / 2);
        CompletableFuture<ChunkAccess> completableFuture = this.task
            .m_78823569(this, serverChunkCache, serverChunkCache.m_75338665(), abstractChunkGenerator, list, chunkAccess);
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
        return Registry.f_57605105.getOrDefault(Identifier.parse(string));
    }

    public boolean updateHeightMaps() {
        return this.updateHeightMaps;
    }

    public boolean isAtLeast(ChunkStatus chunkStatus) {
        return this.m_10947423() >= chunkStatus.m_10947423();
    }

    interface C_21467530 extends ChunkStatus.C_47540903 {
        @Override
        default CompletableFuture<ChunkAccess> m_78823569(
            ChunkStatus chunkStatus,
            ServerChunkCache serverChunkCache,
            World world,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        ) {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                this.m_13668506(serverChunkCache, world, abstractChunkGenerator, list, chunkAccess);
            }

            return CompletableFuture.completedFuture(chunkAccess);
        }

        void m_13668506(
            ServerChunkCache serverChunkCache, World world, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list, ChunkAccess chunkAccess
        );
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

