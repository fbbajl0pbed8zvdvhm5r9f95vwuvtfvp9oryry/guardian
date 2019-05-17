package net.minecraft.world.chunk;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.ChunkMap;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Utils;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.structure.template.StructureManager;

public class ChunkStatus {
    private static final EnumSet<HeightMap.Type> f_73537032 = EnumSet.of(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
    private static final EnumSet<HeightMap.Type> f_95109754 = EnumSet.of(
        HeightMap.Type.OCEAN_FLOOR, HeightMap.Type.WORLD_SURFACE, HeightMap.Type.MOTION_BLOCKING, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES
    );
    private static final ChunkStatus.C_45336630 f_80650348 = (chunkStatus, serverWorld, structureManager, chunkMap, function, chunkAccess) -> {
        if (chunkAccess instanceof ProtoChunk && !chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
        }

        return CompletableFuture.completedFuture(Either.left(chunkAccess));
    };
    public static final ChunkStatus EMPTY = m_87302881(
        "empty", null, -1, f_73537032, ChunkStatus.ChunkType.PROTO_CHUNK, (serverWorld, abstractChunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus STRUCTURE_STARTS = m_10348597(
        "structure_starts",
        EMPTY,
        0,
        f_73537032,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                if (serverWorld.getData().allowStructures()) {
                    abstractChunkGenerator.m_49110382(chunkAccess, abstractChunkGenerator, structureManager);
                }

                if (chunkAccess instanceof ProtoChunk) {
                    ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }
    );
    public static final ChunkStatus STRUCTURE_REFERENCES = m_87302881(
        "structure_references",
        STRUCTURE_STARTS,
        8,
        f_73537032,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_99640899(new WorldGenRegion(serverWorld, list), chunkAccess)
    );
    public static final ChunkStatus BIOMES = m_87302881(
        "biomes",
        STRUCTURE_REFERENCES,
        0,
        f_73537032,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_50413944(chunkAccess)
    );
    public static final ChunkStatus NOISE = m_87302881(
        "noise",
        BIOMES,
        8,
        f_73537032,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_77550574(new WorldGenRegion(serverWorld, list), chunkAccess)
    );
    public static final ChunkStatus BASE = m_87302881(
        "surface",
        NOISE,
        0,
        f_73537032,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_64016995(chunkAccess)
    );
    public static final ChunkStatus CARVED = m_87302881(
        "carvers",
        BASE,
        0,
        f_73537032,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_62068603(chunkAccess, GenerationStep.Carving.AIR)
    );
    public static final ChunkStatus LIQUID_CARVED = m_87302881(
        "liquid_carvers",
        CARVED,
        0,
        f_95109754,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_62068603(chunkAccess, GenerationStep.Carving.LIQUID)
    );
    public static final ChunkStatus DECORATED = m_10348597(
        "features",
        LIQUID_CARVED,
        8,
        f_95109754,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> {
            chunkAccess.m_29946706(chunkMap);
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                HeightMap.m_45632978(
                    chunkAccess,
                    EnumSet.of(
                        HeightMap.Type.MOTION_BLOCKING, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, HeightMap.Type.OCEAN_FLOOR, HeightMap.Type.WORLD_SURFACE
                    )
                );
                abstractChunkGenerator.m_54880533(new WorldGenRegion(serverWorld, list));
                if (chunkAccess instanceof ProtoChunk) {
                    ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }
    );
    public static final ChunkStatus LIGHTED = m_36168957(
        "light",
        DECORATED,
        1,
        f_95109754,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> m_15302940(
            chunkStatus, chunkMap, chunkAccess
        ),
        (chunkStatus, serverWorld, structureManager, chunkMap, function, chunkAccess) -> m_15302940(chunkStatus, chunkMap, chunkAccess)
    );
    public static final ChunkStatus MOBS_SPAWNED = m_87302881(
        "spawn",
        LIGHTED,
        0,
        f_95109754,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_31974134(new WorldGenRegion(serverWorld, list))
    );
    public static final ChunkStatus FINALIZED = m_87302881(
        "heightmaps", MOBS_SPAWNED, 0, f_95109754, ChunkStatus.ChunkType.PROTO_CHUNK, (serverWorld, abstractChunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus FULL_CHUNK = m_36168957(
        "full",
        FINALIZED,
        0,
        f_95109754,
        ChunkStatus.ChunkType.WORLD_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> (CompletableFuture)function.apply(
            chunkAccess
        ),
        (chunkStatus, serverWorld, structureManager, chunkMap, function, chunkAccess) -> (CompletableFuture)function.apply(chunkAccess)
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
    private final ChunkStatus.C_45336630 f_82585548;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final EnumSet<HeightMap.Type> updateHeightMaps;

    private static CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_15302940(
        ChunkStatus chunkStatus, ChunkMap chunkMap, ChunkAccess chunkAccess
    ) {
        boolean bl = m_66479530(chunkStatus, chunkAccess);
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
        }

        return chunkMap.m_08275675(chunkAccess, bl).thenApply(Either::left);
    }

    private static ChunkStatus m_87302881(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_21467530 c_21467530
    ) {
        return m_10348597(string, chunkStatus, i, enumSet, chunkType, c_21467530);
    }

    private static ChunkStatus m_10348597(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_47540903 c_47540903
    ) {
        return m_36168957(string, chunkStatus, i, enumSet, chunkType, c_47540903, f_80650348);
    }

    private static ChunkStatus m_36168957(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_47540903 c_47540903,
        ChunkStatus.C_45336630 c_45336630
    ) {
        return Registry.register(Registry.CHUNK_STATUS, string, new ChunkStatus(string, chunkStatus, i, enumSet, chunkType, c_47540903, c_45336630));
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

    private static boolean m_66479530(ChunkStatus chunkStatus, ChunkAccess chunkAccess) {
        return chunkAccess.getStatus().isAtLeast(chunkStatus) && chunkAccess.updatesHeightMaps();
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

    ChunkStatus(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_47540903 c_47540903,
        ChunkStatus.C_45336630 c_45336630
    ) {
        this.key = string;
        this.f_84321717 = chunkStatus == null ? this : chunkStatus;
        this.task = c_47540903;
        this.f_82585548 = c_45336630;
        this.range = i;
        this.chunkType = chunkType;
        this.updateHeightMaps = enumSet;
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

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> run(
        ServerWorld serverWorld,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        ChunkMap chunkMap,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> function,
        List<ChunkAccess> list
    ) {
        return this.task.m_78823569(this, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, list.get(list.size() / 2));
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_35710555(
        ServerWorld serverWorld,
        StructureManager structureManager,
        ChunkMap chunkMap,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> function,
        ChunkAccess chunkAccess
    ) {
        return this.f_82585548.m_49425153(this, serverWorld, structureManager, chunkMap, function, chunkAccess);
    }

    public int getRange() {
        return this.range;
    }

    public ChunkStatus.ChunkType getChunkType() {
        return this.chunkType;
    }

    public static ChunkStatus byKey(String string) {
        return Registry.CHUNK_STATUS.getOrDefault(Identifier.parse(string));
    }

    public EnumSet<HeightMap.Type> updateHeightMaps() {
        return this.updateHeightMaps;
    }

    public boolean isAtLeast(ChunkStatus chunkStatus) {
        return this.m_10947423() >= chunkStatus.m_10947423();
    }

    @Override
    public String toString() {
        return Registry.CHUNK_STATUS.getKey(this).toString();
    }

    interface C_21467530 extends ChunkStatus.C_47540903 {
        @Override
        default CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_78823569(
            ChunkStatus chunkStatus,
            ServerWorld serverWorld,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            StructureManager structureManager,
            ChunkMap chunkMap,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> function,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        ) {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                this.m_13668506(serverWorld, abstractChunkGenerator, list, chunkAccess);
                if (chunkAccess instanceof ProtoChunk) {
                    ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }

        void m_13668506(ServerWorld serverWorld, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list, ChunkAccess chunkAccess);
    }

    interface C_45336630 {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_49425153(
            ChunkStatus chunkStatus,
            ServerWorld serverWorld,
            StructureManager structureManager,
            ChunkMap chunkMap,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> function,
            ChunkAccess chunkAccess
        );
    }

    interface C_47540903 {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>> m_78823569(
            ChunkStatus chunkStatus,
            ServerWorld serverWorld,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            StructureManager structureManager,
            ChunkMap chunkMap,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_79647026>>> function,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        );
    }

    public enum ChunkType {
        PROTO_CHUNK,
        WORLD_CHUNK;
    }
}

