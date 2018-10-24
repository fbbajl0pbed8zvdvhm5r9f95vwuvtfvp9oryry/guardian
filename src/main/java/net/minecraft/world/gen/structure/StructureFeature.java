package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_28364041;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkStatus;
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

    public StructureFeature(Function<Dynamic<?>, ? extends C> function) {
        super(function, false);
    }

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
        boolean bl = false;

        for (int n = j - i; n <= j + i; n++) {
            for (int o = k - i; o <= k + i; o++) {
                long p = ChunkPos.toLong(n, o);
                StructureStart structureStart = this.getStructureFromReference(worldAccess, chunkGenerator, (WorldGenRandom)random, p);
                if (structureStart != INVALID && structureStart.getBounds().intersects(l, m, l + 15, m + 15)) {
                    worldAccess.getChunkAt(j, k).addStructureReference(this.getName(), p);
                    structureStart.postProcess(worldAccess, random, new StructureBox(l, m, l + 15, m + 15), new ChunkPos(j, k));
                    structureStart.postPlacement(new ChunkPos(j, k));
                    bl = true;
                }
            }
        }

        return bl;
    }

    protected StructureStart findStructure(WorldAccess worldAccess, BlockPos blockPos, boolean bl) {
        for (StructureStart structureStart : this.getStructureReferences(worldAccess, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (structureStart.isValid() && structureStart.getBounds().contains(blockPos)) {
                if (!bl) {
                    return structureStart;
                }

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
        return this.findStructure(worldAccess, blockPos, false).isValid();
    }

    public boolean isValid(WorldAccess worldAccess, BlockPos blockPos) {
        return this.findStructure(worldAccess, blockPos, true).isValid();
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
        ChunkAccess chunkAccess = worldAccess.getChunkAt(i, j, ChunkStatus.EMPTY);
        LongIterator longIterator = chunkAccess.getStructureReferences(this.getName()).iterator();

        while (longIterator.hasNext()) {
            long l = longIterator.nextLong();
            C_28364041 c_28364041 = worldAccess.getChunkAt(ChunkPos.getX(l), ChunkPos.getZ(l), ChunkStatus.EMPTY);
            StructureStart structureStart = c_28364041.getStructureStart(this.getName());
            if (structureStart != null) {
                list.add(structureStart);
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

        ChunkPos chunkPos = new ChunkPos(l);
        C_28364041 c_28364041 = worldAccess.getChunkAt(chunkPos.x, chunkPos.z, ChunkStatus.EMPTY);
        StructureStart structureStart = c_28364041.getStructureStart(this.getName());
        if (structureStart == null) {
            if (this.isFeatureChunk(chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z)) {
                StructureStart structureStart2 = this.createStructure(worldAccess, chunkGenerator, worldGenRandom, chunkPos.x, chunkPos.z);
                structureStart = structureStart2.isValid() ? structureStart2 : INVALID;
            } else {
                structureStart = INVALID;
            }

            c_28364041.setStructureStart(this.getName(), structureStart);
        }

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

