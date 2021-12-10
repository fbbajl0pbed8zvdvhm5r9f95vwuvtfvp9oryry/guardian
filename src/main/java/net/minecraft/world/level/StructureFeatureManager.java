package net.minecraft.world.level;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.FeatureAccess;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

public class StructureFeatureManager {
    private final LevelAccessor level;
    private final WorldGenSettings worldGenSettings;
    private final StructureCheck structureCheck;

    public StructureFeatureManager(LevelAccessor level, WorldGenSettings worldGenSettings, StructureCheck structureCheck) {
        this.level = level;
        this.worldGenSettings = worldGenSettings;
        this.structureCheck = structureCheck;
    }

    public StructureFeatureManager forWorldGenRegion(WorldGenRegion region) {
        if (region.getLevel() != this.level) {
            throw new IllegalStateException("Using invalid feature manager (source level: " + region.getLevel() + ", region: " + region);
        } else {
            return new StructureFeatureManager(region, this.worldGenSettings, this.structureCheck);
        }
    }

    public List<? extends StructureStart<?>> startsForFeature(SectionPos pos, StructureFeature<?> structure) {
        LongSet longSet = this.level.getChunk(pos.x(), pos.z(), ChunkStatus.STRUCTURE_REFERENCES).getReferencesForFeature(structure);
        Builder<StructureStart<?>> builder = ImmutableList.builder();

        for (long l : longSet) {
            SectionPos sectionPos = SectionPos.of(new ChunkPos(l), this.level.getMinSection());
            StructureStart<?> structureStart = this.getStartForFeature(
                sectionPos, structure, this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_STARTS)
            );
            if (structureStart != null && structureStart.isValid()) {
                builder.add(structureStart);
            }
        }

        return builder.build();
    }

    @Nullable
    public StructureStart<?> getStartForFeature(SectionPos sectionPos, StructureFeature<?> structure, FeatureAccess reader) {
        return reader.getStartForFeature(structure);
    }

    public void setStartForFeature(SectionPos sectionPos, StructureFeature<?> structure, StructureStart<?> start, FeatureAccess reader) {
        reader.setStartForFeature(structure, start);
    }

    public void addReferenceForFeature(SectionPos sectionPos, StructureFeature<?> structure, long chunkValue, FeatureAccess reader) {
        reader.addReferenceForFeature(structure, chunkValue);
    }

    public boolean shouldGenerateFeatures() {
        return this.worldGenSettings.generateFeatures();
    }

    public StructureStart<?> getStructureAt(BlockPos pos, StructureFeature<?> structure) {
        for (StructureStart<?> structureStart : this.startsForFeature(SectionPos.of(pos), structure)) {
            if (structureStart.getBoundingBox().isInside(pos)) {
                return structureStart;
            }
        }

        return StructureStart.INVALID_START;
    }

    public StructureStart<?> getStructureWithPieceAt(BlockPos blockPos, StructureFeature<?> structureFeature) {
        for (StructureStart<?> structureStart : this.startsForFeature(SectionPos.of(blockPos), structureFeature)) {
            for (StructurePiece structurePiece : structureStart.getPieces()) {
                if (structurePiece.getBoundingBox().isInside(blockPos)) {
                    return structureStart;
                }
            }
        }

        return StructureStart.INVALID_START;
    }

    public boolean hasAnyStructureAt(BlockPos blockPos) {
        SectionPos sectionPos = SectionPos.of(blockPos);
        return this.level.getChunk(sectionPos.x(), sectionPos.z(), ChunkStatus.STRUCTURE_REFERENCES).hasAnyStructureReferences();
    }

    public StructureCheckResult checkStructurePresence(ChunkPos chunkPos, StructureFeature<?> structureFeature, boolean bl) {
        return this.structureCheck.checkStart(chunkPos, structureFeature, bl);
    }

    public void addReference(StructureStart<?> structureStart) {
        structureStart.addReference();
        this.structureCheck.incrementReference(structureStart.getChunkPos(), structureStart.getFeature());
    }
}

