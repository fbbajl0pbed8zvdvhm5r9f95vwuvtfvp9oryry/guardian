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
    private static final EnumSet<HeightMap.Type> f_2258218 = EnumSet.of(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, HeightMap.Type.WORLD_SURFACE_WORLDGEN);
    private static final EnumSet<HeightMap.Type> f_6328015 = EnumSet.of(
        HeightMap.Type.OCEAN_FLOOR, HeightMap.Type.WORLD_SURFACE, HeightMap.Type.MOTION_BLOCKING, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES
    );
    private static final ChunkStatus.C_9774073 f_7085685 = (chunkStatus, serverWorld, structureManager, chunkMap, function, chunkAccess) -> {
        if (chunkAccess instanceof ProtoChunk && !chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
        }

        return CompletableFuture.completedFuture(Either.left(chunkAccess));
    };
    public static final ChunkStatus EMPTY = m_4232696(
        "empty", null, -1, f_2258218, ChunkStatus.ChunkType.PROTO_CHUNK, (serverWorld, abstractChunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus f_0220240 = m_0735529(
        "structure_starts",
        EMPTY,
        0,
        f_2258218,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                if (serverWorld.getData().allowStructures()) {
                    abstractChunkGenerator.m_6100832(chunkAccess, abstractChunkGenerator, structureManager);
                }

                if (chunkAccess instanceof ProtoChunk) {
                    ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }
    );
    public static final ChunkStatus f_1486285 = m_4232696(
        "structure_references",
        f_0220240,
        8,
        f_2258218,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1893809(new WorldGenRegion(serverWorld, list), chunkAccess)
    );
    public static final ChunkStatus f_2737686 = m_4232696(
        "biomes",
        f_1486285,
        0,
        f_2258218,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_9109516(chunkAccess)
    );
    public static final ChunkStatus f_9665686 = m_4232696(
        "noise",
        f_2737686,
        8,
        f_2258218,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_6318238(new WorldGenRegion(serverWorld, list), chunkAccess)
    );
    public static final ChunkStatus BASE = m_4232696(
        "surface",
        f_9665686,
        0,
        f_2258218,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_6667540(chunkAccess)
    );
    public static final ChunkStatus CARVED = m_4232696(
        "carvers",
        BASE,
        0,
        f_2258218,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1530121(chunkAccess, GenerationStep.Carving.AIR)
    );
    public static final ChunkStatus LIQUID_CARVED = m_4232696(
        "liquid_carvers",
        CARVED,
        0,
        f_6328015,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1530121(chunkAccess, GenerationStep.Carving.LIQUID)
    );
    public static final ChunkStatus DECORATED = m_0735529(
        "features",
        LIQUID_CARVED,
        8,
        f_6328015,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> {
            chunkAccess.m_0379505(chunkMap);
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                HeightMap.m_7564007(
                    chunkAccess,
                    EnumSet.of(
                        HeightMap.Type.MOTION_BLOCKING, HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, HeightMap.Type.OCEAN_FLOOR, HeightMap.Type.WORLD_SURFACE
                    )
                );
                abstractChunkGenerator.m_4129669(new WorldGenRegion(serverWorld, list));
                if (chunkAccess instanceof ProtoChunk) {
                    ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }
    );
    public static final ChunkStatus LIGHTED = m_4933046(
        "light",
        DECORATED,
        1,
        f_6328015,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> m_2467279(
            chunkStatus, chunkMap, chunkAccess
        ),
        (chunkStatus, serverWorld, structureManager, chunkMap, function, chunkAccess) -> m_2467279(chunkStatus, chunkMap, chunkAccess)
    );
    public static final ChunkStatus MOBS_SPAWNED = m_4232696(
        "spawn",
        LIGHTED,
        0,
        f_6328015,
        ChunkStatus.ChunkType.PROTO_CHUNK,
        (serverWorld, abstractChunkGenerator, list, chunkAccess) -> abstractChunkGenerator.m_1060834(new WorldGenRegion(serverWorld, list))
    );
    public static final ChunkStatus FINALIZED = m_4232696(
        "heightmaps", MOBS_SPAWNED, 0, f_6328015, ChunkStatus.ChunkType.PROTO_CHUNK, (serverWorld, abstractChunkGenerator, list, chunkAccess) -> {}
    );
    public static final ChunkStatus FULL_CHUNK = m_4933046(
        "full",
        FINALIZED,
        0,
        f_6328015,
        ChunkStatus.ChunkType.WORLD_CHUNK,
        (chunkStatus, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, chunkAccess) -> function.apply(chunkAccess),
        (chunkStatus, serverWorld, structureManager, chunkMap, function, chunkAccess) -> function.apply(chunkAccess)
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
    private final ChunkStatus.C_9774073 f_3685245;
    private final int range;
    private final ChunkStatus.ChunkType chunkType;
    private final EnumSet<HeightMap.Type> updateHeightMaps;

    private static CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_2467279(ChunkStatus chunkStatus, ChunkMap chunkMap, ChunkAccess chunkAccess) {
        boolean bl = m_2192189(chunkStatus, chunkAccess);
        if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
            ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
        }

        return chunkMap.m_9701677(chunkAccess, bl).thenApply(Either::left);
    }

    private static ChunkStatus m_4232696(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_0879457 c_0879457
    ) {
        return m_0735529(string, chunkStatus, i, enumSet, chunkType, c_0879457);
    }

    private static ChunkStatus m_0735529(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_6638778 c_6638778
    ) {
        return m_4933046(string, chunkStatus, i, enumSet, chunkType, c_6638778, f_7085685);
    }

    private static ChunkStatus m_4933046(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_6638778 c_6638778,
        ChunkStatus.C_9774073 c_9774073
    ) {
        return Registry.register(Registry.f_3397741, string, new ChunkStatus(string, chunkStatus, i, enumSet, chunkType, c_6638778, c_9774073));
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

    private static boolean m_2192189(ChunkStatus chunkStatus, ChunkAccess chunkAccess) {
        return chunkAccess.getStatus().isAtLeast(chunkStatus) && chunkAccess.updatesHeightMaps();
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

    ChunkStatus(
        String string,
        @Nullable ChunkStatus chunkStatus,
        int i,
        EnumSet<HeightMap.Type> enumSet,
        ChunkStatus.ChunkType chunkType,
        ChunkStatus.C_6638778 c_6638778,
        ChunkStatus.C_9774073 c_9774073
    ) {
        this.key = string;
        this.f_4420016 = chunkStatus == null ? this : chunkStatus;
        this.task = c_6638778;
        this.f_3685245 = c_9774073;
        this.range = i;
        this.chunkType = chunkType;
        this.updateHeightMaps = enumSet;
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

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> run(
        ServerWorld serverWorld,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        StructureManager structureManager,
        ChunkMap chunkMap,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> function,
        List<ChunkAccess> list
    ) {
        return this.task.doWork(this, serverWorld, abstractChunkGenerator, structureManager, chunkMap, function, list, list.get(list.size() / 2));
    }

    public CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> m_4749519(
        ServerWorld serverWorld,
        StructureManager structureManager,
        ChunkMap chunkMap,
        Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> function,
        ChunkAccess chunkAccess
    ) {
        return this.f_3685245.doWork(this, serverWorld, structureManager, chunkMap, function, chunkAccess);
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

    public EnumSet<HeightMap.Type> updateHeightMaps() {
        return this.updateHeightMaps;
    }

    public boolean isAtLeast(ChunkStatus chunkStatus) {
        return this.m_0881561() >= chunkStatus.m_0881561();
    }

    @Override
    public String toString() {
        return Registry.f_3397741.getKey(this).toString();
    }

    interface C_0879457 extends ChunkStatus.C_6638778 {
        @Override
        default CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> doWork(
            ChunkStatus chunkStatus,
            ServerWorld serverWorld,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            StructureManager structureManager,
            ChunkMap chunkMap,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> function,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        ) {
            if (!chunkAccess.getStatus().isAtLeast(chunkStatus)) {
                this.doWork(serverWorld, abstractChunkGenerator, list, chunkAccess);
                if (chunkAccess instanceof ProtoChunk) {
                    ((ProtoChunk)chunkAccess).setStatus(chunkStatus);
                }
            }

            return CompletableFuture.completedFuture(Either.left(chunkAccess));
        }

        void doWork(ServerWorld serverWorld, AbstractChunkGenerator<?> abstractChunkGenerator, List<ChunkAccess> list, ChunkAccess chunkAccess);
    }

    interface C_6638778 {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> doWork(
            ChunkStatus chunkStatus,
            ServerWorld serverWorld,
            AbstractChunkGenerator<?> abstractChunkGenerator,
            StructureManager structureManager,
            ChunkMap chunkMap,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> function,
            List<ChunkAccess> list,
            ChunkAccess chunkAccess
        );
    }

    interface C_9774073 {
        CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>> doWork(
            ChunkStatus chunkStatus,
            ServerWorld serverWorld,
            StructureManager structureManager,
            ChunkMap chunkMap,
            Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.C_7867660>>> function,
            ChunkAccess chunkAccess
        );
    }

    public enum ChunkType {
        PROTO_CHUNK,
        WORLD_CHUNK;
    }
}

