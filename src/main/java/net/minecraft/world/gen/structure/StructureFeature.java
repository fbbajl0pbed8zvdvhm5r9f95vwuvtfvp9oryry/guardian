package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class StructureFeature<C extends Configuration> extends Feature<C> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final StructureStart INVALID = new StructureStart() {
        @Override
        public boolean isValid() {
            return false;
        }
    };

    @Override
    public boolean place(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, C configuration
    ) {
        if (!this.canGenerateStructures(worldAccess)) {
            return false;
        }

        int i = this.getLookupRange();
        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;
        int l = j << 4;
        int m = k << 4;
        long n = ChunkPos.toLong(j, k);
        boolean bl = false;

        for (int o = j - i; o <= j + i; o++) {
            for (int p = k - i; p <= k + i; p++) {
                long q = ChunkPos.toLong(o, p);
                StructureStart structureStart = this.getStructureFromReference(worldAccess, chunkGenerator, (WorldGenRandom)random, q);
                if (structureStart != INVALID && structureStart.getBounds().intersects(l, m, l + 15, m + 15)) {
                    chunkGenerator.getStructureReferences(this).computeIfAbsent(n, lx -> new LongOpenHashSet()).add(q);
                    worldAccess.getChunkSource().getChunkForWorldGen(j, k, true).addStructureReference(this.getName(), q);
                    structureStart.postProcess(worldAccess, random, new StructureBox(l, m, l + 15, m + 15), new ChunkPos(j, k));
                    structureStart.postPlacement(new ChunkPos(j, k));
                    bl = true;
                }
            }
        }

        return bl;
    }

    protected StructureStart findStructure(WorldAccess worldAccess, BlockPos blockPos) {
        for (StructureStart structureStart : this.getStructureReferences(worldAccess, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                for (StructurePiece structurePiece : structureStart.getPieces()) {
                    if (structurePiece.getBounds().contains(blockPos)) {
                        return structureStart;
                    }
                }
            }
        }

        return INVALID;
    }

    public boolean isInsideBounds(WorldAccess worldAccess, BlockPos blockPos) {
        for (StructureStart structureStart : this.getStructureReferences(worldAccess, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                return true;
            }
        }

        return false;
    }

    public boolean isValid(WorldAccess worldAccess, BlockPos blockPos) {
        return this.findStructure(worldAccess, blockPos).isValid();
    }

    @Nullable
    public BlockPos findNearestPosition(World world, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, BlockPos blockPos, int i, boolean bl) {
        if (!chunkGenerator.getBiomeSource().canGenerateStructure(this)) {
            return null;
        }

        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;
        int l = 0;
        WorldGenRandom worldGenRandom = new WorldGenRandom();

        while (l <= i) {
            for (int m = -l; m <= l; m++) {
                boolean bl2 = m == -l || m == l;

                for (int n = -l; n <= l; n++) {
                    boolean bl3 = n == -l || n == l;
                    if (bl2 || bl3) {
                        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(chunkGenerator, worldGenRandom, j, k, m, n);
                        StructureStart structureStart = this.getStructureFromReference(world, chunkGenerator, worldGenRandom, chunkPos.toLong());
                        if (structureStart != INVALID) {
                            if (bl && structureStart.canBeReferenced()) {
                                structureStart.addReference();
                                return structureStart.getLocatePos();
                            }

                            if (!bl) {
                                return structureStart.getLocatePos();
                            }
                        }

                        if (l == 0) {
                            break;
                        }
                    }
                }

                if (l == 0) {
                    break;
                }
            }

            l++;
        }

        return null;
    }

    private List<StructureStart> getStructureReferences(WorldAccess worldAccess, int i, int j) {
        List<StructureStart> list = Lists.newArrayList();
        Long2ObjectMap<StructureStart> long2ObjectMap = worldAccess.getChunkSource().getGenerator().getStructureStarts(this);
        Long2ObjectMap<LongSet> long2ObjectMap2 = worldAccess.getChunkSource().getGenerator().getStructureReferences(this);
        long l = ChunkPos.toLong(i, j);
        LongSet longSet = long2ObjectMap2.get(l);
        if (longSet == null) {
            longSet = worldAccess.getChunkSource().getChunkForWorldGen(i, j, true).getStructureReferences(this.getName());
            long2ObjectMap2.put(l, longSet);
        }

        for (Long long_ : longSet) {
            StructureStart structureStart = long2ObjectMap.get(long_);
            if (structureStart != null) {
                list.add(structureStart);
            } else {
                ChunkPos chunkPos = new ChunkPos(long_);
                ChunkAccess chunkAccess = worldAccess.getChunkSource().getChunkForWorldGen(chunkPos.x, chunkPos.z, true);
                structureStart = chunkAccess.getStructureStart(this.getName());
                if (structureStart != null) {
                    long2ObjectMap.put(long_, structureStart);
                    list.add(structureStart);
                }
            }
        }

        return list;
    }

    private StructureStart getStructureFromReference(
        WorldAccess worldAccess, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, WorldGenRandom worldGenRandom, long l
    ) {
        if (!chunkGenerator.getBiomeSource().canGenerateStructure(this)) {
            return INVALID;
        }

        Long2ObjectMap<StructureStart> long2ObjectMap = chunkGenerator.getStructureStarts(this);
        StructureStart structureStart = long2ObjectMap.get(l);
        if (structureStart != null) {
            return structureStart;
        }

        ChunkPos chunkPos = new ChunkPos(l);
        ChunkAccess chunkAccess = worldAccess.getChunkSource().getChunkForWorldGen(chunkPos.x, chunkPos.z, false);
        if (chunkAccess != null) {
            structureStart = chunkAccess.getStructureStart(this.getName());
            if (structureStart != null) {
                long2ObjectMap.put(l, structureStart);
                return structureStart;
            }
        }

        if (this.isFeatureChunk(chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z)) {
            StructureStart structureStart2 = this.createStructure(worldAccess, chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z);
            structureStart = structureStart2.isValid() ? structureStart2 : INVALID;
        } else {
            structureStart = INVALID;
        }

        if (structureStart.isValid()) {
            worldAccess.getChunkSource().getChunkForWorldGen(chunkPos.x, chunkPos.z, true).setStructureStart(this.getName(), structureStart);
        }

        long2ObjectMap.put(l, structureStart);
        return structureStart;
    }

    protected ChunkPos getPotentialFeatureChunkPos(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        return new ChunkPos(i + k, j + l);
    }

    protected abstract boolean isFeatureChunk(ChunkGenerator<?> chunkGenerator, Random random, int i, int j);

    protected abstract boolean canGenerateStructures(WorldAccess worldAccess);

    protected abstract StructureStart createStructure(WorldAccess worldAccess, ChunkGenerator<?> chunkGenerator, WorldGenRandom worldGenRandom, int i, int j);

    protected abstract String getName();

    public abstract int getLookupRange();
}

