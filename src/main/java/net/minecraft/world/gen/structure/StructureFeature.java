package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_0983367;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.gen.Configuration;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class StructureFeature<C extends Configuration> extends Feature<C> {
    private static final Logger LOGGER = LogManager.getLogger();

    public StructureFeature(Function<Dynamic<?>, ? extends C> function) {
        super(function, false);
    }

    @Override
    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C configuration
    ) {
        if (!worldAccess.getData().allowStructures()) {
            return false;
        }

        int i = blockPos.getX() >> 4;
        int j = blockPos.getZ() >> 4;
        int k = i << 4;
        int l = j << 4;
        boolean bl = false;

        for (Long long_ : worldAccess.m_0668165(i, j).getStructureReferences(this.getName())) {
            ChunkPos chunkPos = new ChunkPos(long_);
            StructureStart structureStart = worldAccess.m_0668165(chunkPos.x, chunkPos.z).getStructureStart(this.getName());
            if (structureStart != null && structureStart != StructureStart.f_6365920) {
                structureStart.postProcess(worldAccess, random, new StructureBox(k, l, k + 15, l + 15), new ChunkPos(i, j));
                bl = true;
            }
        }

        return bl;
    }

    protected StructureStart findStructure(WorldAccess worldAccess, BlockPos blockPos, boolean bl) {
        for (StructureStart structureStart : this.getStructureReferences(worldAccess, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (structureStart.m_7468581() && structureStart.getBounds().contains(blockPos)) {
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

        return StructureStart.f_6365920;
    }

    public boolean isInsideBounds(WorldAccess worldAccess, BlockPos blockPos) {
        return this.findStructure(worldAccess, blockPos, false).m_7468581();
    }

    public boolean isValid(WorldAccess worldAccess, BlockPos blockPos) {
        return this.findStructure(worldAccess, blockPos, true).m_7468581();
    }

    @Nullable
    public BlockPos findNearestPosition(
        World world, AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator, BlockPos blockPos, int i, boolean bl
    ) {
        if (!abstractChunkGenerator.getBiomeSource().canGenerateStructure(this)) {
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
                        ChunkPos chunkPos = this.getPotentialFeatureChunkPos(abstractChunkGenerator, worldGenRandom, j, k, m, n);
                        StructureStart structureStart = world.m_3079658(chunkPos.x, chunkPos.z, ChunkStatus.f_0220240).getStructureStart(this.getName());
                        if (structureStart != null && structureStart.m_7468581()) {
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
        ChunkAccess chunkAccess = worldAccess.m_3079658(i, j, ChunkStatus.f_1486285);
        LongIterator longIterator = chunkAccess.getStructureReferences(this.getName()).iterator();

        while (longIterator.hasNext()) {
            long l = longIterator.nextLong();
            C_0983367 c_0983367 = worldAccess.m_3079658(ChunkPos.getX(l), ChunkPos.getZ(l), ChunkStatus.f_0220240);
            StructureStart structureStart = c_0983367.getStructureStart(this.getName());
            if (structureStart != null) {
                list.add(structureStart);
            }
        }

        return list;
    }

    protected ChunkPos getPotentialFeatureChunkPos(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j, int k, int l) {
        return new ChunkPos(i + k, j + l);
    }

    public abstract boolean isFeatureChunk(AbstractChunkGenerator<?> abstractChunkGenerator, Random random, int i, int j);

    public abstract StructureFeature.C_5274331 createStructure();

    public abstract String getName();

    public abstract int getLookupRange();

    public interface C_5274331 {
        StructureStart create(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l);
    }
}

